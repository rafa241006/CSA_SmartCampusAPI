# Smart Campus Sensor & Room Management API

A JAX-RS RESTful API built with Jersey 2.32 and Apache Tomcat 9, managing campus Rooms and IoT Sensors for the University of Westminster Smart Campus initiative.

---

## Project Overview

This API provides a fully versioned REST interface under `/api/v1` for:

- **Rooms** — create, retrieve, and decommission campus rooms with a safety guard that prevents deletion while sensors remain assigned.
- **Sensors** — register sensors with referential integrity checks, filter by type, and manage their lifecycle.
- **Sensor Readings** — append historical readings via a sub-resource pattern; each new reading automatically updates the parent sensor's `currentValue`.
- **Error Handling** — structured JSON error responses for every failure scenario (409, 422, 403, 500) with a global safety net that prevents raw stack traces reaching the client.
- **Logging** — every request and response is logged via a JAX-RS filter without touching business code.

---

## Technology Stack

| Component | Choice |
|---|---|
| Language | Java 8 |
| REST Framework | JAX-RS via Jersey 2.32 |
| Server | Apache Tomcat 9.x |
| Build Tool | Maven |
| JSON | Jackson (jersey-media-json-jackson 2.32) |
| Data Store | In-memory HashMap / ArrayList (no database) |

---

## Project Structure

```
smartcampus/
├── pom.xml
└── src/main/
    ├── java/com/smartcampus/
    │   ├── SmartCampusApplication.java      # JAX-RS Application entry point
    │   ├── model/
    │   │   ├── Room.java
    │   │   ├── Sensor.java
    │   │   ├── SensorReading.java
    │   │   └── ErrorMessage.java
    │   ├── dao/
    │   │   └── MockDatabase.java            # Static in-memory data store
    │   ├── resource/
    │   │   ├── DiscoveryResource.java       # GET /api/v1
    │   │   ├── RoomResource.java            # /api/v1/rooms
    │   │   ├── SensorResource.java          # /api/v1/sensors
    │   │   └── SensorReadingResource.java   # sub-resource /readings
    │   ├── exception/
    │   │   ├── RoomNotEmptyException.java
    │   │   ├── RoomNotEmptyExceptionMapper.java
    │   │   ├── LinkedResourceNotFoundException.java
    │   │   ├── LinkedResourceNotFoundExceptionMapper.java
    │   │   ├── SensorUnavailableException.java
    │   │   ├── SensorUnavailableExceptionMapper.java
    │   │   └── GlobalExceptionMapper.java
    │   └── filter/
    │       └── LoggingFilter.java
    └── webapp/WEB-INF/
        └── web.xml
```

---

## How to Build and Run

### Prerequisites
- Java JDK 8 or above
- Apache Maven 3.x
- Apache Tomcat 9.x (configured in NetBeans as shown in Tutorial Week 07)
- Apache NetBeans IDE (recommended)

### Steps

1. **Clone / open the project** in NetBeans via `File → Open Project`.
2. Right-click the project → **Clean and Build** (downloads Maven dependencies automatically).
3. Right-click the project → **Run** (deploys to Tomcat and opens the browser).
4. The API root is available at:

```
http://localhost:8080/smartcampus/api/v1
```

> **Note:** The context path `smartcampus` comes from the `artifactId` in `pom.xml`. If Tomcat uses a different port, replace `8080` accordingly. Check via Services → Apache Tomcat → Edit server.xml and look for `<Connector port="...">`.

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1` | Discovery — API metadata and resource links |
| GET | `/api/v1/rooms` | List all rooms |
| POST | `/api/v1/rooms` | Create a new room |
| GET | `/api/v1/rooms/{roomId}` | Get room by ID |
| DELETE | `/api/v1/rooms/{roomId}` | Delete room (blocked if sensors assigned) |
| GET | `/api/v1/sensors` | List all sensors (optional `?type=` filter) |
| POST | `/api/v1/sensors` | Register a new sensor (validates roomId) |
| GET | `/api/v1/sensors/{sensorId}` | Get sensor by ID |
| DELETE | `/api/v1/sensors/{sensorId}` | Delete a sensor |
| GET | `/api/v1/sensors/{sensorId}/readings` | Get all readings for a sensor |
| POST | `/api/v1/sensors/{sensorId}/readings` | Add a reading (blocked if MAINTENANCE) |

---

## Sample curl Commands

### 1. Discovery Endpoint
```bash
curl -X GET http://localhost:8080/smartcampus/api/v1 \
     -H "Accept: application/json"
```
Returns API version, admin contact, and links to `/api/v1/rooms` and `/api/v1/sensors`.

---

### 2. Get All Rooms
```bash
curl -X GET http://localhost:8080/smartcampus/api/v1/rooms \
     -H "Accept: application/json"
```

---

### 3. Create a New Room
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/rooms \
     -H "Content-Type: application/json" \
     -d '{"id":"LAB-202","name":"AI Research Lab","capacity":20}'
```
Returns `201 Created` with the room object.

---

### 4. Attempt to Delete a Room That Has Sensors (demonstrates 409)
```bash
curl -X DELETE http://localhost:8080/smartcampus/api/v1/rooms/LIB-301 \
     -H "Accept: application/json"
```
Returns `409 Conflict` because sensor `TEMP-001` is still assigned to `LIB-301`.

---

### 5. Filter Sensors by Type
```bash
curl -X GET "http://localhost:8080/smartcampus/api/v1/sensors?type=CO2" \
     -H "Accept: application/json"
```
Returns only sensors of type `CO2`.

---

### 6. Register a New Sensor
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors \
     -H "Content-Type: application/json" \
     -d '{"id":"TEMP-002","type":"Temperature","status":"ACTIVE","currentValue":0.0,"roomId":"LAB-101"}'
```
Returns `201 Created`. If `roomId` does not exist, returns `422 Unprocessable Entity`.

---

### 7. Post a Sensor Reading
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors/TEMP-001/readings \
     -H "Content-Type: application/json" \
     -d '{"value":24.5}'
```
Returns `201 Created`. Also updates `TEMP-001`'s `currentValue` to `24.5`.

---

### 8. Attempt to Post a Reading to a MAINTENANCE Sensor (demonstrates 403)
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors/OCC-001/readings \
     -H "Content-Type: application/json" \
     -d '{"value":15}'
```
Returns `403 Forbidden` because `OCC-001` is in `MAINTENANCE` status.

---

### 9. Register a Sensor with a Non-Existent Room (demonstrates 422)
```bash
curl -X POST http://localhost:8080/smartcampus/api/v1/sensors \
     -H "Content-Type: application/json" \
     -d '{"id":"CO2-999","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"GHOST-ROOM"}'
```
Returns `422 Unprocessable Entity`.

---

### 10. Get Historical Readings for a Sensor
```bash
curl -X GET http://localhost:8080/smartcampus/api/v1/sensors/TEMP-001/readings \
     -H "Accept: application/json"
```

---

## Conceptual Questions & Answers

### Part 1 — Service Architecture

**Q: Explain the default lifecycle of a JAX-RS Resource class. Is a new instance created per request or is it a singleton? How does this affect in-memory data management?**

By default, JAX-RS creates a **new instance** of each resource class for every incoming HTTP request (per-request lifecycle). This means any instance variable on a resource class is reset with each call and cannot be used to share data between requests. To maintain a persistent in-memory state (such as the room and sensor maps), data must live at the **class level** (static fields) rather than the instance level. In this project, `MockDatabase` holds all data in `public static final` maps that are initialised once when the class loads and remain in memory for the lifetime of the application. Because multiple requests can arrive concurrently, a production system would use `ConcurrentHashMap` or synchronised blocks to prevent race conditions; for this coursework the scope is single-user demonstration so standard `HashMap` is acceptable.

---

**Q: Why is HATEOAS considered a hallmark of advanced RESTful design? How does it benefit client developers compared to static documentation?**

HATEOAS (Hypermedia as the Engine of Application State) means embedding navigable links directly inside API responses. The discovery endpoint at `GET /api/v1` returns `"rooms": "/api/v1/rooms"` and `"sensors": "/api/v1/sensors"` so a client can find all entry points dynamically. Benefits over static documentation: (1) **Discoverability** — a new developer can start at the root URI and follow links to every resource without consulting external docs. (2) **Loose coupling** — if a URI changes, the server updates the link in the response and any client that resolves URIs dynamically still works without code changes. (3) **Self-documentation** — the API describes itself, reducing the risk of docs and implementation drifting out of sync.

---

### Part 2 — Room Management

**Q: When returning a list of rooms, what are the implications of returning only IDs versus full room objects?**

Returning full objects costs more bandwidth per response but saves the client from making N additional requests to resolve each ID into usable data — one request serves the entire collection. Returning IDs only is appropriate when the collection is very large (thousands of rooms), the client caches objects locally, or it only ever needs a subset of records. For a facilities dashboard that renders room names and capacities, returning full objects is the correct trade-off because the extra bandwidth is justified by eliminating N round-trips.

**Q: Is the DELETE operation idempotent in your implementation?**

Yes. The first DELETE call removes the room and returns `200 OK`. Every subsequent call with the same room ID finds nothing to remove and returns `404 Not Found`. The observable resource state — the room does not exist — is identical after every call. The HTTP status code may differ, but idempotency is defined by the effect on server state, not by the response code, so the operation satisfies the idempotency contract.

---

### Part 3 — Sensor Operations

**Q: What are the consequences of a client sending data in a format other than `application/json` to a `@Consumes(APPLICATION_JSON)` endpoint?**

JAX-RS inspects the `Content-Type` header of every incoming request and compares it against the `@Consumes` annotation. If there is no match (e.g. the client sends `text/plain` or `application/xml`), the framework returns `HTTP 415 Unsupported Media Type` before the method body is ever executed. No application code runs and no exception mapper is needed; the framework enforces the contract automatically.

**Q: Why is `@QueryParam` preferred over embedding the filter value in the URL path for filtering?**

Query parameters are the HTTP convention for filtering, searching, and paginating a collection. `?type=CO2` is optional by nature — omitting it returns all sensors — and multiple filters compose naturally (`?type=CO2&status=ACTIVE`). A path segment like `/sensors/type/CO2` implies `CO2` is its own addressable resource, which is architecturally incorrect: resources are nouns that exist independently, not filter values. Path segments also become unwieldy and non-composable when multiple dimensions are needed.

---

### Part 4 — Sub-Resource Locator

**Q: Discuss the architectural benefits of the Sub-Resource Locator pattern.**

The sub-resource locator (`@Path("/{sensorId}/readings")` on a method with no HTTP verb annotation) delegates all `/readings` requests to a dedicated `SensorReadingResource` class. Benefits: (1) **Single Responsibility** — readings logic (validation, side-effect on parent sensor) lives in one class; sensor CRUD lives in another. Neither class grows beyond its concern. (2) **Testability** — each class can be unit tested independently with a mock `sensorId`. (3) **Scalability** — adding nested paths (e.g. `/readings/{rid}/annotations`) only requires changes to `SensorReadingResource`, not the parent. Contrast this with a single monolithic controller: it grows without bound, any change risks breaking unrelated endpoints, and the class becomes impossible to navigate.

---

### Part 5 — Error Handling

**Q: Why is HTTP 422 more semantically accurate than 404 when a referenced resource is missing inside a JSON payload?**

`404 Not Found` means the requested URI does not exist on the server. Here the URI `/api/v1/sensors` is completely valid — the endpoint was found. The problem is that the JSON body contains a `roomId` field pointing to a non-existent room: the payload is syntactically valid JSON (not a 400) but semantically unprocessable because a dependency cannot be satisfied. HTTP 422 Unprocessable Entity communicates exactly this — the server understood the request format but could not act on it due to a semantic error in the body. Using 404 would mislead clients into thinking the `/sensors` endpoint does not exist rather than pointing them at the invalid reference inside their payload.

**Q: From a cybersecurity standpoint, explain the risks of exposing internal Java stack traces.**

Stack traces expose: (1) **Internal class names and package structure** — giving an attacker a roadmap of the codebase to identify targeted injection points. (2) **Framework and library versions** — allowing attackers to look up known CVEs for those exact versions and craft dependency-based exploits. (3) **File paths** — revealing server directory layout useful for path traversal attacks. (4) **Business logic clues** — method names and call chains can hint at data flow, helping an attacker craft payloads that exploit edge cases. The `GlobalExceptionMapper` in this project logs all details server-side (where only administrators can see them) and returns only a safe, generic message to the client.

**Q: Why use JAX-RS filters for cross-cutting concerns like logging instead of Logger.info() in every method?**

Logging is a cross-cutting concern — it applies equally to all endpoints and is entirely separate from business logic. Embedding log calls in every resource method violates the Single Responsibility Principle: each method now has two jobs (handle the request AND log it). It also means any change to the log format (adding a correlation ID, switching to structured JSON logs) requires editing every method in the codebase. A filter applies the behaviour once, centrally, and is completely invisible to business code. This is the same architectural reason that authentication, CORS headers, and request timing are implemented as filters in production APIs.
