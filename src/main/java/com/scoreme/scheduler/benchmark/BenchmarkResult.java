package com.scoreme.scheduler.benchmark;

public class BenchmarkResult {
    private final String instanceName;
    private final int numberOfTasks;
    private final int slots;
    private final long runtimeMs;
    private final double penalty;
    private final boolean feasible;

    public BenchmarkResult(String instanceName, int numberOfTasks, int slots, long runtimeMs, double penalty, boolean feasible) {
        this.instanceName = instanceName;
        this.numberOfTasks = numberOfTasks;
        this.slots = slots;
        this.runtimeMs = runtimeMs;
        this.penalty = penalty;
        this.feasible = feasible;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public int getNumberOfTasks() {
        return numberOfTasks;
    }

    public int getSlots() {
        return slots;
    }

    public long getRuntimeMs() {
        return runtimeMs;
    }

    public double getPenalty() {
        return penalty;
    }

    public boolean isFeasible() {
        return feasible;
    }
}
