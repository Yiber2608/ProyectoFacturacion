package co.edu.uptc.model;

import java.util.ArrayList;

public class ItemResponse extends ItemBasic{

    private ArrayList<TaxeResponse> taxes;
    private ArrayList<ItemBasic> itemsCombo;

    public ItemResponse() {
    }

    public ArrayList<TaxeResponse> getTaxes() {
        return taxes;
    }

    public void setTaxes(ArrayList<TaxeResponse> taxes) {
        this.taxes = taxes;
    }

    public ArrayList<ItemBasic> getItemsCombo() {
        return itemsCombo;
    }


    /**
     * Asigna una lista de ítems al combo. Este método se utiliza para establecer los ítems
     * asociados a un combo, como parte de los datos del combo en un objeto de tipo `ItemResponse`.
     *
     * @param itemsCombo Una lista de objetos `ItemBasic` que representan los ítems asociados al combo.
     *                   La lista no puede ser nula, ya que se espera una lista de ítems a asignar.
     */
    public void setItemsCombo(ArrayList<ItemBasic> itemsCombo) {
        this.itemsCombo = itemsCombo;
    }
}
