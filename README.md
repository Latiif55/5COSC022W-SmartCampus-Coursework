# Smart Campus Sensor and Room Management API

This is my 5COSC022W Client-Server Architectures coursework project.

The API is built with Java, Maven, Jersey JAX-RS and an embedded Grizzly server. It uses JSON and stores data in memory using Java collections. It does not use Spring Boot and does not use a database.

## API Overview

Base URL:

```text
http://localhost:8080/api/v1
Main resources:

Resource	Endpoint
Discovery	GET /api/v1
Rooms	GET /api/v1/rooms, POST /api/v1/rooms, GET /api/v1/rooms/{roomId}, DELETE /api/v1/rooms/{roomId}
Sensors	GET /api/v1/sensors, GET /api/v1/sensors?type=CO2, POST /api/v1/sensors, GET /api/v1/sensors/{sensorId}
Readings	GET /api/v1/sensors/{sensorId}/readings, POST /api/v1/sensors/{sensorId}/readings
Rooms, sensors and readings are stored in memory using ConcurrentHashMap and ArrayList.

Build and Run
To build and test the project:

mvn clean test
To start the server:

mvn exec:java
I used NetBeans for development. In NetBeans I start the server by running the Maven goal:

exec:java
The server runs at:

http://localhost:8080/api/v1
Sample Curl Commands
1. Discovery endpoint
curl http://localhost:8080/api/v1
2. List all rooms
curl http://localhost:8080/api/v1/rooms
3. Create a room
curl -i -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"SCI-101\",\"name\":\"Science Lecture Room\",\"capacity\":60}"
4. Create a sensor linked to an existing room
curl -i -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"CO2-200\",\"type\":\"CO2\",\"status\":\"ACTIVE\",\"currentValue\":415.5,\"roomId\":\"SCI-101\"}"
5. Filter sensors by type
curl "http://localhost:8080/api/v1/sensors?type=CO2"
6. Add a sensor reading
curl -i -X POST http://localhost:8080/api/v1/sensors/CO2-001/readings \
  -H "Content-Type: application/json" \
  -d "{\"value\":422.9}"
7. Trigger 409 Conflict
curl -i -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
8. Trigger 422 Unprocessable Entity
curl -i -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"TEMP-404\",\"type\":\"Temperature\",\"status\":\"ACTIVE\",\"currentValue\":0,\"roomId\":\"NO-ROOM\"}"
9. Trigger 403 Forbidden
curl -i -X POST http://localhost:8080/api/v1/sensors/OCC-001/readings \
  -H "Content-Type: application/json" \
  -d "{\"value\":1}"
Report Answers
Part 1.1 - JAX-RS resource lifecycle and shared data
By default, JAX-RS resource classes use a per-request lifecycle. This means the runtime normally creates a new resource class instance for each incoming request. Because of this, I should not store the main API data inside normal resource instance fields.
In this project, shared data is kept in a separate singleton store. The main data maps use ConcurrentHashMap. I also synchronise operations that update more than one structure, such as creating a sensor and adding the sensor ID to a room. This helps keep the in-memory data consistent when multiple requests are made.

Part 1.2 - Hypermedia and HATEOAS
Hypermedia means that API responses can include links to related resources. The discovery endpoint returns links such as /api/v1/rooms and /api/v1/sensors.
This is useful because clients can start from the API root and find the main available resources. It reduces the need to hard-code every path in the client and makes the API easier to navigate.

Part 2.1 - Returning room IDs versus full room objects
Returning only room IDs uses less bandwidth and can be useful when the client only needs references. However, the client may then need extra requests to load the full room details.
Returning full room objects gives the client the room name, capacity and sensor IDs in one response. In this coursework I return full room objects because it makes the API easier to inspect and test.

Part 2.2 - DELETE idempotency
The DELETE operation is idempotent in terms of final state. If an empty room is deleted successfully, the room is gone. If the same DELETE request is sent again, the API may return 404 Not Found, but the final state is still the same because the room is still absent.
If a room has sensors assigned, the API returns 409 Conflict and does not delete it. Sending the same request again gives the same result and does not create extra side effects.

Part 3.1 - @Consumes(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON) tells JAX-RS that the POST method expects JSON. If a client sends another content type, such as text/plain or application/xml, the request does not match the expected representation.
The server should return 415 Unsupported Media Type. This shows that the endpoint exists, but the submitted format is not supported.

Part 3.2 - Query parameters versus path parameters for filtering
I used @QueryParam for filtering sensors, for example /api/v1/sensors?type=CO2. This is suitable because the main resource is still the sensors collection and the query parameter narrows the result.
A path such as /api/v1/sensors/type/CO2 is less flexible. Query parameters are better for optional filtering, searching, sorting and pagination.

Part 4.1 - Sub-resource locator pattern
The sub-resource locator lets SensorResource pass reading requests to a separate SensorReadingResource. This matches the API design because readings belong to a specific sensor.
This keeps the code easier to manage. Instead of putting every nested route inside one large resource class, the reading logic is handled in its own class.

Part 5.2 - Why 422 is more accurate than 404
404 Not Found usually means the requested URL does not exist. In the missing roomId case, the URL /api/v1/sensors exists and the JSON is valid.
The problem is that the JSON refers to a room that does not exist. 422 Unprocessable Entity is more accurate because the server understands the request but cannot process it because the data is invalid.

Part 5.4 - Security risks of exposing Java stack traces
Java stack traces can reveal internal details about the application, such as package names, class names, method names, file paths and library information.
An attacker could use this information to understand the system and look for weaknesses. For this reason, the API returns controlled JSON error responses instead of raw stack traces or default server error pages.

Part 5.5 - Why filters are better for logging
Logging is a cross-cutting concern because it applies to all endpoints. A JAX-RS filter allows request and response logging to be handled in one place.
This avoids repeating Logger.info() inside every resource method. It also keeps the resource classes focused on the API behaviour.

