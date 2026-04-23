package com.smartcampus.resource;

import com.smartcampus.exception.SensorUnavailableException;
import com.smartcampus.model.DataStore;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Sub-resource class managing the reading history of a single sensor.
 *
 * Instantiated by the sub-resource locator in SensorResource — it is NOT
 * annotated with @Path here because the path is already resolved by the
 * locator. Keeping it in its own class avoids a monolithic SensorResource
 * and makes each concern independently testable.
 *
 * Routes handled (relative to the locator path):
 *   GET  /api/v1/sensors/{sensorId}/readings   — fetch history
 *   POST /api/v1/sensors/{sensorId}/readings   — append a new reading
 */
public class SensorReadingResource {

    private final String sensorId;

    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // --------------------------------------------------------------- GET /
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReadings() {
        if (!DataStore.sensors.containsKey(sensorId)) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Sensor not found: " + sensorId + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }
        List<SensorReading> history = DataStore.readings
                .getOrDefault(sensorId, new ArrayList<>());
        return Response.ok(history).build();
    }

    // -------------------------------------------------------------- POST /
    /**
     * Appends a reading and — as a deliberate side effect — updates
     * the parent sensor's currentValue to keep the API data consistent.
     *
     * Throws SensorUnavailableException (→ 403) if status is MAINTENANCE.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor sensor = DataStore.sensors.get(sensorId);
        if (sensor == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Sensor not found: " + sensorId + "\"}")
                    .type(MediaType.APPLICATION_JSON).build();
        }

        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException(
                "Sensor '" + sensorId + "' is under MAINTENANCE and cannot "
                + "accept new readings at this time."
            );
        }

        // Ensure the reading has a UUID and timestamp if not provided by client
        if (reading.getId() == null || reading.getId().trim().isEmpty()) {
            reading.setId(UUID.randomUUID().toString());
        }
        if (reading.getTimestamp() == 0) {
            reading.setTimestamp(System.currentTimeMillis());
        }

        // Persist reading
        DataStore.readings
                .computeIfAbsent(sensorId, k -> new ArrayList<>())
                .add(reading);

        // Side effect: keep parent sensor's currentValue in sync
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}
