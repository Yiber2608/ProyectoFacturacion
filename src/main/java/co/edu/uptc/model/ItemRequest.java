package co.edu.uptc.model;

import java.util.ArrayList;


public class ItemRequest extends ItemBasic {


    private ArrayList<TaxeRequest> taxes;
    private ArrayList<ItemRequest> itemsCombo;

    public ItemRequest() {
    }

    /*
    Metodo Get -> Obtener Los Impuestos
     */
    public ArrayList<TaxeRequest> getTaxes() {
        return taxes;
    }

    public void setTaxes(ArrayList<TaxeRequest> taxes) {
        this.taxes = taxes;
    }

    /**
     * Obtiene la lista de items asociados a un combo.
     *
     * Este método retorna una lista de objetos `ItemRequest` que representan los items
     * que forman parte de un combo. Es útil cuando se necesita acceder a los detalles
     * de los items relacionados con un producto de tipo combo.
     *
     * @return Una lista de objetos `ItemRequest` que contiene los items del combo.
     *         Si no hay items asociados, se devolverá una lista vacía.
     */

    public ArrayList<ItemRequest> getItemsCombo() {
        return itemsCombo;
    }

    public void setItemsCombo(ArrayList<ItemRequest> itemsCombo) {
        this.itemsCombo = itemsCombo;
    }
}
