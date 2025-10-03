package co.edu.uptc.controladores;

import co.edu.uptc.model.RespuestaDto;
import co.edu.uptc.model.Usuario;
import co.edu.uptc.negocio.facturas.FacturasUC;
import co.edu.uptc.negocio.usuarios.UsuariosUC;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;

import static spark.Spark.*;

/**
 * <strong>Descripción:
 * Controlador encargado de manejar las peticiones relacionadas con el usuario.
 * Distribuye la lógica de la aplicación
 * </strong>
 * </br>
 *
 * @author Daniel Condía Figueredo
 */
public class ControladorUsuario {

    private static final Logger log = LoggerFactory.getLogger(ControladorUsuario.class);
    private final Gson gson = new Gson();
    private FacturasUC facturasUC;
    private static UsuariosUC usuariosUC;

    /**
     * Constructor encargado de manejar peticiones REST
     */
    public ControladorUsuario() {
        usuariosUC = new UsuariosUC();

        post("/crearUsuario", (request, response) -> {
            response.type("application/json");
            int id;
            String nombre;
            String contrasena;
            try {
                JsonObject jsonObject = gson.fromJson(request.body(), JsonObject.class);
                id = jsonObject.get("id").getAsInt();
                nombre = jsonObject.get("nombre").getAsString();
                contrasena = jsonObject.get("contrasena").getAsString();
            } catch (Exception e) {
                response.status(400);
                return gson.toJsonTree(new RespuestaDto<>(null, "Datos requeridos incompletos", false));
            }

            if (nombre.isEmpty() || contrasena.isEmpty()) {
                response.status(400);
                return gson.toJsonTree(new RespuestaDto<>(null, "Datos requeridos incompletos", false));
            }

            if (usuariosUC.crearUsuario(id, nombre, contrasena)) {
                response.status(201);
                return gson.toJsonTree(new RespuestaDto<Usuario>(null, "Usuario creado", true));
            } else {
                response.status(422);
                return gson.toJsonTree(new RespuestaDto<>(null, "Error al crear el usuario", false));
            }
        });

        put("/actualizarUsuario", (request, response) -> {
            response.type("application/json");
            int id;
            String nombre;
            String contrasena;
            try{
                JsonObject jsonObject = gson.fromJson(request.body(), JsonObject.class);
                id = jsonObject.get("id").getAsInt();
                nombre = jsonObject.get("nombre").getAsString();
                contrasena = jsonObject.get("contrasena").getAsString();
            }catch (Exception e){
                response.status(400);
                return gson.toJsonTree(new RespuestaDto<>(null, "Datos requeridos incompletos", false));
            }

            if (nombre.isEmpty() || contrasena.isEmpty()) {
                response.status(400);
                return gson.toJsonTree(new RespuestaDto<>(null, "Datos requeridos incompletos", false));
            }

            if (usuariosUC.actualizarUsuario(id, nombre, contrasena)) {
                response.status(200);
                return gson.toJsonTree(new RespuestaDto<Usuario>(null, "Usuario actualizado", true));
            } else {
                response.status(422);
                return gson.toJsonTree(new RespuestaDto<>(null, "Usuario a actualizar no encontrado", false));
            }
        });

        delete("/eliminarUsuario", (request, response) -> {
            response.type("application/json");
            int id;
            try{
                JsonObject jsonObject = gson.fromJson(request.body(), JsonObject.class);
                id = jsonObject.get("id").getAsInt();
            }catch (Exception e){
                response.status(400);
                return gson.toJsonTree(new RespuestaDto<>(null, "Id requerido", false));
            }

            if (usuariosUC.eliminarUsuario(id)) {
                response.status(200);
                return gson.toJsonTree(new RespuestaDto<>(null, "Usuario eliminado", true));
            } else {
                response.status(422);
                return gson.toJsonTree(new RespuestaDto<>(null, "Usuario a eliminar no encontrado", false));
            }
        });

        get("/buscarUsuario", (request, response) -> {
            response.type("application/json");
            String idquery = request.queryParams("id");
            int id;

            if (idquery == null) {
                response.status(400);
                return gson.toJsonTree(new RespuestaDto<>(null, "El id es requerido", true));
            }else{
                id = Integer.parseInt(idquery);
            }

            Usuario usuario = usuariosUC.buscarUsuario(id);

            if (usuario != null) {
                response.status(200);
                return gson.toJsonTree(new RespuestaDto<Usuario>(usuario, "Usuario encontrado", true));
            } else {
                response.status(422);
                return gson.toJsonTree(new RespuestaDto<>(null, "Usuario no encontrado", false));
            }
        });

        get("/listarUsuarios", (request, response) -> {
            response.type("application/json");
            response.status(200);
            ArrayList<Usuario> arrayList = usuariosUC.listarUsuarios();

            if (arrayList == null) {
                return gson.toJsonTree(new RespuestaDto<>(null, "No hay usuarios registrados", false));
            }

            return gson.toJsonTree(new RespuestaDto<ArrayList<Usuario>>(arrayList, "Usuarios encontrados", true));
        });
    }
}
