package com.smartcampus.dao;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Central in-memory data store for the Smart Campus API.
 *
 * All fields are static so they are shared across every JAX-RS resource
 * instance. Because JAX-RS creates a new resource instance per request
 * (per-request lifecycle), instance fields would reset on every call —
 * static fields persist for the lifetime of the application.
 *
 * No database technology is used; only standard Java data structures
 * (HashMap / ArrayList) as required by the coursework specification.
 */
public class MockDatabase {

    // --- Primary collections ---
    public static final Map<String, Room> ROOMS = new HashMap<>();
    public static final Map<String, Sensor> SENSORS = new HashMap<>();

    // sensor-id -> ordered list of historical readings
    public static final Map<String, List<SensorReading>> READINGS = new HashMap<>();

    static {
        // ---- Seed Rooms ----
        Room r1 = new Room("LIB-301", "Library Quiet Study", 40);
        Room r2 = new Room("LAB-101", "Computer Science Lab", 30);
        Room r3 = new Room("HALL-B2", "Lecture Hall B2", 120);
        ROOMS.put(r1.getId(), r1);
        ROOMS.put(r2.getId(), r2);
        ROOMS.put(r3.getId(), r3);

        // ---- Seed Sensors ----
        Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
        Sensor s2 = new Sensor("CO2-001",  "CO2",         "ACTIVE", 412.0, "LAB-101");
        Sensor s3 = new Sensor("OCC-001",  "Occupancy",   "MAINTENANCE", 0.0, "HALL-B2");

        SENSORS.put(s1.getId(), s1);
        SENSORS.put(s2.getId(), s2);
        SENSORS.put(s3.getId(), s3);

        // Link sensors to rooms
        ROOMS.get("LIB-301").getSensorIds().add("TEMP-001");
        ROOMS.get("LAB-101").getSensorIds().add("CO2-001");
        ROOMS.get("HALL-B2").getSensorIds().add("OCC-001");

        // ---- Seed Readings ----
        List<SensorReading> temp001Readings = new ArrayList<>();
        temp001Readings.add(new SensorReading("READ-001", System.currentTimeMillis() - 60000, 21.0));
        temp001Readings.add(new SensorReading("READ-002", System.currentTimeMillis(), 22.5));
        READINGS.put("TEMP-001", temp001Readings);

        List<SensorReading> co2001Readings = new ArrayList<>();
        co2001Readings.add(new SensorReading("READ-003", System.currentTimeMillis(), 412.0));
        READINGS.put("CO2-001", co2001Readings);

        READINGS.put("OCC-001", new ArrayList<>());
    }
}
