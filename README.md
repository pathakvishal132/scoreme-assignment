# ScoreMe Scheduler Assignment

This project contains a Java 17 scheduling algorithm implementation along with a benchmark and reporting suite. 

## Prerequisites
- **Java 17** or higher
- **Maven 3.6+**

## Building the Project

Before running the application, compile the code and build the executable JAR file using Maven:

```bash
mvn clean package
```

*(Note: Depending on your `pom.xml` configuration, this will generate a `.jar` file in the `target/` directory.)*

## Running the Application

The application supports two modes of execution: **Single File Mode** and **Benchmark Mode**.

### 1. Single File Mode (Default)
Runs the scheduler on a single `input.json` file located in the root directory and outputs the result to `output.json`.

```bash
mvn exec:java -Dexec.mainClass="com.scoreme.scheduler.Main"
```
*Or using the compiled JAR (if you have the manifest configured):*
```bash
java -jar target/scheduler-1.0-SNAPSHOT-jar-with-dependencies.jar
```

### 2. Benchmark Mode
Runs the scheduler against a suite of benchmark instances, measures performance, generates a report, outputs a CSV, and creates performance charts.

**Setup:**
Place all your benchmark JSON instances into the `benchmark/input/` directory.

**Execution:**
Pass the `--benchmark` flag to the application.

```bash
mvn exec:java -Dexec.mainClass="com.scoreme.scheduler.Main" -Dexec.args="--benchmark"
```
*Or using the compiled JAR:*
```bash
java -jar target/scheduler-1.0-SNAPSHOT-jar-with-dependencies.jar --benchmark
```

## Benchmark Output
After running the benchmark mode, the following artifacts are generated:
- **Terminal output**: A summary report showing Average/Max Runtime, Average/Max Penalty, and the count of Feasible/Infeasible solutions.
- **`benchmark/results.csv`**: A detailed CSV file containing metrics for each individual JSON instance.
- **`benchmark/charts/`**: 
  - `runtime_vs_n.png` (Runtime vs Number of Tasks)
  - `penalty_vs_n.png` (Penalty vs Number of Tasks)

## Project Structure
- `src/main/java/.../model/`: Data models (Task, Slot, InputData, AssignmentResult)
- `src/main/java/.../io/`: JSON reading/writing utilities
- `src/main/java/.../core/`: The core `Scheduler` logic
- `src/main/java/.../benchmark/`: Code for benchmarking, CSV exporting, charting, and reporting
- `benchmark/`: Directory containing input JSONs, output CSVs, and XChart PNGs.
