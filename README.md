<<<<<<< HEAD
# Smart Campus Sensor & Room Management API

## Overview
This is a RESTful application created using JAX-RS (Jersey 2.32) and deployed in an Apache Tomcat server. This application has no database; it holds all the information in memory by means of static collections of Hashmaps contained in the DataStore.java class.

Three main types of objects are managed by the application – these are Room, Sensor and SensorReading and reflect the architecture of the Smart Campus where each room holds sensors that give readings at a certain mom

## How to Build and Run

### Prerequisites
- Java 8 or higher
- Apache NetBeans IDE
- Apache Tomcat 9.x (configured in NetBeans Services tab — see Tutorial Week 07 setup guide)
- Maven (bundled with NetBeans)

### Steps

1. Extract the ZIP file — do **not** open it directly inside NetBeans
2. Open NetBeans → **File → Open Project** → select the extracted `SmartCampusAPI` folder
3. Right-click the project → **Clean and Build** — wait for `BUILD SUCCESS`
4. Right-click the project → **Run** — Tomcat deploys the WAR automatically
5. The server starts on `http://localhost:8080/SmartCampusAPI/api/v1/`

---

## Base URL

```
http://localhost:8080/SmartCampusAPI/api/v1/
```

> `SmartCampusAPI` is the WAR context root (taken from `artifactId` in `pom.xml`).  
> `/api/v1/` is set by `@ApplicationPath("/api/v1")` in `SmartCampusApplication.java`.

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/` | Discovery — API metadata and resource links |
| GET | `/api/v1/rooms` | List all rooms |
| POST | `/api/v1/rooms` | Create a new room |
| GET | `/api/v1/rooms/{roomId}` | Get a single room by ID |
| DELETE | `/api/v1/rooms/{roomId}` | Delete a room (blocked if sensors exist) |
| GET | `/api/v1/sensors` | List all sensors (supports `?type=` filter) |
| POST | `/api/v1/sensors` | Register a new sensor (validates roomId) |
| GET | `/api/v1/sensors/{sensorId}` | Get a single sensor by ID |
| GET | `/api/v1/sensors/{sensorId}/readings` | Get reading history for a sensor |
| POST | `/api/v1/sensors/{sensorId}/readings` | Post a new reading (403 if MAINTENANCE) |

---

## Sample curl Commands

### 1. Discovery
```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/ \
  -H "Accept: application/json"
```

### 2. Get all rooms
```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms \
  -H "Accept: application/json"
```

### 3. Create a room
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LIB-001","name":"Library Reading Room","capacity":60}'
```

### 4. Get a room by ID
```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/rooms/ENG-101 \
  -H "Accept: application/json"
```

### 5. Delete a room that has sensors — triggers 409 Conflict
```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI/api/v1/rooms/ENG-101 \
  -H "Accept: application/json"
```

### 6. Get all sensors filtered by type
```bash
curl -X GET "http://localhost:8080/SmartCampusAPI/api/v1/sensors?type=Temperature" \
  -H "Accept: application/json"
```

### 7. Register a sensor with an invalid roomId — triggers 422
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-999","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"FAKE-999"}'
```

### 8. Register a sensor successfully
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-999","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"ENG-101"}'
```

### 9. Post a reading to a MAINTENANCE sensor — triggers 403
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/OCC-202/readings \
  -H "Content-Type: application/json" \
  -d '{"value":12.0}'
```

### 10. Post a reading to an ACTIVE sensor
```bash
curl -X POST http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-101/readings \
  -H "Content-Type: application/json" \
  -d '{"value":23.8}'
```

### 11. Get reading history
```bash
curl -X GET http://localhost:8080/SmartCampusAPI/api/v1/sensors/TEMP-101/readings \
  -H "Accept: application/json"
```

---

## Project Structure

```
SmartCampusAPI/
├── pom.xml
└── src/main/
    ├── java/com/smartcampus/
    │   ├── SmartCampusApplication.java         @ApplicationPath("/api/v1")
    │   ├── model/
    │   │   ├── Room.java                       POJO — campus room entity
    │   │   ├── Sensor.java                     POJO — IoT sensor entity
    │   │   ├── SensorReading.java              POJO — timestamped reading event
    │   │   ├── ApiError.java                   Uniform JSON error payload
    │   │   └── DataStore.java                  Static in-memory HashMap store
    │   ├── resource/
    │   │   ├── DiscoveryResource.java          GET /api/v1/
    │   │   ├── RoomResource.java               CRUD /api/v1/rooms
    │   │   ├── SensorResource.java             CRUD /api/v1/sensors + sub-resource locator
    │   │   └── SensorReadingResource.java      /api/v1/sensors/{id}/readings
    │   ├── exception/
    │   │   ├── RoomNotEmptyException.java      → 409 Conflict
    │   │   ├── RoomNotEmptyExceptionMapper.java
    │   │   ├── LinkedResourceNotFoundException.java  → 422 Unprocessable Entity
    │   │   ├── LinkedResourceNotFoundExceptionMapper.java
    │   │   ├── SensorUnavailableException.java → 403 Forbidden
    │   │   ├── SensorUnavailableExceptionMapper.java
    │   │   └── GenericExceptionMapper.java     → 500 global safety net
    │   └── filter/
    │       └── LoggingFilter.java              Request + Response logging
    └── webapp/WEB-INF/
        └── web.xml                             Servlet configuration
```

---

## Report: Answers to Coursework Questions

---

### Part 1.1 — JAX-RS Resource Lifecycle and In-Memory Data Management

By default, JAX-RS resource classes are **request-scoped**: the runtime creates a brand-new instance of each resource class for every incoming HTTP request, and discards it once the response is sent. This is the default lifecycle defined by the JAX-RS specification, in contrast to a singleton where one instance handles all requests.

**Impact on shared data:** Because each request gets a fresh resource object, any data stored as an instance field on the resource class would be created and immediately lost when the request ends. This is why all shared data in this project lives in `DataStore.java` as `public static final` fields — static fields belong to the class itself, not to any instance, so they persist for the full lifetime of the application regardless of how many resource instances are created and destroyed.

**Thread-safety and race conditions:** The Tomcat servlet container handles concurrent requests on separate threads, meaning multiple resource instances can access `DataStore` simultaneously. The current implementation uses `HashMap`, which is not thread-safe — concurrent writes could corrupt the map or cause a `ConcurrentModificationException`. In a production system, this would be replaced with `ConcurrentHashMap`, which allows safe simultaneous access across threads. The `computeIfAbsent` call in `SensorReadingResource` already uses a thread-safe pattern for initialising reading lists.

---

### Part 1.2 — HATEOAS and Hypermedia

HATEOAS (Hypermedia As The Engine Of Application State) means that API responses include embedded links (`_links`) pointing to related resources and available actions, rather than just returning raw data. The discovery endpoint at `GET /api/v1/` returns a `_links` map containing the URLs for `/rooms` and `/sensors`, so a client only needs to know the single entry point and can discover everything else from there.

**Why it is a hallmark of advanced RESTful design:** Static documentation becomes outdated as soon as API URLs change. With HATEOAS, the API is self-describing — the server communicates navigable paths directly within its responses. A client that follows links from responses can traverse the entire API without hard-coding any URLs beyond the entry point. This creates loose coupling between client and server: if the server restructures its URL scheme, the client following hypermedia links adapts automatically, whereas a client with hard-coded URLs breaks.

**Benefit over static documentation for client developers:** Client developers interact with a living, always-accurate map of the API embedded in the responses themselves rather than relying on external documentation that may lag behind the implementation. This is why HATEOAS is considered the most mature level of REST API design.

---

### Part 2.1 — Returning IDs Only vs Full Objects in List Responses

Returning only IDs (e.g., `["ENG-101", "MED-202"]`) produces tiny payloads but forces the client to issue a separate GET request for every ID to retrieve the actual data — the **N+1 request problem**. For a list of 50 rooms, that means 51 network round-trips, dramatically increasing total latency.

Returning full room objects is larger in payload size but allows the client to retrieve all needed information in a single request. This is the approach used in `GET /api/v1/rooms`, which returns the complete `Room` object for each entry including `id`, `name`, `capacity`, and `sensorIds`. For a facilities management dashboard that needs to display room names and capacities immediately, this is the correct approach. The trade-off only favours IDs in cases where the client genuinely only needs identifiers, such as a parent-child relationship where listing child IDs is sufficient.

---

### Part 2.2 — Is DELETE Idempotent?

Yes, DELETE is idempotent in this implementation. An operation is idempotent when applying it multiple times produces the same server state as applying it once: `f(x) = f(f(x))`.

**Scenario with room `STF-010`:**
- **First DELETE:** Room `STF-010` exists and has no sensors → it is removed → server returns `204 No Content`.
- **Second DELETE (same request):** Room `STF-010` no longer exists → server returns `404 Not Found`.

The **server state** after both calls is identical: the room does not exist. The HTTP response code differs (204 vs 404), but the outcome from the perspective of resource state is the same — the room is absent. This satisfies idempotency as defined in the HTTP specification. The client can safely retry a DELETE request after a network timeout without risk of accidentally deleting a different resource, which is exactly why idempotency matters in distributed systems where retries are common.

---

### Part 3.1 — @Consumes and Content-Type Mismatch

When `@Consumes(MediaType.APPLICATION_JSON)` is declared on the `POST /sensors` method, the JAX-RS runtime inspects the `Content-Type` header of every incoming request **before** the method body executes. If a client sends `Content-Type: text/plain` or `Content-Type: application/xml`, the runtime cannot find a matching method for that media type combination and automatically returns **HTTP 415 Unsupported Media Type**. The resource method is never invoked — this enforcement happens entirely within the JAX-RS request matching pipeline.

This is part of the three-stage matching algorithm: path matching first, then HTTP verb, then media type via `@Consumes` and `@Produces`. A `@Consumes` mismatch produces 415; a `@Produces` mismatch (where the client's `Accept` header requests a format the method cannot produce) returns 406 Not Acceptable. This clean automatic handling means no application code needs to manually validate content types.

---

### Part 3.2 — @QueryParam vs Path Segment for Type Filtering

`GET /api/v1/sensors?type=CO2` using `@QueryParam` is superior to embedding the filter in the path (`/sensors/type/CO2`) for the following reasons:

**Semantic correctness:** A path segment identifies a distinct resource. `CO2` is not a resource — it is a filter criterion applied to the sensors collection. Query parameters are semantically designed for optional modifiers on a resource representation.

**Optionality:** Query parameters are naturally optional. `GET /sensors` returns all sensors; `GET /sensors?type=CO2` filters them. The path-based approach would require two separate endpoint definitions with duplicated logic.

**Composability:** Query parameters combine naturally for future extensions: `?type=CO2&status=ACTIVE`. Achieving equivalent filtering via path parameters requires increasingly awkward nested paths.

**REST convention:** As covered in the JAX-RS lectures, `@PathParam` identifies a specific resource (like a room by its ID), while `@QueryParam` configures or filters the representation returned — exactly the use case for type filtering.

---

### Part 4.1 — Sub-Resource Locator Pattern Benefits

The sub-resource locator in `SensorResource` is the method annotated with `@Path("/{sensorId}/readings")` but **no** HTTP method annotation. Its only job is to return a new instance of `SensorReadingResource`, which the JAX-RS runtime then uses to handle the remainder of the request including HTTP method dispatch.

**Benefits of this pattern:**

**Separation of concerns:** `SensorResource` manages the sensor collection; `SensorReadingResource` manages the readings sub-collection. Each class has one clear responsibility. If the readings logic changes, only `SensorReadingResource` needs to be modified.

**Managing complexity in large APIs:** In a large system with dozens of nested paths, placing all logic in one controller creates an unmaintainable class. The sub-resource locator delegates complexity outward — each sub-resource class is focused, independently readable, and independently testable. Adding new sub-resources (e.g., `/sensors/{id}/alerts`) requires no changes to existing classes.

**Accurate domain modelling:** The class hierarchy mirrors the URL hierarchy — sensors contain readings, just as `SensorResource` instantiates `SensorReadingResource`. This makes the codebase self-documenting.

---

### Part 5.1 — Why HTTP 422 is More Accurate than 404

When a client registers a new sensor with a `roomId` that does not exist, HTTP 404 (Not Found) would be semantically misleading. A 404 response means the **requested URL** was not found on the server. Here, the URL `POST /api/v1/sensors` is perfectly valid and the endpoint exists.

The problem is that the **content of the JSON payload** contains a reference field (`roomId`) that points to a non-existent resource. HTTP 422 Unprocessable Entity means the request was syntactically correct and the server understood the content type, but the **semantic content** of the payload could not be processed — precisely because a field within it references something that does not exist.

Using 422 gives the client precise, actionable feedback: your JSON was valid, but the data inside it is semantically broken. A 404 would mislead the client into thinking the sensor registration endpoint itself was missing, sending them to check the wrong thing entirely.

---

### Part 5.2 — Security Risks of Exposing Stack Traces

Exposing raw Java stack traces to external API consumers is a serious security vulnerability as highlighted in the Week 08 lecture:

**1. Internal path disclosure:** Stack traces reveal full file system paths and package names (e.g., `com.smartcampus.resource.RoomResource.java:87`), giving an attacker a complete map of the codebase structure to target specific classes.

**2. Library and version fingerprinting:** Framework class names and JAR versions appear in stack traces (e.g., `jersey-server-2.32`, `jackson-databind-2.x`). An attacker can look up published CVEs for those exact versions and craft targeted exploits.

**3. Business logic exposure:** Method names, parameter names, and call chains reveal how the application processes data — an attacker can infer validation gaps, bypass conditions, or injection points.

**4. Framework internals:** Servlet container details (Tomcat internals, Jersey dispatch paths) expose the infrastructure layer, enabling more sophisticated attacks against the underlying platform.

The `GenericExceptionMapper` in this project maps `Throwable` — catching all unhandled exceptions — and uses `LOGGER.log(Level.SEVERE, ..., ex)` to record the full stack trace **server-side only** in the Tomcat console/logs. The client receives only a generic `500 Internal Server Error` message with no internal details. This is the "graceful degradation + observability" pattern from the Week 08 lecture.

---

### Part 5 — Why Filters are Better Than Manual Logging

The `LoggingFilter` implements both `ContainerRequestFilter` and `ContainerResponseFilter` in a single `@Provider` class, automatically logging every incoming request and outgoing response across the entire API.

Manually inserting `LOGGER.info()` calls into every resource method would mean:
- **Duplication:** The same boilerplate written in every method across `RoomResource`, `SensorResource`, and `SensorReadingResource`.
- **Inconsistency:** Easy to forget on new endpoints, creating observability gaps.
- **Coupling:** Resource methods mix business logic with infrastructure concerns, violating the Single Responsibility Principle.
- **Maintenance overhead:** Changing the log format requires editing every resource class.

Using a JAX-RS filter applies the logging concern once, at the edge of the request pipeline, to every request automatically — including future endpoints added later. As stated in the Week 09 lecture: *"By adding filters today, you are taking the first step towards building observable cloud systems."* In production, these logs would be directed into log aggregation tools like the ELK stack (Elasticsearch, Logstash, Kibana) or AWS CloudWatch for enterprise-level observability.
=======
# Smart-Campus
>>>>>>> 9ad64d4a74cd22545867a45364ae3af496661e95
