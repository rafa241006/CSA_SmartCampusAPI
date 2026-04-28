package com.smartcampus.resource;

import com.smartcampus.dao.MockDatabase;
import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Part 4 — Sub-Resource: Historical readings for a specific sensor.
 *
 * This class is NOT annotated with @Path at the class level. It is returned
 * by the sub-resource locator in SensorResource and JAX-RS injects the
 * sensorId at that point.
 *
 * The Sub-Resource Locator pattern delegates path handling to a separate class.
 * Benefits in large APIs:
 *  - Each resource class has a single, focused responsibility — readings logic
 *    lives here, sensor CRUD logic lives in SensorResource.
 *  - The parent class stays small and readable regardless of how deep the
 *    hierarchy grows.
 *  - Sub-resources can be unit tested independently.
 *  - Contrast with defining every nested path in one giant controller: that
 *    class grows unbounded and any change risks breaking unrelated endpoints.
 */
public class SensorReadingResource {

    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    /**
     * GET /api/v1/sensors/{sensorId}/readings
     * Returns all historical readings for the sensor.
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadings() {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Sensor not found: " + sensorId + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        List<SensorReading> readings = MockDatabase.READINGS
                .getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(readings).build();
    }

    /**
     * POST /api/v1/sensors/{sensorId}/readings
     * Appends a new reading and updates the parent sensor's currentValue.
     *
     * State constraint: sensors in MAINTENANCE cannot accept new readings (403).
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Sensor not found: " + sensorId + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        // State constraint check — MAINTENANCE sensors cannot accept readings
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "Sensor '" + sensorId + "' is currently under MAINTENANCE and " +
                "cannot accept new readings. Please take it out of maintenance first."
            );
        }

        // Auto-assign UUID if not provided
        if (reading.getId() == null || reading.getId().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Persist the reading
        MockDatabase.READINGS
                .computeIfAbsent(sensorId, k -> new ArrayList<>())
                .add(reading);

        // Side effect: update the parent sensor's currentValue for data consistency
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
