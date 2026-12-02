package ec.edu.monster.servicios;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClienteRestEurekaTest {
    @Test void conservaBearerYExplicaUn404HtmlDelServidor() throws Exception {
        String previous = System.getProperty("EUREKABANK_URL");
        AtomicReference<String> authorization = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/EUREKABANK-RESTFUL/api/cuentas", exchange -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] html = "<html>Not Found</html>".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/html");
            exchange.sendResponseHeaders(404, html.length);
            try (var output = exchange.getResponseBody()) { output.write(html); }
        });
        server.start();
        try {
            System.setProperty("EUREKABANK_URL", "http://127.0.0.1:" + server.getAddress().getPort() + "/EUREKABANK-RESTFUL");
            IllegalStateException error = assertThrows(IllegalStateException.class,
                    () -> new ClienteRestEureka().cuentas("token-prueba"));
            assertTrue(error.getMessage().contains("HTTP 404"));
            assertTrue(error.getMessage().contains("EUREKABANK_URL"));
            assertEquals("Bearer token-prueba", authorization.get());
        } finally {
            server.stop(0);
            if (previous == null) System.clearProperty("EUREKABANK_URL");
            else System.setProperty("EUREKABANK_URL", previous);
        }
    }
}
