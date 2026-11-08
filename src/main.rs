use reqwest::blocking::{Client, Response};
use reqwest::header::{ACCEPT, USER_AGENT};
use serde_json::Value;
use std::error::Error;
use std::io::{self, Read, Write};
use std::thread::sleep;
use std::time::{Duration, Instant};

const RELEASE_URL: &str =
    "https://api.github.com/repos/xecured/files/releases/tags/arch-full";
const ASSET_NAME: &str = "archlinux-2026.06.01-x86_64.iso";

fn build_client() -> Result<Client, reqwest::Error> {
    Client::builder()
        .user_agent("release-download-bench/0.1")
        .connect_timeout(Duration::from_secs(30))
        .timeout(Duration::from_secs(0)) // The stream itself is measured; no total-download timeout.
        .redirect(reqwest::redirect::Policy::limited(20))
        .build()
}

fn api_get(client: &Client, url: &str, token: Option<&str>, accept: &str)
    -> Result<Response, reqwest::Error>
{
    let mut request = client.get(url).header(ACCEPT, accept);
    if let Some(token) = token {
        request = request.bearer_auth(token);
    }
    request.send()?.error_for_status()
}

fn format_bytes(bytes: u64) -> String {
    const UNITS: [&str; 4] = ["B", "KiB", "MiB", "GiB"];
    let mut value = bytes as f64;
    let mut unit = 0;
    while value >= 1024.0 && unit < UNITS.len() - 1 {
        value /= 1024.0;
        unit += 1;
    }
    format!("{value:.2} {}", UNITS[unit])
}

fn download_once(
    client: &Client,
    asset_url: &str,
    token: Option<&str>,
) -> Result<u64, Box<dyn Error>> {
    let mut request = client
        .get(asset_url)
        .header(ACCEPT, "application/octet-stream");
    if let Some(token) = token {
        request = request.bearer_auth(token);
    }

    let mut response = request.send()?.error_for_status()?;
    let expected = response.content_length();
    let started = Instant::now();
    let mut last_report = started;
    let mut total = 0_u64;
    let mut buffer = vec![0_u8; 1024 * 1024];
    let mut sink = io::sink();

    loop {
        let count = response.read(&mut buffer)?;
        if count == 0 {
            break;
        }
        sink.write_all(&buffer[..count])?;
        total += count as u64;

        if last_report.elapsed() >= Duration::from_secs(1) {
            let elapsed = started.elapsed().as_secs_f64().max(0.001);
            let mib_s = total as f64 / 1024.0 / 1024.0 / elapsed;
            match expected {
                Some(size) => println!(
                    "Downloaded {} / {} ({:.2} MiB/s)",
                    format_bytes(total),
                    format_bytes(size),
                    mib_s
                ),
                None => println!(
                    "Downloaded {} ({:.2} MiB/s)",
                    format_bytes(total),
                    mib_s
                ),
            }
            last_report = Instant::now();
        }
    }

    let elapsed = started.elapsed().as_secs_f64().max(0.001);
    let mib_s = total as f64 / 1024.0 / 1024.0 / elapsed;
    let mbps = total as f64 * 8.0 / 1_000_000.0 / elapsed;

    println!();
    println!("===== RESULT =====");
    println!("Bytes received : {} ({total} bytes)", format_bytes(total));
    println!("Elapsed        : {elapsed:.2} seconds");
    println!("Average        : {mib_s:.2} MiB/s");
    println!("Average        : {mbps:.2} Mbit/s");

    if let Some(size) = expected {
        if total != size {
            return Err(format!(
                "Download size mismatch: received {total} bytes, expected {size}"
            )
            .into());
        }
    }

    Ok(total)
}

fn main() -> Result<(), Box<dyn Error>> {
    let token = std::env::var("GITHUB_TOKEN").ok();
    let client = build_client()?;

    println!("===== RUNNER =====");
    println!("OS: {}", std::env::consts::OS);
    println!("Architecture: {}", std::env::consts::ARCH);
    println!("Rust release download benchmark");
    println!("Asset: {ASSET_NAME}");
    println!(
        "GitHub API authentication: {}",
        if token.is_some() { "enabled" } else { "disabled" }
    );

    println!();
    println!("===== RESOLVE RELEASE ASSET =====");
    let metadata = api_get(
        &client,
        RELEASE_URL,
        token.as_deref(),
        "application/vnd.github+json",
    )?
    .json::<Value>()?;

    let tag = metadata["tag_name"].as_str().unwrap_or("unknown");
    let asset = metadata["assets"]
        .as_array()
        .and_then(|assets| {
            assets
                .iter()
                .find(|asset| asset["name"].as_str() == Some(ASSET_NAME))
        })
        .ok_or_else(|| format!("Asset not found in release {tag}: {ASSET_NAME}"))?;

    let asset_id = asset["id"]
        .as_u64()
        .ok_or("Release asset has no valid numeric ID")?;
    let asset_size = asset["size"].as_u64();
    let asset_url = format!(
        "https://api.github.com/repos/xecured/files/releases/assets/{asset_id}"
    );

    println!("Release tag : {tag}");
    println!("Asset name  : {ASSET_NAME}");
    println!("Asset ID    : {asset_id}");
    if let Some(size) = asset_size {
        println!("Asset size  : {}", format_bytes(size));
    }

    println!();
    println!("===== DOWNLOAD TO SINK (NOT SAVED) =====");

    let mut last_error = None;
    for attempt in 1..=5 {
        println!("Download attempt {attempt}/5");
        match download_once(&client, &asset_url, token.as_deref()) {
            Ok(_) => {
                println!("The ISO was streamed successfully and was not saved.");
                return Ok(());
            }
            Err(error) => {
                eprintln!("Attempt {attempt} failed: {error}");
                last_error = Some(error);
                if attempt < 5 {
                    let delay = 5 * attempt as u64;
                    eprintln!("Retrying in {delay} seconds...");
                    sleep(Duration::from_secs(delay));
                }
            }
        }
    }

    Err(last_error.unwrap_or_else(|| "Download failed".into()))
}
