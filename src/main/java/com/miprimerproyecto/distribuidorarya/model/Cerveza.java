package com.miprimerproyecto.distribuidorarya.model;

public class Cerveza extends Alcohol{
    public static final String TIPO = "Cerveza";
    private String lupulo;
    private String color;
    private Boolean tiene_gas;
    private static final int COSTO_BASE = 1500;

    public Cerveza(String marca, String nombre, int mililitros, double porcentaje_alcohol, String lupulo, String color, Boolean tiene_gas) {
        super(marca, nombre, mililitros, porcentaje_alcohol);
        setLupulo(lupulo);
        setColor(color);
        this.tiene_gas = tiene_gas;
    }

    public String getLupulo() {
        return lupulo;
    }
    public void setLupulo(String lupulo) {
        if (lupulo == null || lupulo.isBlank()){
            throw new IllegalArgumentException("Los lupulos no pueden estar vacios.");
        }
        this.lupulo = lupulo;
    }

    public String getColor() {
        return color;
    }
    public void setColor(String color) {
        if (color == null || color.isBlank()){
            throw new IllegalArgumentException("El color no puede estar vacio.");
        }
        this.color = color;
    }

    public Boolean getTiene_gas() {
        return tiene_gas;
    }
    public void setTiene_gas(Boolean tiene_gas) {
        this.tiene_gas = tiene_gas;
    }

    public double calcularcosto(){
        double costo = COSTO_BASE;
        if (tiene_gas){
            costo = costo * 0.15;
        }

        if (lupulo.equals("industrial")){
            costo = costo * 1.05;
        } else if (lupulo.equals("premium")) {
            costo = costo * 1.1;
        } else {
            costo = costo * 1.15;
        }
        return costo;
    }

    public String getTipo(){
        return TIPO;
    }

    @Override
    public boolean isEnviadofrecuentemente() {
        return false;
    }
    @Override
    public void setEnviadoFrecuentemente(boolean enviadoFrecuentemente) {
    }
}
