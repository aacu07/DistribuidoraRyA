package com.miprimerproyecto.distribuidorarya.dao;

import com.miprimerproyecto.distribuidorarya.model.Alcohol;

import java.util.List;

public interface AlcoholDAO {

    List<Alcohol> obtenerTodos() throws PersistenciaException;

    void insertar(Alcohol alcohol) throws PersistenciaException;

    void actualizar(Alcohol alcohol) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
