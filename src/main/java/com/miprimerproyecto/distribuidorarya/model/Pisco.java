package com.miprimerproyecto.distribuidorarya.model;

public class Pisco extends Alcohol{
    public static final String TIPO = "Pisco";
    private Boolean esRectificado;
    private static final int COSTO_BASE = 9000;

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

    public double calcularcosto(){
        double costo = COSTO_BASE;
        if (esRectificado){
            costo += 1000;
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
