package org.example.losalerces;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import org.example.losalerces.model.Estudio;
import org.example.losalerces.model.Paciente;
import org.example.losalerces.pdf.InformePDFGenerator;

import java.awt.*;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.Map;

public class InformeController {

    // ===== FXML =====
    @FXML
    private VBox boxCampos;

    @FXML
    private FlowPane panelImagenes;

    @FXML
    private Label lblTituloInforme;
    @FXML
    private CheckBox chkTerapeutica;


    // ===== DATOS =====
    private Paciente paciente;
    private Estudio estudio;
    private String carpetaPaciente;

    // Campos texto
    private final Map<String, TextArea> camposTexto = new LinkedHashMap<>();

    // Imágenes seleccionadas
    private final Map<File, CheckBox> imagenesSeleccionadas = new HashMap<>();

    // ===== INICIALIZACIÓN =====
    public void setDatos(Paciente paciente, Estudio estudio,String carpetaPaciente) {
        this.paciente = paciente;
        this.estudio = estudio;
        this.carpetaPaciente = carpetaPaciente;
        configurarTituloInforme();
        cargarCampos();
        cargarImagenes();
    }

    private void configurarTituloInforme() {

        String tipo = estudio.getTipoEstudio().toLowerCase();

        if (tipo.contains("colon")) {
            lblTituloInforme.setText("Informe Colonoscopia");
        } else if (tipo.contains("gastro")) {
            lblTituloInforme.setText("Informe Gastroduodenoscopia");
        } else {
            lblTituloInforme.setText("Informe Endoscópico");
        }
    }

    // ===== CAMPOS DINÁMICOS =====
    private void cargarCampos() {

        boxCampos.getChildren().clear();
        camposTexto.clear();

        if (estudio.getTipoEstudio().equalsIgnoreCase("Gastroduodenoscopia")) {
            agregarCampo("Esófago");
            agregarCampo("Estómago");
            agregarCampo("Duodeno");
            agregarCampo("Impresión Diagnóstica");
        } else {
            agregarCampo("Tacto Rectal");
            agregarCampo("Recto-sigma");
            agregarCampo("Colon");
            agregarCampo("Impresión Diagnóstica");
        }
    }

    private void agregarCampo(String titulo) {
        Label lbl = new Label(titulo);
        lbl.setStyle("-fx-font-weight: bold;");

        TextArea area = new TextArea();
        area.setPrefRowCount(3);
        area.setWrapText(true);

        boxCampos.getChildren().addAll(lbl, area);
        camposTexto.put(titulo, area);
    }

    // ===== CARGA DE IMÁGENES =====
    private void cargarImagenes() {

        panelImagenes.getChildren().clear();
        imagenesSeleccionadas.clear();

        File carpeta = new File(carpetaPaciente);
        File[] fotos = carpeta.listFiles(f ->
                f.isFile() && f.getName().toLowerCase().matches(".*\\.(jpg|jpeg|png)")
        );

        if (fotos == null) return;

        for (File foto : fotos) {

            Image img = new Image(
                    foto.toURI().toString(),
                    120, 90,
                    true,
                    true
            );

            ImageView imageView = new ImageView(img);

            CheckBox check = new CheckBox("Incluir");
            check.setSelected(true);

            VBox box = new VBox(5, imageView, check);
            box.setAlignment(Pos.CENTER);

            panelImagenes.getChildren().add(box);
            imagenesSeleccionadas.put(foto, check);
        }
    }

    // ===== GENERAR PDF =====
    @FXML
    private void generarInforme() {

        try {
            // Texto del informe
            Map<String, String> informe = new LinkedHashMap<>();

            for (Map.Entry<String, TextArea> entry : camposTexto.entrySet()) {
                String texto = entry.getValue().getText();
                if (texto != null && !texto.trim().isEmpty()) {
                    informe.put(entry.getKey(), texto.trim());
                }
            }

            // Imágenes seleccionadas
            Map<File, Boolean> imagenes = new LinkedHashMap<>();
            for (Map.Entry<File, CheckBox> entry : imagenesSeleccionadas.entrySet()) {
                if (entry.getValue().isSelected()) {
                    imagenes.put(entry.getKey(), true);
                }
            }
            boolean esTerapeutica = chkTerapeutica.isSelected();
            File pdfGenerado = InformePDFGenerator.generarInforme(
                    paciente,
                    estudio,
                    informe,
                    esTerapeutica,
                    imagenes
            );
            Desktop.getDesktop().open(pdfGenerado);


            cerrarVentana();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al generar el informe", e.getMessage());
        }
    }

    private void cerrarVentana() {
        Stage stage = (Stage) boxCampos.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
