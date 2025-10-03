package co.edu.uptc.negocio.items;

import co.edu.uptc.dao.ItemDAO;
import co.edu.uptc.dao.TaxeDAO;
import co.edu.uptc.model.ItemRequest;
import co.edu.uptc.model.ItemResponse;
import co.edu.uptc.model.Taxe;
import co.edu.uptc.model.TaxeResponse;

import java.sql.SQLException;
import java.util.List;
import java.util.Objects;

public class TaxeUC {

    TaxeDAO taxeDAO = new TaxeDAO();
    ItemDAO itemDAO = new ItemDAO();

    public String createTaxe(Taxe impuesto) {
        try {
            // Validaciones de entrada
            if (impuesto.getName() == null || impuesto.getName().isEmpty()) {
                return "El nombre del impuesto es obligatorio.";
            }

            if (impuesto.getTypeTaxe() == null || impuesto.getTypeTaxe().isEmpty()) {
                return "El tipo de impuesto es obligatorio.";
            }

            // Guardar el impuesto en la base de datos
            long impuestoId = taxeDAO.saveTaxeBasic(impuesto);

            return "Impuesto creado con éxito. ID: " + impuestoId; // Retornar mensaje de éxito
        } catch (SQLException e) {
            e.printStackTrace(); // Log del error para depuración
            return "Error al interactuar con la base de datos: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace(); // Log del error para depuración
            return "Error inesperado: " + e.getMessage();
        }
    }

    public String deleteTaxeBasic(int id) {
        try {
            taxeDAO.deleteTaxeBasicId(id);

            return "Impuesto eliminado exitosamente.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al eliminar el Impuesto en la base de datos: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error inesperado: " + e.getMessage();
        }
    }

    public String searchTaxesItemId(Long id, List<TaxeResponse> impuestosResult) {
        try {
            // Consultar el ítem por su ID
            ItemResponse itemResponse = itemDAO.consultItemById(id);

            // Validar si el ítem existe
            if (itemResponse == null) {
                return "No se encontró ningún ítem con el ID: " + id;
            }

            // Verificar si el ítem es un combo
            if (Objects.equals(itemResponse.getTypeItem(), "combo")) {
                // Buscar los impuestos de los ítems asociados al combo
                List<TaxeResponse> taxes = taxeDAO.searchTaxesByComboId(id);

                if (taxes.isEmpty()) {
                    return "No se encontraron impuestos asociados al combo con ID: " + id;
                }

                impuestosResult.addAll(taxes);
                return "Impuestos obtenidos exitosamente del ID : " + id + " .";
            } else {
                // Buscar los impuestos del ítem individual
                List<TaxeResponse> taxes = taxeDAO.searchTaxesItemId(id);

                if (taxes.isEmpty()) {
                    return "No se encontraron impuestos asociados al ítem con ID: " + id;
                }

                impuestosResult.addAll(taxes);
                return "Impuestos obtenidos exitosamente del ID : " + id + " .";
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al consultar los impuestos para el ID: " + id + ". Detalle: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "Ocurrió un error inesperado al consultar los impuestos para el ID: " + id + ".";
        }
    }

    public String searchTaxes(List<Taxe> impuestosResult) {
        try {
            List<Taxe> taxes = taxeDAO.searchTaxesBasic();

            if (taxes.isEmpty()) {
                return "No se encontraron impuestos en la base de datos.";
            }


            impuestosResult.addAll(taxes);
            return "Impuestos obtenidos exitosamente.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al consultar los impuestos: " + e.getMessage();
        }
    }




}
