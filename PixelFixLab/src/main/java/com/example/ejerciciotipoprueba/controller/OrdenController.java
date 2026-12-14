package com.example.ejerciciotipoprueba.controller;

import com.example.ejerciciotipoprueba.dao.OrdenMysqlDao;
import com.example.ejerciciotipoprueba.model.IGarantizable;
import com.example.ejerciciotipoprueba.model.OrdenServicio;
import com.example.ejerciciotipoprueba.repository.OrdenRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

public class OrdenController {

    private final OrdenRepository ordenRepository = new OrdenRepository(new OrdenMysqlDao());
    private final ObservableList<OrdenServicio> ordenes = FXCollections.observableArrayList();
    private final FilteredList<OrdenServicio> filtradas = new FilteredList<>(ordenes);
    private final HelperController helper = new HelperController();

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenServicio> tblOrdenes;
    @FXML private TableColumn colCodigo, colMarca, colModelo, colEstado;
    @FXML private TableColumn<OrdenServicio, String> colCliente, colTipo;
    @FXML private TableColumn<OrdenServicio, Integer> colCosto, colGarantia;

    @FXML
    public void initialize(){
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colTipo.setCellValueFactory(o -> new SimpleObjectProperty<>(
                o.getValue() instanceof com.example.ejerciciotipoprueba.model.OrdenSobremesa ? "Sobremesa" : "Portatil"));
        colCliente.setCellValueFactory(o -> new SimpleObjectProperty<>(o.getValue().getCliente().getNombre()));
        colCosto.setCellValueFactory(o -> new SimpleObjectProperty<>(o.getValue().calcularCosto()));
        colGarantia.setCellValueFactory(o -> new SimpleObjectProperty<>(((IGarantizable) o.getValue()).calcularDiasGarantia()));

        tblOrdenes.setItems(filtradas);
        txtBuscar.textProperty().addListener((obs, antes, texto) -> {
            String t = texto.trim().toLowerCase();
            filtradas.setPredicate(o -> (o.getCodigo() + " " + o.getCliente().getNombre() + " "
                    + o.getMarca() + " " + o.getModelo()).toLowerCase().contains(t));
        });
        try {
            ordenRepository.cargar();
            ordenes.setAll(ordenRepository.listar());
        } catch (SQLException e){
            helper.mostrarError("No se pudo conectar a la base de datos: " + e.getMessage());
        }
    }

    @FXML
    public void nuevo(){
        abrirFormulario(null);
    }

    @FXML
    public void editar(){
        OrdenServicio orden = seleccionada();
        if (orden != null){
            abrirFormulario(orden);
        }
    }

    @FXML
    public void eliminar(){
        OrdenServicio orden = seleccionada();
        if (orden == null){
            return;
        }
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, "Eliminar la orden " + orden.getCodigo() + "?");
        if (alerta.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK){
            return;
        }
        try {
            if (!ordenRepository.eliminar(orden.getCodigo())){
                helper.mostrarError("La orden ya no existe.");
            }
            ordenes.setAll(ordenRepository.listar());
        } catch (SQLException e){
            helper.mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    private OrdenServicio seleccionada(){
        OrdenServicio orden = tblOrdenes.getSelectionModel().getSelectedItem();
        if (orden == null){
            helper.mostrarError("Debe seleccionar una orden en la tabla.");
        }
        return orden;
    }

    private void abrirFormulario(OrdenServicio orden){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/ejerciciotipoprueba/views/Formulario.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            FormularioController formulario = loader.getController();
            formulario.iniciar(ordenRepository, orden);
            stage.setTitle(orden == null ? "Nueva orden" : "Editar orden");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            ordenes.setAll(ordenRepository.listar());
        } catch (IOException e){
            helper.mostrarError("No se pudo abrir el formulario.");
        }
    }
}
