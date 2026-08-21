package edu.utng.controller;

import edu.utng.dao.interfaces.LibroDAO;
import edu.utng.dao.impl.LibroDAOImpl;
import edu.utng.model.Libro;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LibroController {

    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtAnio;

    @FXML private TableView<Libro> tblLibros;

    @FXML private TableColumn<Libro, Number> colId;
    @FXML private TableColumn<Libro, String> colTitulo;
    @FXML private TableColumn<Libro, String> colAutor;
    @FXML private TableColumn<Libro, Number> colAnio;

    private LibroDAO libroDAO;

    private ObservableList<Libro> listaLibros;

    private Libro libroSeleccionado;

    @FXML
    public void initialize() {
        libroDAO = new LibroDAOImpl();

        listaLibros = FXCollections.observableArrayList();

        colId.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        colTitulo.setCellValueFactory(cellData -> cellData.getValue().tituloProperty());
        colAutor.setCellValueFactory(cellData -> cellData.getValue().autorProperty());
        colAnio.setCellValueFactory(cellData -> cellData.getValue().anioProperty());

        cargarLibros();

        tblLibros.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                libroSeleccionado = newSelection;

                txtTitulo.setText(libroSeleccionado.getTitulo());
                txtAutor.setText(libroSeleccionado.getAutor());
                txtAnio.setText(String.valueOf(libroSeleccionado.getAnio()));
            }
        });
    }

    private void cargarLibros() {
        listaLibros.clear();
        listaLibros.addAll(libroDAO.listar());
        tblLibros.setItems(listaLibros);
    }

    @FXML
    private void guardarLibro() {
        if (validarCampos()) {
            Libro nuevoLibro = new Libro(txtTitulo.getText(), txtAutor.getText(), Integer.parseInt(txtAnio.getText()));

            if (libroDAO.insertar(nuevoLibro)) {
                cargarLibros();
                limpiarCampos();
            }
        }
    }

    @FXML
    private void modificarLibro() {
        if (libroSeleccionado != null && validarCampos()) {
            libroSeleccionado.setTitulo(txtTitulo.getText());
            libroSeleccionado.setAutor(txtAutor.getText());
            libroSeleccionado.setAnio(Integer.parseInt(txtAnio.getText()));

            if (libroDAO.actualizar(libroSeleccionado)) {
                cargarLibros();
                limpiarCampos();
            }
        }
    }

    @FXML
    private void eliminarLibro() {
        if (libroSeleccionado != null) {
            if (libroDAO.eliminar(libroSeleccionado.getId())) {
                cargarLibros();
                limpiarCampos();
            }
        }
    }

    @FXML
    private void limpiarCampos() {
        txtTitulo.clear();
        txtAutor.clear();
        txtAnio.clear();
        libroSeleccionado = null;
        tblLibros.getSelectionModel().clearSelection();
    }

    private boolean validarCampos() {
        return !txtTitulo.getText().isEmpty() && !txtAutor.getText().isEmpty() && !txtAnio.getText().isEmpty();
    }
}
