package com.smartcampus;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

/**
 * JAX-RS Application bootstrap class.
 *
 * Registering @ApplicationPath("/api/v1") establishes the versioned root
 * for every resource in this service. By default, JAX-RS creates a new
 * instance of each resource class per request (request-scoped lifecycle),
 * which means shared state must live in a static data store (DataStore)
 * rather than instance fields.
 */
@ApplicationPath("/api/v1")
public class SmartCampusApplication extends Application {
    // No overrides needed — Jersey auto-scans for @Path and @Provider classes.
}
