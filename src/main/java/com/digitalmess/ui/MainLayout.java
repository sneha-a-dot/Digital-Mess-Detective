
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainLayout {

    private final BorderPane root;
    private final BorderPane contentArea;
    private final Stage primaryStage;

    private ScanResult latestScanResult;

    private Button overviewButton;
    private Button scanButton;
    private Button duplicateButton;

    private Button activeButton;

    private Label breadcrumbLabel;

    private static final String BACKGROUND = "#0B0D14";
    private static final String SIDEBAR = "#10131D";
    private static final String SURFACE = "#141824";
    private static final String TEXT_PRIMARY = "#F1F3F9";
    private static final String TEXT_SECONDARY = "#9299AB";
    private static final String ACCENT = "#8175F5";

    public MainLayout(Stage primaryStage) {

        this.primaryStage = primaryStage;

        root = new BorderPane();
        contentArea = new BorderPane();

        root.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        contentArea.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        VBox sidebar = createSidebar();

        BorderPane applicationArea = new BorderPane();

        applicationArea.setTop(createTopBar());
        applicationArea.setCenter(contentArea);

        root.setLeft(sidebar);
        root.setCenter(applicationArea);

        showOverview();
    }

    // --------------------------------------------------
    // SIDEBAR
    // --------------------------------------------------

    private VBox createSidebar() {

        VBox sidebar = new VBox(0);

        sidebar.setPrefWidth(250);
        sidebar.setMinWidth(230);
        sidebar.setMaxWidth(250);

        sidebar.setPadding(new Insets(28, 16, 20, 16));

        sidebar.setStyle(
                "-fx-background-color: " + SIDEBAR + ";" +
                "-fx-border-color: transparent #252A38 transparent transparent;" +
                "-fx-border-width: 0 1 0 0;"
        );

        // Brand identity

        HBox brand = new HBox(13);
        brand.setAlignment(Pos.CENTER_LEFT);
        brand.setPadding(new Insets(0, 8, 34, 8));

        Label logo = new Label("D");

        logo.setMinSize(46, 46);
        logo.setPrefSize(46, 46);
        logo.setMaxSize(46, 46);

        logo.setAlignment(Pos.CENTER);

        logo.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #9488FF, #6255D9);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 15px;"
        );

        VBox brandText = new VBox(3);

        Label brandName = new Label("DIGITAL MESS");
        brandName.setStyle(
                "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1.1px;"
        );

        Label brandSubtitle = new Label("DETECTIVE");
        brandSubtitle.setStyle(
                "-fx-text-fill: " + TEXT_SECONDARY + ";" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 2.5px;"
        );

        brandText.getChildren().addAll(
                brandName,
                brandSubtitle
        );

        brand.getChildren().addAll(
                logo,
                brandText
        );

        // Workspace section

        Label workspaceLabel = new Label("WORKSPACE");

        workspaceLabel.setPadding(
                new Insets(0, 10, 12, 10)
        );

        workspaceLabel.setStyle(
                "-fx-text-fill: #666E82;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1.5px;"
        );

        // Navigation

        VBox navigation = new VBox(7);

        overviewButton = createNavButton(
                "⌂",
                "Overview"
        );

        scanButton = createNavButton(
                "◎",
                "Scan Center"
        );

        duplicateButton = createNavButton(
                "▤",
                "Duplicate Manager"
        );

        overviewButton.setOnAction(
                event -> showOverview()
        );

        scanButton.setOnAction(
                event -> showScanCenter()
        );

        duplicateButton.setOnAction(
                event -> showDuplicateManager()
        );

        navigation.getChildren().addAll(
                overviewButton,
                scanButton,
                duplicateButton
        );

        // Sidebar bottom section

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox footer = new VBox(9);

        footer.setPadding(
                new Insets(18, 10, 0, 10)
        );

        Label footerLine = new Label(
                "YOUR STORAGE. YOUR CONTROL."
        );

        footerLine.setStyle(
                "-fx-text-fill: #737B8E;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1px;"
        );

        Label footerVersion = new Label(
                "DIGITAL MESS DETECTIVE"
        );

        footerVersion.setStyle(
                "-fx-text-fill: #454D60;" +
                "-fx-font-size: 9px;"
        );

        footer.getChildren().addAll(
                footerLine,
                footerVersion
        );

        sidebar.getChildren().addAll(
                brand,
                workspaceLabel,
                navigation,
                spacer,
                footer
        );

        return sidebar;
    }

    // --------------------------------------------------
    // NAVIGATION BUTTONS
    // --------------------------------------------------

    private Button createNavButton(
            String symbol,
            String title
    ) {

        Button button = new Button(title);

        Label icon = new Label(symbol);

        icon.setMinWidth(23);
        icon.setAlignment(Pos.CENTER);

        icon.setStyle(
                "-fx-text-fill: #969DB0;" +
                "-fx-font-size: 18px;"
        );

        button.setGraphic(icon);
        button.setGraphicTextGap(13);

        button.setPrefHeight(48);
        button.setMinHeight(48);
        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(Pos.CENTER_LEFT);

        button.setPadding(
                new Insets(0, 14, 0, 14)
        );

        button.setStyle(getInactiveButtonStyle());

        button.setOnMouseEntered(event -> {

            if (button != activeButton) {
                button.setStyle(getHoverButtonStyle());
            }
        });

        button.setOnMouseExited(event -> {

            if (button != activeButton) {
                button.setStyle(getInactiveButtonStyle());
            }
        });

        return button;
    }

    private String getInactiveButtonStyle() {

        return
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + TEXT_SECONDARY + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: normal;" +
                "-fx-background-radius: 11px;" +
                "-fx-cursor: hand;";
    }

    private String getHoverButtonStyle() {

        return
                "-fx-background-color: #1C2232;" +
                "-fx-text-fill: " + TEXT_PRIMARY + ";" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 11px;" +
                "-fx-cursor: hand;";
    }

    private String getActiveButtonStyle() {

        return
                "-fx-background-color: linear-gradient(to right, #292B48, #222438);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 11px;" +
                "-fx-border-color: #45416D;" +
                "-fx-border-width: 1px;" +
                "-fx-border-radius: 11px;" +
                "-fx-cursor: hand;";
    }

    // --------------------------------------------------
    // TOP BAR
    // --------------------------------------------------

    private HBox createTopBar() {

        HBox topBar = new HBox();

        topBar.setAlignment(Pos.CENTER_LEFT);

        topBar.setPadding(
                new Insets(19, 30, 19, 30)
        );

        topBar.setStyle(
                "-fx-background-color: " + BACKGROUND + ";" +
                "-fx-border-color: transparent transparent #252A38 transparent;" +
                "-fx-border-width: 0 0 1 0;"
        );

        // Breadcrumb

        breadcrumbLabel = new Label(
                "WORKSPACE    /    OVERVIEW"
        );

        breadcrumbLabel.setStyle(
                "-fx-text-fill: #A0A7B9;" +
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1px;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Local environment status

        HBox status = new HBox(9);

        status.setAlignment(Pos.CENTER);

        status.setPadding(
                new Insets(8, 13, 8, 13)
        );

        status.setStyle(
                "-fx-background-color: #171F25;" +
                "-fx-background-radius: 20px;" +
                "-fx-border-color: #263D35;" +
                "-fx-border-radius: 20px;"
        );

        Label statusDot = new Label("●");

        statusDot.setStyle(
                "-fx-text-fill: #54D69A;" +
                "-fx-font-size: 9px;"
        );

        Label statusText = new Label(
                "LOCAL ENVIRONMENT"
        );

        statusText.setStyle(
                "-fx-text-fill: #A5CDB8;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1px;"
        );

        status.getChildren().addAll(
                statusDot,
                statusText
        );

        topBar.getChildren().addAll(
                breadcrumbLabel,
                spacer,
                status
        );

        return topBar;
    }

    // --------------------------------------------------
    // PAGE NAVIGATION
    // --------------------------------------------------

    private void updatePageContext(String pageName) {

        breadcrumbLabel.setText(
                "WORKSPACE    /    " + pageName.toUpperCase()
        );
    }

    private void showOverview() {

        OverviewView overviewView = new OverviewView();

        Parent overviewContent =
                overviewView.createView(latestScanResult);

        contentArea.setCenter(overviewContent);

        if (overviewContent instanceof ScrollPane scrollPane) {

            Platform.runLater(
                    () -> scrollPane.setVvalue(0)
            );
        }

        updateActiveButton(overviewButton);
        updatePageContext("Overview");
    }

    private void showScanCenter() {

        ScanCenterView scanCenterView = new ScanCenterView();

        contentArea.setCenter(
                scanCenterView.createView(
                        primaryStage,
                        result -> {
                            latestScanResult = result;
                        }
                )
        );

        updateActiveButton(scanButton);
        updatePageContext("Scan Center");
    }

    private void showDuplicateManager() {

        DuplicateManagerView duplicateManagerView =
                new DuplicateManagerView();

        contentArea.setCenter(
                duplicateManagerView.createView(
                        latestScanResult
                )
        );

        updateActiveButton(duplicateButton);
        updatePageContext("Duplicate Manager");
    }

    // --------------------------------------------------
    // ACTIVE NAVIGATION STATE
    // --------------------------------------------------

    private void updateActiveButton(Button selectedButton) {

        Button[] buttons = {
                overviewButton,
                scanButton,
                duplicateButton
        };

        for (Button button : buttons) {

            button.setStyle(
                    getInactiveButtonStyle()
            );

            if (button.getGraphic() instanceof Label icon) {

                icon.setStyle(
                        "-fx-text-fill: #969DB0;" +
                        "-fx-font-size: 18px;"
                );
            }
        }

        activeButton = selectedButton;

        activeButton.setStyle(
                getActiveButtonStyle()
        );

        if (activeButton.getGraphic() instanceof Label icon) {

            icon.setStyle(
                    "-fx-text-fill: #A99FFF;" +
                    "-fx-font-size: 18px;"
            );
        }
    }

    // --------------------------------------------------
    // APPLICATION ROOT
    // --------------------------------------------------

    public Parent getView() {

        return root;
    }
}
