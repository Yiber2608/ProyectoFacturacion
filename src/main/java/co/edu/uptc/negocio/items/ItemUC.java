package co.edu.uptc.negocio.items;

import co.edu.uptc.dao.ItemDAO;
import co.edu.uptc.dao.RelationDAO;
import co.edu.uptc.dao.TaxeDAO;
import co.edu.uptc.model.*;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class ItemUC {

    ItemDAO itemDAO = new ItemDAO();
    TaxeDAO taxeDAO = new TaxeDAO();
    RelationDAO relationDAO = new RelationDAO();

    /**
     * Busca y obtiene una lista básica de items desde la base de datos.
     *
     * @param itemsResult Lista donde se almacenarán los items obtenidos.
     * @return Mensaje indicando el resultado:
     *         - "Items obtenidos exitosamente." si la consulta fue exitosa.
     *         - "No se encontraron items en la base de datos." si no hay resultados.
     *         - Mensajes de error en caso de fallos.
     */


    public String searchBasicItems(List<ItemRequest> itemsResult) {
        try {
            List<ItemRequest> items = itemDAO.consultItemsBasic();

            if (items.isEmpty()) {
                return "No se encontraron items en la base de datos.";
            }

            // Asignar los resultados al parámetro de salida
            itemsResult.addAll(items);

            return "Items obtenidos exitosamente.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al consultar los items básicos: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error inesperado: " + e.getMessage();
        }
    }

    /**
     * Busca un ítem completo en la base de datos utilizando su identificador, incluyendo la información del ítem,
     * los impuestos asociados y los ítems de un combo si el ítem es de tipo "combo".
     * Los datos completos del ítem se asignan al objeto proporcionado como parámetro.
     *
     * @param itemId      El identificador único del ítem a consultar.
     * @param itemResponse El objeto donde se asignarán los datos del ítem encontrado.
     * @return Un mensaje indicando si el ítem fue encontrado exitosamente o si ocurrió un error.
     *         Si el ítem no existe, retorna un mensaje específico indicando su ausencia.
     */

    public String searchCompleteItemById(long itemId, ItemResponse itemResponse) {
        try {
            // Obtener el item principal
            ItemResponse item = itemDAO.consultItemById(itemId);

            if (item == null) {
                return "El item con ID " + itemId + " no existe.";
            }

            // Agregar impuestos si existen
            List<TaxeResponse> impuestos = taxeDAO.searchTaxesItemId(itemId);
            item.setTaxes(new ArrayList<>(impuestos));

            // Agregar items del combo si es un combo
            if ("combo".equalsIgnoreCase(item.getTypeItem())) {
                List<ItemBasic> itemsCombo = itemDAO.consultItemsByComboId(itemId);
                item.setItemsCombo(new ArrayList<>(itemsCombo));
            }

            // Asignar el item completo al parámetro de salida
            itemResponse.setId(item.getId());
            itemResponse.setCode(item.getCode());
            itemResponse.setName(item.getName());
            itemResponse.setDescription(item.getDescription());
            itemResponse.setUnitPrice(item.getUnitPrice());
            itemResponse.setTotalTaxes(item.getTotalTaxes());
            itemResponse.setSalesPrice(item.getSalesPrice());
            itemResponse.setStatus(item.isStatus());
            itemResponse.setTypeItem(item.getTypeItem());
            itemResponse.setTaxes(item.getTaxes());
            itemResponse.setItemsCombo(item.getItemsCombo());

            return "ItemRequest encontrado exitosamente.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error inesperado al consultar el item: " + e.getMessage();
        }
    }

    /**
     * Método para crear un nuevo item en el sistema con todas las validaciones necesarias y guardar la información en la base de datos.
     *
     * Este método realiza las siguientes acciones:
     *
     * 1. **Validación de datos de entrada**:
     *    - Verifica que el código, el nombre y el tipo del item no sean nulos ni vacíos.
     *    - En caso de que el tipo del item sea "combo", valida que la lista de items que conforman el combo tenga al menos dos elementos.
     *
     * 2. **Validación de duplicados en la base de datos**:
     *    - Comprueba que no exista otro item con el mismo código en la base de datos.
     *    - Comprueba que no exista otro item con el mismo nombre en la base de datos.
     *
     * 3. **Guardado del item**:
     *    - Guarda el nuevo item en la base de datos utilizando el DAO correspondiente y obtiene el ID asignado.
     *
     * 4. **Asignación de impuestos**:
     *    - Si el item incluye impuestos, guarda cada impuesto relacionado con el item y establece las relaciones necesarias.
     *
     * 5. **Relaciones específicas para combos**:
     *    - Si el tipo de item es "combo", asigna los items relacionados al combo en la base de datos.
     *
     * 6. **Gestión de excepciones**:
     *    - Captura errores de base de datos (SQLException) y errores generales (Exception).
     *    - Proporciona mensajes descriptivos en caso de errores, para facilitar la depuración y la retroalimentación al usuario.
     *
     * @param item Objeto `ItemRequest` que contiene los datos del item que se desea crear.
     * @return Una cadena de texto que indica el resultado de la operación. Puede ser un mensaje de éxito o un mensaje de error detallado.
     */


    public String createCompleteItem(ItemRequest item) {
        try {
            // **Validaciones de entrada**
            if (item.getCode() == null || item.getCode().isEmpty()) {
                return "El código del item es obligatorio.";
            }
            if (item.getName() == null || item.getName().isEmpty()) {
                return "El nombre del item es obligatorio.";
            }
            if (item.getTypeItem() == null || item.getTypeItem().isEmpty()) {
                return "El tipo del item es obligatorio.";
            }

            // Validar que un combo tenga al menos 2 items en su lista
            if ("combo".equalsIgnoreCase(item.getTypeItem()) &&
                    (item.getItemsCombo() == null || item.getItemsCombo().size() < 2)) {
                return "Un item de tipo combo debe tener al menos 2 items en su lista.";
            }

            // **Validaciones contra la base de datos**
            // Validar que no exista un item con el mismo código
            if (itemDAO.consultItemByCode(item.getCode()) != null) {
                return "Ya existe un item con el código proporcionado.";
            }

            // Validar que no exista un item con el mismo nombre
            if (itemDAO.consultItemByName(item.getName()) != null) {
                return "Ya existe un item con el nombre proporcionado.";
            }

            // **Guardado del item en la base de datos**
            long itemId = itemDAO.saveItem(item); // Guardar el item y obtener su ID

            // **Asignación de impuestos**
            if (item.getTaxes() != null && !item.getTaxes().isEmpty() && !Objects.equals(item.getTypeItem(), "combo")) {
                for (TaxeRequest request : item.getTaxes()) {
                    // Guardar cada impuesto y relacionarlo con el item
                    long idSaveRequest = taxeDAO.saveTaxeRequest(request, request.getIdTaxe());
                    relationDAO.assignTaxeItem(itemId, idSaveRequest);
                }
            }

            // **Asignación de items a un combo**
            if ("combo".equalsIgnoreCase(item.getTypeItem()) && item.getItemsCombo() != null) {
                List<Long> itemIds = item.getItemsCombo().stream()
                        .map(ItemRequest::getId) // Obtener los IDs de los items del combo
                        .toList();
                itemDAO.assignItemsACombo(itemId, itemIds); // Asignar items al combo
            }

            // **Éxito**
            return "ItemRequest creado con éxito. ID: " + itemId;

        } catch (SQLException e) {
            e.printStackTrace(); // Log del error para depuración
            return "Error al interactuar con la base de datos: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace(); // Log del error para depuración
            return "Error inesperado: " + e.getMessage();
        }
    }


    private List<TaxeResponse> searchTaxesRemoved(List<TaxeRequest> taxesNew, List<TaxeResponse> taxesOld) {
        // Verificar si las listas son null o están vacías
        if (taxesOld == null || taxesOld.isEmpty()) {
            System.out.println("mo hay impuestos antiguos");
            return Collections.emptyList(); // No hay impuestos antiguos, no hay nada que eliminar

        }

        if (taxesNew == null || taxesNew.isEmpty()) {
            // Si la nueva lista está vacía, todos los impuestos antiguos están "eliminados"
            System.out.println("mo hay impuestos nuevos");
            return new ArrayList<>(taxesOld);
        }

        // Extraer los IDs de los impuestos nuevos en un Set para rápida comparación
        Set<Integer> idsNuevos = taxesNew.stream()
                .map(TaxeRequest::getId)
                .collect(Collectors.toSet());

        // Filtrar los impuestos antiguos cuyos IDs no estén en los nuevos
        return taxesOld.stream()
                .filter(taxOld -> !idsNuevos.contains(taxOld.getId()))
                .collect(Collectors.toList());
    }


    private void processTaxes(ItemRequest itemNew, ItemResponse itemOld) throws SQLException {

        ArrayList<TaxeRequest> taxesNew = itemNew.getTaxes();

        List<TaxeResponse> taxesOld = taxeDAO.searchTaxesItemId(itemOld.getId());

        List<TaxeResponse> taxesDeleted = searchTaxesRemoved(taxesNew, taxesOld);

        if (taxesDeleted.isEmpty()) {
            System.out.println("No hay impuestos eliminados.");
        } else {

            for (TaxeResponse taxe : taxesDeleted) {
                relationDAO.deleteRelationTaxeItemId(itemOld.getId(), taxe.getId());
                taxeDAO.deleteTaxeItemId(taxe.getId());
            }

        }
        for (TaxeRequest taxeRequest : taxesNew) {
            System.out.println("Procesando impuesto con ID: " + taxeRequest.getId());
            if (taxeRequest.getId() == 0) {
                long saveTaxe= taxeDAO.saveTaxeRequest(taxeRequest, taxeRequest.getIdTaxe());
                relationDAO.assignTaxeItem(itemNew.getId(), saveTaxe);
            }
        }
    }

    private String validateUpdateCombo(ItemRequest item) throws SQLException {
        // Validar que un combo tenga al menos un ítem
        if (item.getItemsCombo() == null || item.getItemsCombo().isEmpty()) {
            return "Un item de tipo combo debe tener al menos un item en su lista.";
        }

        // Eliminar los ítems del combo existente
        itemDAO.removeComboItems(item.getId());

        // Asignar los nuevos ítems al combo
        List<Long> itemIds = item.getItemsCombo().stream()
                .map(ItemRequest::getId)
                .toList();
        itemDAO.assignItemsACombo(item.getId(), itemIds);

        return null; // Actualización exitosa
    }

    private String validateRequiredFields(ItemRequest item) {
        if (item.getCode() == null || item.getCode().isEmpty()) {
            return "El código del item es obligatorio.";
        }
        if (item.getName() == null || item.getName().isEmpty()) {
            return "El nombre del item es obligatorio.";
        }
        if (item.getTypeItem() == null || item.getTypeItem().isEmpty()) {
            return "El tipo del item es obligatorio.";
        }
        return null; // Todo está validado
    }




    public String updateItemComplete(ItemRequest item) {
        try {
            // Validar la existencia del ítem
            ItemResponse itemExistente = itemDAO.consultItemById(item.getId());
            if (itemExistente == null) {
                return "El item con ID " + item.getId() + " no existe.";
            }

            // Validar campos obligatorios
            String validacion = validateRequiredFields(item);
            if (validacion != null) {
                return validacion;
            }

            // Validar tipo combo y actualizar sus ítems asociados
            if ("combo".equalsIgnoreCase(item.getTypeItem())) {
                String validacionCombo = validateUpdateCombo(item);
                if (validacionCombo != null) {
                    return validacionCombo;
                }
            }

            // Procesar impuestos si los hay
            if (item.getTaxes() != null && !item.getTaxes().isEmpty()) {
                processTaxes(item, itemExistente);
            }

            // Actualizar el ítem en la base de datos
            itemDAO.updateItem(item);
            return "ItemRequest actualizado exitosamente.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al actualizar el item en la base de datos: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error inesperado: " + e.getMessage();
        }
    }

    /**
     * Elimina un ítem completo de la base de datos, incluyendo sus relaciones con impuestos y combos.
     *
     * Este método realiza la eliminación de un ítem de la base de datos, junto con todas las relaciones asociadas,
     * como los impuestos relacionados y los ítems dentro de combos. Primero, valida que el ítem exista. Luego,
     * elimina las relaciones con los impuestos y las asociaciones dentro de combos antes de eliminar el ítem.
     *
     * @param itemId El ID del ítem a eliminar.
     * @return Un mensaje que indica si la eliminación fue exitosa o si ocurrió algún error.
     *         El mensaje puede contener detalles sobre el error si ocurrió uno.
     */


    public String deleteItemComplete(long itemId) {
        try {
            // Validar que el ItemRequest exista
            ItemResponse itemExistente = itemDAO.consultItemById(itemId);

            if (itemExistente == null) {
                return "El item con ID " + itemId + " no existe.";
            }
            List<TaxeResponse> taxes = taxeDAO.searchTaxesItemId(itemExistente.getId());


            relationDAO.deleteRelationTaxesItem(itemId); // Elimina relaciones con impuestos
            itemDAO.removeComboItems(itemId);   // Elimina relaciones donde el item está como combo
            itemDAO.removeItemFromAllCombos(itemId); // Elimina relaciones donde el item está dentro de un combo

            System.out.println("SE VERIFICA SI IINGRESA AL CICLO \n\n\n\n");
            for (TaxeResponse request : taxes) {
                System.out.println("se intenta eliminar el impu id" + request.getId());
                taxeDAO.deleteTaxeItemId(request.getId());
            }

            // Eliminar el ItemRequest
            itemDAO.removeItemById(itemId);

            return "ItemRequest eliminado exitosamente.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al eliminar el item en la base de datos: " + e.getMessage();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error inesperado: " + e.getMessage();
        }
    }

    public String searchItemsbyComboId(Long id, List<ItemBasic> combosResult) {
        try {
            List<ItemBasic> combos = itemDAO.consultItemsByComboId(id);

            if (combos.isEmpty()) {
                return "No se encontraron combos de ese id en la base de datos.";
            }

            combosResult.addAll(combos);
            return "Combos obtenidos exitosamente del ID : " + id + " .";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error al consultar los Combos del ID: " + id + e.getMessage();
        }
    }

}
