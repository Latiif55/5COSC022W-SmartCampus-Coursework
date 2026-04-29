package smartcampus.westminster.api.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartcampus.westminster.api.SmartCampusApplication;
import smartcampus.westminster.api.store.SmartCampusStore;

class ApiEndpointSmokeTest {
    private static final String BASE = "http://localhost:9998/api/v1";

    private final HttpClient client = HttpClient.newHttpClient();
    private HttpServer server;

    @BeforeEach
    void startServer() {
        SmartCampusStore.getInstance().resetWithSeedData();
        server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create(BASE + "/"),
                new SmartCampusApplication()
        );
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.shutdownNow();
        }
    }

    @Test
    void demoFlowWorksOverHttp() throws Exception {
        HttpResponse<String> discovery = send(get(BASE));
        assertEquals(200, discovery.statusCode());
        assertTrue(discovery.body().contains("/api/v1/rooms"));

        HttpResponse<String> room = send(post(BASE + "/rooms",
                "{\"id\":\"SCI-101\",\"name\":\"Science Lecture Room\",\"capacity\":60}"));
        assertEquals(201, room.statusCode());

        HttpResponse<String> sensor = send(post(BASE + "/sensors",
                "{\"id\":\"CO2-200\",\"type\":\"CO2\",\"status\":\"ACTIVE\",\"currentValue\":415.5,\"roomId\":\"SCI-101\"}"));
        assertEquals(201, sensor.statusCode());

        HttpResponse<String> filtered = send(get(BASE + "/sensors?type=CO2"));
        assertEquals(200, filtered.statusCode());
        assertTrue(filtered.body().contains("CO2-200"));

        HttpResponse<String> reading = send(post(BASE + "/sensors/CO2-200/readings", "{\"value\":422.9}"));
        assertEquals(201, reading.statusCode());

        HttpResponse<String> updatedSensor = send(get(BASE + "/sensors/CO2-200"));
        assertEquals(200, updatedSensor.statusCode());
        assertTrue(updatedSensor.body().contains("422.9"));
    }

    @Test
    void requiredErrorStatusesAreReturnedAsJson() throws Exception {
        HttpResponse<String> roomConflict = send(delete(BASE + "/rooms/LIB-301"));
        assertEquals(409, roomConflict.statusCode());
        assertTrue(roomConflict.body().contains("Conflict"));

        HttpResponse<String> missingLinkedRoom = send(post(BASE + "/sensors",
                "{\"id\":\"TEMP-404\",\"type\":\"Temperature\",\"status\":\"ACTIVE\",\"currentValue\":0,\"roomId\":\"NO-ROOM\"}"));
        assertEquals(422, missingLinkedRoom.statusCode());
        assertTrue(missingLinkedRoom.body().contains("Unprocessable Entity"));

        HttpResponse<String> maintenanceSensor = send(post(BASE + "/sensors/OCC-001/readings", "{\"value\":1}"));
        assertEquals(403, maintenanceSensor.statusCode());
        assertTrue(maintenanceSensor.body().contains("Forbidden"));

        HttpResponse<String> unsupportedMedia = send(HttpRequest.newBuilder()
                .uri(URI.create(BASE + "/rooms"))
                .header("Content-Type", "text/plain")
                .POST(HttpRequest.BodyPublishers.ofString("not-json"))
                .build());
        assertEquals(415, unsupportedMedia.statusCode());
        assertTrue(unsupportedMedia.body().contains("Unsupported Media Type"));
    }

    private HttpRequest get(String uri) {
        return baseRequest(uri).GET().build();
    }

    private HttpRequest post(String uri, String json) {
        return baseRequest(uri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
    }

    private HttpRequest delete(String uri) {
        return baseRequest(uri).DELETE().build();
    }

    private HttpRequest.Builder baseRequest(String uri) {
        return HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .version(HttpClient.Version.HTTP_1_1);
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
