package com.miprimerproyecto.distribuidorarya.model;

public class Pisco extends Alcohol implements EnviadoFrecuentemente{
    public static final String TIPO = "Pisco";
    private Boolean esRectificado;
    private Boolean esEnviadoFrecuentemente;
    private static final int COSTO_BASE = 9000;

    public Pisco(String marca, String nombre, int mililitros, double porcentaje_alcohol, Boolean esRectificado,Boolean esenviadofrecuentemente) {
        super(marca, nombre, mililitros, porcentaje_alcohol);
        this.esRectificado = esRectificado;
        this.esEnviadoFrecuentemente = esenviadofrecuentemente;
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
        if (esEnviadoFrecuentemente == true){
            costo = costo * 1.15;
        }
        return costo;
    }

    public String getTipo(){
        return TIPO;
    }

    @Override
    public boolean isEnviadofrecuentemente() {
        return esEnviadoFrecuentemente;
    }
    @Override
    public void setEnviadoFrecuentemente(boolean enviadoFrecuentemente) {
        this.esEnviadoFrecuentemente = esEnviadoFrecuentemente;
    }
}
