package com.aluracursos.DesafioCatalogoDeLibros.service;

public interface IConvierteDatos {

    <T> T obtenerDatos(String Json, Class<T> clase);

}
