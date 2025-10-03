package co.edu.uptc.facturas;


import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AppTest {

    /**
     * Configuración y prueba de integración para el endpoint GET /items.
     *
     * Configuración previa:
     * - Se establece el puerto (8080) y la URL base (`http://localhost`) para las solicitudes HTTP.
     * - Esto asegura que las pruebas se dirijan al servidor correcto.
     *
     * Prueba: `testGetAllItemsConnection`
     * - Objetivo: Verificar que el endpoint GET /items está activo y responde correctamente.
     *
     * Pasos:
     * 1. Realiza una solicitud GET al endpoint `/items`.
     * 2. Registra toda la respuesta en los logs para facilitar la depuración.
     * 3. Verifica que el código de estado de la respuesta sea 200 (OK).
     *
     * Resultado esperado:
     * - Si el servidor está activo y el endpoint `/items` funciona correctamente:
     *   - Se recibe una respuesta con código de estado 200 (OK).
     * - Si el servidor no está activo o el endpoint falla:
     *   - La prueba fallará, indicando problemas en el servicio.
     * */


    // Configuración previa a cada prueba
    @BeforeEach
    public void setup() {
        RestAssured.port = 8045;             // Establecer el puerto donde se está ejecutando el servidor
        RestAssured.baseURI = "http://localhost"; // URL base del servidor
    }


    // Prueba para verificar que el endpoint GET /items responde correctamente
    @Test
    public void testGetAllItemsConnection() {
        // Realizar la solicitud GET para verificar conexión y respuesta
        RestAssured.given()
                .when()
                .get("/items")                      // Llamar al endpoint GET /items
                .then()
                .log().all()                        // Mostrar la respuesta completa para depuración
                .statusCode(200);                   // Verificar que el código de estado sea 200 (OK)
    }


    /**
     * Prueba de integración para el endpoint POST /items.
     *
     * Objetivo:
     * - Verificar que el endpoint POST /items acepta solicitudes con datos válidos
     *   y responde con un código de estado 201 (Creado).
     *
     * Descripción de la prueba:
     * - Se define un cuerpo de solicitud JSON que representa un item válido con atributos
     *   como código, tipo, nombre, descripción, precio unitario, impuestos totales, precio de venta y estado.
     * - La solicitud se envía al endpoint `/items` utilizando el método POST.
     * - La respuesta completa se registra en los logs para facilitar la depuración.
     * - Se verifica que el código de estado de la respuesta sea 201, indicando que
     *   el item fue creado correctamente.
     *
     * Pasos:
     * 1. Configurar el cuerpo de la solicitud en formato JSON.
     * 2. Enviar la solicitud POST al endpoint `/items` con el cuerpo configurado.
     * 3. Registrar la respuesta completa en los logs para depuración.
     * 4. Verificar que el código de estado sea 201 (Creado).
     *
     * Resultado esperado:
     * - Si el endpoint POST /items funciona correctamente:
     *   - La solicitud se procesa y el servidor devuelve un código de estado 201.
     * - Si hay problemas con la lógica de negocio o el servidor:
     *   - La prueba fallará, indicando problemas en la creación de items.
     */


    @Test
    public void testPostItemsConnection() {
        // Cuerpo de la solicitud en formato JSON
        String jsonRequestBody = "{\n" +
                "  \"code\": \"P011\",\n" +
                "  \"typeItem\": \"producto\",\n" +
                "  \"name\": \"Speed Max\",\n" +
                "  \"description\": \"Bebida gaseosa Coca-Cola de 350 ml\",\n" +
                "  \"unitPrice\": 3000.0,\n" +
                "  \"totalTaxes\": 390.0,\n" +
                "  \"salesPrice\": 3390.0,\n" +
                "  \"status\": true\n" +
                "}";

        // Realizar la solicitud POST para verificar conexión y respuesta
        RestAssured.given()
                .header("Content-Type", "application/json") // Configurar tipo de contenido
                .body(jsonRequestBody)                     // Cuerpo de la solicitud
                .when()
                .post("/items")                             // Llamar al endpoint POST /items
                .then()
                .log().all()                                // Mostrar la respuesta completa para depuración
                .statusCode(201);                           // Verificar que el código de estado sea 201 (Creado)
    }



    /**
     * Prueba de integración para el endpoint DELETE /items/:id.
     *
     * Objetivo:
     * - Verificar que el endpoint DELETE /items/:id acepta solicitudes con un ID válido
     *   y responde con un código de estado 200 (OK) al eliminar un item existente.
     *
     * Descripción de la prueba:
     * - Se define un ID de item válido que debe ser eliminado del sistema.
     * - La solicitud se envía al endpoint `/items/{id}` utilizando el método DELETE.
     * - La respuesta completa se registra en los logs para facilitar la depuración.
     * - Se verifica que el código de estado de la respuesta sea 200, indicando que
     *   el item fue eliminado exitosamente.
     *
     * Pasos:
     * 1. Configurar el ID del item que se desea eliminar.
     * 2. Enviar la solicitud DELETE al endpoint `/items/{id}`.
     * 3. Registrar la respuesta completa en los logs para depuración.
     * 4. Verificar que el código de estado sea 200 (OK).
     *
     * Resultado esperado:
     * - Si el endpoint DELETE /items/:id funciona correctamente:
     *   - La solicitud se procesa y el servidor devuelve un código de estado 200.
     * - Si el ID no existe o hay problemas con el servidor:
     *   - La prueba fallará, indicando problemas en la eliminación de items.
     */


    @Test
    public void testDeleteItemConnection() {
        // ID del item a eliminar
        long itemId = 2;

        // Realizar la solicitud DELETE para verificar conexión y respuesta
        RestAssured.given()
                .when()
                .delete("/items/" + itemId)                // Llamar al endpoint DELETE /items/:id
                .then()
                .log().all()                               // Mostrar la respuesta completa para depuración
                .statusCode(200);                          // Verificar que el código de estado sea 200 (OK)
    }
}
