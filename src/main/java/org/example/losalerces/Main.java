package org.example.losalerces;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.opencv.core.Core;

import java.io.IOException;
import java.util.Objects;

public class Main extends Application {
    static {
        try {
            System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
            System.out.println("OpenCV " + Core.VERSION + " cargado exitosamente.");
        } catch (UnsatisfiedLinkError e) {
            System.err.println("Error al cargar la biblioteca nativa de OpenCV: " + e);
            System.exit(1);
        }
    }
    @Override
    public void start(Stage stage) throws IOException {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Inicio.fxml"));
            Scene scene = new Scene(loader.load());
            stage.setTitle("Cargar Paciente");
            Image applicationIcon = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/img/logo.png")));
            stage.getIcons().add(applicationIcon);
            stage.setScene(scene);
            stage.show();
    }
}
