# Task 3: Thread-Safe Telemetry Hub

## Project Overview

This project demonstrates how thread safety affects counting operations in Java. Six gateway CSV files contain readings from milk coolers. The objective is to count all readings using one thread and then compare the result with a six-thread implementation.

## Implementations

### 1. Single-thread version

The `SingleThreadCounter` program reads all six gateway files one after another. It uses a normal integer counter.

**Result: 11,617 readings.**

### 2. Multi-thread version using normal int

The `MultiThreadCounter` program uses an ExecutorService with six threads. Each thread reads one gateway file and updates the same shared integer counter.

The results were inconsistent because multiple threads updated the counter simultaneously.

### 3. Thread-safe version

The `SafeMultiThreadCounter` program uses:

- `AtomicInteger` for the total reading count.
- `ConcurrentHashMap` for cooler-wise counts.
- `ExecutorService` with six worker threads.
- `awaitTermination()` to wait for all tasks to finish.

**Correct result: 11,617 readings.**

## Experimental Results

| Implementation | Result |
|---|---:|
| Single thread | 11,617 |
| Multi-thread normal int, Run 1 | 11,570 |
| Multi-thread normal int, Run 2 | 11,597 |
| Multi-thread normal int, Run 3 | 11,498 |
| Multi-thread normal int, Run 4 | 11,410 |
| Multi-thread normal int, Run 8 | 11,502 |
| Multi-thread normal int, Run 9 | 11,353 |
| Multi-thread normal int, Run 10 | 11,434 |
| Thread-safe version, all 10 runs | 11,617 each |

Runs 5, 6 and 7 of the normal integer experiment were not recorded.

## What Went Wrong and How It Was Fixed

The normal integer counter produced incorrect results because all six threads accessed and modified the same variable. Incrementing an integer involves reading its value, adding one and writing the result. Two threads can read the same value at the same time and overwrite each other's updates. This causes lost increments and is known as a race condition. The result changed between executions because thread scheduling and execution timing were different. I replaced the normal integer counter with AtomicInteger, whose incrementAndGet() operation performs the update atomically. I also used ConcurrentHashMap with AtomicInteger values to maintaSin cooler-wise counts safely. After the repair, the program consistently returned 11,617 readings in all ten recorded runs.

## Conclusion

This experiment demonstrated the importance of thread safety in Java. AtomicInteger and ConcurrentHashMap helped produce consistent results while keeping the six-thread parallel processing approach.
