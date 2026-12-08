package ec.edu.monster.configuracion;

import ec.edu.monster.BuildConfig;

/**
 * URL ajustable del servidor REST en Android.
 */
public final class ConfiguracionRest {

    private static String url = normalizar(BuildConfig.EUREKABANK_URL);

    private ConfiguracionRest() {
    }

    /**
     * Nombre uniforme usado por todos los clientes REST.
     */
    public static String baseUrl() {
        return url;
    }

    /**
     * Conserva compatibilidad con la pantalla de configuración existente.
     */
    public static String urlBase() {
        return baseUrl();
    }

    public static void establecerUrl(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException("La URL no puede estar vacía.");
        }
        url = normalizar(valor);
    }

    private static String normalizar(String valor) {
        try {
            java.net.URI uri = new java.net.URI(valor.trim());
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null)
                throw new IllegalArgumentException();
            String result = valor.trim().replaceAll("/+$", "");
            if (result.endsWith("/api")) return result;
            if (result.endsWith("/EUREKABANK-RESTFUL")) return result + "/api";
            if (uri.getPath().isEmpty() || "/".equals(uri.getPath())) return result + "/EUREKABANK-RESTFUL/api";
            throw new IllegalArgumentException();
        } catch (Exception e) { throw new IllegalArgumentException("Usa http(s)://servidor:puerto/EUREKABANK-RESTFUL/api"); }
    }
}
