package co.edu.uptc.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelationDAO {

    /**
     * Asigna un impuesto específico a un ítem en la base de datos creando una relación
     * en la tabla "impuestos_items". Este método inserta los identificadores del ítem
     * y del impuesto en dicha tabla.
     *
     * @param itemId     Identificador único del ítem al que se le asignará el impuesto.
     * @param impuestoId Identificador único del impuesto que será asociado al ítem.
     * @throws SQLException Si ocurre un error durante la ejecución de la consulta SQL.
     */

    public void assignTaxeItem(long itemId, long impuestoId) throws SQLException {
        String agregarRelacionSQL = """
                    INSERT INTO impuestos_items (item_id, impuesto_id)
                    VALUES (?, ?)
                """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(agregarRelacionSQL)) {

            pstmt.setLong(1, itemId);
            pstmt.setLong(2, impuestoId);

            pstmt.executeUpdate();
        }
    }

    //Elimina una relacion  de impuesto he item
    public boolean deleteRelationTaxeItemId(long itemId, long impuestoId) throws SQLException {
        String eliminarRelacionSQL = """
                DELETE FROM impuestos_items
                WHERE item_id = ? AND impuesto_id = ?;
            """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(eliminarRelacionSQL)) {

            pstmt.setLong(1, itemId);
            pstmt.setLong(2, impuestoId);

            int rowsAffected = pstmt.executeUpdate();

            return rowsAffected > 0; // Devuelve true si la relación fue eliminada, false si no había relación
        } catch (SQLException e) {
            // Lanza una excepción personalizada o maneja el error adecuadamente
            System.out.println("Error al eliminar la relacion");
            throw new SQLException("Error al eliminar la relación entre el item y el impuesto: " + e.getMessage(), e);
        }
    }

    /**
     * Elimina las relaciones de impuestos asociadas a un ítem en la base de datos.
     *
     * Este método elimina las entradas en la tabla `impuestos_items` que vinculan un ítem con sus impuestos
     * a partir del ID del ítem proporcionado. La relación entre el ítem y los impuestos es eliminada sin afectar
     * a los registros de los impuestos o del ítem en sí mismo.
     *
     * @param itemId El ID del ítem cuya relación con los impuestos debe ser eliminada.
     */
    public void deleteRelationTaxesItem(long itemId) throws SQLException {
        String consultaSQL = "DELETE FROM impuestos_items WHERE item_id = ?";

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setLong(1, itemId);
            pstmt.executeUpdate();
        }
    }

    public List<Long> selectTaxesIdByItemId(long itemId) throws SQLException {
        String consultaSQL = """
        SELECT impuesto_id
        FROM impuestos_items
        WHERE item_id = ?
    """;

        List<Long> taxesId = new ArrayList<>();
        try (Connection conexion = DatabaseConfig.getConnection();
        PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {
            pstmt.setLong(1, itemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    taxesId.add(rs.getLong(1));
                }
            }
        }
        return taxesId;
    }

}
