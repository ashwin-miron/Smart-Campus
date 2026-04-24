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

Part 1: Service Architecture & Setup
Q1.1 — JAX-RS Resource Lifecycle and In-Memory Data Management
Question:
Explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? How does this impact the management and synchronisation of in-memory data structures?

Answer:
By default, the JAX-RS resource class has a lifecycle of request scope, meaning that a new instance of the resource class will be instantiated for every HTTP request and then destroyed after sending the response back to the client. However, if we want to define the lifecycle of singleton, we need to annotate the resource class with the @Singleton annotation. The impact of using request scope on the shared data is that every time a new request comes, the application will instantiate a new resource class instance, which means the shared data in the instance variable will be instantiated and destroyed at the end of the request. In our application, the data, such as rooms, sensors, and reading values, is stored in the DataStore class, and they are static variables.

Thread safety and race conditions: In Apache Tomcat, HTTP requests that arrive concurrently are executed by different threads, implying that several instances of resources can use the DataStore at the same time. A HashMap does not have thread-safety capabilities — two threads writing to the HashMap concurrently can cause corruption in the internal state of the HashMap or even throw a ConcurrentModificationException. In practice, this will be substituted by ConcurrentHashMap, which allows for safe access in parallel by multiple threads.


Q1.2 — HATEOAS and Hypermedia-Driven Design
Question:
Why is the provision of Hypermedia (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this benefit client developers compared to static documentation?

Answer:
The concept of HATEOAS, Hypermedia As The Engine Of Application State, implies that API responses must have embedded links, rather than just the data itself. This aspect is illustrated in the example of the Smart Campus API, whose discovery endpoint is found at GET /api/v1/. The link provided contains the URLs of /rooms and /sensors in an object labeled as '_links.' All that a client must know is this starting URL; the rest of it is discoverable from there onwards.

Why it is considered advanced REST: With static documentation, changes to the server URLs render the documentation instantly useless. However, with HATEOAS, the API is self-documenting, and navigable paths are communicated in every response. By using hypermedia links, a client can navigate all around the API with no need for hardcoded URL beyond the root URL itself. Thus, if the server changes the URL structure, this will not affect the clients which are navigating via hypermedia links.
Benefits over static documentation: 
Clients get an always-up-to-date mapping of the API as part of the response itself. 
This avoids having outdated information in your code due to delayed documentation and allows independent evolution of the client and the server – which is one of the constraints of RESTful architectures. 
That’s the reason why the introduction of HATEOAS represents Level 3, or the most mature state of REST API development, according to the Richardson Maturity Model.

Part 2: Room Management
Q2.1 — Returning IDs Only vs Full Objects in List Responses
Question:
When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client-side processing.

Answer:
A response that delivers only ids (["ENG-101", "MED-202"]) is characterised by small payload size, low serialisation overhead, and low response time. The downside is that each individual id requires its GET request for delivering the required data, resulting in the N+1 request problem. Therefore, 50 ids will require 51 requests in the case of a list of 50 rooms. Each request is characterised by latency as a result of DNS resolution, TCP connection, HTTP overhead, and serialisation.

On the other hand, returning full objects may be slightly more cumbersome but will help retrieve all the required information in one single request. For example, GET /api/v1/rooms in the Smart Campus API delivers a Room object that contains id, name, capacity, and sensorIds. Therefore, where there is a need to display the room names and capacities instantly in the facilities management dashboard application, this would be the appropriate action to take.

Full object responses have higher latencies compared to the ID-only responses, but their advantage is clear when the client requires information across multiple fields as in a list view.

Q2.2 — DELETE Idempotency
Question:
Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client sends the same DELETE request multiple times.

Answer:
In fact, yes, DELETE is an idempotent method according to this implementation. 
Scenario for room STF-010, which is not bound to any sensors:
•	DELETE /api/v1/rooms/STF-010 - Room exists but has no sensors -> room gets deleted from DataStore.rooms -> 204 No Content;
•	DELETE /api/v1/rooms/STF-010 - Room STF-010 does not exist -> room does not exist anymore -> 404 Not Found.

The server state after two consecutive calls will be the same because there is no such resource on the server anymore. Even though the HTTP response codes differ (204 and 404), the resource state is the same, and it does not exist anymore. Hence, the DELETE operation complies with idempotency as required. It guarantees that if a client repeats the request after a network timeout, it will not accidentally affect any other resources by mistake, which is the whole point of idempotence.

Also, worth mentioning is that the attempt to delete a room containing sensors (for example, ENG-101 with sensors TEMP-101 and CO2-101 attached) throws RoomNotEmptyException, and this exception maps to HTTP 409 Conflict

Part 3: Sensor Operations & Linking
Q3.1 — @Consumes and Content-Type Mismatch
Question:
We explicitly use the @Consumes(MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml.

Answer:
With @Consumes(MediaType.APPLICATION_JSON) annotation defined on the POST /sensors resource method, when each request comes into the system, the JAX-RS runtime checks the value of the Content-Type header prior to execution of the method body. When the client sends Content-Type:text/plain or Content-Type:application/xml in its request header, there will be no match for any resource method that consumes these media types, and hence a 415 HTTP response message will be returned automatically by the runtime; there won't be an invocation of createSensor() method.

It is important to note that the checking of @Consumes annotation belongs to the third stage of the three stages process that takes place in JAX-RS during handling a request by the JAX-RS runtime:
•	Stage 1 - Path matching, finding the resource classes/methods annotated with @Path matching the request URI.
•	Stage 2 – HTTP method matching, out of all candidates, finding methods annotated with @GET/ @POST/etc matching.
•	Stage 3 – Media type matching, out of all candidates, finding methods with their @Consumes matching the request Content-Type and their @Produces matching the request Accept header.

A failure in media type matching in stage 3 leads to an HTTP 415 error. A failure in media production results in a 406 Not Acceptable error.
Q3.2 — @QueryParam vs Path Segment for Type Filtering
Question:
You implemented filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path. Why is the query parameter approach generally considered superior for filtering and searching collections?

Answer:
The Smart Campus API implements sensor filtering as GET /api/v1/sensors?type=CO2 using @QueryParam("type"). The alternative would be embedding the filter in the path, for example /api/v1/sensors/type/CO2. The query parameter approach is superior for the following reasons:

•	Semantic correctness: A path segment identifies a distinct named resource. CO2 is not a resource — it is a filter criterion applied to the sensors collection. Query parameters are semantically designed for optional modifiers on a resource representation, which is exactly what filtering is.
•	Optionality: Query parameters are optional. The absence of the type query parameter indicates a request for all sensors; its presence is indicative of a filtered query. With a path parameter, two endpoints must be defined, each with its controller code for handling requests in their own way.
•	Composability: Optional parameters combine well together with no modifications to the basic path required – e.g., "?type=CO2&status=ACTIVE". For path elements, more and more convoluted combinations have to be used, e.g., "/sensors/type/CO2/status/ACTIVE".
•	REST convention: @PathParam identifies a specific resource by a unique identifier (such as a room ID in /rooms/{roomId}). @QueryParam configures or filters the representation returned by a resource — exactly the use case for type filtering.


Part 4: Deep Nesting with Sub-Resources
Q4.1 — Sub-Resource Locator Pattern
Question:
Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path in one massive controller class?

Answer:
However, the subresource locator within the SensorResource is the method with @Path annotation "{/sensorId}/readings" and without any HTTP method annotation (@GET, @POST, et al). The sole purpose of this method is to instantiate the SensorReadingResource. Subsequent processing of this request will be performed by the newly instantiated class. The advantages of using such a design include the following:

•Separation of concerns: The class SensorResource deals with sensors; the class SensorReadingResource deals with readings. Thus, they have a single well-defined responsibility. If, for instance, something must be changed in reading management – say, adding pagination – then there is no chance that sensor management may suffer because of a programmer mistake.
•Handling complexity: When developing a huge API that has dozens of sub-resources (sensors, alerts, calibrations, and readings), all functionality in one class becomes unmanageable. It makes no sense to place everything in a single file and have it tested and maintained. Instead, a subresource delegator pattern ensures that all functionality is located in separate files with clear responsibility. Thus, when you introduce yet another subresource (/sensors/{id}/alerts), a new class should be created.
•Accurately modelled domain: The class hierarchy follows the URL structure where sensors have readings just like SensorResource instances create SensorReadingResource instances. The above implementation ensures that the code is self-explanatory for any new developer coming to work on the code base.
•Flexible at runtime: Since the locator function has access to the path variable (sensorId), this is passed on to the sub-resource, hence giving the sub-resource context to run on. For example, the sub-resource (SensorReadingResource) takes sensorId and uses it to query for all its DataStore queries without needing URL parsing.

If the definition of the above nested paths was done in a single controller using @GET @Path("/{sensorId}/readings"), the code would grow to become hundreds of lines of code with different functionalities. The controller would violate the Single Responsibility Principle.

Part 5: Advanced Error Handling, Exception Mapping & Logging
Q5.1 — HTTP 422 vs 404 for Missing Reference
Question:
Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?

Answer:
In cases where a user registers a new sensor with a roomId that doesn't exist in the database, sending an HTTP 404 error would have been incorrect. An HTTP 404 error code is issued when the client requests a URL that does not exist on the server. In this case, POST /api/v1/sensors is a valid endpoint in the system, and there is no problem with it.

What actually happened was that the JSON body contained a roomId field that pointed to a resource that did not exist. The appropriate HTTP code to use here would be 422 Unprocessable Entity, which indicates that even though the JSON body was valid, its content couldn't be processed because one of its fields referenced a non-existent resource.

The distinction matters for client developers:
•	A 404 response would cause the client to investigate whether the /sensors endpoint exists — sending them to check the wrong thing entirely.
•	A 422 response, paired with the message from LinkedResourceNotFoundExceptionMapper ("Cannot register sensor. The referenced roomId does not exist"), tells the client precisely: your JSON was structurally valid, but the data inside it is semantically broken. Please fix the roomId field.

The reason behind its creation in WebDAV (RFC 4918) and adoption in the REST API framework to describe validation errors is due to its semantically precise nature.
Q5.2 — Security Risks of Exposing Stack Traces
Question:
From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?

Answer:
The revelation of the raw Java stack trace to the outside consumer of the API is a severe security flaw. This project's GenericExceptionMapper ensures that any uncaught Throwable object is captured, logged fully via LOGGER.log(Level.SEVERE, ..., ex), and that only the generic 500 error message is sent to the client. These mechanisms eliminate the following possible vectors of attack:

•Exposure of internal pathnames and packages: The stack trace reveals the absolute pathnames of files on the filesystem and their Java package names (com.smartcampus.resource.RoomResource.java:87). The hacker now has an entire blueprint of how the codebase is structured and may attempt injections or manipulations on specific classes.
•Version detection: The names of various framework classes and their JARs (jersey-server-2.32.jar or jackson-databind-2.13.x) appear in the stack trace. The attacker will use this information to cross-check the CVE database for any bugs related to these particular library versions and plan exploits accordingly.
•	Logic disclosure: Function calls and their arguments found in stack traces provide insight into the inner workings of an application and its business logic. For example, one can figure out which validations are missing or which conditions need to be satisfied.
•Infrastructure fingerprinting: The inner workings of a servlet container such as Apache Tomcat become apparent when analyzing stack traces (org.apache.catalina.core.StandardWrapperValve, for instance). With the help of version numbers, it becomes easier to target the system and reduce the potential attack surface significantly.
•SQL injection: Although we do not have any databases to consider, in the case of an SQL injection vulnerability, stack traces would contain table names, column names, and other information about SQL queries and statements used.

GenericExceptionMapper uses a globally safe approach, where all details are logged internally but no sensitive data is sent to the client. Only an "unexpected error occurred" message is returned in the response body.
Q5.3 — Why Filters are Better Than Manual Logging
Question:
Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method?

Answer:
In this project, the LoggingFilter has implemented both ContainerRequestFilter and ContainerResponseFilter within one @Provider annotation, which logs all requests and responses to the entire API without writing additional code for each method.
Placing the LOGGER.info() statements manually in every resource method would have caused the following issues:
•	Duplicate code (Violating DRY): Code repetition in all three resource classes would have led to duplicate code for each endpoint. For an API with 10 endpoints, one will have to repeat the logging statement 10 times.
•	Unpredictability: Omitting the logging statement by mistake while implementing a new endpoint results in a logging hole and hence a production issue cannot be identified by correlating with logs in production.
•	Violation of Single Responsibility: Resource methods are supposed to have the business logic implemented within them. Introducing other functionalities like logging in them violates the Single Responsibility Principle.
•	High Cost of Maintenance: Any update to the log statement has to be applied to all resource methods. This makes maintenance cumbersome and expensive. With a filter, one edit suffices

