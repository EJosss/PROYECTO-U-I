package com.padron.controller;
import com.padron.enums.Rol;
import com.padron.model.Ciudadano;
import com.padron.model.Sesion;
import com.padron.model.Usuario;
import com.padron.service.CiudadanoService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
public class MainController {
    @FXML private Label lblBienvenida;
    @FXML private Label lblRol;
    @FXML private TextField txtBuscar;
    @FXML private Button btnCrear;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private TableView<Ciudadano> tablaCiudadanos;
    @FXML private TableColumn<Ciudadano, String> colDni;
    @FXML private TableColumn<Ciudadano, String> colNombre;
    @FXML private TableColumn<Ciudadano, String> colDireccion;
    @FXML private TableColumn<Ciudadano, String> colTelefono;
    @FXML private TableColumn<Ciudadano, String> colEmail;
    @FXML private TableColumn<Ciudadano, String> colEstado;

    @FXML private Label lblEstado;
    @FXML private Label lblContador;

    private final CiudadanoService service = new CiudadanoService();
    private ObservableList<Ciudadano> listaCiudadanos;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarSesion();
        cargarDatos();
        configurarBusquedaEnTiempoReal();
    }
    private void configurarColumnas() {
        colDni.setCellValueFactory(new PropertyValueFactory<>("dni"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estadoCivil"));
    }
    private void configurarSesion() {
        Usuario usuario = Sesion.getInstancia().getUsuarioActual();
        if (usuario == null) return;

        lblBienvenida.setText("👤 " + usuario.getUsername());
        lblRol.setText("Rol: " + usuario.getRol().getDescripcion());
        if (Rol.CONSULTOR.equals(usuario.getRol())) {
            btnCrear.setVisible(false);
            btnCrear.setManaged(false);
            btnEditar.setVisible(false);
            btnEditar.setManaged(false);
            btnEliminar.setVisible(false);
            btnEliminar.setManaged(false);
            mostrarEstado("Modo de solo lectura — Perfil CONSULTOR", false);
        } else {
            mostrarEstado("Bienvenido, ADMINISTRADOR. Acceso completo habilitado.", false);
        }
    }
    private void cargarDatos() {
        listaCiudadanos = FXCollections.observableArrayList(service.listarTodos());
        tablaCiudadanos.setItems(listaCiudadanos);
        actualizarContador();
    }

    private void configurarBusquedaEnTiempoReal() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            filtrarTabla(nuevo);
        });
    }
    @FXML
    public void onCrearClick(ActionEvent event) {
        Optional<Ciudadano> resultado = mostrarDialogoCiudadano(null);
        resultado.ifPresent(ciudadano -> {
            try {
                service.crear(ciudadano);
                refrescarTabla();
                mostrarEstado("✔ Ciudadano '" + ciudadano.getNombre() + "' creado.", false);
            } catch (IllegalArgumentException e) {
                mostrarAlerta("Error al crear", e.getMessage(), Alert.AlertType.ERROR);
            }
        });
    }

    @FXML
    public void onEditarClick(ActionEvent event) {
        Ciudadano seleccionado = tablaCiudadanos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Sin selección", "Seleccione un ciudadano para editar.", Alert.AlertType.WARNING);
            return;
        }
        Optional<Ciudadano> resultado = mostrarDialogoCiudadano(seleccionado);
        resultado.ifPresent(actualizado -> {
            service.actualizar(seleccionado.getDni(), actualizado);
            refrescarTabla();
            mostrarEstado("✔ Ciudadano actualizado correctamente.", false);
        });
    }
    @FXML
    public void onEliminarClick(ActionEvent event) {
        Ciudadano seleccionado = tablaCiudadanos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Sin selección", "Seleccione un ciudadano para eliminar.", Alert.AlertType.WARNING);
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar ciudadano?");
        confirmacion.setContentText("DNI: " + seleccionado.getDni() + "\nNombre: " + seleccionado.getNombre());
        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                service.eliminar(seleccionado.getDni());
                refrescarTabla();
                mostrarEstado("✔ Ciudadano eliminado.", false);
            }
        });
    }
    @FXML
    public void onBuscarClick(ActionEvent event) {
        filtrarTabla(txtBuscar.getText());
    }

    @FXML
    public void onLimpiarBusquedaClick(ActionEvent event) {
        txtBuscar.clear();
        refrescarTabla();
        mostrarEstado("Búsqueda limpiada.", false);
    }
    @FXML
    public void onCerrarSesionClick(ActionEvent event) {
        Sesion.getInstancia().cerrarSesion();
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/padron/view/login.fxml")
            );
            Parent root = loader.load();
            Stage stage = (Stage) lblBienvenida.getScene().getWindow();
            stage.setScene(new Scene(root, 480, 400));
            stage.setTitle("Padrón de Ciudadanos — Login");
            stage.centerOnScreen();
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private Optional<Ciudadano> mostrarDialogoCiudadano(Ciudadano ciudadanoExistente) {
        boolean esEdicion = (ciudadanoExistente != null);

        Dialog<Ciudadano> dialog = new Dialog<>();
        dialog.setTitle(esEdicion ? "Editar Ciudadano" : "Nuevo Ciudadano");
        dialog.setHeaderText(esEdicion ? "Modifica los datos del ciudadano" : "Completa los datos del nuevo ciudadano");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, btnCancelar);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField fDni       = new TextField();
        TextField fNombre    = new TextField();
        TextField fDireccion = new TextField();
        TextField fTelefono  = new TextField();
        TextField fEmail     = new TextField();
        ComboBox<String> cbEstado = new ComboBox<>();
        cbEstado.getItems().addAll("Soltero/a", "Casado/a", "Divorciado/a", "Viudo/a");
        cbEstado.setValue("Soltero/a");

        fDni.setPromptText("Ej: 12345678");
        fNombre.setPromptText("Nombre completo");
        fDireccion.setPromptText("Dirección completa");
        fTelefono.setPromptText("Ej: 987654321");
        fEmail.setPromptText("correo@ejemplo.com");

        fDni.setPrefWidth(250);
        fNombre.setPrefWidth(250);

        if (esEdicion) {
            fDni.setText(ciudadanoExistente.getDni());
            fDni.setEditable(false);
            fDni.setStyle("-fx-background-color: #ecf0f1;");
            fNombre.setText(ciudadanoExistente.getNombre());
            fDireccion.setText(ciudadanoExistente.getDireccion());
            fTelefono.setText(ciudadanoExistente.getTelefono());
            fEmail.setText(ciudadanoExistente.getEmail());
            cbEstado.setValue(ciudadanoExistente.getEstadoCivil());
        }

        grid.add(new Label("DNI: *"),         0, 0); grid.add(fDni,       1, 0);
        grid.add(new Label("Nombre: *"),      0, 1); grid.add(fNombre,    1, 1);
        grid.add(new Label("Dirección: *"),   0, 2); grid.add(fDireccion, 1, 2);
        grid.add(new Label("Teléfono:"),      0, 3); grid.add(fTelefono,  1, 3);
        grid.add(new Label("Email:"),         0, 4); grid.add(fEmail,     1, 4);
        grid.add(new Label("Estado civil:"),  0, 5); grid.add(cbEstado,   1, 5);

        Label lblObligatorio = new Label("* Campos obligatorios");
        lblObligatorio.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");
        grid.add(lblObligatorio, 0, 6, 2, 1);

        dialog.getDialogPane().setContent(grid);

        javafx.scene.Node nodoBtnGuardar = dialog.getDialogPane().lookupButton(btnGuardar);
        nodoBtnGuardar.setDisable(true);

        Runnable validar = () -> {
            boolean ok = !fDni.getText().trim().isEmpty()
                      && !fNombre.getText().trim().isEmpty()
                      && !fDireccion.getText().trim().isEmpty();
            nodoBtnGuardar.setDisable(!ok);
        };
        fDni.textProperty().addListener((o, a, n) -> validar.run());
        fNombre.textProperty().addListener((o, a, n) -> validar.run());
        fDireccion.textProperty().addListener((o, a, n) -> validar.run());

        dialog.setResultConverter(boton -> {
            if (boton == btnGuardar) {
                return new Ciudadano(
                    fDni.getText().trim(),
                    fNombre.getText().trim(),
                    fDireccion.getText().trim(),
                    fTelefono.getText().trim(),
                    fEmail.getText().trim(),
                    cbEstado.getValue()
                );
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private void filtrarTabla(String criterio) {
        List<Ciudadano> filtrados = service.buscar(criterio);
        listaCiudadanos.setAll(filtrados);
        actualizarContador();
        if (!filtrados.isEmpty()) {
            mostrarEstado("Se encontraron " + filtrados.size() + " resultado(s).", false);
        } else {
            mostrarEstado("Sin resultados para: \"" + criterio + "\"", true);
        }
    }
    private void refrescarTabla() {
        listaCiudadanos.setAll(service.listarTodos());
        actualizarContador();
    }

    private void actualizarContador() {
        lblContador.setText("Total: " + listaCiudadanos.size() + " ciudadanos");
    }
    private void mostrarEstado(String mensaje, boolean esError) {
        lblEstado.setText(mensaje);
        lblEstado.setStyle(esError
            ? "-fx-text-fill: #e74c3c;"
            : "-fx-text-fill: #27ae60;");
    }
    private void mostrarAlerta(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
