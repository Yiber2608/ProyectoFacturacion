package co.edu.uptc.dao;

import co.edu.uptc.model.Taxe;
import co.edu.uptc.model.TaxeRequest;
import co.edu.uptc.model.TaxeResponse;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaxeDAO {

    //guarda impuestos basicos
    public long saveTaxeBasic(Taxe impuesto) throws SQLException {
        String consultaSQL = """
                    INSERT INTO impuestos_basicos (nombre, tipo) 
                    VALUES (?, ?)
                """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, impuesto.getName());
            pstmt.setString(2, impuesto.getTypeTaxe());


            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getLong(1); // Retornar el ID generado
                    }
                }
            }
            throw new SQLException("Error al guardar el impuesto, no se generó un ID.");
        }
    }

    /**
     * Guarda un registro en la tabla "impuestos_completos" de la base de datos
     * asociando los detalles del impuesto con un identificador específico (idTaxe).
     * Retorna el identificador único (ID) del registro recién insertado.
     *
     * @param taxeRequest Objeto que contiene los detalles del impuesto a guardar.
     *                    Incluye porcentaje, valor nominal y unidad de medida.
     * @param idTaxe      Identificador del impuesto principal al cual se asociará este registro.
     * @return El ID autogenerado del registro recién insertado en la tabla "impuestos_completos".
     * @throws SQLException Si ocurre un problema durante la ejecución de la consulta SQL
     *                      o no se genera un ID tras la inserción.
     */

    // guarda la el impuesto completo
    public long saveTaxeRequest(TaxeRequest taxeRequest, int idTaxe) throws SQLException {
        String consultaSQL = """
                    INSERT INTO impuestos_completos (impuesto_id, valor_porcentual, valor_nominal, unidad_medida_id) 
                    VALUES (?, ? , ?, ?)
                """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, idTaxe);
            pstmt.setDouble(2, taxeRequest.getRatePercentage());
            pstmt.setDouble(3, taxeRequest.getRateNominal());
            pstmt.setInt(4, taxeRequest.getIdMesureUnit());


            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getLong(1); // Retornar el ID generado
                    }
                }
            }
            throw new SQLException("Error al guardar el completo, no se generó un ID.");
        }
    }

    //Elimina impuestos basicos por id
    public boolean deleteTaxeBasicId(long id) throws SQLException {
        String consultaSQL = "DELETE FROM impuestos_basicos WHERE id = ?";

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setLong(1, id); // Establecer el ID a eliminar

            int filasAfectadas = pstmt.executeUpdate(); // Ejecutar la consulta

            return filasAfectadas > 0; // Retorna true si se eliminó, false si no
        }
    }

    /**
     * Elimina un impuesto completo de la base de datos por su ID.
     *
     * Este método elimina un registro de la tabla `impuestos_completos` utilizando el ID del impuesto
     * proporcionado. Si se elimina correctamente al menos una fila, el método devuelve `true`; de lo contrario,
     * devuelve `false`. Este método no elimina las relaciones en otras tablas (por ejemplo, `impuestos_items`),
     * solo elimina el impuesto de la tabla principal de impuestos.
     *
     * @param impuestoId El ID del impuesto a eliminar de la base de datos.
     *
     * @return `true` si el impuesto fue eliminado correctamente, o `false` si no se eliminó ninguna fila.
     *
     * @throws SQLException Si ocurre un error al interactuar con la base de datos durante la eliminación.
     */

    public boolean deleteTaxeItemId(long impuestoId) throws SQLException {
        String eliminarSQL = """
    DELETE FROM impuestos_completos
    WHERE id = ?
    """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(eliminarSQL)) {

            pstmt.setLong(1, impuestoId);

            int filasEliminadas = pstmt.executeUpdate();
            return filasEliminadas > 0;
        }
    }

    /**
     * Busca los impuestos asociados a un ítem en la base de datos utilizando su ID.
     *
     * Este método realiza una consulta para obtener los impuestos relacionados con un ítem específico,
     * utilizando el ID del ítem. Si existen impuestos asociados, los mapea a objetos `TaxeResponse` y los
     * agrega a una lista que será retornada. Si no hay impuestos asociados, la lista retornada estará vacía.
     *
     * @param itemId El ID del ítem para el cual se desean consultar los impuestos.
     * @return Una lista de objetos `TaxeResponse` con los detalles de los impuestos asociados al ítem.
     */


    //BUSCAR IMPUESTOS POR ITEM ID
    public List<TaxeResponse> searchTaxesItemId(long itemId) throws SQLException {
        String consultaSQL = """
                    SELECT 
                        ic.id AS impuesto_id,
                        ib.nombre AS impuesto_nombre,
                        ib.tipo AS impuesto_tipo,
                        ic.valor_porcentual,
                        ic.valor_nominal,
                        um.nombre AS unidad_medida
                    FROM 
                        impuestos_items ii
                    INNER JOIN 
                        items i ON ii.item_id = i.id
                    INNER JOIN 
                        impuestos_completos ic ON ii.impuesto_id = ic.id
                    INNER JOIN 
                        impuestos_basicos ib ON ic.impuesto_id = ib.id
                    LEFT JOIN 
                        unidades_medida um ON ic.unidad_medida_id = um.id
                    WHERE 
                        i.id = ?
                """;

        List<TaxeResponse> taxes = new ArrayList<>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {
            pstmt.setLong(1, itemId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    TaxeResponse taxe = new TaxeResponse();
                    taxe.setId(rs.getInt("impuesto_id"));
                    taxe.setName(rs.getString("impuesto_nombre"));
                    taxe.setTypeTaxe(rs.getString("impuesto_tipo"));
                    taxe.setRatePercentage(rs.getDouble("valor_porcentual"));
                    taxe.setRateNominal(rs.getDouble("valor_nominal"));
                    taxe.setMesureUnit(rs.getString("unidad_medida"));

                    taxes.add(taxe);
                }
            }
        }
        return taxes;
    }

    public List<Taxe> searchTaxesBasic() throws SQLException {
        String consultaSQL = "SELECT * FROM impuestos_basicos";

        List<Taxe> taxes = new ArrayList<>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Taxe taxe = new Taxe();
                taxe.setId(rs.getInt("id"));
                taxe.setName(rs.getString("nombre"));
                taxe.setTypeTaxe(rs.getString("tipo"));

                taxes.add(taxe);
            }
        }
        return taxes;
    }

    public List<TaxeResponse> searchTaxesByComboId(long comboId) throws SQLException {
        String consultaSQL = """
                SELECT 
                    ic.id AS impuesto_id,
                    ib.nombre AS impuesto_nombre,
                    ib.tipo AS impuesto_tipo,
                    ic.valor_porcentual,
                    ic.valor_nominal,
                    um.nombre AS unidad_medida
                FROM 
                    combo_items ci
                INNER JOIN 
                    items it ON ci.item_id = it.id
                INNER JOIN 
                    impuestos_items ii ON it.id = ii.item_id
                INNER JOIN 
                    impuestos_completos ic ON ii.impuesto_id = ic.id
                INNER JOIN 
                    impuestos_basicos ib ON ic.impuesto_id = ib.id
                LEFT JOIN 
                    unidades_medida um ON ic.unidad_medida_id = um.id
                WHERE 
                    ci.combo_id = ?
            """;

        List<TaxeResponse> taxes = new ArrayList<>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {
            pstmt.setLong(1, comboId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    TaxeResponse taxe = new TaxeResponse();
                    taxe.setId(rs.getInt("impuesto_id"));
                    taxe.setName(rs.getString("impuesto_nombre"));
                    taxe.setTypeTaxe(rs.getString("impuesto_tipo"));
                    taxe.setRatePercentage(rs.getDouble("valor_porcentual"));
                    taxe.setRateNominal(rs.getDouble("valor_nominal"));
                    taxe.setMesureUnit(rs.getString("unidad_medida"));

                    taxes.add(taxe);
                }
            }
        }

        return taxes;
    }


}
