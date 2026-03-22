package org.example.losalerces;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.losalerces.db.PacienteDAO;
import org.example.losalerces.model.Paciente;

public class InicioController {

    @FXML private TableView<Paciente> tablaPacientes;
    @FXML private TableColumn<Paciente, String> colApellido;
    @FXML private TableColumn<Paciente, String> colNombre;
    @FXML private TableColumn<Paciente, Integer> colEdad;
    @FXML private TableColumn<Paciente, String> colObra;

    @FXML
    public void initialize() {
        colApellido.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApellido()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEdad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getEdad()).asObject());
        colObra.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getObraSocial()));

        tablaPacientes.getItems().setAll(PacienteDAO.listar());
    }

    @FXML
    private void nuevoPaciente() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("datos_pacientes.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nuevo Paciente");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            stage.showAndWait();

            // Al cerrar, recargar la tabla
            tablaPacientes.getItems().setAll(PacienteDAO.listar());

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Error al abrir formulario de paciente\n" + e.getMessage()).show();
        }
    }


    @FXML
    private void nuevoEstudio() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un paciente").show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("Estudio.fxml")
            );
            Stage stage = new Stage();
            stage.setTitle("Nuevo Estudio");
            stage.setScene(new Scene(loader.load()));

            EstudioController controller = loader.getController();
            controller.setPaciente(seleccionado);

            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }

    @FXML
    private void editarPaciente() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un paciente").show();
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("datos_pacientes.fxml")
            );
            Stage stage = new Stage();
            stage.setTitle("Editar Paciente");
            stage.setScene(new Scene(loader.load()));

            DatosPacienteController controller = loader.getController();
            controller.setPaciente(seleccionado); // EDICIÓN

            stage.showAndWait();
            cargarPacientes(); // refrescar

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }
    private void cargarPacientes() {
        tablaPacientes.getItems().setAll(
                PacienteDAO.listar()
        );
    }

    @FXML
    private void eliminarPaciente() {
        Paciente seleccionado = tablaPacientes.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            new Alert(Alert.AlertType.WARNING, "Seleccione un paciente").show();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar");
        confirm.setHeaderText("Eliminar paciente");
        confirm.setContentText(
                "¿Está seguro de eliminar a "
                        + seleccionado.getApellido() + ", "
                        + seleccionado.getNombre() + "?"
        );

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        try {
            PacienteDAO.eliminar(seleccionado.getId());
            cargarPacientes();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "No se pudo eliminar el paciente.\n" +
                            "Puede tener estudios asociados."
            ).show();
        }
    }

}
