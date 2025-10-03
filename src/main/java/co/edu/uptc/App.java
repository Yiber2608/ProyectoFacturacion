package co.edu.uptc;


import co.edu.uptc.controladores.ItemController;
import co.edu.uptc.controladores.MeasureUnitController;
import co.edu.uptc.controladores.TaxeController;
import co.edu.uptc.cors.ConfigCors;
import co.edu.uptc.controladores.ControladorUsuario;

import static spark.Spark.get;
import static spark.Spark.port;

/**
 * Aplicación Principal
 */
public class App {

    public void init() {
        // Configuración de CORS
        ConfigCors.configCors();
        new ControladorUsuario();
        new ItemController();
        new TaxeController();
        new MeasureUnitController();
    }

    public static void main(String[] args) {
        port(8045); // Se establece número de puerto para el servidor
        App app = new App();
        app.init();
    }

}
