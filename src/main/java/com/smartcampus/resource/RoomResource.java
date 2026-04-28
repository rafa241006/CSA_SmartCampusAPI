package com.smartcampus.resource;

import com.smartcampus.dao.MockDatabase;
import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.Room;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

/**
 * Part 2 — Room Management.
 * Handles CRUD operations on the /api/v1/rooms collection.
 *
 * Returning full objects vs IDs only:
 *  - Returning full room objects costs more bandwidth per response but saves
 *    the client from making N follow-up requests to resolve each ID. For a
 *    dashboard showing all room names and capacities this is the right trade-off.
 *  - Returning IDs only makes sense when the collection is very large and the
 *    client only ever needs a subset, or when the client already caches objects.
 *    The bandwidth saving is offset by the extra round-trips needed to hydrate
 *    each ID into a usable object.
 *
 * DELETE idempotency:
 *  The DELETE operation IS idempotent in this implementation. Sending the same
 *  DELETE request multiple times produces the same server state: the room is
 *  absent. The first call removes the room and returns 200 OK. Every subsequent
 *  call finds nothing to remove and returns 404 Not Found. The observable
 *  resource state (room does not exist) is identical after each call, satisfying
 *  the idempotency contract even though the HTTP status code differs.
 */
@Path("/rooms")
public class RoomResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Room> getAllRooms() {
        return new ArrayList<>(MockDatabase.ROOMS.values());
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getId().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Room id is required\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        if (MockDatabase.ROOMS.containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\":\"A room with that id already exists\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        MockDatabase.ROOMS.put(room.getId(), room);
        // Initialise an empty readings list for any future sensors in this room
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = MockDatabase.ROOMS.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Room not found: " + roomId + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
        return Response.ok(room).build();
    }

    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = MockDatabase.ROOMS.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Room not found: " + roomId + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        // Business logic constraint: block deletion if sensors are still assigned
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                "Cannot delete room '" + roomId + "'. It still has " +
                room.getSensorIds().size() + " active sensor(s) assigned: " +
                room.getSensorIds() + ". Please reassign or delete all sensors first."
            );
        }

        MockDatabase.ROOMS.remove(roomId);
        return Response.ok()
                .entity("{\"message\":\"Room '" + roomId + "' deleted successfully.\"}")
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
