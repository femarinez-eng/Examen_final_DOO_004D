package com.example.ejerciciotipoprueba.model;

public class OrdenSobremesa extends OrdenServicio implements IGarantizable {
    private int almacenamiento;
    private String fuentePoder;

    public OrdenSobremesa(String codigo, Cliente cliente, String marca, String modelo, int anioLanzamiento, String descripcionFalla, String estado, int almacenamiento, String fuentePoder) {
        super(codigo, cliente, marca, modelo, anioLanzamiento, descripcionFalla, estado);
        this.almacenamiento = almacenamiento;
        this.fuentePoder = fuentePoder;
    }

    public OrdenSobremesa() {
    }

    public int getAlmacenamiento() {
        return almacenamiento;
    }

    public void setAlmacenamiento(int almacenamiento) {
        this.almacenamiento = almacenamiento;
    }

    public String getFuentePoder() {
        return fuentePoder;
    }

    public void setFuentePoder(String fuentePoder) {
        this.fuentePoder = fuentePoder;
    }

    @Override
    public int calcularCosto() {
        int costo = 35000;
        if (almacenamiento > 500) {
            costo += 10000;
        }
        if ("Interna".equals(fuentePoder)) {
            costo += 8000;
        }
        return costo;
    }

    @Override
    public boolean tieneGarantiaExtendida() {
        return anioLanzamiento >= 2015 && almacenamiento > 500;
    }

    @Override
    public int calcularDiasGarantia() {
        if (tieneGarantiaExtendida()) {
            return 60;
        }
        return 30;
    }
}
