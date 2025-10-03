package co.edu.uptc.cors;

import static spark.Spark.before;
import static spark.Spark.options;

/**
 * <strong>Descripción:
 * Clase encargada de manejar las configuraciones necesarias para el manejo de CORS
 * </strong>
 * </br>
 *
 * @author Daniel Condía Figueredo
 */
public class ConfigCors {
    private static final String ACCESS_CONTROL_REQUEST_HEADERS = "Access-Control-Request-Headers";
    private static final String ACCESS_CONTROL_REQUEST_METHOD = "Access-Control-Request-Method";
    private static final String ACCESS_CONTROL_ALLOW_HEADERS = "Access-Control-Allow-Headers";
    private static final String ACCESS_CONTROL_ALLOW_METHODS = "Access-Control-Allow-Methods";
    private static final String ACCESS_CONTROL_ALLOW_ORIGIN = "Access-Control-Allow-Origin";

    /**
     * Método encargado de configurar el CORS (Cross-Origin Resource Sharing)
     * para que la aplicación pueda ser consumida desde cualquier origen.
     */
    public static void configCors() {
        options("/*", (req, res) -> {
            String accessControlRequestHeaders = req.headers(ACCESS_CONTROL_REQUEST_HEADERS);
            if (accessControlRequestHeaders != null)
                res.header(ACCESS_CONTROL_ALLOW_HEADERS, accessControlRequestHeaders);
            String accessControlRequestMethod = req.headers(ACCESS_CONTROL_REQUEST_METHOD);
            if (accessControlRequestMethod != null)
                res.header(ACCESS_CONTROL_ALLOW_METHODS, accessControlRequestMethod);
            return "OK";
        });
        // Permitir solicitudes desde cualquier origen
        before((req, res) -> res.header(ACCESS_CONTROL_ALLOW_ORIGIN, "*"));
    }
}
