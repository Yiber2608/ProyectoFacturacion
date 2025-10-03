package co.edu.uptc.dao;

import co.edu.uptc.model.ItemBasic;
import co.edu.uptc.model.ItemRequest;
import co.edu.uptc.model.ItemResponse;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    /**
     * Consulta todos los items básicos de la base de datos.
     *
     * Este método recupera todos los registros de la tabla `items` en la base de datos. Los resultados obtenidos
     * se mapean a objetos de tipo `ItemRequest`, los cuales se almacenan en una lista y se retornan al usuario.
     * Solo se consultan los campos básicos como ID, código, nombre, tipo de item, precios, estado y descripción.
     *
     * @return Una lista de objetos `ItemRequest` con los datos de todos los items recuperados.
     *
     * @throws SQLException Si ocurre un error al interactuar con la base de datos durante la consulta.
     */


    public List<ItemRequest> consultItemsBasic() throws SQLException {
        String consultaSQL = """
                    SELECT * FROM items
    """;

        List<ItemRequest> items = new ArrayList<>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                ItemRequest item = new ItemRequest();
                item.setId(rs.getLong("id"));
                item.setCode(rs.getString("codigo"));
                item.setName(rs.getString("nombre"));
                item.setTypeItem(rs.getString("tipo_item"));
                item.setUnitPrice(rs.getDouble("precio_unitario"));
                item.setTotalTaxes(rs.getDouble("total_impuestos"));
                item.setSalesPrice(rs.getDouble("precio_venta"));
                item.setStatus(rs.getBoolean("estado"));
                item.setDescription(rs.getString("descripcion"));

                items.add(item);
            }
        }
        return items;
    }

    /**
     * Consulta un ítem en la base de datos utilizando su ID.
     *
     * Este método realiza una búsqueda en la base de datos utilizando el ID del ítem proporcionado.
     * Si el ítem existe, se mapea el resultado de la consulta a un objeto `ItemResponse` y se retorna.
     * Si no se encuentra el ítem, se retorna `null`.
     *
     * @param itemId El ID del ítem que se desea consultar.
     * @return Un objeto `ItemResponse` con los detalles del ítem, o `null` si no se encuentra el ítem.
     */


    public ItemResponse consultItemById(long itemId) throws SQLException {
        String consultaSQL = """
                    SELECT id, codigo, nombre, descripcion, precio_unitario, total_impuestos, precio_venta, estado, tipo_item 
                    FROM items 
                    WHERE id = ?
                """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setLong(1, itemId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ItemResponse item = new ItemResponse();
                    item.setId(rs.getLong("id"));
                    item.setCode(rs.getString("codigo"));
                    item.setName(rs.getString("nombre"));
                    item.setDescription(rs.getString("descripcion"));
                    item.setUnitPrice(rs.getDouble("precio_unitario"));
                    item.setTotalTaxes(rs.getDouble("total_impuestos"));
                    item.setSalesPrice(rs.getDouble("precio_venta"));
                    item.setStatus(rs.getBoolean("estado"));
                    item.setTypeItem(rs.getString("tipo_item"));

                    return item; // Retorna el item encontrado
                }
            }
        }
        return null; // Retorna null si no encuentra el item
    }

    /**
     * Guarda un nuevo ítem en la base de datos y devuelve el ID generado para el registro.
     *
     * Este método inserta un nuevo registro en la tabla `items` utilizando los datos proporcionados
     * en el objeto `ItemRequest`. Si la operación es exitosa, retorna el ID generado para el ítem.
     *
     * @param item Un objeto `ItemRequest` que contiene los datos del ítem a guardar, incluyendo:
     *             - `code`: Código único del ítem.
     *             - `name`: Nombre del ítem.
     *             - `description`: Descripción del ítem.
     *             - `unitPrice`: Precio unitario del ítem.
     *             - `totalTaxes`: Impuestos totales del ítem.
     *             - `salesPrice`: Precio de venta del ítem (incluyendo impuestos).
     *             - `status`: Estado del ítem (activo/inactivo).
     *             - `typeItem`: Tipo de ítem (ej. producto, combo).
     *
     * @return El ID único generado para el nuevo ítem registrado en la base de datos.
     * @throws SQLException Si ocurre un error durante la ejecución de la consulta SQL,
     *                      o si no se genera un ID para el nuevo registro.
     */


    public long saveItem(ItemRequest item) throws SQLException {
        String consultaSQL = """
                    INSERT INTO items 
                    (codigo, nombre, descripcion, precio_unitario, total_impuestos, precio_venta, estado, tipo_item) 
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, item.getCode());
            pstmt.setString(2, item.getName());
            pstmt.setString(3, item.getDescription());
            pstmt.setDouble(4, item.getUnitPrice());
            pstmt.setDouble(5, item.getTotalTaxes());
            pstmt.setDouble(6, item.getSalesPrice());
            pstmt.setBoolean(7, item.isStatus());
            pstmt.setString(8, item.getTypeItem());

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getLong(1); // Retornar el ID generado
                    }
                }
            }
            throw new SQLException("Error al guardar el item, no se generó un ID.");
        }
    }

    /**
     * Asigna una lista de ítems a un combo en la base de datos mediante la creación
     * de relaciones en la tabla "combo_items". Este método inserta en la tabla las combinaciones
     * de un combo con los ítems correspondientes, utilizando un batch para realizar las inserciones
     * de manera más eficiente.
     *
     * @param comboId  El identificador único del combo al que se asignarán los ítems.
     * @param itemIds  Una lista de identificadores de los ítems que se asociarán al combo.
     * @throws SQLException Si ocurre un error durante la ejecución de las consultas SQL o el batch.
     */

    public void assignItemsACombo(long comboId, List<Long> itemIds) throws SQLException {
        String consultaSQL = """
                    INSERT INTO combo_items (combo_id, item_id) 
                    VALUES (?, ?)
                """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            for (Long itemId : itemIds) {
                pstmt.setLong(1, comboId);
                pstmt.setLong(2, itemId);
                pstmt.addBatch(); // Agregar la consulta al batch
            }

            pstmt.executeBatch(); // Ejecutar el batch de inserciones
        }
    }

    /**
     * Consulta los ítems asociados a un combo a partir del identificador del combo.
     * Retorna una lista de objetos `ItemBasic` con los datos básicos de cada ítem incluido en el combo.
     *
     * @param comboId El identificador único del combo para el cual se consultan los ítems asociados.
     * @return Una lista de objetos `ItemBasic` que contiene los detalles de los ítems asociados al combo.
     *         Si no se encuentran ítems para el combo, la lista será vacía.
     * @throws SQLException Si ocurre un error durante la ejecución de la consulta en la base de datos.
     */

    public List<ItemBasic> consultItemsByComboId(long comboId) throws SQLException {
        String consultaSQL = """
                    SELECT i.id, i.codigo, i.nombre, i.descripcion, i.precio_unitario, i.total_impuestos, 
                           i.precio_venta, i.estado, i.tipo_item 
                    FROM combo_items ci
                    INNER JOIN items i ON ci.item_id = i.id
                    WHERE ci.combo_id = ?
                """;

        List<ItemBasic> itemsCombo = new ArrayList<>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setLong(1, comboId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ItemBasic item = new ItemRequest();
                    item.setId(rs.getLong("id"));
                    item.setCode(rs.getString("codigo"));
                    item.setName(rs.getString("nombre"));
                    item.setDescription(rs.getString("descripcion"));
                    item.setUnitPrice(rs.getDouble("precio_unitario"));
                    item.setTotalTaxes(rs.getDouble("total_impuestos"));
                    item.setSalesPrice(rs.getDouble("precio_venta"));
                    item.setStatus(rs.getBoolean("estado"));
                    item.setTypeItem(rs.getString("tipo_item"));

                    itemsCombo.add(item);
                }
            }
        }
        return itemsCombo;
    }


    public void updateItem(ItemRequest item) throws SQLException {
        String consultaSQL = """
                    UPDATE items 
                    SET codigo = ?, nombre = ?, descripcion = ?, precio_unitario = ?, total_impuestos = ?, precio_venta = ?, estado = ?, tipo_item = ?
                    WHERE id = ?
                """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setString(1, item.getCode());
            pstmt.setString(2, item.getName());
            pstmt.setString(3, item.getDescription());
            pstmt.setDouble(4, item.getUnitPrice());
            pstmt.setDouble(5, item.getTotalTaxes());
            pstmt.setDouble(6, item.getSalesPrice());
            pstmt.setBoolean(7, item.isStatus());
            pstmt.setString(8, item.getTypeItem());
            pstmt.setLong(9, item.getId());

            pstmt.executeUpdate();
        }
    }

    /**
     * Elimina los ítems asociados a un combo en la base de datos.
     *
     * Este método elimina las entradas en la tabla `combo_items` que vinculan los ítems con un combo específico
     * a partir del ID del combo proporcionado. La relación entre los ítems y el combo es eliminada, pero no se
     * eliminan los registros de los ítems o del combo en sí.
     *
     * @param comboId El ID del combo cuyas relaciones con los ítems deben ser eliminadas.
     */

    public void removeComboItems(long comboId) throws SQLException {
        String consultaSQL = "DELETE FROM combo_items WHERE combo_id = ?";

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setLong(1, comboId);
            pstmt.executeUpdate();
        }
    }

    /**
     * Elimina un ítem de todos los combos en los que está asociado en la base de datos.
     *
     * Este método elimina las entradas en la tabla `combo_items` que vinculan un ítem específico con
     * los combos en los que está involucrado, a partir del ID del ítem proporcionado. La relación entre el ítem
     * y los combos es eliminada, pero los registros de los combos y los ítems no se eliminan.
     *
     * @param itemId El ID del ítem que debe ser eliminado de todos los combos.
     */

    public void removeItemFromAllCombos(long itemId) throws SQLException {
        String consultaSQL = "DELETE FROM combo_items WHERE item_id = ?";

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {
            pstmt.setLong(1, itemId);
            pstmt.executeUpdate();
        }
    }

    /**
     * Elimina un item de la base de datos por su ID.
     *
     * Este método elimina un registro de la tabla `items` utilizando el ID del item proporcionado. Si la eliminación
     * es exitosa, el item se elimina permanentemente de la base de datos. No se manejan relaciones con otras tablas,
     * como impuestos o combos, por lo que si el item tiene dependencias, éstas deben ser eliminadas previamente.
     *
     * @param itemId El ID del item a eliminar de la base de datos.
     *
     * @throws SQLException Si ocurre un error al interactuar con la base de datos durante la eliminación.
     */

    public void removeItemById(long itemId) throws SQLException {
        String consultaSQL = "DELETE FROM items WHERE id = ?";

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {
            pstmt.setLong(1, itemId);
            pstmt.executeUpdate();
        }
    }

    /**
     * Consulta un item en la base de datos utilizando su código único.
     *
     * Este método realiza una búsqueda en la tabla `items` para obtener los detalles
     * de un item basado en su código. Si se encuentra un registro con el código
     * proporcionado, se retorna un objeto `ItemResponse` con la información del item.
     * Si no se encuentra, retorna `null`.
     *
     * @param code El código único del item a buscar.
     * @return Un objeto `ItemResponse` con los detalles del item si se encuentra; de lo contrario, `null`.
     * @throws SQLException Si ocurre un error al interactuar con la base de datos.
     */
    public ItemResponse consultItemByCode(String code) throws SQLException {
        String consultaSQL = """
        SELECT id, codigo, nombre, descripcion, precio_unitario, total_impuestos, precio_venta, estado, tipo_item 
        FROM items 
        WHERE codigo = ?
        """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setString(1, code); // Configuración del parámetro código

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToItemResponse(rs); // Mapea el ResultSet al objeto ItemResponse
                }
            }
        }
        return null; // Retorna null si no se encuentra el item
    }


    /**
     * Consulta un ítem en la base de datos por su nombre y devuelve un objeto `ItemResponse`.
     *
     * Este método realiza una consulta a la base de datos para buscar un ítem que coincida con
     * el nombre proporcionado. Si encuentra un registro, lo convierte en un objeto `ItemResponse`.
     *
     * @param name El nombre del ítem a buscar. Este valor se utiliza como parámetro en la consulta SQL.
     * @return Un objeto `ItemResponse` con los datos del ítem encontrado, o `null` si no se encuentra ningún ítem.
     * @throws SQLException Si ocurre un error al ejecutar la consulta o acceder a la base de datos.
     */


    public ItemResponse consultItemByName(String name) throws SQLException {
        String consultaSQL = """
            SELECT id, codigo, nombre, descripcion, precio_unitario, total_impuestos, precio_venta, estado, tipo_item 
            FROM items 
            WHERE nombre = ?
        """;

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL)) {

            pstmt.setString(1, name); // Configuración del parámetro Nombre

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToItemResponse(rs); // Mapea el ResultSet al objeto ItemResponse
                }
            }
        }
        return null; // Retorna null si no se encuentra el item
    }

    /**
     * Convierte un registro de un `ResultSet` en un objeto `ItemResponse`.
     *
     * Este método toma los datos del registro actual del `ResultSet` y los asigna
     * a un nuevo objeto `ItemResponse`. Cada campo en el objeto es configurado
     * utilizando los valores obtenidos del `ResultSet`.
     *
     * @param rs El `ResultSet` que contiene los datos de la consulta a la base de datos.
     *           Se asume que el cursor del `ResultSet` ya está posicionado en un registro válido.
     * @return Un objeto `ItemResponse` con los datos mapeados desde el `ResultSet`.
     * @throws SQLException Si ocurre un error al acceder a los datos del `ResultSet`.
     */
    private ItemResponse mapResultSetToItemResponse(ResultSet rs) throws SQLException {
        ItemResponse item = new ItemResponse();
        item.setId(rs.getLong("id"));
        item.setCode(rs.getString("codigo"));
        item.setName(rs.getString("nombre"));
        item.setDescription(rs.getString("descripcion"));
        item.setUnitPrice(rs.getDouble("precio_unitario"));
        item.setTotalTaxes(rs.getDouble("total_impuestos"));
        item.setSalesPrice(rs.getDouble("precio_venta"));
        item.setStatus(rs.getBoolean("estado"));
        item.setTypeItem(rs.getString("tipo_item"));
        return item;
    }






}
