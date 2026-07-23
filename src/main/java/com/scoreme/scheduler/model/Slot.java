package com.scoreme.scheduler.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Slot {
    private String id;
    
    // TODO: Add fields such as capacity, time window, resource availability, etc.

    public Slot() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
