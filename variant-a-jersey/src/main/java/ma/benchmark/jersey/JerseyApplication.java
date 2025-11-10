package ma.benchmark.jersey;

import ma.benchmark.jersey.config.PersistenceConfig;
import ma.benchmark.jersey.exception.RestExceptionMapper;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.jsonb.JsonBindingFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.server.ServerProperties;
import org.glassfish.jersey.server.validation.ValidationFeature;

import java.io.IOException;
import java.net.URI;

public class JerseyApplication {
    public static final String BASE_URI = "http://0.0.0.0:8080/api/";

    public static HttpServer startServer() {
        final ResourceConfig rc = new ResourceConfig()
            .packages("ma.benchmark.jersey.resource")
            .register(RestExceptionMapper.class)
            .register(JsonBindingFeature.class)
            .register(ValidationFeature.class)
            .property(ServerProperties.BV_SEND_ERROR_IN_RESPONSE, true);

        // Fail fast if database configuration is invalid
        PersistenceConfig.getInstance().validateConnection();

        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void main(String[] args) throws IOException {
        final HttpServer server = startServer();
        System.out.println("Jersey server started at " + BASE_URI);
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));
        final java.util.concurrent.CountDownLatch keepAlive = new java.util.concurrent.CountDownLatch(1);
        try {
            keepAlive.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            server.shutdownNow();
        }
    }
}
