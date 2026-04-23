package com.smartcampus.resource;

import com.smartcampus.exception.LinkedResourceNotFoundException;
import com.smartcampus.model.DataStore;
import com.smartcampus.model.Sensor;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles all /api/v1/sensors endpoints plus the sub-resource locator
 * that delegates /sensors/{id}/readings to SensorReadingResource.
 *
 * Routes:
 *   GET  /sensors             — list sensors (optional ?type= filter)
 *   POST /sensors             — register a new sensor
 *   GET  /sensors/{id}        — fetch a single sensor
 *   *    /sensors/{id}/readings — delegated to SensorReadingResource
 */
@Path("/sensors")
public class SensorResource {

    // ------------------------------------------------------------------ GET /
    /**
     * Returns all sensors. If the optional 'type' query parameter is supplied
     * (e.g. ?type=CO2), the list is filtered to matching sensor types only.
     *
     * Using @QueryParam rather than a path segment (e.g. /sensors/type/CO2)
     * is preferred for filtering because query parameters are optional by
     * nature, leave the canonical resource URI clean, and can be combined
     * easily (e.g. ?type=CO2&status=ACTIVE in a future extension).
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensors(@QueryParam("type") String type) {
        List<Sensor> result = new ArrayList<>(DataStore.sensors.values());

        if (type != null && !type.trim().isEmpty()) {
            result = result.stream()
                    .filter(s -> s.getType().equalsIgnoreCase(type.trim()))
                    .collect(Collectors.toList());
        }

        return Response.ok(result).build();
    }

    // ----------------------------------------------------------------- POST /
    /**
     * Registers a new sensor. The roomId in the request body must reference
     * an existing room — if not, LinkedResourceNotFoundException is thrown,
     * resulting in HTTP 422 Unprocessable Entity.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor sensor) {
        if (sensor.getId() == null || sensor.getId().trim().isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Sensor 'id' field is required.\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
        if (DataStore.sensors.containsKey(sensor.getId())) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"Sensor '" + sensor.getId() + "' already exists.\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }

        // Validate the referenced room exists before registering the sensor
        if (sensor.getRoomId() == null || !DataStore.rooms.containsKey(sensor.getRoomId())) {
            throw new LinkedResourceNotFoundException(
                "Cannot register sensor '" + sensor.getId() + "'. "
                + "The referenced roomId '" + sensor.getRoomId()
                + "' does not exist in the system."
            );
        }

        DataStore.sensors.put(sensor.getId(), sensor);
        DataStore.rooms.get(sensor.getRoomId()).getSensorIds().add(sensor.getId());
        DataStore.readings.put(sensor.getId(), new ArrayList<>());

        return Response.status(Response.Status.CREATED).entity(sensor).build();
    }

    // --------------------------------------------------------------- GET /{id}
    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = DataStore.sensors.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Sensor not found: " + sensorId + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
        return Response.ok(sensor).build();
    }

    // ----------------------------------------- Sub-resource locator for readings
    /**
     * Sub-resource locator. JAX-RS resolves the path up to this point, then
     * delegates further processing (HTTP method dispatch) to the returned
     * SensorReadingResource instance. This keeps the readings logic isolated
     * in its own class rather than polluting this controller.
     */
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingsSubResource(@PathParam("sensorId") String sensorId) {
        return new SensorReadingResource(sensorId);
    }
}
