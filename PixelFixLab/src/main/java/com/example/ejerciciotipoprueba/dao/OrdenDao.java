package com.example.ejerciciotipoprueba.dao;

import com.example.ejerciciotipoprueba.model.OrdenServicio;

import java.sql.SQLException;
import java.util.List;

public interface OrdenDao {
    List<OrdenServicio> listarOrdenes() throws SQLException;
    boolean insertar(OrdenServicio orden) throws SQLException;
    boolean eliminar(String codigo) throws SQLException;
    boolean editar(OrdenServicio orden) throws SQLException;
}
