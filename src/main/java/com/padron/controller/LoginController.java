package com.padron.controller;
import com.padron.model.Sesion;
import com.padron.model.Usuario;
import com.padron.service.AutenticacionService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;
public class LoginController {
    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMensaje;

    // Servicio de autenticación
    private final AutenticacionService autenticacionService = new AutenticacionService();
    @FXML
    public void initialize() {
        lblMensaje.setText("");
    }
    @FXML
    public void onIngresarClick(ActionEvent event) {
        String username = txtUsuario.getText().trim();
        String password = txtPassword.getText();
        if (username.isEmpty() || password.isEmpty()) {
            mostrarError("⚠ Complete todos los campos.");
            return;
        }
        Optional<Usuario> resultado = autenticacionService.autenticar(username, password);

        if (resultado.isPresent()) {
            Usuario usuario = resultado.get();
            Sesion.getInstancia().setUsuarioActual(usuario);
            abrirVentanaPrincipal(event);
        } else {
            mostrarError("✗ Usuario o contraseña incorrectos.");
            txtPassword.clear();
        }
    }
    private void abrirVentanaPrincipal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/padron/view/main.fxml")
            );
            Parent root = loader.load();

            Stage stage = (Stage) txtUsuario.getScene().getWindow();
            Scene scene = new Scene(root, 1000, 680);
            stage.setTitle("Padrón de Ciudadanos — Sistema");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.centerOnScreen();
            stage.show();

        } catch (IOException e) {
            mostrarAlertaError("Error al cargar la ventana principal: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.setStyle("-fx-text-fill: #e74c3c;");
    }
    private void mostrarAlertaError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error del sistema");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
