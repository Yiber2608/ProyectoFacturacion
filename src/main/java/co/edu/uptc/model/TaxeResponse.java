package co.edu.uptc.model;

public class TaxeResponse extends Taxe {
    private double ratePercentage;
    private double rateNominal;
    private String MesureUnit;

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

    public String getMesureUnit() {
        return MesureUnit;
    }

    public void setMesureUnit(String mesureUnit) {
        MesureUnit = mesureUnit;
    }
}
