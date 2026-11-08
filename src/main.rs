use anyhow::{anyhow, bail, Context, Result};
use futures_util::StreamExt;
use reqwest::header::{
    ACCEPT, ACCEPT_ENCODING, CONTENT_RANGE, RETRY_AFTER, RANGE,
};
use reqwest::{Client, Response, StatusCode};
use serde::Deserialize;
use std::env;
use std::sync::{
    atomic::{AtomicU64, Ordering},
    Arc,
};
use std::time::{Duration, Instant};
use tokio::task::{JoinHandle, JoinSet};
use tokio::time::sleep;

const RELEASE_URL: &str =
    "https://api.github.com/repos/xecured/files/releases/tags/arch-full";
const ASSET_NAME: &str = "archlinux-2026.06.01-x86_64.iso";
const API_VERSION: &str = "2022-11-28";
const MAX_ATTEMPTS: usize = 4;
const MAX_CONNECTIONS: usize = 8;
const PARALLEL_MIN_SIZE: u64 = 64 * 1024 * 1024;

#[derive(Debug, Deserialize)]
struct Release {
    tag_name: String,
    assets: Vec<ReleaseAsset>,
}

#[derive(Debug, Deserialize)]
struct ReleaseAsset {
    id: u64,
    name: String,
    size: u64,
}

fn build_client() -> Result<Client> {
    Ok(Client::builder()
        .user_agent(concat!(
            "release-download-bench/",
            env!("CARGO_PKG_VERSION")
        ))
        .https_only(true)
        .connect_timeout(Duration::from_secs(30))
        .read_timeout(Duration::from_secs(90))
        .pool_idle_timeout(Duration::from_secs(120))
        .pool_max_idle_per_host(16)
        .tcp_keepalive(Duration::from_secs(30))
        .tcp_nodelay(true)
        .http2_adaptive_window(true)
        .http2_keep_alive_interval(Duration::from_secs(20))
        .http2_keep_alive_timeout(Duration::from_secs(10))
        .http2_keep_alive_while_idle(true)
        .redirect(reqwest::redirect::Policy::limited(20))
        .build()
        .context("building the HTTP client")?)
}

fn format_bytes(bytes: u64) -> String {
    const UNITS: [&str; 5] = ["B", "KiB", "MiB", "GiB", "TiB"];
    let mut value = bytes as f64;
    let mut unit = 0;
    while value >= 1024.0 && unit < UNITS.len() - 1 {
        value /= 1024.0;
        unit += 1;
    }
    format!("{value:.2} {}", UNITS[unit])
}

fn format_rate(bytes_per_second: f64) -> String {
    format!(
        "{:.2} MiB/s ({:.2} Mbit/s)",
        bytes_per_second / 1024.0 / 1024.0,
        bytes_per_second * 8.0 / 1_000_000.0
    )
}

fn retry_delay(attempt: usize, response: Option<&Response>) -> Duration {
    if let Some(seconds) = response
        .and_then(|r| r.headers().get(RETRY_AFTER))
        .and_then(|v| v.to_str().ok())
        .and_then(|s| s.parse::<u64>().ok())
    {
        return Duration::from_secs(seconds.min(60));
    }

    let exponent = attempt.saturating_sub(1).min(5) as u32;
    Duration::from_secs((1_u64 << exponent).min(30))
}

fn is_retryable_status(status: StatusCode, response: &Response) -> bool {
    status == StatusCode::TOO_MANY_REQUESTS
        || status == StatusCode::REQUEST_TIMEOUT
        || status.is_server_error()
        || (status == StatusCode::FORBIDDEN
            && response.headers().contains_key(RETRY_AFTER))
}

fn token_for_url<'a>(url: &str, token: Option<&'a str>) -> Option<&'a str> {
    // Never send the GitHub token to the external release-asset CDN.
    if url.starts_with("https://api.github.com/") {
        token
    } else {
        None
    }
}

async fn send_get(
    client: &Client,
    url: &str,
    token: Option<&str>,
    accept: &str,
    byte_range: Option<(u64, u64)>,
) -> Result<Response> {
    let mut last_error = None;
    let target = if url.starts_with("https://api.github.com/") {
        "GitHub API"
    } else {
        "release CDN"
    };

    for attempt in 1..=MAX_ATTEMPTS {
        let mut request = client
            .get(url)
            .header(ACCEPT, accept)
            .header(ACCEPT_ENCODING, "identity")
            .header("X-GitHub-Api-Version", API_VERSION);

        if let Some(token) = token_for_url(url, token) {
            request = request.bearer_auth(token);
        }

        if let Some((start, end)) = byte_range {
            request = request.header(RANGE, format!("bytes={start}-{end}"));
        }

        match request.send().await {
            Ok(response) if response.status().is_success() => return Ok(response),
            Ok(response) => {
                let status = response.status();
                if !is_retryable_status(status, &response) || attempt == MAX_ATTEMPTS {
                    bail!("HTTP {status} returned while requesting {url}");
                }

                let delay = retry_delay(attempt, Some(&response));
                eprintln!(
                    "Transient HTTP {status}; retrying attempt {}/{} in {}s",
                    attempt + 1,
                    MAX_ATTEMPTS,
                    delay.as_secs()
                );
                sleep(delay).await;
            }
            Err(error) => {
                let retryable =
                    error.is_connect() || error.is_timeout() || error.is_request();

                if !retryable || attempt == MAX_ATTEMPTS {
                    return Err(error).with_context(|| format!("request to {target} failed"));
                }

                last_error = Some(error.to_string());
                let delay = retry_delay(attempt, None);
                eprintln!(
                    "Network error; retrying attempt {}/{} in {}s: {}",
                    attempt + 1,
                    MAX_ATTEMPTS,
                    delay.as_secs(),
                    last_error.as_deref().unwrap_or("unknown error")
                );
                sleep(delay).await;
            }
        }
    }

    Err(anyhow!(
        "request to {target} failed after {MAX_ATTEMPTS} attempts: {}",
        last_error.unwrap_or_else(|| "server kept returning a retryable response".to_owned())
    ))
}

async fn fetch_release(client: &Client, token: Option<&str>) -> Result<Release> {
    let response = send_get(
        client,
        RELEASE_URL,
        token,
        "application/vnd.github+json",
        None,
    )
    .await
    .context("fetching GitHub release metadata")?;

    response
        .json::<Release>()
        .await
        .context("parsing GitHub release metadata")
}

fn parse_content_range(value: &str) -> Option<(u64, u64, u64)> {
    let value = value.strip_prefix("bytes ")?;
    let (range, total) = value.split_once('/')?;
    let (start, end) = range.split_once('-')?;

    Some((
        start.parse().ok()?,
        end.parse().ok()?,
        total.parse().ok()?,
    ))
}

fn start_progress_logger(
    network_bytes: Arc<AtomicU64>,
) -> JoinHandle<()> {
    tokio::spawn(async move {
        let started = Instant::now();
        let mut previous_bytes = 0_u64;

        loop {
            sleep(Duration::from_secs(1)).await;

            let current_bytes = network_bytes.load(Ordering::Relaxed);
            let interval_bytes = current_bytes.saturating_sub(previous_bytes);
            previous_bytes = current_bytes;

            let instantaneous = interval_bytes as f64;
            let average = current_bytes as f64 / started.elapsed().as_secs_f64().max(0.001);

            println!(
                "Network received: {} | current: {} | average: {}",
                format_bytes(current_bytes),
                format_rate(instantaneous),
                format_rate(average)
            );
        }
    })
}

fn print_result(
    mode: &str,
    expected_bytes: u64,
    network_bytes: u64,
    elapsed: Duration,
) {
    let seconds = elapsed.as_secs_f64().max(0.001);
    let payload_rate = expected_bytes as f64 / seconds;
    let network_rate = network_bytes as f64 / seconds;

    println!();
    println!("===== DOWNLOAD RESULT =====");
    println!("Transfer mode       : {mode}");
    println!("File size           : {}", format_bytes(expected_bytes));
    println!("Network bytes read  : {}", format_bytes(network_bytes));
    println!("Elapsed             : {seconds:.2} seconds");
    println!("Payload throughput  : {}", format_rate(payload_rate));
    println!("Wire throughput     : {}", format_rate(network_rate));

    if network_bytes > expected_bytes {
        println!(
            "Retry overhead      : {}",
            format_bytes(network_bytes - expected_bytes)
        );
    }
}

async fn stream_full_response(
    response: Response,
    expected_bytes: u64,
    network_bytes: &AtomicU64,
) -> Result<u64> {
    if let Some(length) = response.content_length() {
        if length != expected_bytes {
            bail!(
                "server reported {} bytes, but release metadata says {} bytes",
                length,
                expected_bytes
            );
        }
    }

    let mut stream = response.bytes_stream();
    let mut received = 0_u64;

    while let Some(chunk) = stream.next().await {
        let chunk = chunk.context("connection interrupted while reading the asset")?;
        let length = chunk.len() as u64;

        received = received
            .checked_add(length)
            .ok_or_else(|| anyhow!("download byte counter overflow"))?;
        network_bytes.fetch_add(length, Ordering::Relaxed);

        if received > expected_bytes {
            bail!("server sent more data than the advertised asset size");
        }
        // The chunk is intentionally dropped here: this is a network benchmark,
        // not a disk-write benchmark.
    }

    if received != expected_bytes {
        bail!(
            "incomplete response: received {} of {} bytes",
            received,
            expected_bytes
        );
    }

    Ok(received)
}

async fn download_single_stream(
    client: &Client,
    initial_response: Option<Response>,
    url: &str,
    token: Option<&str>,
    expected_bytes: u64,
) -> Result<()> {
    let network_bytes = Arc::new(AtomicU64::new(0));
    let progress_task = start_progress_logger(Arc::clone(&network_bytes));
    let started = Instant::now();

    let mut first_response = initial_response;
    let mut last_error = None;

    for attempt in 1..=MAX_ATTEMPTS {
        let response = match first_response.take() {
            Some(response) => response,
            None => {
                send_get(
                    client,
                    url,
                    token_for_url(url, token),
                    "application/octet-stream",
                    None,
                )
                .await
                .context("restarting full asset download")?
            }
        };

        match stream_full_response(response, expected_bytes, &network_bytes).await {
            Ok(_) => {
                let elapsed = started.elapsed();
                let total_network_bytes = network_bytes.load(Ordering::Relaxed);
                progress_task.abort();
                print_result(
                    "single HTTP stream",
                    expected_bytes,
                    total_network_bytes,
                    elapsed,
                );
                return Ok(());
            }
            Err(error) => {
                last_error = Some(error.to_string());
                eprintln!(
                    "Stream attempt {attempt}/{MAX_ATTEMPTS} failed: {error}"
                );

                if attempt < MAX_ATTEMPTS {
                    let delay = retry_delay(attempt, None);
                    eprintln!("Restarting the stream in {}s", delay.as_secs());
                    sleep(delay).await;
                }
            }
        }
    }

    progress_task.abort();
    Err(anyhow!(
        "download did not complete after {MAX_ATTEMPTS} attempts: {}",
        last_error.unwrap_or_else(|| "unknown stream error".to_owned())
    ))
}

async fn download_one_range(
    client: Client,
    url: String,
    token: Option<String>,
    start: u64,
    end: u64,
    total_size: u64,
    network_bytes: Arc<AtomicU64>,
) -> Result<u64> {
    let expected_range_size = end - start + 1;
    let mut last_error = None;

    for attempt in 1..=MAX_ATTEMPTS {
        let response = match send_get(
            &client,
            &url,
            token.as_deref(),
            "application/octet-stream",
            Some((start, end)),
        )
        .await
        {
            Ok(response) => response,
            Err(error) => {
                last_error = Some(error.to_string());
                if attempt < MAX_ATTEMPTS {
                    sleep(retry_delay(attempt, None)).await;
                    continue;
                }
                break;
            }
        };

        if response.status() != StatusCode::PARTIAL_CONTENT {
            bail!(
                "server stopped honoring byte ranges (HTTP {})",
                response.status()
            );
        }

        let content_range = response
            .headers()
            .get(CONTENT_RANGE)
            .and_then(|value| value.to_str().ok())
            .and_then(parse_content_range)
            .ok_or_else(|| anyhow!("range response did not include a valid Content-Range"))?;

        if content_range != (start, end, total_size) {
            bail!(
                "unexpected Content-Range: got {:?}, expected ({start}, {end}, {total_size})",
                content_range
            );
        }

        if let Some(length) = response.content_length() {
            if length != expected_range_size {
                bail!(
                    "range response length mismatch: got {length}, expected {expected_range_size}"
                );
            }
        }

        let mut stream = response.bytes_stream();
        let mut received = 0_u64;
        let mut stream_error = None;

        while let Some(chunk) = stream.next().await {
            match chunk {
                Ok(chunk) => {
                    let length = chunk.len() as u64;
                    received = received
                        .checked_add(length)
                        .ok_or_else(|| anyhow!("range byte counter overflow"))?;
                    network_bytes.fetch_add(length, Ordering::Relaxed);

                    if received > expected_range_size {
                        bail!("server sent more bytes than requested for range {start}-{end}");
                    }
                }
                Err(error) => {
                    stream_error = Some(error.to_string());
                    break;
                }
            }
        }

        if stream_error.is_none() && received == expected_range_size {
            return Ok(received);
        }

        last_error = Some(stream_error.unwrap_or_else(|| {
            format!(
                "range {start}-{end} ended after {received} of {expected_range_size} bytes"
            )
        }));

        if attempt < MAX_ATTEMPTS {
            let delay = retry_delay(attempt, None);
            eprintln!(
                "Range {start}-{end} interrupted; retrying in {}s",
                delay.as_secs()
            );
            sleep(delay).await;
        }
    }

    bail!(
        "range {start}-{end} failed after {MAX_ATTEMPTS} attempts: {}",
        last_error.unwrap_or_else(|| "unknown range error".to_owned())
    )
}

async fn download_parallel_ranges(
    client: &Client,
    url: &str,
    token: Option<&str>,
    expected_bytes: u64,
    connections: usize,
) -> Result<()> {
    let connection_count = connections.min(expected_bytes as usize).max(1);
    let network_bytes = Arc::new(AtomicU64::new(0));
    let progress_task = start_progress_logger(Arc::clone(&network_bytes));
    let started = Instant::now();

    println!("Using {connection_count} parallel byte-range streams.");

    let mut tasks = JoinSet::new();

    for index in 0..connection_count {
        let start = ((expected_bytes as u128 * index as u128)
            / connection_count as u128) as u64;
        let end = ((expected_bytes as u128 * (index + 1) as u128)
            / connection_count as u128) as u64
            - 1;

        tasks.spawn(download_one_range(
            client.clone(),
            url.to_owned(),
            token.map(str::to_owned),
            start,
            end,
            expected_bytes,
            Arc::clone(&network_bytes),
        ));
    }

    let mut completed_bytes = 0_u64;

    while let Some(result) = tasks.join_next().await {
        match result {
            Ok(Ok(bytes)) => completed_bytes += bytes,
            Ok(Err(error)) => {
                tasks.abort_all();
                progress_task.abort();
                return Err(error).context("parallel range download failed");
            }
            Err(error) => {
                tasks.abort_all();
                progress_task.abort();
                return Err(error).context("parallel download task failed");
            }
        }
    }

    let elapsed = started.elapsed();
    let total_network_bytes = network_bytes.load(Ordering::Relaxed);
    progress_task.abort();

    if completed_bytes != expected_bytes {
        bail!(
            "parallel download incomplete: received {} of {} unique bytes",
            completed_bytes,
            expected_bytes
        );
    }

    print_result(
        "parallel HTTP byte ranges",
        expected_bytes,
        total_network_bytes,
        elapsed,
    );

    Ok(())
}

fn configured_connections() -> usize {
    env::var("DOWNLOAD_CONNECTIONS")
        .ok()
        .and_then(|value| value.parse::<usize>().ok())
        .unwrap_or(4)
        .clamp(1, MAX_CONNECTIONS)
}

#[tokio::main]
async fn main() -> Result<()> {
    let token = env::var("GITHUB_TOKEN")
        .ok()
        .filter(|value| !value.trim().is_empty());
    let connections = configured_connections();
    let client = build_client()?;

    println!("===== RUST DOWNLOAD BENCHMARK =====");
    println!("OS / architecture : {} / {}", env::consts::OS, env::consts::ARCH);
    println!("Rust package      : {}", env!("CARGO_PKG_VERSION"));
    println!("Asset             : {ASSET_NAME}");
    println!("Parallel streams  : {connections}");
    println!(
        "GitHub API token  : {}",
        if token.is_some() { "enabled" } else { "not available" }
    );
    println!("TLS               : Rustls");
    println!("HTTP              : HTTP/2 enabled; protocol negotiated with server");
    println!("Output            : streamed and discarded (no disk I/O)");

    println!();
    println!("===== RESOLVE RELEASE =====");
    let release = fetch_release(&client, token.as_deref()).await?;
    let asset = release
        .assets
        .iter()
        .find(|asset| asset.name == ASSET_NAME)
        .ok_or_else(|| anyhow!("asset not found in release {}: {ASSET_NAME}", release.tag_name))?;

    if asset.size == 0 {
        bail!("release asset reports an empty file");
    }

    let asset_api_url = format!(
        "https://api.github.com/repos/xecured/files/releases/assets/{}",
        asset.id
    );

    println!("Release tag : {}", release.tag_name);
    println!("Asset ID    : {}", asset.id);
    println!("Asset size  : {}", format_bytes(asset.size));

    println!();
    println!("===== PROBE CDN RANGE SUPPORT =====");
    let probe = send_get(
        &client,
        &asset_api_url,
        token.as_deref(),
        "application/octet-stream",
        Some((0, 0)),
    )
    .await
    .context("resolving the release asset download URL")?;

    let final_url = probe.url().to_string();
    let is_github_api_url = final_url.starts_with("https://api.github.com/");
    let range_info = probe
        .headers()
        .get(CONTENT_RANGE)
        .and_then(|value| value.to_str().ok())
        .and_then(parse_content_range);

    if probe.status() == StatusCode::OK {
        println!("Byte ranges are not supported; using a single streaming connection.");
        return download_single_stream(
            &client,
            Some(probe),
            &final_url,
            token.as_deref(),
            asset.size,
        )
        .await;
    }

    let supports_ranges = probe.status() == StatusCode::PARTIAL_CONTENT
        && range_info == Some((0, 0, asset.size));

    if supports_ranges
        && asset.size >= PARALLEL_MIN_SIZE
        && connections > 1
        && !is_github_api_url
    {
        // The API token was used only for the API request. The signed CDN URL
        // is used for ranges, with no Authorization header sent to that host.
        drop(probe);
        println!("CDN supports byte ranges; starting parallel transfer.");
        match download_parallel_ranges(
            &client,
            &final_url,
            None,
            asset.size,
            connections,
        )
        .await
        {
            Ok(()) => Ok(()),
            Err(error) => {
                eprintln!("Parallel transfer failed: {error}");
                eprintln!("Falling back to a single streaming connection.");
                download_single_stream(
                    &client,
                    None,
                    &final_url,
                    None,
                    asset.size,
                )
                .await
            }
        }
    } else {
        drop(probe);
        if supports_ranges && is_github_api_url {
            println!("Asset endpoint did not redirect to a CDN; avoiding parallel API requests.");
        } else if !supports_ranges {
            println!("Range support was not confirmed; switching to a normal full GET.");
        } else {
            println!("Asset is small; using one streaming connection.");
        }

        download_single_stream(
            &client,
            None,
            &final_url,
            token.as_deref(),
            asset.size,
        )
        .await
    }
}
