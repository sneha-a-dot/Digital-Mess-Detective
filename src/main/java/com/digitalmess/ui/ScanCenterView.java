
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
import javafx.scene.layout.Priority;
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

    // Existing single-folder scanning service
    private final ScanService scanService = new ScanService();

    // Service for scanning common computer folders
    private final ComputerScanService computerScanService =
            new ComputerScanService();

    // Selected folder
    private Path selectedFolder;

    // Sends completed results to MainLayout
    private Consumer<ScanResult> onScanCompleted;

    // UI components
    private Label folderLabel;
    private Label statusLabel;
    private Label resultLabel;
    private Label statusBadge;

    private ProgressBar progressBar;

    private Button chooseFolderButton;
    private Button startScanButton;
    private Button computerScanButton;
    private Button cancelButton;

    // Cancellation flag
    private AtomicBoolean cancellationRequested;

    // Results grid
    private GridPane resultsGrid;

    // Stores result cards independently of the grid layout
    private final List<VBox> resultCards = new ArrayList<>();

    // Stores the current number of result columns
    private int currentColumnCount = 0;

    // Empty-state message
    private Label emptyResultsLabel;

    // Creates the Scan Center screen
    public Parent createView(
            Stage primaryStage,
            Consumer<ScanResult> onScanCompleted
    ) {

        this.onScanCompleted = onScanCompleted;

        // 1. Main heading
        Label heading = new Label("Scan Center");

        heading.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #F5F5F7;"
        );

        Label subtitle = new Label(
                "Analyse your computer or select an individual folder."
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #A1A1AA;"
        );

        VBox header = new VBox(8, heading, subtitle);

        // 2. Folder selection card
        VBox folderCard = createFolderCard(primaryStage);

        // 3. Scan controls
        FlowPane buttonSection = createScanButtons();

        // 4. Progress card
        VBox progressCard = createProgressCard();

        // 5. Results heading
        Label resultsHeading = new Label("Scan Results");

        resultsHeading.setStyle(
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #F5F5F7;"
        );

        // 6. Responsive results grid
        resultsGrid = new GridPane();

        resultsGrid.setHgap(16);
        resultsGrid.setVgap(16);

        emptyResultsLabel = new Label(
                "Your scan results will appear here after scanning."
        );

        emptyResultsLabel.setWrapText(true);

        emptyResultsLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #A1A1AA;"
        );

        resultsGrid.add(emptyResultsLabel, 0, 0);

        // Watch available width and adjust result columns
        resultsGrid.widthProperty().addListener(
                (observable, oldWidth, newWidth) -> {

                    if (resultCards.isEmpty()) {
                        return;
                    }

                    int columns =
                            newWidth.doubleValue() < 700 ? 1 : 2;

                    if (columns != currentColumnCount) {
                        rearrangeResultCards(columns);
                    }
                }
        );

        // 7. Main content
        VBox content = new VBox(
                24,
                header,
                folderCard,
                buttonSection,
                progressCard,
                resultsHeading,
                resultsGrid
        );

        content.setPadding(new Insets(30));
        content.setFillWidth(true);

        content.setStyle(
                "-fx-background-color: #17171F;"
        );

        // 8. Scrollable screen
        ScrollPane scrollPane = new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background: #17171F;" +
                "-fx-background-color: #17171F;" +
                "-fx-border-color: transparent;"
        );

        BorderPane screen = new BorderPane();

        screen.setCenter(scrollPane);

        return screen;
    }

    // Creates the folder selection card
    private VBox createFolderCard(Stage primaryStage) {

        Label heading = new Label("Scan a Selected Folder");

        heading.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFFFFF;"
        );

        Label folderIcon = new Label("📁");

        folderIcon.setStyle(
                "-fx-font-size: 25px;"
        );

        folderLabel = new Label("No folder selected");

        folderLabel.setWrapText(true);
        folderLabel.setPrefWidth(300);
        folderLabel.setMaxWidth(500);

        folderLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #A1A1AA;"
        );

        chooseFolderButton = new Button("Choose Folder");

        chooseFolderButton.setStyle(
                "-fx-background-color: #39394A;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 12px 18px;" +
                "-fx-cursor: hand;"
        );

        chooseFolderButton.setOnAction(
                event -> chooseFolder(primaryStage)
        );

        FlowPane folderControls = new FlowPane(
                14,
                12,
                folderIcon,
                folderLabel,
                chooseFolderButton
        );

        folderControls.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(
                16,
                heading,
                folderControls
        );

        card.setPadding(new Insets(24));

        applyCardStyle(card);

        return card;
    }

    // Creates all scanning buttons
    private FlowPane createScanButtons() {

        // Selected folder scan button
        startScanButton = new Button("Scan Selected Folder");

        startScanButton.setDisable(true);

        startScanButton.setStyle(
                "-fx-background-color: #6366F1;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 13px 20px;" +
                "-fx-cursor: hand;"
        );

        startScanButton.setOnAction(
                event -> startScanning(false)
        );

        // Entire computer scan button
        computerScanButton = new Button("Scan Entire Computer");

        computerScanButton.setStyle(
                "-fx-background-color: #287D70;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 13px 20px;" +
                "-fx-cursor: hand;"
        );

        computerScanButton.setOnAction(
                event -> startScanning(true)
        );

        // Cancellation button
        cancelButton = new Button("Cancel");

        cancelButton.setDisable(true);

        cancelButton.setStyle(
                "-fx-background-color: #29232D;" +
                "-fx-text-fill: #E879A9;" +
                "-fx-font-size: 13px;" +
                "-fx-background-radius: 10px;" +
                "-fx-padding: 13px 25px;" +
                "-fx-cursor: hand;"
        );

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

        return buttons;
    }

    // Creates scanning progress card
    private VBox createProgressCard() {

        Label heading = new Label("Scanning Progress");

        heading.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFFFFF;"
        );

        statusBadge = new Label("WAITING");

        statusBadge.setStyle(
                "-fx-background-color: #303044;" +
                "-fx-text-fill: #A5A5FF;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 20px;" +
                "-fx-padding: 5px 10px;"
        );

        FlowPane headingRow = new FlowPane(
                10,
                8,
                heading,
                statusBadge
        );

        headingRow.setAlignment(Pos.CENTER_LEFT);

        progressBar = new ProgressBar(0);

        progressBar.setMaxWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(10);

        progressBar.setStyle(
                "-fx-accent: #7778F5;"
        );

        statusLabel = new Label(
                "Choose a scan type to get started."
        );

        statusLabel.setWrapText(true);

        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #A1A1AA;"
        );

        resultLabel = new Label("");

        resultLabel.setWrapText(true);

        resultLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: #D4D4DC;"
        );

        VBox card = new VBox(
                16,
                headingRow,
                progressBar,
                statusLabel,
                resultLabel
        );

        card.setPadding(new Insets(24));

        applyCardStyle(card);

        return card;
    }

    // Opens folder selection dialog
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

            startScanButton.setDisable(false);

            statusLabel.setText(
                    "Your folder is ready to scan."
            );

            statusBadge.setText("READY");

            resultLabel.setText("");

            progressBar.setProgress(0);

            clearPreviousResults();
        }
    }

    // Clears old scan result cards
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

    // Starts either selected-folder or entire-computer scanning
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

                // Shared progress listener for both scan types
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

        // Disable controls while scanning
        chooseFolderButton.setDisable(true);
        startScanButton.setDisable(true);
        computerScanButton.setDisable(true);
        cancelButton.setDisable(false);

        statusBadge.setText("SCANNING");

        resultLabel.setText("");

        if (scanEntireComputer) {

            statusLabel.setText(
                    "Preparing to scan your common computer folders..."
            );

        } else {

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

        // Successful scan
        scanTask.setOnSucceeded(event -> {

            ScanResult result = scanTask.getValue();

            statusLabel.textProperty().unbind();
            progressBar.progressProperty().unbind();

            progressBar.setProgress(1);

            displayResults(result);

            // Send result back to MainLayout
            if (onScanCompleted != null) {
                onScanCompleted.accept(result);
            }

            restoreControls();
        });

        // Failed scan
        scanTask.setOnFailed(event -> {

            statusLabel.textProperty().unbind();
            progressBar.progressProperty().unbind();

            Throwable error = scanTask.getException();

            statusBadge.setText("FAILED");

            statusLabel.setText(
                    "Scanning failed."
            );

            resultLabel.setText(
                    error == null
                            ? "An unknown error occurred."
                            : error.getMessage()
            );

            progressBar.setProgress(0);

            restoreControls();
        });

        // Run the task on a separate thread
        Thread scanningThread = new Thread(scanTask);

        scanningThread.setName(
                scanEntireComputer
                        ? "DigitalMess-Computer-Scanning-Thread"
                        : "DigitalMess-Folder-Scanning-Thread"
        );

        scanningThread.setDaemon(true);

        scanningThread.start();
    }

    // Requests cancellation
    private void requestCancellation() {

        if (cancellationRequested != null) {

            cancellationRequested.set(true);

            cancelButton.setDisable(true);

            statusBadge.setText("CANCELLING");

            statusLabel.setText(
                    "Cancellation requested. Finishing current operation..."
            );
        }
    }

    // Displays final scan status and results
    private void displayResults(ScanResult result) {

        switch (result.getScanStatus()) {

            case COMPLETED -> {
                statusBadge.setText("COMPLETED");

                statusLabel.setText(
                        "Your scan completed successfully!"
                );
            }

            case PARTIALLY_COMPLETED -> {
                statusBadge.setText("PARTIAL");

                statusLabel.setText(
                        "Scan partially completed. Some errors occurred."
                );
            }

            case FAILED -> {
                statusBadge.setText("FAILED");

                statusLabel.setText("Scan failed.");
            }

            case CANCELLED -> {
                statusBadge.setText("CANCELLED");

                statusLabel.setText(
                        "Scan cancelled. Partial results are available."
                );
            }
        }

        resultLabel.setText(
                "Files: " + result.getTotalFiles()
                        + " | Folders: " + result.getTotalFolders()
                        + " | Errors: " + result.getScanErrorsCount()
        );

        // Clear old result cards
        resultCards.clear();

        resultCards.add(
                createMetricCard(
                        "Total Files",
                        String.valueOf(result.getTotalFiles()),
                        "Files analysed"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Total Folders",
                        String.valueOf(result.getTotalFolders()),
                        "Folders analysed"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Storage Used",
                        formatStorage(result.getTotalStorage()),
                        "Total space occupied"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Scan Errors",
                        String.valueOf(result.getScanErrorsCount()),
                        "Errors encountered"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Duplicate Files",
                        String.valueOf(result.getDuplicateFiles()),
                        "Repeated file content"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Large Files",
                        String.valueOf(result.getLargeFiles()),
                        "Files at least 1 MB"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Empty Files",
                        String.valueOf(result.getEmptyFiles()),
                        "Files containing no data"
                )
        );

        resultCards.add(
                createMetricCard(
                        "Hidden Files",
                        String.valueOf(result.getHiddenFiles()),
                        "Hidden files detected"
                )
        );

        int columns =
                resultsGrid.getWidth() < 700 ? 1 : 2;

        rearrangeResultCards(columns);
    }

    // Repositions result cards for available width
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

            constraints.setPercentWidth(100.0 / columns);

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

    // Creates a result metric card
    private VBox createMetricCard(
            String title,
            String value,
            String description
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #A1A1AA;"
        );

        Label valueLabel = new Label(value);

        valueLabel.setStyle(
                "-fx-font-size: 27px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFFFFF;"
        );

        Label descriptionLabel = new Label(description);

        descriptionLabel.setWrapText(true);

        descriptionLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: #8B8B98;"
        );

        VBox card = new VBox(
                12,
                titleLabel,
                valueLabel,
                descriptionLabel
        );

        card.setPadding(new Insets(20));

        card.setMinHeight(125);
        card.setMaxWidth(Double.MAX_VALUE);

        GridPane.setHgrow(
                card,
                Priority.ALWAYS
        );

        applyCardStyle(card);

        return card;
    }

    // Shared card styling
    private void applyCardStyle(VBox card) {

        card.setStyle(
                "-fx-background-color: #24242D;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-color: #353540;" +
                "-fx-border-radius: 14px;"
        );
    }

    // Converts bytes into a readable storage format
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

    // Restores controls after scanning
    private void restoreControls() {

        chooseFolderButton.setDisable(false);

        startScanButton.setDisable(
                selectedFolder == null
        );

        computerScanButton.setDisable(false);

        cancelButton.setDisable(true);
    }
}
