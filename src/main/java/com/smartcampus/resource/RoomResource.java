package com.smartcampus.resource;

import com.smartcampus.exception.RoomNotEmptyException;
import com.smartcampus.model.DataStore;
import com.smartcampus.model.Room;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all /api/v1/rooms endpoints.
 *
 * Room lifecycle:
 *   GET    /rooms         — list all rooms
 *   POST   /rooms         — create a new room
 *   GET    /rooms/{id}    — fetch a single room
 *   DELETE /rooms/{id}    — decommission a room (blocked if sensors present)
 */
@Path("/rooms")
public class RoomResource {

    // ------------------------------------------------------------------ GET /
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllRooms() {
        List<Room> roomList = new ArrayList<>(DataStore.rooms.values());
        return Response.ok(roomList).build();
    }

    // ----------------------------------------------------------------- POST /
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        if (room.getId() == null || room.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Room 'id' field is required.\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
        if (DataStore.rooms.containsKey(room.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"A room with id '" + room.getId() + "' already exists.\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
        DataStore.rooms.put(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    // --------------------------------------------------------------- GET /{id}
    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoomById(@PathParam("roomId") String roomId) {
        Room room = DataStore.rooms.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Room not found: " + roomId + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
        return Response.ok(room).build();
    }

    // ------------------------------------------------------------ DELETE /{id}
    /**
     * DELETE is idempotent by REST convention. In this implementation:
     *   - First call on an existing, empty room  → 204 No Content (deleted).
     *   - Second call (room already gone)         → 404 Not Found.
     * Neither outcome mutates global state in an unexpected way, satisfying
     * the idempotency requirement: repeating the request causes no additional
     * side effects beyond the first successful deletion.
     *
     * A room with active sensors throws RoomNotEmptyException → 409 Conflict.
     */
    @DELETE
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = DataStore.rooms.get(roomId);
        if (room == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Room not found: " + roomId + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
        if (!room.getSensorIds().isEmpty()) {
            throw new RoomNotEmptyException(
                "Room '" + roomId + "' cannot be deleted — it still has "
                + room.getSensorIds().size() + " sensor(s) assigned: "
                + room.getSensorIds() + ". Reassign or remove all sensors first."
            );
        }
        DataStore.rooms.remove(roomId);
        return Response.noContent().build();
    }
}
