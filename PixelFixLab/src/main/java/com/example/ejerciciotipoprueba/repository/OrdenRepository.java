package com.example.ejerciciotipoprueba.repository;

import com.example.ejerciciotipoprueba.dao.OrdenDao;
import com.example.ejerciciotipoprueba.model.OrdenServicio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenRepository {
    private final OrdenDao dao;
    private final List<OrdenServicio> ordenes = new ArrayList<>();

    public OrdenRepository(OrdenDao dao){
        this.dao = dao;
    }

    public void cargar() throws SQLException {
        ordenes.clear();
        ordenes.addAll(dao.listarOrdenes());
    }

    public List<OrdenServicio> listar(){
        return new ArrayList<>(ordenes);
    }

    public List<OrdenServicio> listar(String rut){
        return ordenes.stream().filter(o -> o.getCliente().getRut().equals(rut)).toList();
    }

    public boolean agregar(OrdenServicio orden) throws SQLException {
        boolean ok = dao.insertar(orden);
        cargar();
        return ok;
    }

    public boolean editar(OrdenServicio orden) throws SQLException {
        boolean ok = dao.editar(orden);
        cargar();
        return ok;
    }

    public boolean eliminar(String codigo) throws SQLException {
        boolean ok = dao.eliminar(codigo);
        cargar();
        return ok;
    }
}
