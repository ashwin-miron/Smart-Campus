package com.smartcampus.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a physical campus room that may contain one or more sensors.
 */
public class Room {

    private String id;          // e.g. "ENG-101"
    private String name;        // e.g. "Engineering Lab A"
    private int capacity;       // maximum occupancy
    private List<String> sensorIds = new ArrayList<>(); // IDs of sensors deployed here

    public Room() {}

    public Room(String id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public List<String> getSensorIds() { return sensorIds; }
    public void setSensorIds(List<String> sensorIds) { this.sensorIds = sensorIds; }
}
