package com.scoreme.scheduler;

import com.scoreme.scheduler.io.JsonParser;
import com.scoreme.scheduler.io.JsonWriter;
import com.scoreme.scheduler.model.InputData;
import com.scoreme.scheduler.model.AssignmentResult;
import com.scoreme.scheduler.core.Scheduler;

import java.io.IOException;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--benchmark".equals(args[0])) {
            runBenchmarkMode();
        } else {
            runSingleMode();
        }
    }

    private static void runBenchmarkMode() {
        System.out.println("Running in Benchmark Mode...");
        com.scoreme.scheduler.benchmark.BenchmarkRunner runner = new com.scoreme.scheduler.benchmark.BenchmarkRunner();
        List<com.scoreme.scheduler.benchmark.BenchmarkResult> results = runner.runBenchmarks("benchmark/input");
        
        com.scoreme.scheduler.benchmark.BenchmarkReportGenerator reportGen = new com.scoreme.scheduler.benchmark.BenchmarkReportGenerator();
        reportGen.generateReport(results);
        
        com.scoreme.scheduler.benchmark.CsvWriter csvWriter = new com.scoreme.scheduler.benchmark.CsvWriter();
        try {
            csvWriter.export("benchmark/results.csv", results);
            System.out.println("Exported results to benchmark/results.csv");
        } catch (IOException e) {
            System.err.println("Failed to write CSV: " + e.getMessage());
        }

        com.scoreme.scheduler.benchmark.ChartGenerator chartGen = new com.scoreme.scheduler.benchmark.ChartGenerator();
        try {
            chartGen.generateRuntimeChart(results, "benchmark/charts/runtime_vs_n");
            chartGen.generatePenaltyChart(results, "benchmark/charts/penalty_vs_n");
            System.out.println("Generated charts in benchmark/charts/");
        } catch (IOException e) {
            System.err.println("Failed to generate charts: " + e.getMessage());
        }
    }

    private static void runSingleMode() {
        String inputFilePath = "input.json";
        String outputFilePath = "output.json";

        // Read input.json
        JsonParser parser = new JsonParser();
        InputData inputData = null;
        try {
            System.out.println("Reading input data from " + inputFilePath + "...");
            inputData = parser.parse(inputFilePath);
        } catch (IOException e) {
            System.err.println("Error reading input file: " + e.getMessage());
            System.exit(1);
        }

        // Create Scheduler
        Scheduler scheduler = new Scheduler(inputData);

        // Call schedule()
        System.out.println("Starting scheduling process...");
        AssignmentResult result = scheduler.schedule();

        // Write output.json
        JsonWriter writer = new JsonWriter();
        try {
            System.out.println("Writing output to " + outputFilePath + "...");
            writer.write(outputFilePath, java.util.Collections.singletonList(result));
            System.out.println("Done.");
        } catch (IOException e) {
            System.err.println("Error writing output file: " + e.getMessage());
        }
    }
}
