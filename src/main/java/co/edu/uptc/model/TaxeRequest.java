package co.edu.uptc.model;

public class TaxeRequest extends Taxe {

    private double ratePercentage;
    private double rateNominal;
    private int idMesureUnit;
    private int idTaxe;

    // Metodo Get -> Obtener El ID Del Impuesto
    public int getIdTaxe() {
        return idTaxe;
    }

    public void setIdTaxe(int idTaxe) {
        this.idTaxe = idTaxe;
    }

    public double getRatePercentage() {
        return ratePercentage;
    }

    public void setRatePercentage(double ratePercentage) {
        this.ratePercentage = ratePercentage;
    }

    public double getRateNominal() {
        return rateNominal;
    }

    public void setRateNominal(double rateNominal) {
        this.rateNominal = rateNominal;
    }

    public int getIdMesureUnit() {
        return idMesureUnit;
    }

    public void setIdMesureUnit(int idMesureUnit) {
        this.idMesureUnit = idMesureUnit;
    }
}
