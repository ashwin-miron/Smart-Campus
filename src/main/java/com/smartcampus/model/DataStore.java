package com.smartcampus.model;

import java.util.*;

/**
 * Singleton-style in-memory data store using static HashMaps.
 *
 * Because JAX-RS resource classes are request-scoped by default (a new instance
 * is created per HTTP request), instance fields would be lost between calls.
 * Static fields on a shared class survive for the lifetime of the application,
 * giving us a simple thread-visible data store without a database.
 *
 * Seed data pre-populates the store so the API is useful immediately after startup.
 */
public class DataStore {

    public static final Map<String, Room>              rooms          = new HashMap<>();
    public static final Map<String, Sensor>            sensors        = new HashMap<>();
    public static final Map<String, List<SensorReading>> readings     = new HashMap<>();

    static {
        // --- Rooms ---
        Room r1 = new Room("ENG-101", "Engineering Lab A", 40);
        Room r2 = new Room("MED-202", "Media Production Suite", 20);
        Room r3 = new Room("AUD-001", "Main Auditorium", 300);
        Room r4 = new Room("STF-010", "Staff Common Room", 25);

        rooms.put(r1.getId(), r1);
        rooms.put(r2.getId(), r2);
        rooms.put(r3.getId(), r3);
        rooms.put(r4.getId(), r4);

        // --- Sensors ---
        Sensor s1 = new Sensor("TEMP-101", "Temperature", "ACTIVE",   21.3, "ENG-101");
        Sensor s2 = new Sensor("CO2-101",  "CO2",         "ACTIVE",  512.0, "ENG-101");
        Sensor s3 = new Sensor("OCC-202",  "Occupancy",   "MAINTENANCE", 0.0, "MED-202");
        Sensor s4 = new Sensor("TEMP-202", "Temperature", "OFFLINE",  18.7, "AUD-001");
        Sensor s5 = new Sensor("HUM-010",  "Humidity",    "ACTIVE",   55.2, "STF-010");

        sensors.put(s1.getId(), s1);
        sensors.put(s2.getId(), s2);
        sensors.put(s3.getId(), s3);
        sensors.put(s4.getId(), s4);
        sensors.put(s5.getId(), s5);

        // Link sensors to rooms
        r1.getSensorIds().add("TEMP-101");
        r1.getSensorIds().add("CO2-101");
        r2.getSensorIds().add("OCC-202");
        r3.getSensorIds().add("TEMP-202");
        r4.getSensorIds().add("HUM-010");

        // --- Seed readings ---
        List<SensorReading> temp101History = new ArrayList<>();
        temp101History.add(new SensorReading(20.1));
        temp101History.add(new SensorReading(21.3));
        readings.put("TEMP-101", temp101History);

        readings.put("CO2-101", new ArrayList<>(
                Collections.singletonList(new SensorReading(500.0))));

        readings.put("HUM-010", new ArrayList<>(
                Collections.singletonList(new SensorReading(54.8))));
    }

    private DataStore() { /* utility class — do not instantiate */ }
}
