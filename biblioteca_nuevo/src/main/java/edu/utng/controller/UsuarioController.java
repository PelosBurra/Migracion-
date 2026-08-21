package edu.utng.controller;

import edu.utng.dao.interfaces.UsuarioDAO;
import edu.utng.dao.impl.UsuarioDAOImpl;
import edu.utng.model.Usuario;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class UsuarioController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;

    @FXML private TableView<Usuario> tblUsuarios;

    @FXML private TableColumn<Usuario, Number> colId;
    @FXML private TableColumn<Usuario, String> colNombre;
    @FXML private TableColumn<Usuario, String> colCorreo;
    @FXML private TableColumn<Usuario, String> colTelefono;

    private UsuarioDAO usuarioDAO;

    private ObservableList<Usuario> listaUsuarios;

    private Usuario usuarioSeleccionado;

    @FXML
    public void initialize() {
        usuarioDAO = new UsuarioDAOImpl();

        listaUsuarios = FXCollections.observableArrayList();

        colId.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        colNombre.setCellValueFactory(cellData -> cellData.getValue().nombreProperty());
        colCorreo.setCellValueFactory(cellData -> cellData.getValue().correoProperty());
        colTelefono.setCellValueFactory(cellData -> cellData.getValue().telefonoProperty());

        cargarUsuarios();

        tblUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                usuarioSeleccionado = newSelection;

                txtNombre.setText(usuarioSeleccionado.getNombre());
                txtCorreo.setText(usuarioSeleccionado.getCorreo());
                txtTelefono.setText(usuarioSeleccionado.getTelefono());
            }
        });
    }

    private void cargarUsuarios() {
        listaUsuarios.clear();
        listaUsuarios.addAll(usuarioDAO.listar());
        tblUsuarios.setItems(listaUsuarios);
    }

    @FXML
    private void guardarUsuario() {
        if (validarCampos()) {
            Usuario nuevoUsuario = new Usuario(txtNombre.getText(), txtCorreo.getText(), txtTelefono.getText());

            if (usuarioDAO.insertar(nuevoUsuario)) {
                cargarUsuarios();
                limpiarCampos();
            }
        }
    }

    @FXML
    private void modificarUsuario() {
        if (usuarioSeleccionado != null && validarCampos()) {
            usuarioSeleccionado.setNombre(txtNombre.getText());
            usuarioSeleccionado.setCorreo(txtCorreo.getText());
            usuarioSeleccionado.setTelefono(txtTelefono.getText());

            if (usuarioDAO.actualizar(usuarioSeleccionado)) {
                cargarUsuarios();
                limpiarCampos();
            }
        }
    }

    @FXML
    private void eliminarUsuario() {
        if (usuarioSeleccionado != null) {
            if (usuarioDAO.eliminar(usuarioSeleccionado.getId())) {
                cargarUsuarios();
                limpiarCampos();
            }
        }
    }

    @FXML
    private void limpiarCampos() {
        txtNombre.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        usuarioSeleccionado = null;
        tblUsuarios.getSelectionModel().clearSelection();
    }

    private boolean validarCampos() {
        return !txtNombre.getText().isEmpty() && !txtCorreo.getText().isEmpty() && !txtTelefono.getText().isEmpty();
    }
}
