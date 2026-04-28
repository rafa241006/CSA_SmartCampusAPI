package com.smartcampus.model;

/**
 * Represents a single historical reading captured by a sensor.
 * A UUID string is recommended for the id field.
 */
public class SensorReading {

    private String id;        // unique event ID (UUID)
    private long timestamp;   // epoch-millis when the reading was captured
    private double value;     // the actual metric value

    public SensorReading() {}

    public SensorReading(String id, long timestamp, double value) {
        this.id = id;
        this.timestamp = timestamp;
        this.value = value;
    }

    // --- Getters & Setters ---

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public double getValue() { return value; }
    public void setValue(double value) { this.value = value; }
}
