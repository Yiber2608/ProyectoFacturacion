package co.edu.uptc.model;

/**
 * <strong>Descripcion:</strong>
 *
 *
 * </br>
 *
 * @author Daniel Condía Figueredo
 */
public class RespuestaDto<T> {
    public T data;
    public String message;
    public boolean success;

    /**
     * Constructor de la clase `RespuestaDto`.
     *
     * @param data El objeto de datos asociado a la respuesta (puede ser `null` si no aplica).
     * @param message Mensaje descriptivo del resultado de la operación.
     * @param success Indica si la operación fue exitosa (`true`) o fallida (`false`).
     */


    public RespuestaDto(T data, String message, boolean success) {
        this.data = data;
        this.message = message;
        this.success = success;
    }

    @Override
    public String toString() {
        return "RespuestaDto{" +
                "data=" + data +
                ", message='" + message + '\'' +
                ", success=" + success +
                '}';
    }
}
