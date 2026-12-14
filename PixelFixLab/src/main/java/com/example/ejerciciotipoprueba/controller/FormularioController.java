package com.example.ejerciciotipoprueba.controller;

import com.example.ejerciciotipoprueba.model.*;
import com.example.ejerciciotipoprueba.repository.OrdenRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.SQLException;
import java.util.List;

public class FormularioController {

    private static final String TIPO_SOBREMESA = "Sobremesa";
    private static final String TIPO_PORTATIL = "Portatil";
    private static final List<String> ESTADOS = List.of("Ingresada", "En diagnostico", "En reparacion", "Lista para retiro");

    private OrdenRepository ordenRepository;
    private OrdenServicio actual;
    private final HelperController helper = new HelperController();

    @FXML private TextField txtCodigo, txtRut, txtNombre, txtTelefono, txtMarca, txtModelo, txtAnio, txtFalla, txtAlmacenamiento;
    @FXML private ComboBox<String> cmbTipo, cmbEstado, cmbFuente, cmbPantalla;
    @FXML private CheckBox chbCargador;

    @FXML
    public void initialize(){
        cmbTipo.getItems().setAll("Seleccione", TIPO_SOBREMESA, TIPO_PORTATIL);
        cmbTipo.getSelectionModel().select(0);
        cmbEstado.getItems().setAll(ESTADOS);
        cmbEstado.getSelectionModel().select(0);
        cmbEstado.setDisable(true);
        cmbFuente.getItems().setAll("Interna", "Externa");
        cmbPantalla.getItems().setAll("LCD", "OLED", "IPS");
        cambiarTipo();
    }

    public void iniciar(OrdenRepository repository, OrdenServicio orden){
        ordenRepository = repository;
        actual = orden;
        if (orden != null){
            cargarFormulario(orden);
            txtCodigo.setDisable(true);
            cmbEstado.setDisable(false);
        }
    }

    @FXML
    public void guardar(){
        String codigo = txtCodigo.getText().trim();
        String estado = cmbEstado.getValue();
        if (actual == null){
            boolean repetido = ordenRepository.listar().stream().anyMatch(o -> o.getCodigo().equals(codigo));
            if (!codigo.matches("ORD-\\d{4}") || repetido){
                helper.mostrarError("Ingrese un codigo unico con formato ORD- y 4 digitos.");
                return;
            }
        } else {
            int avance = ESTADOS.indexOf(estado) - ESTADOS.indexOf(actual.getEstado());
            if (avance != 0 && avance != 1){
                helper.mostrarError("El estado solo puede avanzar al siguiente.");
                return;
            }
        }
        OrdenServicio orden = leerFormulario(codigo, estado);
        if (orden == null || !cumpleLimites(orden)){
            return;
        }
        try {
            boolean ok = actual == null ? ordenRepository.agregar(orden) : ordenRepository.editar(orden);
            if (ok){
                cerrar();
            } else {
                helper.mostrarError("No se guardo la orden. Actualice la lista.");
            }
        } catch (SQLException e){
            helper.mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    public void cerrar(){
        txtCodigo.getScene().getWindow().hide();
    }

    @FXML
    public void cambiarTipo(){
        boolean esSobremesa = TIPO_SOBREMESA.equals(cmbTipo.getValue());
        boolean esPortatil = TIPO_PORTATIL.equals(cmbTipo.getValue());

        txtAlmacenamiento.setDisable(!esSobremesa);
        cmbFuente.setDisable(!esSobremesa);
        cmbPantalla.setDisable(!esPortatil);
        chbCargador.setDisable(!esPortatil);
    }

    private OrdenServicio leerFormulario(String codigo, String estado){
        String rut = txtRut.getText().trim().toUpperCase();
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String marca = txtMarca.getText().trim();
        String modelo = txtModelo.getText().trim();
        String falla = txtFalla.getText().trim();

        if (!rutValido(rut)){
            helper.mostrarError("RUT invalido. Ejemplo de formato: 12345678-5.");
            return null;
        }
        if (nombre.isEmpty()){
            helper.mostrarError("Ingrese el nombre completo del cliente.");
            return null;
        }
        if (!telefono.matches("\\d{9}")){
            helper.mostrarError("El telefono debe tener 9 digitos.");
            return null;
        }
        if (marca.isEmpty()){
            helper.mostrarError("Complete el campo marca.");
            return null;
        }
        if (modelo.isEmpty()){
            helper.mostrarError("Complete el campo modelo.");
            return null;
        }
        if (falla.isEmpty()){
            helper.mostrarError("Complete el campo falla.");
            return null;
        }
        int anio = leerNumero(txtAnio);
        if (anio < 1985 || anio > 2026){
            helper.mostrarError("El año debe estar entre 1985 y 2026.");
            return null;
        }

        Cliente cliente = new Cliente(rut, nombre, telefono);

        if (TIPO_SOBREMESA.equals(cmbTipo.getValue())){
            int almacenamiento = leerNumero(txtAlmacenamiento);
            if (almacenamiento < 0 || almacenamiento > 4096){
                helper.mostrarError("El almacenamiento debe estar entre 0 y 4096 GB.");
                return null;
            }
            if (cmbFuente.getValue() == null){
                helper.mostrarError("Seleccione una opcion de la lista.");
                return null;
            }
            return new OrdenSobremesa(codigo, cliente, marca, modelo, anio, falla, estado, almacenamiento, cmbFuente.getValue());
        }
        if (TIPO_PORTATIL.equals(cmbTipo.getValue()) && cmbPantalla.getValue() != null){
            return new OrdenPortatil(codigo, cliente, marca, modelo, anio, falla, estado, cmbPantalla.getValue(), chbCargador.isSelected());
        }
        helper.mostrarError("Seleccione una opcion de la lista.");
        return null;
    }

    // Reglas R2 y R3 de la ficha
    private boolean cumpleLimites(OrdenServicio nueva){
        List<OrdenServicio> otras = ordenRepository.listar().stream()
                .filter(o -> !o.getCodigo().equals(nueva.getCodigo()))
                .toList();

        long delCliente = ordenRepository.listar(nueva.getCliente().getRut()).stream()
                .filter(o -> !o.getCodigo().equals(nueva.getCodigo()))
                .count();
        if (delCliente >= 3){
            helper.mostrarError("El cliente ya tiene 3 ordenes. Use otro cliente.");
            return false;
        }

        if (!"Lista para retiro".equals(nueva.getEstado())){
            long activas = otras.stream()
                    .filter(o -> o.getClass() == nueva.getClass() && !"Lista para retiro".equals(o.getEstado()))
                    .count();
            int maximo = nueva instanceof OrdenSobremesa ? 8 : 12;
            if (activas >= maximo){
                helper.mostrarError("Se alcanzo el maximo de " + maximo + " ordenes activas de este tipo.");
                return false;
            }
        }
        return true;
    }

    private int leerNumero(TextField campo){
        try{
            return Integer.parseInt(campo.getText().trim());
        }catch (NumberFormatException e){
            return -1;
        }
    }

    private boolean rutValido(String rut){
        if (!rut.matches("\\d{7,8}-[0-9K]")){
            return false;
        }
        String[] partes = rut.split("-");
        int suma = 0;
        int factor = 2;
        for (int i = partes[0].length() - 1; i >= 0; i--){
            suma += Character.getNumericValue(partes[0].charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        String digito = resto == 11 ? "0" : resto == 10 ? "K" : String.valueOf(resto);
        return digito.equals(partes[1]);
    }

    private void cargarFormulario(OrdenServicio orden){
        txtCodigo.setText(orden.getCodigo());
        txtRut.setText(orden.getCliente().getRut());
        txtNombre.setText(orden.getCliente().getNombre());
        txtTelefono.setText(orden.getCliente().getTelefono());
        txtMarca.setText(orden.getMarca());
        txtModelo.setText(orden.getModelo());
        txtAnio.setText(String.valueOf(orden.getAnioLanzamiento()));
        txtFalla.setText(orden.getDescripcionFalla());
        cmbEstado.setValue(orden.getEstado());

        if (orden instanceof OrdenSobremesa){
            OrdenSobremesa sobremesa = (OrdenSobremesa) orden;
            cmbTipo.setValue(TIPO_SOBREMESA);
            txtAlmacenamiento.setText(String.valueOf(sobremesa.getAlmacenamiento()));
            cmbFuente.setValue(sobremesa.getFuentePoder());
        }else{
            OrdenPortatil portatil = (OrdenPortatil) orden;
            cmbTipo.setValue(TIPO_PORTATIL);
            cmbPantalla.setValue(portatil.getTipoPantalla());
            chbCargador.setSelected(portatil.isIncluyeCargador());
        }
        cambiarTipo();
    }

}
