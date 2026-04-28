package com.smartcampus;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * JAX-RS Application entry point.
 *
 * The @ApplicationPath annotation sets the base URI for all REST resources.
 * Combined with the servlet mapping in web.xml (/api/v1/*), every resource
 * is reachable under /api/v1/.
 *
 * By default, JAX-RS creates a NEW instance of each resource class per
 * incoming request (per-request lifecycle). This means instance variables
 * are NOT shared between requests. To share data (our in-memory maps) we
 * use static fields in a MockDatabase class — that way the data lives at
 * the class level, not the instance level, and survives across requests.
 */
@ApplicationPath("/")
public class SmartCampusApplication extends Application {
    // We rely on package scanning via web.xml (jersey.config.server.provider.packages)
    // so no manual class registration is needed here.
}
