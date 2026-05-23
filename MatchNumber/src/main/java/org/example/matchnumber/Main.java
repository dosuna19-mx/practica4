package org.example.matchnumber;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * MainApp
 * Entry point of the JavaFX application.
 * Initializes the primary Stage and launches the setup screen.
 * @author Cecilia M. Curlango Rosas
 * @version 01 2026
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("The Match Number");
        primaryStage.setResizable(false);

        // Show the setup screen first
        GameSetupView setupView = new GameSetupView(primaryStage);
        setupView.mostrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}