package com.smartcampus.resource;

import com.smartcampus.dao.MockDatabase;
import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

/**
 * Part 3 — Sensor Operations.
 * Part 4 — Sub-resource locator for sensor readings.
 *
 * @Consumes(APPLICATION_JSON) on POST:
 *   If a client sends Content-Type: text/plain or application/xml, JAX-RS
 *   cannot find a matching MessageBodyReader for that combination and returns
 *   HTTP 415 Unsupported Media Type before the method body is ever executed.
 *   The annotation is a contract between client and server — the client must
 *   honour it or the framework rejects the request automatically.
 *
 * @QueryParam vs path segment for filtering:
 *   /api/v1/sensors?type=CO2  (query param — PREFERRED)
 *   /api/v1/sensors/type/CO2  (path segment — AVOID for filtering)
 *
 *   Query parameters are the REST convention for filtering, searching, and
 *   paginating a collection. They are optional by nature (omitting ?type still
 *   returns all sensors), easy to combine (?type=CO2&status=ACTIVE), and clearly
 *   communicate to clients that we are narrowing a collection, not navigating to
 *   a sub-resource. A path segment like /type/CO2 implies "CO2" is its own
 *   addressable resource, which is architecturally incorrect and becomes unwieldy
 *   when multiple filter dimensions are needed.
 */
@Path("/sensors")
public class SensorResource {

    /**
     * GET /api/v1/sensors
     * GET /api/v1/sensors?type=CO2  (optional filter)
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Sensor> getSensors(@QueryParam("type") String type) {
        List<Sensor> all = new ArrayList<>(MockDatabase.SENSORS.values());
        if (type == null || type.isEmpty()) {
            return all;
        }
        List<Sensor> filtered = new ArrayList<>();
        for (Sensor s : all) {
            if (type.equalsIgnoreCase(s.getType())) {
                filtered.add(s);
            }
        }
        return filtered;
    }

    /**
     * POST /api/v1/sensors
     * Registers a new sensor. Validates that the referenced roomId exists.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor) {
        if (sensor.getId() == null || sensor.getId().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Sensor id is required\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        if (MockDatabase.SENSORS.containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\":\"A sensor with that id already exists\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        // Dependency validation: roomId must reference an existing room
        if (sensor.getRoomId() == null || !MockDatabase.ROOMS.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                "Cannot create sensor: the referenced roomId '" + sensor.getRoomId() +
                "' does not exist. Please create the room first."
            );
        }

        MockDatabase.SENSORS.put(sensor.getId(), sensor);

        // Keep the parent room's sensorIds list in sync
        Room room = MockDatabase.ROOMS.get(sensor.getRoomId());
        if (!room.getSensorIds().contains(sensor.getId())) {
            room.getSensorIds().add(sensor.getId());
        }

        // Initialise an empty readings list for this sensor
        MockDatabase.READINGS.putIfAbsent(sensor.getId(), new ArrayList<>());

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    /**
     * GET /api/v1/sensors/{sensorId}
     * Returns a single sensor by ID.
     */
    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Sensor not found: " + sensorId + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        return Response.ok(sensor).build();
    }

    /**
     * DELETE /api/v1/sensors/{sensorId}
     * Removes a sensor and de-registers it from its parent room.
     */
    @DELETE
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteSensor(@PathParam("sensorId") String sensorId) {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Sensor not found: " + sensorId + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        // Remove from the parent room's sensorIds list
        Room room = MockDatabase.ROOMS.get(sensor.getRoomId());
        if (room != null) {
            room.getSensorIds().remove(sensorId);
        }

        MockDatabase.SENSORS.remove(sensorId);
        MockDatabase.READINGS.remove(sensorId);

        return Response.ok()
                .entity("{\"message\":\"Sensor '" + sensorId + "' deleted successfully.\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    /**
     * Sub-resource locator for readings.
     *
     * Any request to /api/v1/sensors/{sensorId}/readings is delegated to
     * SensorReadingResource. JAX-RS will continue matching the remainder of
     * the path (/readings, /readings/{rid}, etc.) against that class.
     *
     * This method has NO HTTP method annotation intentionally — that is what
     * makes it a sub-resource locator rather than a resource method.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}
