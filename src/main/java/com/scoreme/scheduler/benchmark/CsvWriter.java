package com.scoreme.scheduler.benchmark;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class CsvWriter {
    public void export(String filePath, List<BenchmarkResult> results) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("InstanceName,NumberOfTasks,Slots,RuntimeMs,Penalty,Feasible\n");
            for (BenchmarkResult result : results) {
                writer.write(String.format("%s,%d,%d,%d,%.2f,%b\n",
                        result.getInstanceName(),
                        result.getNumberOfTasks(),
                        result.getSlots(),
                        result.getRuntimeMs(),
                        result.getPenalty(),
                        result.isFeasible()));
            }
        }
    }
}
