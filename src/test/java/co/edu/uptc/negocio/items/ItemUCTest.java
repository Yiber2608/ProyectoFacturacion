package co.edu.uptc.negocio.items;

import co.edu.uptc.dao.ItemDAO;
import co.edu.uptc.dao.RelationDAO;
import co.edu.uptc.dao.TaxeDAO;
import co.edu.uptc.model.*;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Pruebas unitarias de ItemUC usando solo JUnit (sin Mockito).
 * Se emplean stubs de DAOs para simular respuestas y registrar invocaciones.
 */
public class ItemUCTest {

    // ===== Stubs =====
    static class FakeItemDAO extends ItemDAO {
        ItemResponse retByCode;
        ItemResponse retByName;
        ItemResponse retById;
        long saveId = 1L;

        boolean saveCalled;
        ItemRequest lastSaved;
        boolean updateCalled;
        ItemRequest lastUpdated;
        boolean assignItemsCalled;
        long lastAssignComboId;
        List<Long> lastAssignItemIds;
        boolean removeComboItemsCalled;
        boolean removeItemFromAllCombosCalled;
        boolean removeItemByIdCalled;

        @Override
        public ItemResponse consultItemByCode(String code) { return retByCode; }
        @Override
        public ItemResponse consultItemByName(String name) { return retByName; }
        @Override
        public ItemResponse consultItemById(long itemId) { return retById; }

        @Override
        public long saveItem(ItemRequest item) {
            saveCalled = true; lastSaved = item; return saveId;
        }

        @Override
        public void assignItemsACombo(long comboId, List<Long> itemIds) {
            assignItemsCalled = true; lastAssignComboId = comboId; lastAssignItemIds = itemIds;
        }

        @Override
        public void updateItem(ItemRequest item) { updateCalled = true; lastUpdated = item; }
        @Override
        public void removeComboItems(long comboId) { removeComboItemsCalled = true; }
        @Override
        public void removeItemFromAllCombos(long itemId) { removeItemFromAllCombosCalled = true; }
        @Override
        public void removeItemById(long itemId) { removeItemByIdCalled = true; }
    }

    static class FakeTaxeDAO extends TaxeDAO {
        long saveTaxeRequestReturnId = 100L;
        int saveTaxeRequestCalls;
        List<TaxeResponse> taxesByItem = new ArrayList<>();
        List<Integer> deletedTaxIds = new ArrayList<>();

        @Override
        public long saveTaxeRequest(TaxeRequest taxeRequest, int idTaxe) {
            saveTaxeRequestCalls++; return saveTaxeRequestReturnId;
        }
        @Override
        public List<TaxeResponse> searchTaxesItemId(long itemId) { return taxesByItem; }
        @Override
        public boolean deleteTaxeItemId(long impuestoId) { deletedTaxIds.add((int)impuestoId); return true; }
    }

    static class FakeRelationDAO extends RelationDAO {
        static class Pair { long itemId; long taxId; Pair(long i,long t){itemId=i;taxId=t;} }
        List<Pair> assigned = new ArrayList<>();
        List<Pair> deleted = new ArrayList<>();
        boolean deleteAllCalled;

        @Override
        public void assignTaxeItem(long itemId, long impuestoId) { assigned.add(new Pair(itemId, impuestoId)); }
        @Override
        public boolean deleteRelationTaxeItemId(long itemId, long impuestoId) { deleted.add(new Pair(itemId, impuestoId)); return true; }
        @Override
        public void deleteRelationTaxesItem(long itemId) { deleteAllCalled = true; }
    }

    private ItemUC itemUC;
    private FakeItemDAO itemDAO;
    private FakeTaxeDAO taxeDAO;
    private FakeRelationDAO relationDAO;

    @Before
    public void setup() {
        itemUC = new ItemUC();
        itemDAO = new FakeItemDAO();
        taxeDAO = new FakeTaxeDAO();
        relationDAO = new FakeRelationDAO();
        itemUC.itemDAO = itemDAO;
        itemUC.taxeDAO = taxeDAO;
        itemUC.relationDAO = relationDAO;
    }

    // ===== Casos normales =====
    @Test
    public void crearProducto_conImpuestos_exito() {
        ItemRequest req = new ItemRequest();
        req.setCode("P001"); req.setName("Producto Test"); req.setTypeItem("producto");
        req.setDescription("Desc"); req.setUnitPrice(100); req.setTotalTaxes(10); req.setSalesPrice(110); req.setStatus(true);

        ArrayList<TaxeRequest> taxes = new ArrayList<>();
        TaxeRequest t = new TaxeRequest(); t.setId(0); t.setIdTaxe(2); t.setRatePercentage(10);
        taxes.add(t); req.setTaxes(taxes);

        itemDAO.retByCode = null; itemDAO.retByName = null; itemDAO.saveId = 42L; taxeDAO.saveTaxeRequestReturnId = 200L;

        String result = itemUC.createCompleteItem(req);

        assertNotNull(result);
        assertTrue(result.startsWith("ItemRequest creado"));
        assertTrue(itemDAO.saveCalled);
        assertEquals(1, taxeDAO.saveTaxeRequestCalls);
        assertEquals(1, relationDAO.assigned.size());
        assertEquals(42L, relationDAO.assigned.get(0).itemId);
        assertEquals(200L, relationDAO.assigned.get(0).taxId);
    }

    @Test
    public void crearCombo_conDosItems_exito() {
        ItemRequest req = new ItemRequest();
        req.setCode("C002"); req.setName("Combo 2"); req.setTypeItem("combo");
        ArrayList<ItemRequest> items = new ArrayList<>();
        ItemRequest a = new ItemRequest(); a.setId(10);
        ItemRequest b = new ItemRequest(); b.setId(20);
        items.add(a); items.add(b); req.setItemsCombo(items);

        itemDAO.retByCode = null; itemDAO.retByName = null; itemDAO.saveId = 77L;

        String result = itemUC.createCompleteItem(req);
        assertTrue(result.startsWith("ItemRequest creado"));
        assertTrue(itemDAO.assignItemsCalled);
        assertEquals(77L, itemDAO.lastAssignComboId);
        assertNotNull(itemDAO.lastAssignItemIds);
        assertEquals(2, itemDAO.lastAssignItemIds.size());
    }

    @Test
    public void actualizarItem_agregaImpuestoNuevo_exito() {
        ItemRequest req = new ItemRequest();
        req.setId(123); req.setCode("X1"); req.setName("Nombre"); req.setTypeItem("producto");
        ArrayList<TaxeRequest> nuevos = new ArrayList<>();
        TaxeRequest nuevo = new TaxeRequest(); nuevo.setId(0); nuevo.setIdTaxe(3); nuevo.setRatePercentage(5);
        nuevos.add(nuevo); req.setTaxes(nuevos);

        ItemResponse existente = new ItemResponse(); existente.setId(123);
        itemDAO.retById = existente; taxeDAO.taxesByItem = new ArrayList<>(); taxeDAO.saveTaxeRequestReturnId = 300L;

        String result = itemUC.updateItemComplete(req);
        assertEquals("ItemRequest actualizado exitosamente.", result);
        assertEquals(1, taxeDAO.saveTaxeRequestCalls);
        assertEquals(1, relationDAO.assigned.size());
        assertEquals(123L, relationDAO.assigned.get(0).itemId);
        assertEquals(300L, relationDAO.assigned.get(0).taxId);
        assertTrue(itemDAO.updateCalled);
    }

    // ===== Casos extremos =====
    @Test
    public void crearProducto_conPrecioCero_exito() {
        ItemRequest req = new ItemRequest();
        req.setCode("P000"); req.setName("Gratis"); req.setTypeItem("producto"); req.setDescription("Cero");
        req.setUnitPrice(0); req.setTotalTaxes(0); req.setSalesPrice(0); req.setStatus(true);

        itemDAO.retByCode = null; itemDAO.retByName = null; itemDAO.saveId = 1L;

        String result = itemUC.createCompleteItem(req);
        assertTrue(result.startsWith("ItemRequest creado"));
        assertTrue(itemDAO.saveCalled);
    }

    @Test
    public void actualizarItem_eliminaImpuestosAntiguos_exito() {
        ItemRequest req = new ItemRequest();
        req.setId(10); req.setCode("A"); req.setName("B"); req.setTypeItem("producto");
        // Para que processTaxes se ejecute (no lista vacía)
        ArrayList<TaxeRequest> nuevos = new ArrayList<>();
        TaxeRequest nuevo = new TaxeRequest(); nuevo.setId(0); nuevo.setIdTaxe(2); nuevos.add(nuevo);
        req.setTaxes(nuevos);

        ItemResponse existente = new ItemResponse(); existente.setId(10); itemDAO.retById = existente;
        TaxeResponse viejo = new TaxeResponse(); viejo.setId(5); taxeDAO.taxesByItem = new ArrayList<>(); taxeDAO.taxesByItem.add(viejo);

        String result = itemUC.updateItemComplete(req);
        assertEquals("ItemRequest actualizado exitosamente.", result);
        assertEquals(1, relationDAO.deleted.size());
        assertEquals(10L, relationDAO.deleted.get(0).itemId);
        assertEquals(5L, relationDAO.deleted.get(0).taxId);
        assertTrue(taxeDAO.deletedTaxIds.contains(5));
        assertTrue(itemDAO.updateCalled);
    }

    // ===== Casos de error =====
    @Test
    public void crearCombo_conMenosDeDosItems_errorValidacion() {
        ItemRequest req = new ItemRequest();
        req.setCode("C001"); req.setName("Combo 1"); req.setTypeItem("combo");
        ArrayList<ItemRequest> lista = new ArrayList<>();
        ItemRequest solo = new ItemRequest(); solo.setId(10); lista.add(solo); req.setItemsCombo(lista);

        String result = itemUC.createCompleteItem(req);
        assertTrue(result.contains("al menos 2"));
        assertFalse(itemDAO.saveCalled);
        assertEquals(0, taxeDAO.saveTaxeRequestCalls);
        assertTrue(relationDAO.assigned.isEmpty());
    }

    @Test
    public void actualizarItem_inexistente_error() {
        ItemRequest req = new ItemRequest();
        req.setId(99); req.setCode("X"); req.setName("Y"); req.setTypeItem("producto");
        itemDAO.retById = null;

        String result = itemUC.updateItemComplete(req);
        assertTrue(result.contains("no existe"));
        assertFalse(itemDAO.updateCalled);
        assertEquals(0, taxeDAO.saveTaxeRequestCalls);
        assertTrue(relationDAO.assigned.isEmpty());
    }

    @Test
    public void crearProducto_sinCodigo_errorValidacion() {
        ItemRequest req = new ItemRequest();
        req.setCode(""); req.setName("N"); req.setTypeItem("producto");

        String result = itemUC.createCompleteItem(req);
        assertTrue(result.contains("obligatorio"));
        assertFalse(itemDAO.saveCalled);
        assertEquals(0, taxeDAO.saveTaxeRequestCalls);
        assertTrue(relationDAO.assigned.isEmpty());
    }

    @Test
    public void crearProducto_codigoDuplicado_error() {
        ItemRequest req = new ItemRequest();
        req.setCode("DUP"); req.setName("Nombre"); req.setTypeItem("producto");
        itemDAO.retByCode = new ItemResponse();

        String result = itemUC.createCompleteItem(req);
        assertTrue(result.startsWith("Ya existe un item con el c"));
        assertFalse(itemDAO.saveCalled);
        assertEquals(0, taxeDAO.saveTaxeRequestCalls);
        assertTrue(relationDAO.assigned.isEmpty());
    }

    @Test
    public void eliminarItem_flujoCompleto_exito() {
        long itemId = 7L;
        ItemResponse existente = new ItemResponse(); existente.setId(itemId); itemDAO.retById = existente;
        TaxeResponse t1 = new TaxeResponse(); t1.setId(11);
        TaxeResponse t2 = new TaxeResponse(); t2.setId(12);
        taxeDAO.taxesByItem = new ArrayList<>(); taxeDAO.taxesByItem.add(t1); taxeDAO.taxesByItem.add(t2);

        String result = itemUC.deleteItemComplete(itemId);
        assertEquals("ItemRequest eliminado exitosamente.", result);
        assertTrue(relationDAO.deleteAllCalled);
        assertTrue(itemDAO.removeComboItemsCalled);
        assertTrue(itemDAO.removeItemFromAllCombosCalled);
        assertTrue(itemDAO.removeItemByIdCalled);
        assertTrue(taxeDAO.deletedTaxIds.contains(11));
        assertTrue(taxeDAO.deletedTaxIds.contains(12));
    }
}

