package org.example.losalerces;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.embed.swing.SwingFXUtils;
import javafx.stage.Stage;
import org.example.losalerces.model.Estudio;
import org.example.losalerces.model.Paciente;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Objects;

public class CamaraController {

    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    private Paciente paciente;
    private Estudio estudio;
    private String carpetaPaciente;
    private int contadorFotos = 1;

    private VideoCapture camera;
    private boolean running = false;
    private Mat lastFrame = new Mat();
    private String ultimaRutaFoto;

    @FXML private ImageView imageViewCamara;
    @FXML private ImageView imageViewFoto;
    @FXML private Button btnFoto;
    @FXML private Button btnFinalizar;
    @FXML private Label lblSinSenal;

    // =========================
    // INIT
    // =========================
    @FXML
    public void initialize() {
        btnFoto.setDisable(true);
        lblSinSenal.setVisible(true);
    }

    // =========================
    // PACIENTE
    // =========================
    public void setPaciente(Paciente paciente, Estudio estudio) {
        this.paciente = paciente;
        this.estudio= estudio;
        crearCarpetaPaciente();
        iniciarCamaraConReintentos();
    }

    private void crearCarpetaPaciente() {
        carpetaPaciente = System.getProperty("user.home")
                + File.separator + "Pictures"
                + File.separator + "LosAlerces"
                + File.separator + paciente.getApellido() + "_" + paciente.getNombre();

        new File(carpetaPaciente).mkdirs();
        estudio.setCarpeta(carpetaPaciente);
    }

    // =========================
    // CÁMARA (REINTENTOS)
    // =========================
    private void iniciarCamaraConReintentos() {
        new Thread(() -> {
            while (true) {
                camera = new VideoCapture(0, Videoio.CAP_DSHOW);

                if (camera.isOpened()) {
                    camera.set(Videoio.CAP_PROP_FRAME_WIDTH, 1280);
                    camera.set(Videoio.CAP_PROP_FRAME_HEIGHT, 720);
                    iniciarPreview();
                    return;
                }

                System.out.println("Esperando señal de video...");
                try { Thread.sleep(2000); } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    private void iniciarPreview() {
        running = true;

        Thread hilo = new Thread(() -> {
            Mat frame = new Mat();

            while (running) {
                if (camera.read(frame) && !frame.empty() && !esFrameNegro(frame)) {

                    frame.copyTo(lastFrame);

                    Imgproc.cvtColor(frame, frame, Imgproc.COLOR_BGR2RGB);
                    WritableImage fx = SwingFXUtils.toFXImage(
                            matToBufferedImage(frame), null
                    );

                    Platform.runLater(() -> {
                        imageViewCamara.setImage(fx);
                        lblSinSenal.setVisible(false);
                        btnFoto.setDisable(false);
                    });

                } else {
                    Platform.runLater(() -> {
                        lblSinSenal.setVisible(true);
                        btnFoto.setDisable(true);
                    });
                }

                try { Thread.sleep(30); } catch (InterruptedException ignored) {}
            }

            frame.release();
        });

        hilo.setDaemon(true);
        hilo.start();
    }

    // =========================
    // FOTO
    // =========================
    @FXML
    private void tomarFoto() {
        if (lastFrame.empty()) {
            mostrarError("Sin señal", "No hay imagen disponible");
            return;
        }

        String nombre = "foto_" + contadorFotos++ + ".jpg";
        ultimaRutaFoto = carpetaPaciente + File.separator + nombre;

        Mat foto = lastFrame.clone();
        Imgcodecs.imwrite(ultimaRutaFoto, foto);

        Imgproc.cvtColor(foto, foto, Imgproc.COLOR_BGR2RGB);
        imageViewFoto.setImage(
                SwingFXUtils.toFXImage(matToBufferedImage(foto), null)
        );

        foto.release();
    }

    // =========================
    // FINALIZAR
    // =========================
    @FXML
    private void finalizarEstudio() {
        stop();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("informe.fxml"));
            Stage stage = new Stage();
            stage.getIcons().add(new Image(
                    Objects.requireNonNull(getClass().getResourceAsStream("/img/logo.png"))
            ));
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Redactar Informe");

            InformeController controller = loader.getController();
            controller.setDatos(paciente, estudio,carpetaPaciente);

            stage.show();
            ((Stage) imageViewCamara.getScene().getWindow()).close();

        } catch (Exception e) {
            mostrarError("Error", e.getMessage());
        }
    }

    public void stop() {
        running = false;
        if (camera != null && camera.isOpened()) camera.release();
    }

    // =========================
    // UTIL
    // =========================
    private boolean esFrameNegro(Mat frame) {
        Mat gris = new Mat();
        Imgproc.cvtColor(frame, gris, Imgproc.COLOR_BGR2GRAY);
        double brillo = Core.mean(gris).val[0];
        gris.release();
        return brillo < 5;
    }

    private BufferedImage matToBufferedImage(Mat m) {
        int w = m.width(), h = m.height(), ch = m.channels();
        byte[] data = new byte[w * h * ch];
        m.get(0, 0, data);
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_3BYTE_BGR);
        img.getRaster().setDataElements(0, 0, w, h, data);
        return img;
    }

    private void mostrarError(String t, String m) {
        Alert a = new Alert(Alert.AlertType.ERROR, m);
        a.setTitle(t);
        a.setHeaderText(null);
        a.showAndWait();
    }
    // ========================= // ELIMINAR FOTO // =========================
    public void eliminarFoto(ActionEvent actionEvent) {
        imageViewFoto.setImage(null);
        if (ultimaRutaFoto != null) {
            File archivo = new File(ultimaRutaFoto);
            if (archivo.exists()) archivo.delete(); ultimaRutaFoto = null; }
    }
}

