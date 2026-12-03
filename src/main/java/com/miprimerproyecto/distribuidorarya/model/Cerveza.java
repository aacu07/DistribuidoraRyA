package com.miprimerproyecto.distribuidorarya.model;

public class Cerveza extends Alcohol{
    //Tal vez hay un atributo llamado tipo? Esta en los trabajos.
    private String lupulo;
    private String color;
    private Boolean tiene_gas;

    public Cerveza(String marca, String nombre, int mililitros, double porcentaje_alcohol, String lupulo, String color, Boolean tiene_gas) {
        super(marca, nombre, mililitros, porcentaje_alcohol);
        this.lupulo = lupulo;
        this.color = color;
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
}
