package smartcampus.westminster.api;

import java.io.IOException;
import java.net.URI;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Logger;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

public class Main {
    public static final String BASE_URI = "http://localhost:8080/api/v1/";
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) throws IOException, InterruptedException {
        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(
                URI.create(BASE_URI),
                new SmartCampusApplication()
        );

        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
        LOGGER.info("Smart Campus API running at " + BASE_URI);
        LOGGER.info("Press Ctrl+C or stop the NetBeans run process to stop the server.");
        new CountDownLatch(1).await();
    }
}
