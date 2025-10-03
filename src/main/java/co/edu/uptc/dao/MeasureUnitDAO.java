package co.edu.uptc.dao;

import co.edu.uptc.model.MeasureUnit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MeasureUnitDAO {

    public List<MeasureUnit> consultUnitsMeasure() throws SQLException {
        String consultaSQL = "SELECT * FROM unidades_medida;";

        List<MeasureUnit> medidas = new ArrayList<>();

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                MeasureUnit medida = new MeasureUnit();

                medida.setId(rs.getInt("id"));
                medida.setName(rs.getString("nombre"));

                medidas.add(medida);
            }
        }
        return medidas;
    }

    public long saveUnitMeasure(MeasureUnit medida) throws SQLException {
        String consultaSQL = "INSERT INTO unidades_medida (nombre) VALUES (?)";

        try (Connection conexion = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(consultaSQL, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, medida.getName());

            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getLong(1); // Retornar el ID generado
                    }
                }
            }
            throw new SQLException("Error al guardar la medida , no se generó un ID.");
        }
    }
}
