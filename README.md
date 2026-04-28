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



## How to Build and Run

### Prerequisites
- Java JDK 8 or above
- Apache Maven 3.x
- Apache Tomcat 9.x (configured in NetBeans as shown in Tutorial Week 07)
- Apache NetBeans IDE (recommended)

### Steps

1. **Clone / open the project** in NetBeans via `File → Open Project`.
2. Right-click the project : **Clean and Build** (downloads Maven dependencies automatically).
3. Right-click the project : **Run** (deploys to Tomcat and opens the browser).
4. The API root is available at:


http://localhost:8080/smartcampus/api/v1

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

**Q: In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.**

Ans: By default, JAX-RS creates a new instance of each resource class for every incoming HTTP request (per-request lifecycle). This means any instance variable on a resource class is reset with each call and cannot be used to share data between requests. To maintain a persistent in-memory state (such as the room and sensor maps), data must live at the class level (static fields) rather than the instance level. In this project, `MockDatabase` holds all data in `public static final` maps that are initialised once when the class loads and remain in memory for the lifetime of the application. Because multiple requests can arrive concurrently, a production system would use ConcurrentHashMap or synchronised blocks to prevent race conditions, for this coursework the scope is single-user demonstration so standard `HashMap` is acceptable.



---

**Q: Why is the provision of ”Hypermedia” (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?**

Ans: HATEOAS (Hypermedia as the Engine of Application State) means embedding navigable links directly inside API responses. The discovery endpoint at `GET /api/v1` returns `"rooms": "/api/v1/rooms"` and `"sensors": "/api/v1/sensors"` so a client can find all entry points. Benefits over static documentation: 
(1) Discoverability: a new developer can start at the root URI and follow links to every resource without consulting external docs. 
(2) Loose coupling: if a URI changes, the server updates the link in the response and any client that resolves URIs dynamically still works without code changes. 
(3) Self-documentation: the API describes itself, reducing the risk of docs and implementation drifting out of sync.


---

### Part 2 — Room Management

**Q: When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client-side processing.**

Ans: It costs more bandwidth to return full objects, but it saves the client from having to make N more requests to turn each ID into usable data. One request serves the whole collection. Returning only IDs is okay when the collection is very big (thousands of rooms), the client stores objects on their own computer, or they only need a small number of records. Returning full objects is the right choice for a facilities dashboard that shows room names and capacities because the extra bandwidth is worth it to avoid N round-trips.


**Q: Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.**

Ans: Yes. The first DELETE call removes the room and returns `200 OK`. Every subsequent call with the same room ID finds nothing to remove and returns `404 Not Found`. The observable resource state  ‘the room does not exist’ is identical after every call. The HTTP status code may differ, but idempotency is defined by the effect on server state, not by the response code, so the operation satisfies the idempotency contract.


---

### Part 3 — Sensor Operations

**Q: We explicitly use the @Consumes (MediaType.APPLICATION_JSON) annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as text/plain or application/xml. How does JAX-RS handle this mismatch?**

Ans: JAX-RS inspects the `Content-Type` header of every incoming request and compares it against the `@Consumes` annotation. If there is no match (e.g. the client sends `text/plain` or `application/xml`), the framework returns `HTTP 415 Unsupported Media Type` before the method body is ever executed. No application code runs and no exception mapper is needed; the framework enforces the contract automatically.



**Q: You implemented this filtering using @QueryParam. Contrast this with an alternative design where the type is part of the URL path (e.g., /api/vl/sensors/type/CO2). Why is the query parameter approach generally considered superior for filtering and searching collections?**

Ans: Query parameters are the HTTP convention for filtering, searching, and paginating a collection. `?type=CO2` is optional by nature, omitting it returns all sensors and multiple filters compose naturally (`?type=CO2&status=ACTIVE`). A path segment like `/sensors/type/CO2` implies `CO2` is its own addressable resource, which is architecturally incorrect because resources are nouns that exist independently, not filter values. When more than one dimension is needed, path segments also become hard to work with and can't be combined.


---

### Part 4 — Sub-Resource Locator

**Q: Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., sensors/{id}/readings/{rid}) in one massive controller class?**

Ans: The sub-resource locator (`@Path("/{sensorId}/readings")` on a method with no HTTP verb annotation) delegates all `/readings` requests to a dedicated `SensorReadingResource` class. Benefits: 
(1) Single Responsibility: readings logic (validation, side-effect on parent sensor) lives in one class; sensor CRUD lives in another. Neither class grows beyond its concern. 
(2) Testability: each class can be unit tested independently with a mock `sensorId`. 
(3) Scalability: to add nested paths like `/readings/{rid}/annotations`, you only need to change `SensorReadingResource`, not the parent. In contrast, a single monolithic controller keeps getting bigger, any change could break endpoints that are not related to it, and the class becomes impossible to navigate.


---

### Part 5 — Error Handling

**Q: Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?**

Ans: `404 Not Found` means the requested URI does not exist on the server. Here the URI `/api/v1/sensors` is completely valid, the endpoint was found. The problem is that the JSON body contains a `roomId` field pointing to a non-existent room: the payload is syntactically valid JSON (not a 400) but semantically unprocessable because a dependency cannot be satisfied. The server understood the request format but couldn't do anything with it because of a semantic error in the body. This is what HTTP 422 Unprocessable Entity means. Using 404 would make clients think that the `/sensors` endpoint doesn't exist instead of pointing them to the wrong reference in their payload.


**Q: From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?**

Ans: Stack traces expose: 
(1) Internal class names and package structure: giving an attacker a roadmap of the codebase to identify targeted injection points. 
(2) Framework and library versions: allowing attackers to look up known CVEs for those exact versions and craft dependency-based exploits. 
(3) File paths: revealing server directory layout useful for path traversal attacks. 
(4) Business logic clues: method names and call chains can hint at data flow, helping an attacker create payloads that exploit edge cases. The `GlobalExceptionMapper` in this project logs all details server-side (where only administrators can see them) and returns only a safe, generic message to the client.


**Q: Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting Logger.info() statements inside every single resource method?**

Ans: Logging is a cross-cutting concern that applies to all endpoints and is not part of business logic. Putting log calls in every resource method goes against the Single Responsibility Principle because each method now has two jobs: handling the request and logging it. It also means that if you want to change the log format by adding a correlation ID or switching to structured JSON logs, you have to change every method in the codebase. A filter applies the behavior once, in the center, and business code can't see it at all. This is the same architectural reason that authentication, CORS headers, and request timing are used as filters in APIs that are live.

