
package com.digitalmess.ui;

import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ScanService;
import com.digitalmess.service.ComputerScanService;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class ScanCenterView {

    // ---------------------------------------------------------
    // THEME
    // ---------------------------------------------------------

    private static final String BACKGROUND = "#080A13";
    private static final String SURFACE = "#111522";
    private static final String SURFACE_LIGHT = "#171D2D";
    private static final String BORDER = "#273047";

    private static final String PRIMARY = "#8177FF";
    private static final String TEAL = "#35C9AE";
    private static final String TEXT = "#F4F5FC";
    private static final String MUTED = "#929AAF";

    // ---------------------------------------------------------
    // SERVICES
    // ---------------------------------------------------------

    private final ScanService scanService = new ScanService();

    private final ComputerScanService computerScanService =
            new ComputerScanService();

    // ---------------------------------------------------------
    // STATE
    // ---------------------------------------------------------

    private Path selectedFolder;

    private Consumer<ScanResult> onScanCompleted;

    private AtomicBoolean cancellationRequested;

    // ---------------------------------------------------------
    // UI COMPONENTS
    // ---------------------------------------------------------

    private Label folderLabel;
    private Label folderStatusLabel;

    private Label statusLabel;
    private Label resultLabel;
    private Label statusBadge;

    private ProgressBar progressBar;

    private Button chooseFolderButton;
    private Button startScanButton;
    private Button computerScanButton;
    private Button cancelButton;

    private GridPane resultsGrid;

    private Label emptyResultsLabel;

    private final List<VBox> resultCards = new ArrayList<>();

    private int currentColumnCount = 0;

    // ---------------------------------------------------------
    // MAIN VIEW
    // ---------------------------------------------------------

    public Parent createView(
            Stage primaryStage,
            Consumer<ScanResult> onScanCompleted
    ) {

        this.onScanCompleted = onScanCompleted;

        VBox header = createHeader();

        VBox folderCard = createFolderCard(primaryStage);

        VBox scanActions = createScanActions();

        VBox progressCard = createProgressCard();

        VBox resultsSection = createResultsSection();

        VBox content = new VBox(
                25,
                header,
                folderCard,
                scanActions,
                progressCard,
                resultsSection
        );

        content.setPadding(new Insets(32, 34, 36, 34));
        content.setFillWidth(true);

        content.setStyle(
                "-fx-background-color: " + BACKGROUND + ";"
        );

        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background: " + BACKGROUND + ";" +
                "-fx-background-color: " + BACKGROUND + ";" +
                "-fx-border-color: transparent;"
        );

        BorderPane screen = new BorderPane();

        screen.setCenter(scrollPane);

        return screen;
    }

    // ---------------------------------------------------------
    // HEADER
    // ---------------------------------------------------------

    private VBox createHeader() {

        Label eyebrow = new Label("STORAGE INTELLIGENCE  /  ANALYSIS");

        eyebrow.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + PRIMARY + ";" +
                "-fx-letter-spacing: 1.4px;"
        );

        Label heading = new Label("Scan Center");

        heading.setStyle(
                "-fx-font-size: 30px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";"
        );

        Label subtitle = new Label(
                "Explore your digital environment and understand where your storage goes."
        );

        subtitle.setWrapText(true);

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: " + MUTED + ";"
        );

        VBox header = new VBox(
                9,
                eyebrow,
                heading,
                subtitle
        );

        return header;
    }

    // ---------------------------------------------------------
    // FOLDER SELECTION
    // ---------------------------------------------------------

    private VBox createFolderCard(Stage primaryStage) {

        Label sectionLabel = createEyebrow(
                "SCAN CONFIGURATION"
        );

        Label heading = new Label("Choose your scan location");

        heading.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";"
        );

        Label description = new Label(
                "Scan an individual folder or analyse your common computer folders."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED + ";"
        );

        Label folderIcon = new Label("▣");

        folderIcon.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-text-fill: " + PRIMARY + ";"
        );

        folderLabel = new Label("No folder selected");

        folderLabel.setWrapText(true);

        folderLabel.setMaxWidth(Double.MAX_VALUE);

        folderLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";"
        );

        folderStatusLabel = new Label(
                "Select a folder to enable individual scanning."
        );

        folderStatusLabel.setWrapText(true);

        folderStatusLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: " + MUTED + ";"
        );

        VBox folderDetails = new VBox(
                5,
                folderLabel,
                folderStatusLabel
        );

        HBox folderInformation = new HBox(
                15,
                folderIcon,
                folderDetails
        );

        folderInformation.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(
                folderDetails,
                Priority.ALWAYS
        );

        chooseFolderButton = createButton(
                "Choose Folder",
                PRIMARY,
                "#FFFFFF"
        );

        chooseFolderButton.setOnAction(
                event -> chooseFolder(primaryStage)
        );

        HBox folderSelection = new HBox(
                18,
                folderInformation,
                chooseFolderButton
        );

        folderSelection.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(
                folderInformation,
                Priority.ALWAYS
        );

        VBox card = new VBox(
                11,
                sectionLabel,
                heading,
                description,
                folderSelection
        );

        card.setPadding(new Insets(24));

        applyCardStyle(card);

        return card;
    }

    // ---------------------------------------------------------
    // SCAN ACTIONS
    // ---------------------------------------------------------

    private VBox createScanActions() {

        Label sectionLabel = createEyebrow(
                "AVAILABLE OPERATIONS"
        );

        startScanButton = createButton(
                "Scan Selected Folder",
                PRIMARY,
                "#FFFFFF"
        );

        startScanButton.setDisable(true);

        startScanButton.setOnAction(
                event -> startScanning(false)
        );

        computerScanButton = createButton(
                "Scan Entire Computer",
                TEAL,
                "#071A18"
        );

        computerScanButton.setOnAction(
                event -> startScanning(true)
        );

        cancelButton = createButton(
                "Cancel Scan",
                "#30202D",
                "#F0A4C4"
        );

        cancelButton.setDisable(true);

        cancelButton.setOnAction(
                event -> requestCancellation()
        );

        FlowPane buttons = new FlowPane(
                12,
                12,
                startScanButton,
                computerScanButton,
                cancelButton
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox section = new VBox(
                12,
                sectionLabel,
                buttons
        );

        return section;
    }

    // ---------------------------------------------------------
    // PROGRESS PANEL
    // ---------------------------------------------------------

    private VBox createProgressCard() {

        Label sectionLabel = createEyebrow(
                "LIVE SYSTEM ACTIVITY"
        );

        Label heading = new Label("Scanning progress");

        heading.setStyle(
                "-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";"
        );

        statusBadge = new Label("WAITING");

        updateStatusBadge("WAITING");

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox headingRow = new HBox(
                12,
                heading,
                spacer,
                statusBadge
        );

        headingRow.setAlignment(Pos.CENTER_LEFT);

        progressBar = new ProgressBar(0);

        progressBar.setMaxWidth(Double.MAX_VALUE);

        progressBar.setPrefHeight(12);

        progressBar.setStyle(
                "-fx-accent: " + PRIMARY + ";"
        );

        statusLabel = new Label(
                "Choose a scan operation to begin analysing your storage."
        );

        statusLabel.setWrapText(true);

        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED + ";"
        );

        resultLabel = new Label("");

        resultLabel.setWrapText(true);

        resultLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + TEXT + ";"
        );

        VBox card = new VBox(
                16,
                sectionLabel,
                headingRow,
                progressBar,
                statusLabel,
                resultLabel
        );

        card.setPadding(new Insets(24));

        applyCardStyle(card);

        return card;
    }

    // ---------------------------------------------------------
    // RESULTS SECTION
    // ---------------------------------------------------------

    private VBox createResultsSection() {

        Label sectionLabel = createEyebrow(
                "ANALYSIS SUMMARY"
        );

        Label heading = new Label("Scan results");

        heading.setStyle(
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";"
        );

        Label subtitle = new Label(
                "Your storage insights and scan findings will appear here."
        );

        subtitle.setWrapText(true);

        subtitle.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED + ";"
        );

        resultsGrid = new GridPane();

        resultsGrid.setHgap(15);
        resultsGrid.setVgap(15);

        emptyResultsLabel = new Label(
                "No scan results yet. Run your first scan to discover files, folders, and storage usage."
        );

        emptyResultsLabel.setWrapText(true);

        emptyResultsLabel.setMaxWidth(Double.MAX_VALUE);

        emptyResultsLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED + ";" +
                "-fx-background-color: " + SURFACE + ";" +
                "-fx-background-radius: 12px;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 12px;" +
                "-fx-padding: 22px;"
        );

        resultsGrid.add(
                emptyResultsLabel,
                0,
                0
        );

        resultsGrid.widthProperty().addListener(
                (observable, oldWidth, newWidth) -> {

                    if (resultCards.isEmpty()) {
                        return;
                    }

                    int columns =
                            newWidth.doubleValue() < 680 ? 1 : 2;

                    if (columns != currentColumnCount) {
                        rearrangeResultCards(columns);
                    }
                }
        );

        VBox section = new VBox(
                10,
                sectionLabel,
                heading,
                subtitle,
                resultsGrid
        );

        return section;
    }

    // ---------------------------------------------------------
    // FOLDER DIALOG
    // ---------------------------------------------------------

    private void chooseFolder(Stage stage) {

        DirectoryChooser directoryChooser =
                new DirectoryChooser();

        directoryChooser.setTitle(
                "Select Folder to Scan"
        );

        File selectedDirectory =
                directoryChooser.showDialog(stage);

        if (selectedDirectory != null) {

            selectedFolder = selectedDirectory.toPath();

            folderLabel.setText(
                    selectedFolder.toString()
            );

            folderStatusLabel.setText(
                    "Folder selected and ready for analysis."
            );

            startScanButton.setDisable(false);

            statusLabel.setText(
                    "Your selected folder is ready to scan."
            );

            updateStatusBadge("READY");

            resultLabel.setText("");

            progressBar.setProgress(0);

            clearPreviousResults();
        }
    }

    // ---------------------------------------------------------
    // CLEAR OLD RESULTS
    // ---------------------------------------------------------

    private void clearPreviousResults() {

        resultCards.clear();

        resultsGrid.getChildren().clear();

        resultsGrid.getColumnConstraints().clear();

        currentColumnCount = 0;

        resultsGrid.add(
                emptyResultsLabel,
                0,
                0
        );
    }

    // ---------------------------------------------------------
    // START SCANNING
    // ---------------------------------------------------------

    private void startScanning(boolean scanEntireComputer) {

        if (!scanEntireComputer && selectedFolder == null) {
            return;
        }

        cancellationRequested =
                new AtomicBoolean(false);

        Task<ScanResult> scanTask = new Task<>() {

            @Override
            protected ScanResult call() throws Exception {

                if (scanEntireComputer) {

                    updateMessage(
                            "Discovering common computer folders..."
                    );

                } else {

                    updateMessage(
                            "Starting selected-folder scan..."
                    );
                }

                Consumer<ScanService.ScanProgress> progressListener =
                        progress -> {

                            Path currentPath =
                                    progress.currentPath();

                            String currentName =
                                    currentPath == null
                                            ? "Preparing..."
                                            : currentPath.getFileName() == null
                                                    ? currentPath.toString()
                                                    : currentPath.getFileName().toString();

                            updateMessage(
                                    "Processed: "
                                            + progress.totalProcessed()
                                            + " | Files: "
                                            + progress.processedFiles()
                                            + " | Folders: "
                                            + progress.processedFolders()
                                            + " | Current: "
                                            + currentName
                            );

                            updateProgress(-1, 1);
                        };

                if (scanEntireComputer) {

                    return computerScanService.scanComputer(
                            progressListener,
                            cancellationRequested
                    );

                } else {

                    return scanService.scanFolder(
                            selectedFolder,
                            progressListener,
                            cancellationRequested
                    );
                }
            }
        };

        // Disable controls during scanning.

        chooseFolderButton.setDisable(true);

        startScanButton.setDisable(true);

        computerScanButton.setDisable(true);

        cancelButton.setDisable(false);

        updateStatusBadge("SCANNING");

        resultLabel.setText("");

        if (scanEntireComputer) {

            folderStatusLabel.setText(
                    "Scanning common computer folders."
            );

            statusLabel.setText(
                    "Preparing to scan your computer..."
            );

        } else {

            folderStatusLabel.setText(
                    "Scanning: " + selectedFolder
            );

            statusLabel.setText(
                    "Preparing to scan the selected folder..."
            );
        }

        statusLabel.textProperty().bind(
                scanTask.messageProperty()
        );

        progressBar.progressProperty().bind(
                scanTask.progressProperty()
        );

        // Successful scan.

        scanTask.setOnSucceeded(event -> {

            ScanResult result = scanTask.getValue();

            statusLabel.textProperty().unbind();

            progressBar.progressProperty().unbind();

            progressBar.setProgress(1);

            displayResults(result);

            if (onScanCompleted != null) {
                onScanCompleted.accept(result);
            }

            restoreControls();
        });

        // Failed scan.

        scanTask.setOnFailed(event -> {

            statusLabel.textProperty().unbind();

            progressBar.progressProperty().unbind();

            Throwable error = scanTask.getException();

            updateStatusBadge("FAILED");

            statusLabel.setText(
                    "Scanning failed. Please review the error below."
            );

            resultLabel.setText(
                    error == null
                            ? "An unknown error occurred."
                            : error.getMessage()
            );

            progressBar.setProgress(0);

            restoreControls();
        });

        Thread scanningThread = new Thread(scanTask);

        scanningThread.setName(
                scanEntireComputer
                        ? "DigitalMess-Computer-Scanning-Thread"
                        : "DigitalMess-Folder-Scanning-Thread"
        );

        scanningThread.setDaemon(true);

        scanningThread.start();
    }

    // ---------------------------------------------------------
    // CANCELLATION
    // ---------------------------------------------------------

    private void requestCancellation() {

        if (cancellationRequested != null) {

            cancellationRequested.set(true);

            cancelButton.setDisable(true);

            updateStatusBadge("CANCELLING");

            statusLabel.setText(
                    "Cancellation requested. Finishing the current operation..."
            );
        }
    }

    // ---------------------------------------------------------
    // DISPLAY RESULTS
    // ---------------------------------------------------------

    private void displayResults(ScanResult result) {

        switch (result.getScanStatus()) {

            case COMPLETED -> {

                updateStatusBadge("COMPLETED");

                statusLabel.setText(
                        "Your scan completed successfully."
                );
            }

            case PARTIALLY_COMPLETED -> {

                updateStatusBadge("PARTIAL");

                statusLabel.setText(
                        "Scan partially completed. Some items could not be accessed."
                );
            }

            case FAILED -> {

                updateStatusBadge("FAILED");

                statusLabel.setText(
                        "Scan failed."
                );
            }

            case CANCELLED -> {

                updateStatusBadge("CANCELLED");

                statusLabel.setText(
                        "Scan cancelled. Partial results are available."
                );
            }
        }

        resultLabel.setText(
                "Files: " + result.getTotalFiles()
                        + "   |   Folders: " + result.getTotalFolders()
                        + "   |   Errors: " + result.getScanErrorsCount()
        );

        resultCards.clear();

        resultCards.add(
                createMetricCard(
                        "Total Files",
                        String.valueOf(result.getTotalFiles()),
                        "Files analysed",
                        PRIMARY
                )
        );

        resultCards.add(
                createMetricCard(
                        "Total Folders",
                        String.valueOf(result.getTotalFolders()),
                        "Folders analysed",
                        TEAL
                )
        );

        resultCards.add(
                createMetricCard(
                        "Storage Used",
                        formatStorage(result.getTotalStorage()),
                        "Total space occupied",
                        "#E9B66B"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Scan Errors",
                        String.valueOf(result.getScanErrorsCount()),
                        "Access or analysis errors",
                        "#F080A6"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Duplicate Files",
                        String.valueOf(result.getDuplicateFiles()),
                        "Repeated file content",
                        "#A68BFF"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Large Files",
                        String.valueOf(result.getLargeFiles()),
                        "Files at least 1 MB",
                        "#61B6ED"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Empty Files",
                        String.valueOf(result.getEmptyFiles()),
                        "Files containing no data",
                        "#E6A36D"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Hidden Files",
                        String.valueOf(result.getHiddenFiles()),
                        "Hidden files detected",
                        "#75C7C0"
                )
        );

        int columns =
                resultsGrid.getWidth() < 680 ? 1 : 2;

        rearrangeResultCards(columns);
    }

    // ---------------------------------------------------------
    // RESPONSIVE RESULTS GRID
    // ---------------------------------------------------------

    private void rearrangeResultCards(int columns) {

        if (resultCards.isEmpty()) {
            return;
        }

        resultsGrid.getChildren().clear();

        resultsGrid.getColumnConstraints().clear();

        currentColumnCount = columns;

        for (int i = 0; i < columns; i++) {

            ColumnConstraints constraints =
                    new ColumnConstraints();

            constraints.setPercentWidth(
                    100.0 / columns
            );

            constraints.setHgrow(
                    Priority.ALWAYS
            );

            resultsGrid.getColumnConstraints().add(
                    constraints
            );
        }

        for (int index = 0; index < resultCards.size(); index++) {

            int column = index % columns;

            int row = index / columns;

            VBox card = resultCards.get(index);

            resultsGrid.add(
                    card,
                    column,
                    row
            );
        }
    }

    // ---------------------------------------------------------
    // RESULT METRIC CARD
    // ---------------------------------------------------------

    private VBox createMetricCard(
            String title,
            String value,
            String description,
            String accent
    ) {

        Label accentLabel = new Label("●");

        accentLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: " + accent + ";"
        );

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED + ";"
        );

        HBox titleRow = new HBox(
                8,
                accentLabel,
                titleLabel
        );

        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label valueLabel = new Label(value);

        valueLabel.setWrapText(true);

        valueLabel.setStyle(
                "-fx-font-size: 25px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT + ";"
        );

        Label descriptionLabel = new Label(description);

        descriptionLabel.setWrapText(true);

        descriptionLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: " + MUTED + ";"
        );

        VBox card = new VBox(
                12,
                titleRow,
                valueLabel,
                descriptionLabel
        );

        card.setPadding(new Insets(20));

        card.setMinHeight(130);

        card.setMaxWidth(Double.MAX_VALUE);

        GridPane.setHgrow(
                card,
                Priority.ALWAYS
        );

        applyCardStyle(card);

        return card;
    }

    // ---------------------------------------------------------
    // SHARED UI HELPERS
    // ---------------------------------------------------------

    private Label createEyebrow(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + PRIMARY + ";" +
                "-fx-letter-spacing: 1px;"
        );

        return label;
    }

    private Button createButton(
            String text,
            String background,
            String foreground
    ) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: " + background + ";" +
                "-fx-text-fill: " + foreground + ";" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 13px 19px;" +
                "-fx-cursor: hand;"
        );

        button.setMinHeight(43);

        return button;
    }

    private void applyCardStyle(VBox card) {

        card.setStyle(
                "-fx-background-color: " + SURFACE + ";" +
                "-fx-background-radius: 15px;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 15px;"
        );
    }

    private void updateStatusBadge(String status) {

        statusBadge.setText(status);

        String background;
        String foreground;

        switch (status) {

            case "READY" -> {
                background = "#18382F";
                foreground = "#65D9B4";
            }

            case "SCANNING" -> {
                background = "#29254C";
                foreground = "#AAA1FF";
            }

            case "CANCELLING" -> {
                background = "#44331E";
                foreground = "#F1C47A";
            }

            case "COMPLETED" -> {
                background = "#18382F";
                foreground = "#65D9B4";
            }

            case "PARTIAL" -> {
                background = "#44331E";
                foreground = "#F1C47A";
            }

            case "FAILED" -> {
                background = "#482532";
                foreground = "#F28BAA";
            }

            case "CANCELLED" -> {
                background = "#34313F";
                foreground = "#C3B8D9";
            }

            default -> {
                background = "#29254C";
                foreground = "#AAA1FF";
            }
        }

        statusBadge.setStyle(
                "-fx-background-color: " + background + ";" +
                "-fx-text-fill: " + foreground + ";" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 20px;" +
                "-fx-padding: 6px 11px;"
        );
    }

    // ---------------------------------------------------------
    // STORAGE FORMATTING
    // ---------------------------------------------------------

    private String formatStorage(long bytes) {

        if (bytes < 1024) {
            return bytes + " B";
        }

        double size = bytes;

        String[] units = {
                "B", "KB", "MB", "GB", "TB"
        };

        int unitIndex = 0;

        while (size >= 1024 && unitIndex < units.length - 1) {

            size /= 1024;

            unitIndex++;
        }

        return String.format(
                "%.2f %s",
                size,
                units[unitIndex]
        );
    }

    // ---------------------------------------------------------
    // RESTORE CONTROLS
    // ---------------------------------------------------------

    private void restoreControls() {

        chooseFolderButton.setDisable(false);

        startScanButton.setDisable(
                selectedFolder == null
        );

        computerScanButton.setDisable(false);

        cancelButton.setDisable(true);

        if (selectedFolder != null) {

            folderStatusLabel.setText(
                    "Folder selected: ready for another scan."
            );

        } else {

            folderStatusLabel.setText(
                    "You can select a folder or scan your computer."
            );
        }
    }
}
