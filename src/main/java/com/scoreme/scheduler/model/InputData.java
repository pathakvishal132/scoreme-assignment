package com.scoreme.scheduler.model;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InputData {
    private List<String> tasks;
    private List<List<Integer>> conflicts;
    private List<List<Double>> resources;
    private List<List<Double>> capacities;
    private List<List<Integer>> windows;
    private List<Integer> weights;
    
    @JsonProperty("K")
    private int K;

    public InputData() {
    }

    public List<String> getTasks() { return tasks; }
    public void setTasks(List<String> tasks) { this.tasks = tasks; }

    public List<List<Integer>> getConflicts() { return conflicts; }
    public void setConflicts(List<List<Integer>> conflicts) { this.conflicts = conflicts; }

    public List<List<Double>> getResources() { return resources; }
    public void setResources(List<List<Double>> resources) { this.resources = resources; }

    public List<List<Double>> getCapacities() { return capacities; }
    public void setCapacities(List<List<Double>> capacities) { this.capacities = capacities; }

    public List<List<Integer>> getWindows() { return windows; }
    public void setWindows(List<List<Integer>> windows) { this.windows = windows; }

    public List<Integer> getWeights() { return weights; }
    public void setWeights(List<Integer> weights) { this.weights = weights; }

    public int getK() { return K; }
    public void setK(int k) { this.K = k; }
}
