package co.edu.uptc.controladores;

import co.edu.uptc.model.RespuestaDto;
import co.edu.uptc.model.Taxe;
import co.edu.uptc.model.TaxeResponse;
import co.edu.uptc.negocio.items.TaxeUC;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import static spark.Spark.*;

public class TaxeController {
    private final Gson gson = new Gson(); // Se inicializan objeto de tipo Gson para convertir y viceversa
    private final TaxeUC taxeUC;// Instanciamos la logica de negocio de impuestos

    // constructor de la clase TaxeController
    public TaxeController() {
        this.taxeUC = new TaxeUC(); // Inicializamos la logica de negocio

        //Definimos la ruta Get para obtener todos los impuestos
        get("/impuestos", (request, response) -> {
            response.type("application/json"); // establecemos el tipo de respuesta como JSON

            // Crear una lista para almacenar los resultados
            List<Taxe> impuestosResult = new ArrayList<>();

            // Llamar a la lógica de negocio
            String resultado = taxeUC.searchTaxes(impuestosResult);

            // Verificar el resultado
            if (resultado.equals("Impuestos obtenidos exitosamente.")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(impuestosResult, resultado, true));
            } else {
                response.status(404); // Código HTTP 404: Not Found
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false)); // Retorna un mensaje de error
            }
        });


        //Definimos una ruta GET para obtener un impuesto especifico por medio del ID
        get("/item/impuestos/:id", (request, response) -> {
            response.type("application/json"); // establecemos el tipo de respuesta

            long id; //variable para almacenar el ID

            // Validar que el ID sea un número válido
            try {
                //Intentamos convertir el parametro de la ruta a un numero
                id = Long.parseLong(request.params(":id"));
            } catch (NumberFormatException e) {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, "El ID debe ser un número válido.", false));
            }

            // Crear una lista para almacenar los resultados
            List<TaxeResponse> impuestosResult = new ArrayList<>();

            // Llamar a la lógica de negocio
            String resultado = taxeUC.searchTaxesItemId(id, impuestosResult);

            // Verificar el resultado
            if (resultado.equals("Impuestos obtenidos exitosamente del ID : " + id + " .")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(impuestosResult, resultado, true));
            } else {
                response.status(404); // Código HTTP 404: Not Found
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });
        //Definimos la ruta POST para crear un nuevo impuesto
        post("/impuestos", (request, response) -> {
            response.type("application/json"); //establecemos el tipo de respuesta como JSON

            //Convertimos el cuerpo de la solicitud Json a un objeto taxe
            Taxe impuesto = gson.fromJson(request.body(), Taxe.class);

            // Llamar a la lógica de negocio
            String resultado = taxeUC.createTaxe(impuesto);

            // Manejar la respuesta
            if (resultado.startsWith("Impuesto creado con éxito")) {
                response.status(201); // Código HTTP 201: Created
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, true));
            } else {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });


        //Definimos la ruta DELETE para eliminar un impuesto por ID
        delete("/impuestos/:id", (request, response) -> {
            response.type("application/json"); //establecemos el tipo de repsuesta JSON
            int id; //variable para almacenar el ID

            // Validar que el ID sea un número válido
            try {
                id = Integer.parseInt(request.params(":id"));
            } catch (NumberFormatException e) {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, "El ID debe ser un número válido.", false));
            }

            // Llamar a la lógica de negocio para eliminar el impuesto
            String resultado = taxeUC.deleteTaxeBasic(id);

            // Verificar el resultado de la eliminación
            if (resultado.equals("Impuesto eliminado exitosamente.")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, true));
            } else {
                response.status(404); // Código HTTP 404: Not Found si no se encuentra el impuesto
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });


    }
}
