package org.example.losalerces;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.example.losalerces.model.Estudio;
import org.example.losalerces.model.Paciente;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class EstudioController {
    @FXML
    private TextArea txtMotivo;
    @FXML
    private ComboBox<String> cbTipoEstudio;

    private Paciente paciente;

    @FXML
    public void initialize() {
        cbTipoEstudio.getItems().addAll(
                "Colonoscopia",
                "Gastroduodenoscopia",
                "Endoscópica"
        );
    }

    public void comenzar() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/org/example/losalerces/Cam.fxml")
            );

            Parent root = loader.load();
            String fecha_actual =LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Estudio estudio = new Estudio(paciente.getId(),cbTipoEstudio.getValue(),txtMotivo.getText(),fecha_actual);
            CamaraController camaraController = loader.getController();
            camaraController.setPaciente(paciente , estudio);

            Stage stage = new Stage();
            Image applicationIcon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/img/logo.png")));
            stage.getIcons().add(applicationIcon);
            stage.setTitle("Estudio - " + paciente.getApellido() +" "+ paciente.getNombre());
            stage.setScene(new Scene(root));
            stage.show();

            ((Stage) txtMotivo.getScene().getWindow()).close();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error", "No se pudo abrir la cámara");
        }
    }


    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }
    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
