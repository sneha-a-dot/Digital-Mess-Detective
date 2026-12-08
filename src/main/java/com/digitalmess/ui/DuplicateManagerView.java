
package com.digitalmess.ui;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DuplicateManagerView {

    private static final String TEXT_COLOR = "#F5F5F7";
    private static final String MUTED_COLOR = "#A1A1AA";
    private static final String CARD_COLOR = "#24242D";
    private static final String BORDER_COLOR = "#353540";
    private static final String ACCENT_COLOR = "#7C8CFF";

    // Stores paths selected by the user
    private final Set<Path> selectedPaths = new HashSet<>();

    // Displays live selection information
    private Label selectionSummaryLabel;

    // Current duplicate groups
    private List<DuplicateGroup> currentGroups = new ArrayList<>();

    // Creates the Duplicate Manager screen
    public Parent createView(ScanResult scanResult) {

        selectedPaths.clear();
        currentGroups = new ArrayList<>();

        Label heading = new Label("Duplicate Manager");

        heading.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        Label subtitle = new Label(
                "Find identical files, select unwanted copies and reclaim storage safely."
        );

        subtitle.setWrapText(true);

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        VBox header = new VBox(7, heading, subtitle);

        // Handle the case where no scan has been performed
        if (scanResult == null) {

            VBox emptyState = createEmptyState(
                    "No scan results available",
                    "Visit Scan Center and scan your folders to discover duplicate files."
            );

            VBox emptyContent = new VBox(
                    25,
                    header,
                    emptyState
            );

            emptyContent.setPadding(new Insets(32));
            emptyContent.setStyle(
                    "-fx-background-color: #17171F;"
            );

            return createScrollableLayout(emptyContent);
        }

        // Build a lookup of file paths and their details
        Map<Path, FileDetail> fileLookup = new HashMap<>();

        for (FileDetail file : scanResult.getFiles()) {
            fileLookup.put(file.getPath(), file);
        }

        // Convert duplicate groups into table rows
        long potentialSavings = 0;

        for (Map.Entry<String, List<Path>> entry :
                scanResult.getDuplicateGroups().entrySet()) {

            List<Path> paths = entry.getValue();

            if (paths.size() < 2) {
                continue;
            }

            FileDetail fileDetail = fileLookup.get(paths.get(0));

            if (fileDetail == null) {
                continue;
            }

            long fileSize = fileDetail.getSizeInBytes();

            long extraStorage = fileSize * (paths.size() - 1);

            String fileName = paths.get(0)
                    .getFileName()
                    .toString();

            DuplicateGroup group = new DuplicateGroup(
                    fileName,
                    entry.getKey(),
                    paths,
                    fileSize,
                    extraStorage
            );

            currentGroups.add(group);

            potentialSavings += extraStorage;
        }

        // Show groups with the largest potential savings first
        currentGroups.sort(
                Comparator.comparingLong(
                        DuplicateGroup::getExtraStorage
                ).reversed()
        );

        // Summary cards
        GridPane summaryGrid = new GridPane();

        summaryGrid.setHgap(16);
        summaryGrid.setVgap(16);

        summaryGrid.add(
                createSummaryCard(
                        "Duplicate Groups",
                        String.valueOf(currentGroups.size()),
                        "Groups of identical files"
                ),
                0, 0
        );

        summaryGrid.add(
                createSummaryCard(
                        "Extra Copies",
                        String.valueOf(scanResult.getDuplicateFiles()),
                        "Additional identical files"
                ),
                1, 0
        );

        summaryGrid.add(
                createSummaryCard(
                        "Potential Savings",
                        formatStorage(potentialSavings),
                        "Storage occupied by extra copies"
                ),
                2, 0
        );

        Label groupsHeading = new Label("Duplicate Groups");

        groupsHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        VBox groupsCard;

        if (currentGroups.isEmpty()) {

            groupsCard = createEmptyState(
                    "No duplicate groups found",
                    "Your latest scan did not identify any identical files."
            );

        } else {

            groupsCard = createGroupsTable(currentGroups);
        }

        VBox content = new VBox(
                25,
                header,
                summaryGrid,
                groupsHeading,
                groupsCard
        );

        content.setPadding(new Insets(32));
        content.setStyle(
                "-fx-background-color: #17171F;"
        );

        return createScrollableLayout(content);
    }

    // Creates the duplicate groups table and selection controls
    private VBox createGroupsTable(List<DuplicateGroup> groups) {

        TableView<DuplicateGroup> table = new TableView<>();

        TableColumn<DuplicateGroup, String> nameColumn =
                new TableColumn<>("File Name");

        nameColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getFileName()
                )
        );

        TableColumn<DuplicateGroup, String> copiesColumn =
                new TableColumn<>("Copies");

        copiesColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getPaths().size())
                )
        );

        TableColumn<DuplicateGroup, String> sizeColumn =
                new TableColumn<>("File Size");

        sizeColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        formatStorage(data.getValue().getFileSize())
                )
        );

        TableColumn<DuplicateGroup, String> savingsColumn =
                new TableColumn<>("Extra Storage");

        savingsColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        formatStorage(data.getValue().getExtraStorage())
                )
        );

        table.getColumns().addAll(
                nameColumn,
                copiesColumn,
                sizeColumn,
                savingsColumn
        );

        table.setItems(
                FXCollections.observableArrayList(groups)
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        table.setPlaceholder(
                new Label("No duplicate groups available.")
        );

        table.setPrefHeight(420);
        table.setMinHeight(350);

        table.setStyle(
                "-fx-background-color: " + CARD_COLOR + ";" +
                "-fx-control-inner-background: " + CARD_COLOR + ";" +
                "-fx-control-inner-background-alt: #292934;" +
                "-fx-text-background-color: " + TEXT_COLOR + ";" +
                "-fx-table-cell-border-color: " + BORDER_COLOR + ";"
        );

        // Live selection summary
        selectionSummaryLabel = new Label();

        selectionSummaryLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + ACCENT_COLOR + ";"
        );

        updateSelectionSummary();

        // Select extra copies across all duplicate groups
        Button selectExtraButton = new Button(
                "Select Extra Copies"
        );

        selectExtraButton.setStyle(
                "-fx-background-color: " + ACCENT_COLOR + ";" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 10 16 10 16;" +
                "-fx-cursor: hand;"
        );

        selectExtraButton.setOnAction(event -> {

            selectedPaths.clear();

            for (DuplicateGroup group : currentGroups) {

                List<Path> paths = group.getPaths();

                // Keep the first copy and select the remaining copies
                for (int i = 1; i < paths.size(); i++) {
                    selectedPaths.add(paths.get(i));
                }
            }

            updateSelectionSummary();

            // Refresh the selected group's details
            DuplicateGroup selectedGroup =
                    table.getSelectionModel().getSelectedItem();

            if (selectedGroup != null) {
                table.getSelectionModel().clearSelection();
                table.getSelectionModel().select(selectedGroup);
            }
        });

        // Clear all selections
        Button clearSelectionButton = new Button(
                "Clear Selection"
        );

        clearSelectionButton.setStyle(
                "-fx-background-color: #393944;" +
                "-fx-text-fill: " + TEXT_COLOR + ";" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 10 16 10 16;" +
                "-fx-cursor: hand;"
        );

        clearSelectionButton.setOnAction(event -> {

            selectedPaths.clear();

            updateSelectionSummary();

            DuplicateGroup selectedGroup =
                    table.getSelectionModel().getSelectedItem();

            if (selectedGroup != null) {
                table.getSelectionModel().clearSelection();
                table.getSelectionModel().select(selectedGroup);
            }
        });

        HBox selectionControls = new HBox(
                12,
                selectExtraButton,
                clearSelectionButton
        );

        selectionControls.setAlignment(Pos.CENTER_LEFT);

        // Details panel
        VBox detailsCard = new VBox(12);

        detailsCard.setPadding(new Insets(20));
        detailsCard.setStyle(cardStyle());

        Label instruction = new Label(
                "Select a duplicate group to inspect its files and choose which copies to keep or remove."
        );

        instruction.setWrapText(true);

        instruction.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        detailsCard.getChildren().add(instruction);

        // Update details when the user selects a group
        table.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldGroup, selectedGroup) -> {

                    detailsCard.getChildren().clear();

                    if (selectedGroup == null) {
                        detailsCard.getChildren().add(instruction);
                        return;
                    }

                    Label fileName = new Label(
                            selectedGroup.getFileName()
                    );

                    fileName.setStyle(
                            "-fx-font-size: 15px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + TEXT_COLOR + ";"
                    );

                    Label groupInfo = new Label(
                            selectedGroup.getPaths().size()
                            + " identical files | "
                            + formatStorage(selectedGroup.getFileSize())
                            + " each | "
                            + formatStorage(selectedGroup.getExtraStorage())
                            + " extra storage"
                    );

                    groupInfo.setWrapText(true);

                    groupInfo.setStyle(
                            "-fx-font-size: 12px;" +
                            "-fx-text-fill: " + MUTED_COLOR + ";"
                    );

                    Label hashLabel = new Label(
                            "SHA-256: " + selectedGroup.getHash()
                    );

                    hashLabel.setWrapText(true);

                    hashLabel.setStyle(
                            "-fx-font-size: 10px;" +
                            "-fx-text-fill: " + MUTED_COLOR + ";"
                    );

                    Label locationsHeading = new Label(
                            "File Locations"
                    );

                    locationsHeading.setStyle(
                            "-fx-font-size: 13px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: " + TEXT_COLOR + ";"
                    );

                    VBox fileLocations = new VBox(10);

                    List<Path> paths = selectedGroup.getPaths();

                    for (int i = 0; i < paths.size(); i++) {

                        Path path = paths.get(i);

                        boolean retainedCopy = (i == 0);

                        CheckBox fileCheckBox = new CheckBox(
                                path.toString()
                        );

                        fileCheckBox.setWrapText(true);

                        fileCheckBox.setMaxWidth(Double.MAX_VALUE);

                        fileCheckBox.setStyle(
                                "-fx-text-fill: " + TEXT_COLOR + ";" +
                                "-fx-font-size: 11px;"
                        );

                        if (retainedCopy) {

                            fileCheckBox.setSelected(false);
                            fileCheckBox.setDisable(true);

                        } else {

                            fileCheckBox.setSelected(
                                    selectedPaths.contains(path)
                            );

                            fileCheckBox.setOnAction(event -> {

                                if (fileCheckBox.isSelected()) {
                                    selectedPaths.add(path);
                                } else {
                                    selectedPaths.remove(path);
                                }

                                updateSelectionSummary();
                            });
                        }

                        Label copyStatus = new Label(
                                retainedCopy
                                        ? "RETAINED COPY"
                                        : "DUPLICATE COPY"
                        );

                        copyStatus.setStyle(
                                "-fx-font-size: 10px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: "
                                + (retainedCopy ? "#45C4B0" : MUTED_COLOR)
                                + ";"
                        );

                        VBox fileRow = new VBox(
                                6,
                                fileCheckBox,
                                copyStatus
                        );

                        fileRow.setPadding(new Insets(10));

                        fileRow.setStyle(
                                "-fx-background-color: #1E1E28;" +
                                "-fx-background-radius: 8px;"
                        );

                        fileLocations.getChildren().add(fileRow);
                    }

                    fileLocations.setMaxWidth(Double.MAX_VALUE);

                    detailsCard.getChildren().addAll(
                            fileName,
                            groupInfo,
                            hashLabel,
                            locationsHeading,
                            fileLocations
                    );
                });

        VBox card = new VBox(
                15,
                selectionSummaryLabel,
                selectionControls,
                table,
                detailsCard
        );

        card.setPadding(new Insets(20));
        card.setStyle(cardStyle());

        return card;
    }

    // Updates the selected file count and estimated storage savings
    private void updateSelectionSummary() {

        if (selectionSummaryLabel == null) {
            return;
        }

        long selectedStorage = 0;

        for (DuplicateGroup group : currentGroups) {

            for (Path path : group.getPaths()) {

                if (selectedPaths.contains(path)) {
                    selectedStorage += group.getFileSize();
                }
            }
        }

        selectionSummaryLabel.setText(
                selectedPaths.size()
                + " files selected  |  "
                + formatStorage(selectedStorage)
                + " potential storage savings"
        );
    }

    // Creates a summary card
    private VBox createSummaryCard(
            String title,
            String value,
            String description
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        Label valueLabel = new Label(value);

        valueLabel.setStyle(
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        Label descriptionLabel = new Label(description);

        descriptionLabel.setWrapText(true);

        descriptionLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        VBox card = new VBox(
                10,
                titleLabel,
                valueLabel,
                descriptionLabel
        );

        card.setPadding(new Insets(18));
        card.setMinHeight(120);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(cardStyle());

        GridPane.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // Creates an empty state card
    private VBox createEmptyState(
            String title,
            String message
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        Label messageLabel = new Label(message);

        messageLabel.setWrapText(true);

        messageLabel.setStyle(
                "-fx-font-size: 12px;" +
                "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        VBox card = new VBox(
                10,
                titleLabel,
                messageLabel
        );

        card.setPadding(new Insets(25));
        card.setStyle(cardStyle());

        return card;
    }

    // Creates a scrollable screen
    private Parent createScrollableLayout(Parent content) {

        javafx.scene.control.ScrollPane scrollPane =
                new javafx.scene.control.ScrollPane();

        scrollPane.setContent(content);
        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                javafx.scene.control.ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setPannable(true);

        scrollPane.setStyle(
                "-fx-background: #17171F;" +
                "-fx-background-color: #17171F;"
        );

        return scrollPane;
    }

    // Shared card appearance
    private String cardStyle() {

        return
                "-fx-background-color: " + CARD_COLOR + ";" +
                "-fx-background-radius: 14px;" +
                "-fx-border-color: " + BORDER_COLOR + ";" +
                "-fx-border-radius: 14px;";
    }

    // Converts bytes into a readable storage format
    private static String formatStorage(long bytes) {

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

    // Represents one group of identical files
    private static class DuplicateGroup {

        private final String fileName;
        private final String hash;
        private final List<Path> paths;
        private final long fileSize;
        private final long extraStorage;

        private DuplicateGroup(
                String fileName,
                String hash,
                List<Path> paths,
                long fileSize,
                long extraStorage
        ) {

            this.fileName = fileName;
            this.hash = hash;
            this.paths = List.copyOf(paths);
            this.fileSize = fileSize;
            this.extraStorage = extraStorage;
        }

        public String getFileName() {
            return fileName;
        }

        public String getHash() {
            return hash;
        }

        public List<Path> getPaths() {
            return paths;
        }

        public long getFileSize() {
            return fileSize;
        }

        public long getExtraStorage() {
            return extraStorage;
        }
    }
}
