package co.edu.uptc.controladores;

import co.edu.uptc.model.ItemBasic;
import co.edu.uptc.model.ItemRequest;
import co.edu.uptc.model.ItemResponse;
import co.edu.uptc.model.RespuestaDto;
import co.edu.uptc.negocio.items.ItemUC;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import static spark.Spark.*;

public class ItemController {

    private final Gson gson = new Gson();
    private ItemUC itemUC;


    public ItemController() {
        this.itemUC = new ItemUC();

        /**
         * Endpoint para obtener una lista de ítems básicos.
         *
         * Ruta: /items
         * Método: GET
         *
         * Funcionamiento:
         * - Llama al método `searchBasicItems` de la capa de negocio para obtener los ítems básicos.
         * - Si se obtienen ítems:
         *   - Devuelve código HTTP 200 (OK) y un objeto `RespuestaDto` con la lista de ítems, mensaje de éxito y `success: true`.
         * - Si no se encuentran ítems:
         *   - Devuelve código HTTP 404 (Not Found) y un objeto `RespuestaDto` con `data: null`, mensaje descriptivo y `success: false`.
         *
         * Ejemplo respuesta exitosa (200):
         * {
         *   "data": [...],
         *   "message": "Items obtenidos exitosamente.",
         *   "success": true
         * }
         *
         * Ejemplo respuesta fallida (404):
         * {
         *   "data": null,
         *   "message": "No se encontraron ítems básicos.",
         *   "success": false
         * }
         */



        get("/items", (request, response) -> {
            response.type("application/json");

            // Crear una lista para almacenar los resultados
            List<ItemRequest> itemsResult = new ArrayList<>();

            // Llamar a la lógica de negocio
            String resultado = itemUC.searchBasicItems(itemsResult);

            // Verificar el resultado
            if (resultado.equals("Items obtenidos exitosamente.")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(itemsResult, resultado, true));
            } else {
                response.status(404); // Código HTTP 404: Not Found
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });


        get("/items/:id", (request, response) -> {
            response.type("application/json");

            long id;

            // Validar que el ID sea un número válido
            try {
                id = Long.parseLong(request.params(":id"));
            } catch (NumberFormatException e) {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, "El ID debe ser un número válido.", false));
            }

            // Crear un objeto ItemRequest para llenarlo en la lógica de negocio
            ItemResponse itemResponse = new ItemResponse();

            // Llamar a la lógica de negocio
            String resultado = itemUC.searchCompleteItemById(id, itemResponse);

            // Verificar el resultado
            if (resultado.equals("ItemRequest encontrado exitosamente.")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(itemResponse, resultado, true));
            } else {
                response.status(404); // Código HTTP 404: Not Found
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });

        /**
         * Método para crear un nuevo item en el sistema con todas las validaciones necesarias y guardar la información en la base de datos.
         *
         * Este método realiza las siguientes acciones:
         *
         * 1. **Validación de datos de entrada**:
         *    - Verifica que el código, el nombre y el tipo del item no sean nulos ni vacíos.
         *    - En caso de que el tipo del item sea "combo", valida que la lista de items que conforman el combo tenga al menos dos elementos.
         *
         * 2. **Validación de duplicados en la base de datos**:
         *    - Comprueba que no exista otro item con el mismo código en la base de datos.
         *    - Comprueba que no exista otro item con el mismo nombre en la base de datos.
         *
         * 3. **Guardado del item**:
         *    - Guarda el nuevo item en la base de datos utilizando el DAO correspondiente y obtiene el ID asignado.
         *
         * 4. **Asignación de impuestos**:
         *    - Si el item incluye impuestos, guarda cada impuesto relacionado con el item y establece las relaciones necesarias.
         *
         * 5. **Relaciones específicas para combos**:
         *    - Si el tipo de item es "combo", asigna los items relacionados al combo en la base de datos.
         *
         * 6. **Gestión de excepciones**:
         *    - Captura errores de base de datos (SQLException) y errores generales (Exception).
         *    - Proporciona mensajes descriptivos en caso de errores, para facilitar la depuración y la retroalimentación al usuario.
         *
         * @param item Objeto `ItemRequest` que contiene los datos del item que se desea crear.
         * @return Una cadena de texto que indica el resultado de la operación. Puede ser un mensaje de éxito o un mensaje de error detallado.
         */


        post("/items", (request, response) -> {
            response.type("application/json");

            // Leer el cuerpo de la solicitud y convertirlo en un objeto ItemRequest
            ItemRequest item;
            try {
                item = gson.fromJson(request.body(), ItemRequest.class);
            } catch (Exception e) {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, "Formato de datos inválido", false));
            }

            // Llamar a la lógica de negocio para crear el item
            String resultado = itemUC.createCompleteItem(item);

            // Verificar el resultado y establecer el código de respuesta HTTP
            if (resultado.startsWith("ItemRequest creado con éxito")) {
                response.status(201); // Código HTTP 201: Created
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, true));
            } else {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });

        put("/items/:id", (request, response) -> {
            response.type("application/json");

            // Leer el cuerpo de la solicitud y convertirlo en un objeto ItemRequest
            ItemRequest item;
            try {
                item = gson.fromJson(request.body(), ItemRequest.class);
                item.setId(Long.parseLong(request.params(":id"))); // Asegurar que el ID se toma de la URL
            } catch (Exception e) {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, "Formato de datos inválido.", false));
            }

            // Llamar a la lógica de negocio
            String resultado = itemUC.updateItemComplete(item);

            // Verificar el resultado
            if (resultado.equals("ItemRequest actualizado exitosamente.")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, true));
            } else {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });

        /**
         * Endpoint para eliminar un ítem por su ID.
         *
         * Ruta: /items/:id
         * Método: DELETE
         *
         * Funcionamiento:
         * - Extrae el parámetro `id` de la URL.
         * - Valida que el `id` sea un número válido:
         *   - Si no lo es:
         *     - Devuelve código HTTP 400 (Bad Request) con mensaje de error y `success: false`.
         * - Llama al método `deleteItemComplete` de la capa de negocio para eliminar el ítem.
         * - Verifica el resultado:
         *   - Si el ítem se elimina exitosamente:
         *     - Devuelve código HTTP 200 (OK) con mensaje de éxito y `success: true`.
         *   - Si ocurre algún error en el proceso:
         *     - Devuelve código HTTP 400 (Bad Request) con el mensaje de error y `success: false`.
         *
         * Ejemplo respuesta exitosa (200):
         * {
         *   "data": null,
         *   "message": "ItemRequest eliminado exitosamente.",
         *   "success": true
         * }
         *
         * Ejemplo respuesta fallida (400):
         * {
         *   "data": null,
         *   "message": "El ID debe ser un número válido.",
         *   "success": false
         * }
         */

        delete("/items/:id", (request, response) -> {
            response.type("application/json");
            long id;

            // Validar que el ID sea un número válido
            try {
                id = Long.parseLong(request.params(":id"));
            } catch (NumberFormatException e) {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, "El ID debe ser un número válido.", false));
            }

            // Llamar a la lógica de negocio
            String resultado = itemUC.deleteItemComplete(id);

            // Verificar el resultado
            if (resultado.equals("ItemRequest eliminado exitosamente.")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, true));
            } else {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });


        get("/item/combos/:id", (request, response) -> {
            response.type("application/json");

            long id;

            // Validar que el ID sea un número válido
            try {
                id = Long.parseLong(request.params(":id"));
            } catch (NumberFormatException e) {
                response.status(400); // Código HTTP 400: Bad Request
                return gson.toJsonTree(new RespuestaDto<>(null, "El ID debe ser un número válido.", false));
            }

            // Crear una lista para almacenar los resultados
            List<ItemBasic> combosResult = new ArrayList<>();

            // Llamar a la lógica de negocio
            String resultado = itemUC.searchItemsbyComboId(id, combosResult);

            // Verificar el resultado
            if (resultado.equals("Combos obtenidos exitosamente del ID : " + id + " .")) {
                response.status(200); // Código HTTP 200: OK
                return gson.toJsonTree(new RespuestaDto<>(combosResult, resultado, true));
            } else {
                response.status(404); // Código HTTP 404: Not Found
                return gson.toJsonTree(new RespuestaDto<>(null, resultado, false));
            }
        });


    }
}
