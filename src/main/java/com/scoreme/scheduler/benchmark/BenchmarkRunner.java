package com.scoreme.scheduler.benchmark;

import com.scoreme.scheduler.core.Scheduler;
import com.scoreme.scheduler.io.JsonParser;
import com.scoreme.scheduler.model.AssignmentResult;
import com.scoreme.scheduler.model.InputData;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class BenchmarkRunner {

    private final JsonParser jsonParser;

    public BenchmarkRunner() {
        this.jsonParser = new JsonParser();
    }

    public List<BenchmarkResult> runBenchmarks(String inputFolderPath) {
        List<BenchmarkResult> results = new ArrayList<>();
        File folder = new File(inputFolderPath);

        if (!folder.exists() || !folder.isDirectory()) {
            System.err.println("Benchmark input folder does not exist: " + inputFolderPath);
            return results;
        }

        File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            System.out.println("No JSON files found in " + inputFolderPath);
            return results;
        }

        Arrays.sort(files, Comparator.comparing(File::getName));

        for (File file : files) {
            try {
                InputData inputData = jsonParser.parse(file.getAbsolutePath());
                Scheduler scheduler = new Scheduler(inputData);

                int numTasks = inputData.getTasks() != null ? inputData.getTasks().size() : 0;
                int numSlots = inputData.getK();

                long start = System.nanoTime();
                AssignmentResult result = scheduler.schedule();
                long end = System.nanoTime();

                long runtimeMs = (end - start) / 1_000_000;

                BenchmarkResult benchmarkResult = new BenchmarkResult(
                        file.getName(),
                        numTasks,
                        numSlots,
                        runtimeMs,
                        result.getPenalty(),
                        result.isFeasible());

                results.add(benchmarkResult);

            } catch (IOException e) {
                System.err.println("Failed to process benchmark instance: " + file.getName() + " - " + e.getMessage());
            } catch (Exception e) {
                System.err.println("Error during scheduling of: " + file.getName() + " - " + e.getMessage());
            }
        }

        return results;
    }
}
