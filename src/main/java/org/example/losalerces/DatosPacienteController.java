package org.example.losalerces;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import org.example.losalerces.db.PacienteDAO;
import org.example.losalerces.model.Paciente;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Objects;


public class DatosPacienteController {
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtEdad;
    @FXML private TextField txtObraSocial;

    private Paciente paciente; // null = nuevo

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
        txtNombre.setText(paciente.getNombre());
        txtApellido.setText(paciente.getApellido());
        txtEdad.setText(String.valueOf(paciente.getEdad()));
        txtObraSocial.setText(paciente.getObraSocial());
    }


    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    @FXML
    private void guardar() {
        try {
            if (paciente == null) {
                // NUEVO
                Paciente nuevo = new Paciente(
                        txtNombre.getText(),
                        txtApellido.getText(),
                        Integer.parseInt(txtEdad.getText()),
                        txtObraSocial.getText()
                );
                PacienteDAO.insertar(nuevo);
            } else {
                // EDITAR
                paciente.setNombre(txtNombre.getText());
                paciente.setApellido(txtApellido.getText());
                paciente.setEdad(Integer.parseInt(txtEdad.getText()));
                paciente.setObraSocial(txtObraSocial.getText());

                PacienteDAO.actualizar(paciente);
            }

            cerrar();

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Datos inválidos").show();
        }
    }

    @FXML
    private void cancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtNombre.getScene().getWindow()).close();
    }
}
