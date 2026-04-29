package smartcampus.westminster.api.resource;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class DiscoveryResource {
    @GET
    public Map<String, Object> discover() {
        Map<String, String> links = new LinkedHashMap<>();
        links.put("rooms", "/api/v1/rooms");
        links.put("sensors", "/api/v1/sensors");
        links.put("sensorReadings", "/api/v1/sensors/{sensorId}/readings");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("name", "Smart Campus Sensor and Room Management API");
        response.put("version", "1.0.0");
        response.put("contact", "facilities-api@westminster.ac.uk");
        response.put("resources", links);
        return response;
    }
}
