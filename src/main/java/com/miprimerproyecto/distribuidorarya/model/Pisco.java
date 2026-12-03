package com.miprimerproyecto.distribuidorarya.model;

public class Pisco extends Alcohol{
    private Boolean esRectificado;

    public Pisco(String marca, String nombre, int mililitros, double porcentaje_alcohol, Boolean esRectificado) {
        super(marca, nombre, mililitros, porcentaje_alcohol);
        this.esRectificado = esRectificado;
    }

    public Boolean getEsRectificado() {
        return esRectificado;
    }
    public void setEsRectificado(Boolean esRectificado) {
        this.esRectificado = esRectificado;
    }
}
