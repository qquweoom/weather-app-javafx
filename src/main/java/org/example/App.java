package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import java.util.Locale;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            Locale.setDefault(new Locale("pl", "PL"));

            Parent root = FXMLLoader.load(getClass().getResource("/org/example/views/main.fxml"));

            Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

            Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());

            scene.getStylesheets().add(getClass().getResource("/org/example/views/styles.css").toExternalForm());

            primaryStage.setX(screenBounds.getMinX());
            primaryStage.setY(screenBounds.getMinY());
            primaryStage.setWidth(screenBounds.getWidth());
            primaryStage.setHeight(screenBounds.getHeight());

            primaryStage.setScene(scene);
            primaryStage.setTitle("Aplikacja pogodowa z wykorzystaniem Open-Meteo API");
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
