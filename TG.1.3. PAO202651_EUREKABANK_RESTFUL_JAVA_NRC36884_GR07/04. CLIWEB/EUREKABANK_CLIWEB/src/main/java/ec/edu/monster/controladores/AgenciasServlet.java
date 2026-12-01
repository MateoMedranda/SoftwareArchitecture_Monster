package ec.edu.monster.controladores;

import ec.edu.monster.configuracion.ConfiguracionRest;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonReader;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Catálogo público: el navegador nunca recibe la URL interna ni credenciales. */
@WebServlet(urlPatterns = {"/agencias", "/agencias/datos"})
public class AgenciasServlet extends HttpServlet {
    private static final Logger LOG = Logger.getLogger(AgenciasServlet.class.getName());
    private static final int MAX_BYTES = 2 * 1024 * 1024;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("X-Content-Type-Options", "nosniff");
        if (!"/agencias/datos".equals(request.getServletPath())) {
            request.getRequestDispatcher("/WEB-INF/agencias.jsp").forward(request, response);
            return;
        }
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "no-store");
        try {
            HttpURLConnection connection = (HttpURLConnection) new URL(ConfiguracionRest.baseUrl() + "/agencias").openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(12000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Accept", "application/json");
            try {
                if (connection.getResponseCode() != HttpServletResponse.SC_OK) {
                    throw new IOException("Respuesta de catálogo " + connection.getResponseCode());
                }
                try (InputStream stream = connection.getInputStream()) {
                    byte[] bytes = stream.readNBytes(MAX_BYTES + 1);
                    if (bytes.length > MAX_BYTES) {
                        throw new IOException("Catálogo excede el tamaño permitido");
                    }
                    try (JsonReader reader = Json.createReader(new StringReader(new String(bytes, StandardCharsets.UTF_8)))) {
                        JsonArray agencias = reader.readArray();
                        response.getWriter().write(agencias.toString());
                    }
                }
            } finally {
                connection.disconnect();
            }
        } catch (IOException | RuntimeException ex) {
            LOG.log(Level.WARNING, "No se pudo consultar el catálogo de agencias", ex);
            error(response);
        }
    }

    private void error(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
        response.getWriter().write("{\"mensaje\":\"No se pudieron cargar las agencias. Intenta nuevamente.\"}");
    }
}
