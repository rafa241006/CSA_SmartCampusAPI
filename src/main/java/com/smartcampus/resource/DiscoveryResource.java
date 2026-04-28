package com.smartcampus.resource;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.HashMap;
import java.util.Map;

/**
 * Part 1 — Discovery Endpoint.
 * GET /api/v1  returns metadata about the API: version, admin contact,
 * and a map of primary resource collection URIs (HATEOAS links).
 *
 * HATEOAS (Hypermedia as the Engine of Application State) means embedding
 * navigable links directly inside responses rather than forcing clients to
 * rely on static documentation. Benefits for client developers:
 *  - Discoverability: clients can explore the API by following links rather
 *    than memorising paths from docs that may be out of date.
 *  - Loose coupling: if a URI changes, the server updates the link and clients
 *    that follow the link dynamically still work without code changes.
 *  - Self-documentation: a new developer can start at /api/v1 and navigate
 *    to any resource without a separate reference guide.
 */
@Path("/")
public class DiscoveryResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Map<String, Object> discover() {
        Map<String, Object> response = new HashMap<>();

        response.put("apiName", "Smart Campus Sensor & Room Management API");
        response.put("version", "v1");
        response.put("description", "RESTful API for managing campus rooms and IoT sensors.");
        response.put("adminContact", "admin@smartcampus.edu");

        // HATEOAS-style links to primary resource collections
        Map<String, String> links = new HashMap<>();
        links.put("rooms",    "/api/v1/rooms");
        links.put("sensors",  "/api/v1/sensors");
        response.put("resources", links);

        return response;
    }
}
