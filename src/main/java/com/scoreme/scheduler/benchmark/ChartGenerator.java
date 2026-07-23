package com.scoreme.scheduler.benchmark;

import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

import java.io.IOException;
import java.util.List;

public class ChartGenerator {

    public void generateRuntimeChart(List<BenchmarkResult> results, String outputPath) throws IOException {
        if (results.isEmpty()) return;

        double[] nData = new double[results.size()];
        double[] runtimeData = new double[results.size()];

        for (int i = 0; i < results.size(); i++) {
            nData[i] = results.get(i).getNumberOfTasks();
            runtimeData[i] = results.get(i).getRuntimeMs();
        }

        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(600)
                .title("Runtime vs Number of Tasks")
                .xAxisTitle("Number of Tasks (n)")
                .yAxisTitle("Runtime (ms)")
                .build();
        
        chart.getStyler().setLegendVisible(false);
        chart.addSeries("Runtime", nData, runtimeData);

        BitmapEncoder.saveBitmap(chart, outputPath, BitmapEncoder.BitmapFormat.PNG);
    }

    public void generatePenaltyChart(List<BenchmarkResult> results, String outputPath) throws IOException {
        if (results.isEmpty()) return;

        double[] nData = new double[results.size()];
        double[] penaltyData = new double[results.size()];

        for (int i = 0; i < results.size(); i++) {
            nData[i] = results.get(i).getNumberOfTasks();
            penaltyData[i] = results.get(i).getPenalty();
        }

        XYChart chart = new XYChartBuilder()
                .width(800)
                .height(600)
                .title("Penalty vs Number of Tasks")
                .xAxisTitle("Number of Tasks (n)")
                .yAxisTitle("Penalty")
                .build();

        chart.getStyler().setLegendVisible(false);
        chart.addSeries("Penalty", nData, penaltyData);

        BitmapEncoder.saveBitmap(chart, outputPath, BitmapEncoder.BitmapFormat.PNG);
    }
}
