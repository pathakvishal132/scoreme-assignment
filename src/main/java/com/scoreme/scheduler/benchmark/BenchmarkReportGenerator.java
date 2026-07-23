package com.scoreme.scheduler.benchmark;

import java.util.List;

public class BenchmarkReportGenerator {

    public void generateReport(List<BenchmarkResult> results) {
        if (results == null || results.isEmpty()) {
            System.out.println("No benchmark results to report.");
            return;
        }

        long totalRuntime = 0;
        long maxRuntime = Long.MIN_VALUE;
        double totalPenalty = 0;
        double maxPenalty = Double.MIN_VALUE;
        int feasibleSolutions = 0;
        int infeasibleSolutions = 0;

        for (BenchmarkResult r : results) {
            totalRuntime += r.getRuntimeMs();
            if (r.getRuntimeMs() > maxRuntime) maxRuntime = r.getRuntimeMs();

            totalPenalty += r.getPenalty();
            if (r.getPenalty() > maxPenalty) maxPenalty = r.getPenalty();

            if (r.isFeasible()) {
                feasibleSolutions++;
            } else {
                infeasibleSolutions++;
            }
        }

        double averageRuntime = (double) totalRuntime / results.size();
        double averagePenalty = totalPenalty / results.size();

        System.out.println("\n--- Benchmark Report ---");
        System.out.printf("Average Runtime: %.2f ms\n", averageRuntime);
        System.out.printf("Maximum Runtime: %d ms\n", maxRuntime);
        System.out.printf("Average Penalty: %.2f\n", averagePenalty);
        System.out.printf("Maximum Penalty: %.2f\n", maxPenalty);
        System.out.println("Number of Feasible Solutions: " + feasibleSolutions);
        System.out.println("Number of Infeasible Solutions: " + infeasibleSolutions);
        System.out.println("------------------------\n");
    }
}
