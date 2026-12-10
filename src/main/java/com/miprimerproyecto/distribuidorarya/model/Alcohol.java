package com.miprimerproyecto.distribuidorarya.model;

public abstract class Alcohol implements EnviadoFrecuentemente{
    private int id;
    private String marca;
    private String nombre;
    private int mililitros;
    private double porcentaje_alcohol;

    protected Alcohol(String marca, String nombre, int mililitros, double porcentaje_alcohol) {
        setMarca(marca);
        setNombre(nombre);
        setMililitros(mililitros);
        setPorcentaje_alcohol(porcentaje_alcohol);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.marca = marca.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {

        this.nombre = nombre;
    }

    public int getMililitros() {
        return mililitros;
    }
//Agregar or
    public void setMililitros(int mililitros) {
        if(mililitros <= 0)
            throw new IllegalArgumentException("Milimetraje no puede estar vacio.");
        this.mililitros = mililitros;
    }

    public double getPorcentaje_alcohol() {
        return porcentaje_alcohol;
    }

    public void setPorcentaje_alcohol(double porcentaje_alcohol) {
        if (porcentaje_alcohol < 0)
            throw new IllegalArgumentException("El porcentaje de alcohol no puede ser bajo a cero.");
        this.porcentaje_alcohol = porcentaje_alcohol;
    }
    public abstract String getTipo();
    public abstract double calcularcosto();
}
