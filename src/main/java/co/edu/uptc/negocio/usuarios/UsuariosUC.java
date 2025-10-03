package co.edu.uptc.negocio.usuarios;

import co.edu.uptc.model.Usuario;
import com.google.gson.Gson;

import java.util.ArrayList;

/**
 * <strong>Descripcion:</strong>
 *
 *
 * </br>
 *
 * @author Daniel Condía Figueredo
 */
public class UsuariosUC {

    private ArrayList<Usuario> usuarios = new ArrayList<Usuario>();

    public boolean crearUsuario(int id, String nombre, String password) {
        Usuario usuario = new Usuario(id, nombre, password);
        usuarios.add(usuario);
        return true;
    }

    public boolean actualizarUsuario(int id, String nombre, String password) {
            for (int i = 0; i < usuarios.size(); i++) {
                if (usuarios.get(i).getId() == id) {
                    usuarios.get(i).setUsername(nombre);
                    usuarios.get(i).setPassword(password);
                    return true;
                }
            }
        return false;
    }

    public boolean eliminarUsuario(int id) {
        for (int i = 0; i < usuarios.size(); i++) {
            if (usuarios.get(i).getId() == id) {
                usuarios.remove(i);
                return true;
            }
        }
        return false;
    }

    public Usuario buscarUsuario(int id) {
            for (int i = 0; i < usuarios.size(); i++) {
                if (usuarios.get(i).getId() == id) {
                    return usuarios.get(i);
                }
            }
        return null;
    }

    public ArrayList<Usuario> listarUsuarios() {
        if (usuarios.isEmpty()) {
            return null;
        }

        return usuarios;
    }
}
