package com.scoreme.scheduler.core;

import com.scoreme.scheduler.model.AssignmentResult;
import com.scoreme.scheduler.model.InputData;

import java.util.*;

public class Scheduler {

    private final InputData inputData;

    private int[] assignments; // task index -> slot index, -1 if unassigned
    private double[][] usedCapacities; // [slot][dimension]
    private List<List<Integer>> adjacencyList;

    // Extracted from input
    private int numTasks;
    private int numSlots;
    private int numDimensions;

    public Scheduler(InputData inputData) {
        this.inputData = inputData;

        this.numTasks = (inputData.getTasks() != null) ? inputData.getTasks().size() : 0;
        this.numSlots = inputData.getK();

        if (inputData.getCapacities() != null && !inputData.getCapacities().isEmpty()) {
            this.numDimensions = inputData.getCapacities().get(0).size();
        } else {
            this.numDimensions = 0;
        }

        this.assignments = new int[numTasks];
        Arrays.fill(this.assignments, -1);

        this.usedCapacities = new double[numSlots][numDimensions];

        // Build adjacency list for conflicts
        this.adjacencyList = new ArrayList<>(numTasks);
        for (int i = 0; i < numTasks; i++) {
            this.adjacencyList.add(new ArrayList<>());
        }

        if (inputData.getConflicts() != null) {
            for (List<Integer> conflict : inputData.getConflicts()) {
                if (conflict.size() >= 2) {
                    int u = conflict.get(0);
                    int v = conflict.get(1);
                    this.adjacencyList.get(u).add(v);
                    this.adjacencyList.get(v).add(u);
                }
            }
        }
    }

    public AssignmentResult schedule() {
        AssignmentResult result = new AssignmentResult();

        if (numTasks == 0) {
            result.setFeasible(true);
            result.setPenalty(0.0);
            return result;
        }

        // Phase 1: Initialization & Sorting
        List<TaskMeta> metaList = new ArrayList<>();
        for (int i = 0; i < numTasks; i++) {
            List<Integer> validSlots = new ArrayList<>();
            List<Integer> window = inputData.getWindows().get(i);
            int start = window.get(0);
            int end = window.get(1);
            for (int s = start; s <= end; s++) {
                if (s < numSlots) {
                    validSlots.add(s);
                }
            }

            double dp = (double) inputData.getWeights().get(i) / Math.max(1, validSlots.size());
            int conflictDegree = adjacencyList.get(i).size();

            metaList.add(new TaskMeta(i, dp, conflictDegree, validSlots));
        }

        // Sort descending by DP, then descending by conflict degree
        metaList.sort((a, b) -> {
            int dpCompare = Double.compare(b.dp, a.dp);
            if (dpCompare != 0)
                return dpCompare;
            return Integer.compare(b.conflictDegree, a.conflictDegree);
        });

        // Phase 2 & 3: Assignment
        for (TaskMeta meta : metaList) {
            int t = meta.taskId;

            if (!assignTask(t, meta.validSlots)) {
                // Phase 3: Backtracking
                boolean repacked = attemptBacktrack(t, meta.validSlots);
                if (!repacked) {
                    result.setFeasible(false);
                    result.setViolationReason("Could not place task " + inputData.getTasks().get(t)
                            + " or resolve via 1-level backtrack");
                    result.setPenalty(0.0);
                    return result;
                }
            }
        }

        // Finalize results
        result.setFeasible(true);
        result.setPenalty(calculateTotalPenalty());

        Map<String, Integer> assignmentMap = new HashMap<>();
        for (int i = 0; i < numTasks; i++) {
            assignmentMap.put(inputData.getTasks().get(i), assignments[i]);
        }
        result.setAssignment(assignmentMap);

        return result;
    }

    private boolean assignTask(int t, List<Integer> validSlots) {
        int bestSlot = -1;
        double minMarginalPenalty = Double.MAX_VALUE;

        for (int s : validSlots) {
            if (checkCapacity(s, t) && checkConflicts(s, t)) {
                double deltaP = evaluateMarginalPenalty(s, t);
                if (deltaP < minMarginalPenalty) {
                    minMarginalPenalty = deltaP;
                    bestSlot = s;
                }
            }
        }

        if (bestSlot != -1) {
            placeTask(t, bestSlot);
            return true;
        }
        return false;
    }

    private boolean attemptBacktrack(int t, List<Integer> validSlots) {
        // Search all valid slots for t. For each task C assigned to those slots, try
        // moving C
        for (int s : validSlots) {
            // Find tasks C currently assigned to s
            List<Integer> occupants = new ArrayList<>();
            for (int i = 0; i < numTasks; i++) {
                if (assignments[i] == s) {
                    occupants.add(i);
                }
            }

            for (int c : occupants) {
                // Temporarily remove C
                removeTask(c, s);

                // Can we place t in s now?
                if (checkCapacity(s, t) && checkConflicts(s, t)) {
                    // Try to find an alternate slot for C
                    List<Integer> cWindow = inputData.getWindows().get(c);
                    int cStart = cWindow.get(0);
                    int cEnd = cWindow.get(1);

                    int bestAltSlot = -1;
                    double minAltMarginalPenalty = Double.MAX_VALUE;

                    for (int sAlt = cStart; sAlt <= cEnd; sAlt++) {
                        if (sAlt >= numSlots || sAlt == s)
                            continue;

                        if (checkCapacity(sAlt, c) && checkConflicts(sAlt, c)) {
                            // C can be moved here. Pick the best one based on marginal penalty
                            double deltaP = evaluateMarginalPenalty(sAlt, c);
                            if (deltaP < minAltMarginalPenalty) {
                                minAltMarginalPenalty = deltaP;
                                bestAltSlot = sAlt;
                            }
                        }
                    }

                    if (bestAltSlot != -1) {
                        // Found valid alternate! Execute swap.
                        placeTask(c, bestAltSlot);
                        placeTask(t, s);
                        return true;
                    }
                }

                // Put C back if swap failed
                placeTask(c, s);
            }
        }

        return false;
    }

    private boolean checkCapacity(int s, int t) {
        List<Double> reqs = inputData.getResources().get(t);
        List<Double> caps = inputData.getCapacities().get(s);
        for (int d = 0; d < numDimensions; d++) {
            if (usedCapacities[s][d] + reqs.get(d) > caps.get(d)) {
                return false;
            }
        }
        return true;
    }

    private boolean checkConflicts(int s, int t) {
        for (int neighbor : adjacencyList.get(t)) {
            if (assignments[neighbor] == s) {
                return false;
            }
        }
        return true;
    }

    private void placeTask(int t, int s) {
        assignments[t] = s;
        List<Double> reqs = inputData.getResources().get(t);
        for (int d = 0; d < numDimensions; d++) {
            usedCapacities[s][d] += reqs.get(d);
        }
    }

    private void removeTask(int t, int s) {
        assignments[t] = -1;
        List<Double> reqs = inputData.getResources().get(t);
        for (int d = 0; d < numDimensions; d++) {
            usedCapacities[s][d] -= reqs.get(d);
            // Handle floating point imprecision
            if (usedCapacities[s][d] < 1e-9) {
                usedCapacities[s][d] = 0.0;
            }
        }
    }

    private double evaluateMarginalPenalty(int s, int t) {
        double deltaBase = inputData.getWeights().get(t) * (s + 1); // 1-indexed for penalty
        double deltaGpu = 0.0;

        if (numDimensions > 0) {
            double rGpu = inputData.getResources().get(t).get(0);
            double cGpu = inputData.getCapacities().get(s).get(0);
            double currentlyUsedGpu = usedCapacities[s][0];

            if (currentlyUsedGpu < 1e-9 && rGpu > 0) {
                // Slot was empty (GPU wise). Now we pay fragmentation for the rest of the
                // capacity
                deltaGpu = cGpu - rGpu;
            } else if (currentlyUsedGpu > 0) {
                // Slot is already active, adding this task reduces the wasted space
                deltaGpu = -rGpu;
            }
        }

        return deltaBase + deltaGpu; // assuming lambda_gpu = 1.0
    }

    private double calculateTotalPenalty() {
        double totalPenalty = 0.0;

        // Base penalty
        for (int t = 0; t < numTasks; t++) {
            int s = assignments[t];
            if (s != -1) {
                totalPenalty += inputData.getWeights().get(t) * (s + 1);
            }
        }

        // GPU Fragmentation Penalty
        if (numDimensions > 0) {
            for (int s = 0; s < numSlots; s++) {
                if (usedCapacities[s][0] > 1e-9) { // Indicator I(s) = 1
                    totalPenalty += (inputData.getCapacities().get(s).get(0) - usedCapacities[s][0]);
                }
            }
        }

        return totalPenalty;
    }

    private static class TaskMeta {
        int taskId;
        double dp;
        int conflictDegree;
        List<Integer> validSlots;

        TaskMeta(int taskId, double dp, int conflictDegree, List<Integer> validSlots) {
            this.taskId = taskId;
            this.dp = dp;
            this.conflictDegree = conflictDegree;
            this.validSlots = validSlots;
        }
    }
}
