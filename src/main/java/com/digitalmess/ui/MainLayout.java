
package com.digitalmess.ui;

import com.digitalmess.model.ScanResult;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainLayout {

    // Main application layout
    private final BorderPane root;

    // Main content area
    private final BorderPane contentArea;

    // Main application window
    private final Stage primaryStage;

    // Stores the latest scan result
    private ScanResult latestScanResult;

    // Functional navigation buttons
    private Button overviewButton;
    private Button scanButton;
    private Button duplicateButton;

    // Constructor
    public MainLayout(Stage primaryStage) {

        this.primaryStage = primaryStage;

        root = new BorderPane();
        contentArea = new BorderPane();

        // Create sidebar
        VBox sidebar = createSidebar();

        root.setLeft(sidebar);

        // Set main content area
        root.setCenter(contentArea);

        // Display Overview initially
        showOverview();
    }

    // Creates the navigation sidebar
    private VBox createSidebar() {

        VBox sidebar = new VBox(12);

        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setPadding(new Insets(25, 12, 25, 12));
        sidebar.setPrefWidth(210);
        sidebar.setMinWidth(210);
        sidebar.setMaxWidth(210);

        // Application logo
        Button logo = new Button("DM");

        logo.setPrefSize(48, 48);
        logo.setMinSize(48, 48);
        logo.setMaxSize(48, 48);

        logo.setStyle(
                "-fx-background-color: #6366F1;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 16px;" +
                "-fx-background-radius: 14px;" +
                "-fx-cursor: default;"
        );

        // Sidebar section heading
        Label sectionLabel = new Label("WORKSPACE");

        sectionLabel.setMaxWidth(Double.MAX_VALUE);
        sectionLabel.setPadding(new Insets(20, 10, 8, 10));

        sectionLabel.setStyle(
                "-fx-text-fill: #777789;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        // Navigation buttons
        overviewButton = createNavButton(
                "⌂",
                "Overview"
        );

        scanButton = createNavButton(
                "◎",
                "Scan Center"
        );

        duplicateButton = createNavButton(
                "⧉",
                "Duplicate Manager"
        );

        // Overview navigation
        overviewButton.setOnAction(
                event -> showOverview()
        );

        // Scan Center navigation
        scanButton.setOnAction(
                event -> showScanCenter()
        );

        // Duplicate Manager navigation
        duplicateButton.setOnAction(
                event -> showDuplicateManager()
        );

        // Add sidebar components
        sidebar.getChildren().addAll(
                logo,
                sectionLabel,
                overviewButton,
                scanButton,
                duplicateButton
        );

        sidebar.setStyle(
                "-fx-background-color: #20202A;"
        );

        return sidebar;
    }

    // Creates a reusable navigation button
    private Button createNavButton(
            String symbol,
            String title
    ) {

        Button button = new Button(
                symbol + "     " + title
        );

        button.setPrefHeight(46);
        button.setMinHeight(46);
        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(0, 14, 0, 14));

        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #A1A1AA;" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 10px;" +
                "-fx-cursor: hand;"
        );

        return button;
    }

    // Displays the Overview dashboard
    private void showOverview() {

        OverviewView overviewView = new OverviewView();

        Parent overviewContent =
                overviewView.createView(latestScanResult);

        contentArea.setCenter(overviewContent);

        // Reset dashboard scrolling to the top
        if (overviewContent instanceof ScrollPane scrollPane) {

            Platform.runLater(
                    () -> scrollPane.setVvalue(0)
            );
        }

        updateActiveButton(overviewButton);
    }

    // Displays Scan Center
    private void showScanCenter() {

        ScanCenterView scanCenterView = new ScanCenterView();

        contentArea.setCenter(
                scanCenterView.createView(
                        primaryStage,

                        // Receives and stores scan results
                        result -> {
                            latestScanResult = result;
                        }
                )
        );

        updateActiveButton(scanButton);
    }

    // Displays Duplicate Manager
    private void showDuplicateManager() {

        DuplicateManagerView duplicateManagerView =
                new DuplicateManagerView();

        contentArea.setCenter(
                duplicateManagerView.createView(
                        latestScanResult
                )
        );

        updateActiveButton(duplicateButton);
    }

    // Highlights the currently active navigation button
    private void updateActiveButton(Button activeButton) {

        Button[] buttons = {
                overviewButton,
                scanButton,
                duplicateButton
        };

        for (Button button : buttons) {

            button.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #A1A1AA;" +
                    "-fx-font-size: 13px;" +
                    "-fx-background-radius: 10px;" +
                    "-fx-cursor: hand;"
            );
        }

        activeButton.setStyle(
                "-fx-background-color: #39394A;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 10px;" +
                "-fx-cursor: hand;" +
                "-fx-font-weight: bold;"
        );
    }

    // Returns the complete application layout
    public Parent getView() {

        return root;
    }
}
