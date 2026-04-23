package com.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /api/v1
 *
 * Entry point for the Smart Campus API. Returns versioning metadata and
 * hypermedia links to primary resource collections (HATEOAS principle).
 */
@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response discover() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("service",     "Smart Campus Sensor & Room Management API");
        payload.put("version",     "1.0");
        payload.put("description", "Manages campus rooms and IoT sensor devices via REST.");
        payload.put("contact",     "facilities@smartcampus.ac.uk");

        Map<String, String> links = new LinkedHashMap<>();
        links.put("rooms",   "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        payload.put("_links", links);

        return Response.ok(payload).build();
    }
}
