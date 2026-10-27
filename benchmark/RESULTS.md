# IndiaFin API: measured results

All numbers were measured on one machine (Apple M3, 8 GB RAM, macOS). The server and the load generator (k6 v2.3.0) shared that machine, and traffic went over loopback, so throughput is a ceiling for this laptop and not a production figure.

JVM: OpenJDK 25-loom (early-access build). The project compiles for Java 21.

## 1. IFSC lookup latency and throughput

Setup: 50 virtual users for 30 s, random real IFSC codes (`codes.txt`, 1,000 codes sampled with a fixed seed from the 183,214-row dataset), API key filter active, rate limiter raised to 1,000,000 capacity and refill so the lookup path is measured (the default limit is 10 burst / 5 per second per client). One warm-up run was discarded.

| Metric | Result |
|---|---|
| Requests | 2,206,566, 0 failed (100% returned 200) |
| Throughput | 73,550 req/s |
| p50 / p95 / p99 | 0.40 ms / 1.68 ms / 3.54 ms |
| Max | 51.3 ms |

Run it yourself: start the app with `INDIAFIN_API_KEY` set and the two rate-limit properties raised, then `k6 run benchmark/ifsc.js`.

## 2. Local lookup vs a public IFSC API

100 sequential `curl` requests for the same 100 codes, from Pune. Each curl call opens a new connection, so the external figure includes DNS and TLS setup. Treat it as the cost of one stand-alone lookup, not the best case for a client that reuses connections.

| | Public API (ifsc.razorpay.com) | This API (localhost) |
|---|---|---|
| p50 | 107 ms | 0.87 ms |
| p99 (100 samples) | 184 ms | 1.39 ms |

Raw timings: `ext.txt`, `local.txt`.

## 3. Cost of keeping the data in memory

| Metric | Result |
|---|---|
| Live heap after forced GC | about 184 MB (whole app, 188,055 KB) |
| Startup time | about 1.5 s (3 runs: 1.43, 1.48, 1.60 s), measured before the coordinate-validation change |
| Data loaded | 183,214 IFSC branches, 165,627 post offices |

## 4. GSTIN checksum vs format-only validation

`GstinTypoDetectionTest` generates 100,000 valid GSTINs with an independent copy of the official check-character algorithm (fixed seed), then applies single-character substitutions and swaps of adjacent characters.

- 0 of 100,000 valid GSTINs were wrongly rejected.
- 88,792 substitution typos and 49,877 swap typos passed the format regex (which already requires a valid PAN holder-type letter); the checksum rejected all 138,669 of them.
- These are simulated typos on synthetic IDs. The check proves structural validity, not that a GSTIN is registered to anyone.

## 5. Pincode dataset quality

`pincode_profile.py` over 165,627 rows:

| Category | Rows |
|---|---|
| Missing coordinates | 12,009 (7.25%) |
| Unparseable text (degrees/minutes/seconds) | 6 |
| Numeric but outside India's bounding box | 2,602 (1.57%), including 432 at a (1.0, 1.0) placeholder |
| Plausible coordinates | 151,010 (91.17%) |

The loader returns `null` coordinates for the first three groups (14,617 records, 8.8%). The bounding box is a heuristic (latitude 6 to 38, longitude 68 to 98), and some in-range values are repeated approximations, which this check cannot detect.
