package com.example.ejerciciotipoprueba.model;

public abstract class OrdenServicio {
    protected String codigo;
    protected Cliente cliente;
    protected String marca;
    protected String modelo;
    protected int anioLanzamiento;
    protected String descripcionFalla;
    protected String estado;

    public OrdenServicio(String codigo, Cliente cliente, String marca, String modelo, int anioLanzamiento, String descripcionFalla, String estado) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.marca = marca;
        this.modelo = modelo;
        this.anioLanzamiento = anioLanzamiento;
        this.descripcionFalla = descripcionFalla;
        this.estado = estado;
    }

    public OrdenServicio() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }

    public String getDescripcionFalla() {
        return descripcionFalla;
    }

    public void setDescripcionFalla(String descripcionFalla) {
        this.descripcionFalla = descripcionFalla;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public abstract int calcularCosto();
}
