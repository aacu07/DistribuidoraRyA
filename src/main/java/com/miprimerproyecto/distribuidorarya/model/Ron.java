package com.miprimerproyecto.distribuidorarya.model;

public class Ron extends Alcohol implements EnviadoFrecuentemente{
    public static final String TIPO = "Ron";
    private int ano_anejamiento;
    private Boolean esEnviadoFrecuentemente;
    private static final int COSTO_BASE = 12000;

    public Ron(String marca, String nombre, int mililitros, double porcentaje_alcohol, int ano_anejamiento, boolean esenviadofrecuentemente) {
        super(marca, nombre, mililitros, porcentaje_alcohol);
        setAno_anejamiento(ano_anejamiento);
        this.esEnviadoFrecuentemente = esenviadofrecuentemente;
    }

    public int getAno_anejamiento() {
        return ano_anejamiento;
    }
    public void setAno_anejamiento(int ano_anejamiento) {
        if (ano_anejamiento < 0){
            throw new IllegalArgumentException("El año de añejamiento no puede ser menor a cero.");
        }
        this.ano_anejamiento = ano_anejamiento;
    }

    public double calcularcosto(){
        double costo = COSTO_BASE;
        if (esEnviadoFrecuentemente == true){
            costo = costo * 1.15;
        }
        return costo + (ano_anejamiento * 1.01);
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
