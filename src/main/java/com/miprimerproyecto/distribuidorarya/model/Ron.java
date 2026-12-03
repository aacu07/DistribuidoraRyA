package com.miprimerproyecto.distribuidorarya.model;

public class Ron extends Alcohol{
    private int ano_anejamiento;

    public Ron(String marca, String nombre, int mililitros, double porcentaje_alcohol, int ano_anejamiento) {
        super(marca, nombre, mililitros, porcentaje_alcohol);
        setAno_anejamiento(ano_anejamiento);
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
}
