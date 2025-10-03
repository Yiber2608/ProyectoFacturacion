package co.edu.uptc.negocio.items;

import co.edu.uptc.dao.MeasureUnitDAO;
import co.edu.uptc.model.MeasureUnit;

import java.sql.SQLException;
import java.util.List;

public class MeasureUnitUC {
    MeasureUnitDAO measureUnitDAO = new MeasureUnitDAO();

    public String searchMeasureUnit(List<MeasureUnit> medidasResult) {
        try {
            List<MeasureUnit> medidas = measureUnitDAO.consultUnitsMeasure();

            if (medidas.isEmpty()) {
                return "No se encontraron Medidas en la base de datos.";
            }

            medidasResult.addAll(medidas);
            return "Medidas obtenidas exitosamente.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al consultar las Medidas: " + e.getMessage();
        }
    }

    public String createMeasureUnit(MeasureUnit medida) {
        try {
            // Validaciones de entrada
            if (medida.getName() == null || medida.getName().isEmpty()) {
                return "El nombre de la unidad de medida es obligatorio.";
            }

            // Guardar la unidad de medida en la base de datos
            long medidaId = measureUnitDAO.saveUnitMeasure(medida);

            return "Unidad de medida creada con éxito. ID: " + medidaId; // Retornar mensaje de éxito
        } catch (SQLException e) {
            e.printStackTrace(); // Log del error para depuración
            return "Error al interactuar con la base de datos: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace(); // Log del error para depuración
            return "Error inesperado: " + e.getMessage();
        }
    }

}
