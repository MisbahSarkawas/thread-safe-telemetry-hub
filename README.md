# Task 3: Thread-Safe Telemetry Hub

## Project Overview
A Java-based telemetry processing system for Dhenugiri Milk Producers' Co-operative. It processes six gateway CSV files containing readings from 24 Bulk Milk Coolers using parallel threads.

## Technology Stack
- Java 17
- Maven
- JUnit 5
- ExecutorService
- AtomicInteger
- ConcurrentHashMap

## Key Features
- Six-thread parallel gateway processing.
- Thread-safe counters and collections.
- Telemetry validation and error handling.
- Duplicate detection using cooler ID and timestamp.
- Cooler-wise statistics.
- Four alert rules: WARM_MILK, POWER_GAP, SENSOR_STUCK and SILENT_COOLER.
- Deterministic results across replay runs.

## Verified Replay Results

| Metric | Result |
|---|---:|
| Files | 6 |
| Data lines | 11,617 |
| Unique readings | 11,416 |
| Duplicates | 187 |
| Rejected | 14 |
| Coolers | 24 |
| Alerts | 16 |

## Generated Output
The `output/` directory contains:
- `summary.txt`
- `alerts.csv`
- `cooler_stats.csv`
- `rejected.txt`

## Run the Project

**Run tests:**
```bash
mvn test
```

**Run telemetry replay:**
```bash
mvn -q compile exec:java -Dexec.args="data/2026-11-21 output"
```

## Testing
**40 tests passed, 0 failures** in the latest Maven test run.

## Conclusion
The project demonstrates Java concurrency, thread safety, data validation and reliable parallel processing using concurrent collections and atomic operations.