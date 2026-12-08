
package com.digitalmess;

import com.digitalmess.ui.MainLayout;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class DesktopApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        // Create the main application layout
        MainLayout mainLayout = new MainLayout(primaryStage);

        // Create the application scene
        Scene scene = new Scene(
                mainLayout.getView(),
                1200,
                800
        );

        // Configure application window
        primaryStage.setTitle("Digital Mess Detective");

        primaryStage.setScene(scene);

        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);

        // Display application
        primaryStage.show();
    }

    public static void main(String[] args) {

        launch(args);
    }
}
