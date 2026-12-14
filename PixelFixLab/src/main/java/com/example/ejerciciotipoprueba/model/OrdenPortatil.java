package com.example.ejerciciotipoprueba.model;

public class OrdenPortatil extends OrdenServicio implements IGarantizable {
    private String tipoPantalla;
    private boolean incluyeCargador;

    public OrdenPortatil(String codigo, Cliente cliente, String marca, String modelo, int anioLanzamiento, String descripcionFalla, String estado, String tipoPantalla, boolean incluyeCargador) {
        super(codigo, cliente, marca, modelo, anioLanzamiento, descripcionFalla, estado);
        this.tipoPantalla = tipoPantalla;
        this.incluyeCargador = incluyeCargador;
    }

    public OrdenPortatil() {
    }

    public String getTipoPantalla() {
        return tipoPantalla;
    }

    public void setTipoPantalla(String tipoPantalla) {
        this.tipoPantalla = tipoPantalla;
    }

    public boolean isIncluyeCargador() {
        return incluyeCargador;
    }

    public void setIncluyeCargador(boolean incluyeCargador) {
        this.incluyeCargador = incluyeCargador;
    }

    @Override
    public int calcularCosto() {
        int costo = 25000;
        if ("OLED".equals(tipoPantalla) || "IPS".equals(tipoPantalla)) {
            costo += 12000;
        }
        if (!incluyeCargador) {
            costo += 5000;
        }
        return costo;
    }

    @Override
    public boolean tieneGarantiaExtendida() {
        return anioLanzamiento >= 2015 && incluyeCargador;
    }

    @Override
    public int calcularDiasGarantia() {
        if (tieneGarantiaExtendida()) {
            return 60;
        }
        return 30;
    }
}
