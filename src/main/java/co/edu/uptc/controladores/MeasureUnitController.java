package co.edu.uptc.controladores;

import co.edu.uptc.model.MeasureUnit;
import co.edu.uptc.model.RespuestaDto;
import co.edu.uptc.negocio.items.MeasureUnitUC;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import static spark.Spark.get;
import static spark.Spark.post;

public class MeasureUnitController {
    private final Gson gson = new Gson();
    private final MeasureUnitUC measureUnitUC;

    public MeasureUnitController() {
        this.measureUnitUC = new MeasureUnitUC();


        get("/medidas", (request, response) -> {
            response.type("application/json");


            // Crear una lista para almacenar los resultados
            List<MeasureUnit> medidasResult = new ArrayList<>();

            // Llamar a la lógica de negocio
            String resultado = measureUnitUC.searchMeasureUnit(medidasResult);

            // Verificar el resultado
            if (resultado.equals("Medidas obtenidas exitosamente.")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(medidasResult, resultado, true));
            } else {
                response.status(404); // Código HTTP 404: Not Found
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });

        post("/medidas", (request, response) -> {
            response.type("application/json");

            MeasureUnit medida = gson.fromJson(request.body(), MeasureUnit.class);

            // Llamar a la lógica de negocio
            String resultado = measureUnitUC.createMeasureUnit(medida);

            // Manejar la respuesta
            if (resultado.startsWith("Unidad de medida creada con éxito")) {
                response.status(201); // Código HTTP 201: Created
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, true));
            } else {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });


    }
}
