use anyhow::{anyhow, bail, Context, Result};
use futures_util::StreamExt;
use reqwest::header::{ACCEPT, ACCEPT_ENCODING, CONTENT_RANGE, RETRY_AFTER, RANGE};
use reqwest::{Client, Response, StatusCode};
use std::env;
use std::fs::File;
use std::io::{Seek, SeekFrom, Write};
use std::sync::{
    atomic::{AtomicU64, Ordering},
    Arc,
};
use std::time::{Duration, Instant};
use tokio::sync::Mutex;
use tokio::task::{JoinHandle, JoinSet};
use tokio::time::sleep;

const MAX_ATTEMPTS: usize = 4;
const MAX_CONNECTIONS: usize = 8;
const PARALLEL_MIN_SIZE: u64 = 64 * 1024 * 1024;
const DOWNLOAD_URL: &str =
    "https://iso.cachyos.org/desktop/260809/cachyos-desktop-linux-260809.iso";
const OUTPUT_FILE: &str = "cachyos-desktop-linux-260809.iso";

fn build_client() -> Result<Client> {
    Client::builder()
        .user_agent(concat!("cachyos-iso-downloader/", env!("CARGO_PKG_VERSION")))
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
        .context("building the HTTP client")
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
    Duration::from_secs((1_u64 << attempt.saturating_sub(1).min(5)).min(30))
}

fn retryable_status(status: StatusCode, response: &Response) -> bool {
    status == StatusCode::TOO_MANY_REQUESTS
        || status == StatusCode::REQUEST_TIMEOUT
        || status.is_server_error()
        || (status == StatusCode::FORBIDDEN && response.headers().contains_key(RETRY_AFTER))
}

async fn get_response(
    client: &Client,
    url: &str,
    byte_range: Option<(u64, u64)>,
) -> Result<Response> {
    let mut last_error = None;
    for attempt in 1..=MAX_ATTEMPTS {
        let mut request = client
            .get(url)
            .header(ACCEPT, "application/octet-stream")
            .header(ACCEPT_ENCODING, "identity");
        if let Some((start, end)) = byte_range {
            request = request.header(RANGE, format!("bytes={start}-{end}"));
        }

        match request.send().await {
            Ok(response) if response.status().is_success() => return Ok(response),
            Ok(response) => {
                let status = response.status();
                if !retryable_status(status, &response) || attempt == MAX_ATTEMPTS {
                    bail!("HTTP {status} returned while requesting {url}");
                }
                let delay = retry_delay(attempt, Some(&response));
                eprintln!("HTTP {status}; retrying in {}s", delay.as_secs());
                sleep(delay).await;
            }
            Err(error) => {
                if !(error.is_connect() || error.is_timeout() || error.is_request())
                    || attempt == MAX_ATTEMPTS
                {
                    return Err(error).context("HTTP request failed");
                }
                last_error = Some(error.to_string());
                let delay = retry_delay(attempt, None);
                eprintln!("Network error; retrying in {}s: {error}", delay.as_secs());
                sleep(delay).await;
            }
        }
    }
    Err(anyhow!(
        "request failed after {MAX_ATTEMPTS} attempts: {}",
        last_error.unwrap_or_else(|| "unknown network error".to_owned())
    ))
}

fn parse_content_range(value: &str) -> Option<(u64, u64, u64)> {
    let value = value.strip_prefix("bytes ")?;
    let (range, total) = value.split_once('/')?;
    let (start, end) = range.split_once('-')?;
    Some((start.parse().ok()?, end.parse().ok()?, total.parse().ok()?))
}

fn start_progress_logger(network_bytes: Arc<AtomicU64>) -> JoinHandle<()> {
    tokio::spawn(async move {
        let started = Instant::now();
        let mut previous = 0_u64;
        loop {
            sleep(Duration::from_secs(1)).await;
            let current = network_bytes.load(Ordering::Relaxed);
            let interval = current.saturating_sub(previous);
            previous = current;
            let average = current as f64 / started.elapsed().as_secs_f64().max(0.001);
            println!(
                "Received: {} | current: {} | average: {}",
                format_bytes(current),
                format_rate(interval as f64),
                format_rate(average)
            );
        }
    })
}

fn print_result(mode: &str, expected: u64, network: u64, elapsed: Duration) {
    let seconds = elapsed.as_secs_f64().max(0.001);
    println!("\n===== DOWNLOAD COMPLETE =====");
    println!("File              : {OUTPUT_FILE}");
    println!("Transfer mode     : {mode}");
    println!("File size         : {}", format_bytes(expected));
    println!("Network bytes     : {}", format_bytes(network));
    println!("Elapsed           : {seconds:.2} seconds");
    println!("Average throughput: {}", format_rate(expected as f64 / seconds));
    if network > expected {
        println!("Retry overhead    : {}", format_bytes(network - expected));
    }
}

async fn write_at(file: &Arc<Mutex<File>>, offset: u64, data: &[u8]) -> Result<()> {
    let mut file = file.lock().await;
    file.seek(SeekFrom::Start(offset)).context("seeking output file")?;
    file.write_all(data).context("writing output file")?;
    Ok(())
}

async fn stream_full_response(
    response: Response,
    expected_bytes: u64,
    network_bytes: &AtomicU64,
    output: &Arc<Mutex<File>>,
) -> Result<u64> {
    if let Some(length) = response.content_length() {
        if length != expected_bytes {
            bail!("server reported {length} bytes; expected {expected_bytes}");
        }
    }

    let mut stream = response.bytes_stream();
    let mut received = 0_u64;
    while let Some(chunk) = stream.next().await {
        let chunk = chunk.context("connection interrupted while reading the ISO")?;
        let length = chunk.len() as u64;
        let next = received.checked_add(length).ok_or_else(|| anyhow!("byte counter overflow"))?;
        if next > expected_bytes {
            bail!("server sent more data than the advertised ISO size");
        }
        write_at(output, received, &chunk).await?;
        received = next;
        network_bytes.fetch_add(length, Ordering::Relaxed);
    }

    if received != expected_bytes {
        bail!("incomplete response: received {received} of {expected_bytes} bytes");
    }
    output.lock().await.flush().context("flushing ISO to disk")?;
    Ok(received)
}

async fn download_single(
    client: &Client,
    initial_response: Option<Response>,
    url: &str,
    expected_bytes: u64,
) -> Result<()> {
    let file = Arc::new(Mutex::new(File::create(OUTPUT_FILE).context("creating ISO file")?));
    let network_bytes = Arc::new(AtomicU64::new(0));
    let progress = start_progress_logger(Arc::clone(&network_bytes));
    let started = Instant::now();
    let mut first_response = initial_response;
    let mut last_error = None;

    for attempt in 1..=MAX_ATTEMPTS {
        {
            let file = file.lock().await;
            file.set_len(0).context("resetting partial ISO before retry")?;
        }
        let response = match first_response.take() {
            Some(response) => response,
            None => get_response(client, url, None).await.context("restarting ISO download")?,
        };

        match stream_full_response(response, expected_bytes, &network_bytes, &file).await {
            Ok(_) => {
                progress.abort();
                print_result(
                    "single HTTP stream",
                    expected_bytes,
                    network_bytes.load(Ordering::Relaxed),
                    started.elapsed(),
                );
                return Ok(());
            }
            Err(error) => {
                last_error = Some(error.to_string());
                eprintln!("Download attempt {attempt}/{MAX_ATTEMPTS} failed: {error}");
                if attempt < MAX_ATTEMPTS {
                    sleep(retry_delay(attempt, None)).await;
                }
            }
        }
    }

    progress.abort();
    bail!(
        "ISO download failed after {MAX_ATTEMPTS} attempts: {}",
        last_error.unwrap_or_else(|| "unknown error".to_owned())
    )
}

async fn download_one_range(
    client: Client,
    url: String,
    start: u64,
    end: u64,
    total_size: u64,
    output: Arc<Mutex<File>>,
    network_bytes: Arc<AtomicU64>,
) -> Result<u64> {
    let expected = end - start + 1;
    let mut last_error = None;

    for attempt in 1..=MAX_ATTEMPTS {
        let response = match get_response(&client, &url, Some((start, end))).await {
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
            bail!("server did not honour byte range {start}-{end}");
        }
        let actual_range = response
            .headers()
            .get(CONTENT_RANGE)
            .and_then(|v| v.to_str().ok())
            .and_then(parse_content_range)
            .ok_or_else(|| anyhow!("missing or invalid Content-Range header"))?;
        if actual_range != (start, end, total_size) {
            bail!("unexpected Content-Range {actual_range:?} for {start}-{end}");
        }
        if let Some(length) = response.content_length() {
            if length != expected {
                bail!("range length mismatch: got {length}, expected {expected}");
            }
        }

        let mut stream = response.bytes_stream();
        let mut received = 0_u64;
        let mut stream_error = None;
        while let Some(chunk) = stream.next().await {
            match chunk {
                Ok(chunk) => {
                    let length = chunk.len() as u64;
                    let next = received.checked_add(length).ok_or_else(|| anyhow!("range byte counter overflow"))?;
                    if next > expected {
                        bail!("server sent too many bytes for range {start}-{end}");
                    }
                    write_at(&output, start + received, &chunk).await?;
                    received = next;
                    network_bytes.fetch_add(length, Ordering::Relaxed);
                }
                Err(error) => {
                    stream_error = Some(error.to_string());
                    break;
                }
            }
        }

        if stream_error.is_none() && received == expected {
            return Ok(received);
        }
        last_error = Some(stream_error.unwrap_or_else(|| format!("range received {received} of {expected} bytes")));
        if attempt < MAX_ATTEMPTS {
            sleep(retry_delay(attempt, None)).await;
        }
    }

    bail!(
        "range {start}-{end} failed: {}",
        last_error.unwrap_or_else(|| "unknown range error".to_owned())
    )
}

async fn download_parallel(
    client: &Client,
    url: &str,
    expected_bytes: u64,
    connections: usize,
) -> Result<()> {
    let count = connections.min(expected_bytes as usize).max(1);
    let output = Arc::new(Mutex::new(
        File::create(OUTPUT_FILE).context("creating ISO output file")?,
    ));
    output.lock().await.set_len(expected_bytes).context("preallocating ISO file")?;

    let network_bytes = Arc::new(AtomicU64::new(0));
    let progress = start_progress_logger(Arc::clone(&network_bytes));
    let started = Instant::now();
    println!("Downloading with {count} parallel byte-range streams.");

    let mut tasks = JoinSet::new();
    for index in 0..count {
        let start = (expected_bytes as u128 * index as u128 / count as u128) as u64;
        let end = (expected_bytes as u128 * (index + 1) as u128 / count as u128) as u64 - 1;
        tasks.spawn(download_one_range(
            client.clone(),
            url.to_owned(),
            start,
            end,
            expected_bytes,
            Arc::clone(&output),
            Arc::clone(&network_bytes),
        ));
    }

    let mut completed = 0_u64;
    while let Some(result) = tasks.join_next().await {
        match result {
            Ok(Ok(bytes)) => completed += bytes,
            Ok(Err(error)) => {
                tasks.abort_all();
                while tasks.join_next().await.is_some() {}
                progress.abort();
                return Err(error).context("parallel ISO download failed");
            }
            Err(error) => {
                tasks.abort_all();
                while tasks.join_next().await.is_some() {}
                progress.abort();
                return Err(error).context("parallel download task failed");
            }
        }
    }

    output.lock().await.flush().context("flushing ISO to disk")?;
    progress.abort();
    if completed != expected_bytes {
        bail!("parallel download incomplete: {completed} of {expected_bytes} bytes");
    }
    print_result(
        "parallel HTTP byte ranges",
        expected_bytes,
        network_bytes.load(Ordering::Relaxed),
        started.elapsed(),
    );
    Ok(())
}

fn configured_connections() -> usize {
    env::var("DOWNLOAD_CONNECTIONS")
        .ok()
        .and_then(|v| v.parse::<usize>().ok())
        .unwrap_or(4)
        .clamp(1, MAX_CONNECTIONS)
}

#[tokio::main]
async fn main() -> Result<()> {
    let connections = configured_connections();
    let client = build_client()?;

    println!("===== CACHYOS ISO DOWNLOADER =====");
    println!("OS / architecture : {} / {}", env::consts::OS, env::consts::ARCH);
    println!("Download URL      : {DOWNLOAD_URL}");
    println!("Output file       : {OUTPUT_FILE}");
    println!("Parallel streams  : {connections}");

    let head = client
        .head(DOWNLOAD_URL)
        .send()
        .await
        .context("checking CachyOS ISO URL")?;
    if !head.status().is_success() {
        bail!("HTTP {} while checking ISO URL", head.status());
    }
    let expected_bytes = head
        .content_length()
        .ok_or_else(|| anyhow!("server did not provide Content-Length"))?;
    if expected_bytes == 0 {
        bail!("server reported an empty ISO");
    }
    println!("ISO size          : {}", format_bytes(expected_bytes));

    println!("Checking server byte-range support...");
    let probe = get_response(&client, DOWNLOAD_URL, Some((0, 0))).await?;
    let final_url = probe.url().to_string();
    let range = probe
        .headers()
        .get(CONTENT_RANGE)
        .and_then(|v| v.to_str().ok())
        .and_then(parse_content_range);
    let supports_ranges =
        probe.status() == StatusCode::PARTIAL_CONTENT && range == Some((0, 0, expected_bytes));

    if probe.status() == StatusCode::OK {
        println!("Ranges unsupported; using a single stream.");
        return download_single(&client, Some(probe), &final_url, expected_bytes).await;
    }

    if supports_ranges && expected_bytes >= PARALLEL_MIN_SIZE && connections > 1 {
        drop(probe);
        match download_parallel(&client, &final_url, expected_bytes, connections).await {
            Ok(()) => Ok(()),
            Err(error) => {
                eprintln!("Parallel transfer failed: {error}");
                eprintln!("Falling back to a single stream.");
                download_single(&client, None, &final_url, expected_bytes).await
            }
        }
    } else {
        drop(probe);
        if !supports_ranges {
            println!("Range support not confirmed; using a single stream.");
        } else {
            println!("File is small; using a single stream.");
        }
        download_single(&client, None, &final_url, expected_bytes).await
    }
}
