
package com.digitalmess.ui;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;
import com.digitalmess.service.DuplicateTrashService;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleGroup;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DuplicateManagerView {

    private static final String TEXT_COLOR = "#F5F5F7";
    private static final String MUTED_COLOR = "#A1A1AA";
    private static final String CARD_COLOR = "#24242D";
    private static final String BORDER_COLOR = "#353540";
    private static final String ACCENT_COLOR = "#7C8CFF";

    private final Set<Path> selectedPaths = new HashSet<>();
    private final Map<String, Path> retainedPaths = new HashMap<>();

    private final DuplicateTrashService trashService = new DuplicateTrashService();

    private final ExecutorService trashExecutor =
            Executors.newSingleThreadExecutor(runnable -> {
                Thread thread = new Thread(runnable, "duplicate-trash-worker");
                thread.setDaemon(true);
                return thread;
            });

    private Label selectionSummaryLabel;
    private Label duplicateGroupsValueLabel;
    private Label extraCopiesValueLabel;
    private Label potentialSavingsValueLabel;
    private Label operationNoticeLabel;

    private Button moveToTrashButton;

    private TableView<DuplicateGroup> groupsTable;
    private VBox detailsCard;
    private Label detailsInstruction;

    private List<DuplicateGroup> currentGroups = new ArrayList<>();

    public Parent createView(ScanResult scanResult) {

        selectedPaths.clear();
        currentGroups = new ArrayList<>();
        retainedPaths.clear();

        Label heading = new Label("Duplicate Manager");
        heading.setStyle(
                "-fx-font-size: 28px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        Label subtitle = new Label(
                "Find identical files, select unwanted copies and reclaim storage safely."
        );
        subtitle.setWrapText(true);
        subtitle.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        VBox header = new VBox(7, heading, subtitle);

        if (scanResult == null) {

            VBox emptyContent = new VBox(
                    25,
                    header,
                    createEmptyState(
                            "No scan results available",
                            "Visit Scan Center and scan your folders to discover duplicate files."
                    )
            );

            emptyContent.setPadding(new Insets(32));
            emptyContent.setStyle("-fx-background-color: #17171F;");

            return createScrollableLayout(emptyContent);
        }

        Map<Path, FileDetail> fileLookup = new HashMap<>();

        for (FileDetail file : scanResult.getFiles()) {
            fileLookup.put(
                    file.getPath().toAbsolutePath().normalize(),
                    file
            );
        }

        for (Map.Entry<String, List<Path>> entry
                : scanResult.getDuplicateGroups().entrySet()) {

            List<Path> paths = entry.getValue().stream()
                    .map(path -> path.toAbsolutePath().normalize())
                    .distinct()
                    .collect(java.util.stream.Collectors.toCollection(ArrayList::new));

            if (paths.size() < 2) {
                continue;
            }

            paths.sort(
                    Comparator.<Path, java.time.LocalDateTime>comparing(
                            path -> {
                                FileDetail detail = fileLookup.get(path);
                                return detail == null ? null : detail.getLastModified();
                            },
                            Comparator.nullsLast(Comparator.naturalOrder())
                    ).thenComparing(Path::toString)
            );

            FileDetail detail = fileLookup.get(paths.get(0));

            if (detail == null
                    || entry.getKey() == null
                    || entry.getKey().isBlank()) {
                continue;
            }

            long fileSize = detail.getSizeInBytes();

            long extraStorage = safeMultiply(
                    fileSize,
                    paths.size() - 1L
            );

            String fileName = paths.get(0).getFileName().toString();

            DuplicateGroup group = new DuplicateGroup(
                    fileName,
                    entry.getKey(),
                    paths,
                    fileSize,
                    extraStorage
            );

            currentGroups.add(group);
            retainedPaths.put(entry.getKey(), paths.get(0));
        }

        currentGroups.sort(
                Comparator.comparingLong(DuplicateGroup::getExtraStorage)
                        .reversed()
        );

        GridPane summaryGrid = new GridPane();
        summaryGrid.setHgap(16);
        summaryGrid.setVgap(16);

        summaryGrid.add(
                createSummaryCard(
                        "Duplicate Groups",
                        String.valueOf(currentGroups.size()),
                        "Groups of identical files",
                        label -> duplicateGroupsValueLabel = label
                ),
                0,
                0
        );

        summaryGrid.add(
                createSummaryCard(
                        "Extra Copies",
                        String.valueOf(countExtraCopies()),
                        "Additional identical files",
                        label -> extraCopiesValueLabel = label
                ),
                1,
                0
        );

        summaryGrid.add(
                createSummaryCard(
                        "Potential Savings",
                        formatStorage(calculatePotentialSavings()),
                        "Storage occupied by extra copies",
                        label -> potentialSavingsValueLabel = label
                ),
                2,
                0
        );

        Label groupsHeading = new Label("Duplicate Groups");
        groupsHeading.setStyle(
                "-fx-font-size: 18px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        operationNoticeLabel = new Label(
                "Review each duplicate group carefully. Files moved to Trash "
                        + "are removed from this view. Run a new scan to refresh "
                        + "the Overview and full storage statistics."
        );

        operationNoticeLabel.setWrapText(true);
        operationNoticeLabel.setPadding(new Insets(12, 14, 12, 14));
        operationNoticeLabel.setStyle(
                "-fx-font-size: 11px;"
                        + "-fx-text-fill: #C9D0E8;"
                        + "-fx-background-color: #202536;"
                        + "-fx-background-radius: 10px;"
                        + "-fx-border-color: #343D59;"
                        + "-fx-border-radius: 10px;"
        );

        VBox groupsCard = currentGroups.isEmpty()
                ? createEmptyState(
                        "No duplicate groups found",
                        "Your latest scan did not identify any identical files."
                )
                : createGroupsTable(currentGroups);

        VBox content = new VBox(
                25,
                header,
                summaryGrid,
                groupsHeading,
                operationNoticeLabel,
                groupsCard
        );

        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: #17171F;");

        return createScrollableLayout(content);
    }

    private VBox createGroupsTable(List<DuplicateGroup> groups) {

        groupsTable = new TableView<>();

        TableColumn<DuplicateGroup, String> nameColumn =
                new TableColumn<>("File Name");

        nameColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        data.getValue().getFileName()
                )
        );

        nameColumn.setComparator(String.CASE_INSENSITIVE_ORDER);

        TableColumn<DuplicateGroup, String> copiesColumn =
                new TableColumn<>("Copies");

        copiesColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        String.valueOf(data.getValue().getPaths().size())
                )
        );

        copiesColumn.setComparator(
                Comparator.comparingInt(Integer::parseInt)
        );

        TableColumn<DuplicateGroup, String> sizeColumn =
                new TableColumn<>("File Size");

        sizeColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        formatStorage(data.getValue().getFileSize())
                )
        );

        sizeColumn.setComparator(
                Comparator.comparingLong(
                        DuplicateManagerView::parseStorageValue
                )
        );

        TableColumn<DuplicateGroup, String> savingsColumn =
                new TableColumn<>("Extra Storage");

        savingsColumn.setCellValueFactory(
                data -> new ReadOnlyStringWrapper(
                        formatStorage(data.getValue().getExtraStorage())
                )
        );

        savingsColumn.setComparator(
                Comparator.comparingLong(
                        DuplicateManagerView::parseStorageValue
                )
        );

        groupsTable.getColumns().addAll(
                nameColumn,
                copiesColumn,
                sizeColumn,
                savingsColumn
        );

        groupsTable.setItems(
                FXCollections.observableArrayList(groups)
        );

        groupsTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        groupsTable.setPlaceholder(
                new Label("No duplicate groups available.")
        );

        nameColumn.setPrefWidth(430);
        copiesColumn.setPrefWidth(95);
        sizeColumn.setPrefWidth(135);
        savingsColumn.setPrefWidth(155);

        groupsTable.setPrefHeight(430);
        groupsTable.setMinHeight(320);
        groupsTable.setFixedCellSize(42);

        groupsTable.setStyle(
                "-fx-background-color: " + CARD_COLOR + ";"
                        + "-fx-control-inner-background: " + CARD_COLOR + ";"
                        + "-fx-control-inner-background-alt: #292934;"
                        + "-fx-text-background-color: " + TEXT_COLOR + ";"
                        + "-fx-table-cell-border-color: " + BORDER_COLOR + ";"
                        + "-fx-background-radius: 10px;"
        );

        groupsTable.setRowFactory(table -> {
            javafx.scene.control.TableRow<DuplicateGroup> row =
                    new javafx.scene.control.TableRow<>();

            row.selectedProperty().addListener((observable, wasSelected, isSelected) ->
                    row.setStyle(isSelected
                            ? "-fx-background-color: #34385A;"
                            : "-fx-background-color: #24242D;"));

            row.itemProperty().addListener((observable, oldItem, newItem) -> {
                if (newItem == null && !row.isSelected()) {
                    row.setStyle("-fx-background-color: #24242D;");
                }
            });

            return row;
        });

        groupsTable.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(this::styleTableHeaders);
            }
        });

        selectionSummaryLabel = new Label();
        selectionSummaryLabel.setPadding(new Insets(11, 14, 11, 14));
        selectionSummaryLabel.setMaxWidth(Double.MAX_VALUE);
        selectionSummaryLabel.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #AAB5FF;"
                        + "-fx-background-color: #252A43;"
                        + "-fx-background-radius: 9px;"
        );

        updateSelectionSummary();

        Button selectExtraButton = new Button("Select Extra Copies");
        stylePrimaryButton(selectExtraButton);

        selectExtraButton.setOnAction(event -> {

            selectedPaths.clear();

            for (DuplicateGroup group : currentGroups) {

                Path retained = retainedPaths.get(group.getHash());

                for (Path path : group.getPaths()) {

                    if (!path.equals(retained)) {
                        selectedPaths.add(path);
                    }
                }
            }

            updateSelectionSummary();
            refreshSelectedGroupDetails();
        });

        Button clearSelectionButton = new Button("Clear Selection");

        clearSelectionButton.setStyle(
                "-fx-background-color: #393944;"
                        + "-fx-text-fill: " + TEXT_COLOR + ";"
                        + "-fx-background-radius: 8px;"
                        + "-fx-padding: 10 16 10 16;"
                        + "-fx-cursor: hand;"
        );

        clearSelectionButton.setOnAction(event -> {

            selectedPaths.clear();

            updateSelectionSummary();
            refreshSelectedGroupDetails();
        });

        moveToTrashButton = new Button("Move Selected to Trash");

        moveToTrashButton.setStyle(
                "-fx-background-color: #B45353;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 8px;"
                        + "-fx-padding: 10 16 10 16;"
                        + "-fx-cursor: hand;"
        );

        moveToTrashButton.setDisable(true);

        moveToTrashButton.setOnAction(
                event -> confirmAndMoveSelectedToTrash()
        );

        HBox selectionControls = new HBox(
                12,
                selectExtraButton,
                clearSelectionButton,
                moveToTrashButton
        );

        selectionControls.setAlignment(Pos.CENTER_LEFT);

        detailsCard = new VBox(12);
        detailsCard.setPadding(new Insets(20));
        detailsCard.setStyle(cardStyle());

        detailsInstruction = new Label(
                "Select a duplicate group to inspect its files and choose which copies to keep or remove."
        );

        detailsInstruction.setWrapText(true);
        detailsInstruction.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        detailsCard.getChildren().add(detailsInstruction);

        groupsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (observable, oldGroup, selectedGroup) ->
                                populateGroupDetails(
                                        selectedGroup,
                                        detailsCard,
                                        detailsInstruction
                                )
                );

        Label tableHint = new Label(
                "DUPLICATE FILES  ·  Click a column heading to sort the list"
        );

        tableHint.setStyle(
                "-fx-font-size: 10px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #A1A1AA;"
        );

        VBox card = new VBox(
                15,
                selectionSummaryLabel,
                selectionControls,
                tableHint,
                groupsTable,
                detailsCard
        );

        card.setPadding(new Insets(20));
        card.setStyle(cardStyle());

        return card;
    }

    // ---------------------------------------------------------
    // CONFIRMATION AND TRASH OPERATION
    // ---------------------------------------------------------

    private void confirmAndMoveSelectedToTrash() {

        if (selectedPaths.isEmpty()) {
            return;
        }

        List<DuplicateTrashService.GroupRequest> requests =
                new ArrayList<>();

        long selectedBytes = 0;

        int selectedGroupCount = 0;

        StringBuilder reviewDetails = new StringBuilder();

        reviewDetails.append(
                "IMPORTANT: Review these files before continuing.\n\n"
        );

        for (DuplicateGroup group : currentGroups) {

            List<Path> selectedInGroup = group.getPaths().stream()
                    .filter(selectedPaths::contains)
                    .toList();

            if (selectedInGroup.isEmpty()) {
                continue;
            }

            selectedGroupCount++;

            Path retained = retainedPaths.get(group.getHash());

            if (retained == null || selectedInGroup.contains(retained)) {

                showError(
                        "Invalid selection",
                        "Every selected duplicate group must have one protected "
                                + "copy that will remain untouched."
                );

                return;
            }

            requests.add(
                    new DuplicateTrashService.GroupRequest(
                            group.getHash(),
                            retained,
                            group.getPaths(),
                            selectedInGroup
                    )
            );

            selectedBytes += safeMultiply(
                    group.getFileSize(),
                    selectedInGroup.size()
            );

            reviewDetails.append(
                    "GROUP: "
                            + group.getFileName()
                            + "\n"
            );

            reviewDetails.append(
                    "PROTECTED ORIGINAL:\n"
                            + retained
                            + "\n\n"
            );

            reviewDetails.append(
                    "FILES TO MOVE TO TRASH:\n"
            );

            for (Path path : selectedInGroup) {

                reviewDetails.append("  • ")
                        .append(path)
                        .append("\n");
            }

            reviewDetails.append("\n--------------------------------\n\n");
        }

        if (requests.isEmpty()) {
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Review Duplicate Removal");

        confirmation.setHeaderText(
                "You are about to move "
                        + selectedPaths.size()
                        + " file(s) to macOS Trash."
        );

        confirmation.setContentText(
                "Files selected: " + selectedPaths.size()
                        + "\nDuplicate groups affected: " + selectedGroupCount
                        + "\nEstimated storage: " + formatStorage(selectedBytes)
                        + "\n\n"
                        + "Your chosen original copies will be protected."
                        + "\nFiles will be moved to macOS Trash, not permanently deleted."
                        + "\n\nExpand 'Show file review' below to inspect every file."
                        + "\n\nContinue only after reviewing the selection."
        );

        TextArea reviewArea = new TextArea(
                reviewDetails.toString()
        );

        reviewArea.setEditable(false);
        reviewArea.setWrapText(true);
        reviewArea.setPrefRowCount(16);
        reviewArea.setPrefColumnCount(75);

        reviewArea.setStyle(
                "-fx-control-inner-background: #24242D;"
                        + "-fx-text-fill: #F5F5F7;"
                        + "-fx-font-family: monospace;"
                        + "-fx-font-size: 11px;"
        );

        confirmation.getDialogPane().setExpandableContent(
                new VBox(8, reviewArea)
        );

        confirmation.getDialogPane().setExpanded(false);
        confirmation.getDialogPane().setPrefWidth(650);

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {

            return;
        }

        // Freeze the selection used by this operation.
        Set<Path> selectedSnapshot = Set.copyOf(selectedPaths);

        moveToTrashButton.setDisable(true);
        moveToTrashButton.setText("Moving to Trash...");

        operationNoticeLabel.setText(
                "Verifying selected files and moving eligible copies "
                        + "to the system Trash. Please wait..."
        );

        Task<List<DuplicateTrashService.FileResult>> task =
                new Task<>() {

                    @Override
                    protected List<DuplicateTrashService.FileResult> call() {

                        return trashService.moveToTrash(requests);
                    }
                };

        task.setOnSucceeded(event -> {

            List<DuplicateTrashService.FileResult> results =
                    task.getValue();

            Set<Path> movedPaths = new HashSet<>();

            int moved = 0;
            int skipped = 0;
            int failed = 0;

            long movedBytes = 0;

            StringBuilder resultDetails = new StringBuilder();

            for (DuplicateTrashService.FileResult result : results) {

                resultDetails.append(result.status())
                        .append("\n")
                        .append(result.path())
                        .append("\n");

                if (result.message() != null
                        && !result.message().isBlank()) {

                    resultDetails.append(result.message())
                            .append("\n");
                }

                resultDetails.append("\n");

                switch (result.status()) {

                    case MOVED_TO_TRASH -> {

                        moved++;

                        Path normalizedPath =
                                result.path().toAbsolutePath().normalize();

                        movedPaths.add(normalizedPath);

                        movedBytes += findFileSize(normalizedPath);
                    }

                    case SKIPPED -> skipped++;

                    case FAILED -> failed++;
                }
            }

            selectedPaths.removeAll(movedPaths);

            applyMovedPaths(movedPaths);

            updateSelectionSummary();

            moveToTrashButton.setText("Move Selected to Trash");
            moveToTrashButton.setDisable(selectedPaths.isEmpty());

            if (failed == 0 && skipped == 0 && moved > 0) {

                operationNoticeLabel.setText(
                        "Success: " + moved
                                + " file(s) moved to macOS Trash. "
                                + formatStorage(movedBytes)
                                + " of duplicate storage was reclaimed. "
                                + "Your remaining duplicate list has been updated."
                );

            } else if (moved > 0) {

                operationNoticeLabel.setText(
                        "Partially completed: "
                                + moved + " moved, "
                                + skipped + " skipped, "
                                + failed + " failed. "
                                + "Review the operation report for details."
                );

            } else {

                operationNoticeLabel.setText(
                        "No files were moved. Review the operation report "
                                + "to understand why."
                );
            }

            Alert report = new Alert(
                    failed == 0 && skipped == 0
                            ? Alert.AlertType.INFORMATION
                            : Alert.AlertType.WARNING
            );

            report.setTitle("Trash Operation Report");

            report.setHeaderText(
                    moved > 0
                            ? "Operation finished"
                            : "No files moved"
            );

            report.setContentText(
                    "MOVED TO TRASH: " + moved
                            + "\nSKIPPED: " + skipped
                            + "\nFAILED: " + failed
                            + "\n\nSuccessfully moved: "
                            + formatStorage(movedBytes)
                            + "\n\n"
                            + "The Duplicate Manager list has been updated."
                            + "\nRun a new scan to refresh overall storage statistics."
                            + "\n\nExpand 'Show operation details' for individual results."
            );

            TextArea resultArea = new TextArea(
                    resultDetails.toString()
            );

            resultArea.setEditable(false);
            resultArea.setWrapText(true);
            resultArea.setPrefRowCount(14);
            resultArea.setPrefColumnCount(75);

            report.getDialogPane().setExpandableContent(
                    new VBox(8, resultArea)
            );

            report.getDialogPane().setExpanded(false);
            report.getDialogPane().setPrefWidth(650);

            report.showAndWait();
        });

        task.setOnFailed(event -> {

            moveToTrashButton.setText("Move Selected to Trash");
            moveToTrashButton.setDisable(selectedPaths.isEmpty());

            operationNoticeLabel.setText(
                    "The Trash operation could not be completed. "
                            + "Review the error and try again."
            );

            showError(
                    "Trash operation failed",
                    task.getException() == null
                            ? "An unexpected error occurred."
                            : task.getException().getMessage()
            );
        });

        trashExecutor.execute(task);
    }

    private long findFileSize(Path path) {

        for (DuplicateGroup group : currentGroups) {

            if (group.getPaths().contains(
                    path.toAbsolutePath().normalize()
            )) {

                return group.getFileSize();
            }
        }

        return 0;
    }

    // ---------------------------------------------------------
    // UPDATE DUPLICATE GROUPS AFTER TRASH OPERATION
    // ---------------------------------------------------------

    private void applyMovedPaths(Set<Path> movedPaths) {

        if (movedPaths.isEmpty()) {
            return;
        }

        List<DuplicateGroup> refreshed = new ArrayList<>();

        for (DuplicateGroup group : currentGroups) {

            List<Path> remaining = group.getPaths().stream()
                    .filter(path ->
                            !movedPaths.contains(
                                    path.toAbsolutePath().normalize()
                            )
                    )
                    .toList();

            if (remaining.size() < 2) {

                retainedPaths.remove(group.getHash());

                continue;
            }

            Path retained = retainedPaths.get(group.getHash());

            if (retained == null || !remaining.contains(retained)) {

                retainedPaths.put(
                        group.getHash(),
                        remaining.get(0)
                );
            }

            long extra = safeMultiply(
                    group.getFileSize(),
                    remaining.size() - 1L
            );

            refreshed.add(
                    new DuplicateGroup(
                            group.getFileName(),
                            group.getHash(),
                            remaining,
                            group.getFileSize(),
                            extra
                    )
            );
        }

        refreshed.sort(
                Comparator.comparingLong(DuplicateGroup::getExtraStorage)
                        .reversed()
        );

        currentGroups = refreshed;

        groupsTable.setItems(
                FXCollections.observableArrayList(currentGroups)
        );

        updateSummaryCards();

        if (currentGroups.isEmpty()) {

            detailsCard.getChildren().setAll(
                    createEmptyState(
                            "No duplicate groups remain",
                            "The current duplicate list has no groups with two or more copies."
                    )
            );

        } else {

            detailsCard.getChildren().setAll(detailsInstruction);
        }
    }

    private void styleTableHeaders() {

        if (groupsTable == null) {
            return;
        }

        Node headerBackground = groupsTable.lookup(".column-header-background");

        if (headerBackground != null) {
            headerBackground.setStyle(
                    "-fx-background-color: #303044;"
                            + "-fx-background-radius: 9px 9px 0 0;"
            );
        }

        for (Node header : groupsTable.lookupAll(".column-header")) {

            header.setStyle(
                    "-fx-background-color: #303044;"
                            + "-fx-border-color: #414157;"
                            + "-fx-border-width: 0 1 1 0;"
            );

            Node label = header.lookup(".label");

            if (label instanceof Label headerLabel) {
                headerLabel.setStyle(
                        "-fx-text-fill: #DDE1FF;"
                                + "-fx-font-size: 11px;"
                                + "-fx-font-weight: bold;"
                );
            }
        }

        Node filler = groupsTable.lookup(".filler");

        if (filler != null) {
            filler.setStyle("-fx-background-color: #303044;");
        }
    }

    private void updateSummaryCards() {

        if (duplicateGroupsValueLabel != null) {

            duplicateGroupsValueLabel.setText(
                    String.valueOf(currentGroups.size())
            );
        }

        if (extraCopiesValueLabel != null) {

            extraCopiesValueLabel.setText(
                    String.valueOf(countExtraCopies())
            );
        }

        if (potentialSavingsValueLabel != null) {

            potentialSavingsValueLabel.setText(
                    formatStorage(calculatePotentialSavings())
            );
        }
    }

    private int countExtraCopies() {

        int count = 0;

        for (DuplicateGroup group : currentGroups) {

            count += Math.max(
                    0,
                    group.getPaths().size() - 1
            );
        }

        return count;
    }

    private long calculatePotentialSavings() {

        long total = 0;

        for (DuplicateGroup group : currentGroups) {

            total += group.getExtraStorage();
        }

        return total;
    }

    private static long safeMultiply(long value, long multiplier) {

        try {

            return Math.multiplyExact(value, multiplier);

        } catch (ArithmeticException exception) {

            return Long.MAX_VALUE;
        }
    }

    // ---------------------------------------------------------
    // DUPLICATE GROUP DETAILS
    // ---------------------------------------------------------

    private void populateGroupDetails(
            DuplicateGroup group,
            VBox target,
            Label instruction
    ) {

        target.getChildren().clear();

        if (group == null) {

            target.getChildren().add(instruction);

            return;
        }

        Label fileName = new Label(group.getFileName());

        fileName.setStyle(
                "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        Label groupInfo = new Label(
                group.getPaths().size()
                        + " identical files | "
                        + formatStorage(group.getFileSize())
                        + " each | "
                        + formatStorage(group.getExtraStorage())
                        + " extra storage"
        );

        groupInfo.setWrapText(true);

        groupInfo.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        Label hashLabel = new Label(
                "SHA-256: " + group.getHash()
        );

        hashLabel.setWrapText(true);

        hashLabel.setStyle(
                "-fx-font-size: 10px;"
                        + "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        Label locationsHeading = new Label(
                "File Locations — Choose One to Keep"
        );

        locationsHeading.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        VBox fileLocations = new VBox(10);

        ToggleGroup keepGroup = new ToggleGroup();

        Path retainedPath = retainedPaths.get(group.getHash());

        for (Path path : group.getPaths()) {

            boolean isRetained = path.equals(retainedPath);

            RadioButton keepButton = new RadioButton(
                    "KEEP THIS COPY"
            );

            keepButton.setToggleGroup(keepGroup);
            keepButton.setSelected(isRetained);

            keepButton.setStyle(
                    "-fx-text-fill: #45C4B0;"
                            + "-fx-font-size: 10px;"
                            + "-fx-font-weight: bold;"
            );

            keepButton.setOnAction(event -> {

                retainedPaths.put(group.getHash(), path);

                selectedPaths.remove(path);

                updateSelectionSummary();

                populateGroupDetails(
                        group,
                        target,
                        instruction
                );
            });

            CheckBox removeCheckBox = new CheckBox(
                    path.toString()
            );

            removeCheckBox.setWrapText(true);
            removeCheckBox.setMaxWidth(Double.MAX_VALUE);

            removeCheckBox.setStyle(
                    "-fx-text-fill: " + TEXT_COLOR + ";"
                            + "-fx-font-size: 11px;"
            );

            removeCheckBox.setSelected(
                    !isRetained && selectedPaths.contains(path)
            );

            removeCheckBox.setDisable(isRetained);
            removeCheckBox.setMaxWidth(Double.MAX_VALUE);

            removeCheckBox.setOnAction(event -> {

                if (removeCheckBox.isSelected()) {

                    selectedPaths.add(path);

                } else {

                    selectedPaths.remove(path);
                }

                updateSelectionSummary();
                refreshSelectedGroupDetails();
            });

            Button copyPathButton = new Button("Copy Path");

            copyPathButton.setStyle(
                    "-fx-background-color: #34394D;"
                            + "-fx-text-fill: #DDE1FF;"
                            + "-fx-font-size: 10px;"
                            + "-fx-background-radius: 7px;"
                            + "-fx-padding: 6 10 6 10;"
                            + "-fx-cursor: hand;"
            );

            copyPathButton.setOnAction(event -> {

                ClipboardContent clipboardContent = new ClipboardContent();
                clipboardContent.putString(path.toString());

                Clipboard.getSystemClipboard().setContent(clipboardContent);

                copyPathButton.setText("Copied");
            });

            Label copyStatus = new Label(
                    isRetained
                            ? "PROTECTED ORIGINAL"
                            : selectedPaths.contains(path)
                                    ? "SELECTED FOR TRASH"
                                    : "AVAILABLE COPY"
            );

            copyStatus.setStyle(
                    "-fx-font-size: 10px;"
                            + "-fx-font-weight: bold;"
                            + "-fx-text-fill: "
                            + (isRetained ? "#55D6B2"
                                    : selectedPaths.contains(path) ? "#FF9A9A" : MUTED_COLOR)
                            + ";"
            );

            HBox pathActions = new HBox(10, removeCheckBox, copyPathButton);
            pathActions.setAlignment(Pos.CENTER_LEFT);

            HBox.setHgrow(removeCheckBox, Priority.ALWAYS);

            VBox fileRow = new VBox(
                    8,
                    copyStatus,
                    keepButton,
                    pathActions
            );

            fileRow.setPadding(new Insets(13));

            fileRow.setStyle(
                    "-fx-background-color: "
                            + (isRetained ? "#1D302D"
                                    : selectedPaths.contains(path) ? "#35262D" : "#1E1E28")
                            + ";"
                            + "-fx-background-radius: 10px;"
                            + "-fx-border-color: "
                            + (isRetained ? "#326B5D"
                                    : selectedPaths.contains(path) ? "#70414B" : BORDER_COLOR)
                            + ";"
                            + "-fx-border-radius: 10px;"
            );

            fileLocations.getChildren().add(fileRow);
        }

        fileLocations.setMaxWidth(Double.MAX_VALUE);

        target.getChildren().addAll(
                fileName,
                groupInfo,
                hashLabel,
                locationsHeading,
                fileLocations
        );
    }

    private void refreshSelectedGroupDetails() {

        if (groupsTable == null || detailsCard == null) {
            return;
        }

        DuplicateGroup selected =
                groupsTable.getSelectionModel().getSelectedItem();

        populateGroupDetails(
                selected,
                detailsCard,
                detailsInstruction
        );
    }

    // ---------------------------------------------------------
    // SELECTION SUMMARY
    // ---------------------------------------------------------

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

        if (moveToTrashButton != null
                && !moveToTrashButton.getText().equals("Moving to Trash...")) {

            moveToTrashButton.setDisable(
                    selectedPaths.isEmpty()
            );
        }
    }

    // ---------------------------------------------------------
    // UI HELPERS
    // ---------------------------------------------------------

    private VBox createSummaryCard(
            String title,
            String value,
            String description,
            java.util.function.Consumer<Label> valueLabelConsumer
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: " + MUTED_COLOR + ";"
        );

        Label valueLabel = new Label(value);

        valueLabel.setStyle(
                "-fx-font-size: 24px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        valueLabelConsumer.accept(valueLabel);

        Label descriptionLabel = new Label(description);

        descriptionLabel.setWrapText(true);

        descriptionLabel.setStyle(
                "-fx-font-size: 11px;"
                        + "-fx-text-fill: " + MUTED_COLOR + ";"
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

    private VBox createEmptyState(
            String title,
            String message
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 15px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + TEXT_COLOR + ";"
        );

        Label messageLabel = new Label(message);

        messageLabel.setWrapText(true);

        messageLabel.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: " + MUTED_COLOR + ";"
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
                "-fx-background: #17171F;"
                        + "-fx-background-color: #17171F;"
        );

        return scrollPane;
    }

    private void stylePrimaryButton(Button button) {

        button.setStyle(
                "-fx-background-color: " + ACCENT_COLOR + ";"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 8px;"
                        + "-fx-padding: 10 16 10 16;"
                        + "-fx-cursor: hand;"
        );
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(title);

        alert.setContentText(
                message == null || message.isBlank()
                        ? "An unexpected error occurred."
                        : message
        );

        alert.showAndWait();
    }

    private String cardStyle() {

        return "-fx-background-color: " + CARD_COLOR + ";"
                + "-fx-background-radius: 14px;"
                + "-fx-border-color: " + BORDER_COLOR + ";"
                + "-fx-border-radius: 14px;";
    }

    // ---------------------------------------------------------
    // STORAGE VALUE PARSING FOR NUMERIC SORTING
    // ---------------------------------------------------------

    private static long parseStorageValue(String value) {

        if (value == null || value.isBlank()) {
            return 0;
        }

        String[] parts = value.trim().split("\\s+");

        if (parts.length != 2) {
            return 0;
        }

        try {

            double number = Double.parseDouble(parts[0]);

            long multiplier = switch (parts[1].toUpperCase()) {

                case "B" -> 1L;
                case "KB" -> 1024L;
                case "MB" -> 1024L * 1024L;
                case "GB" -> 1024L * 1024L * 1024L;
                case "TB" -> 1024L * 1024L * 1024L * 1024L;

                default -> 1L;
            };

            return Math.round(number * multiplier);

        } catch (NumberFormatException exception) {

            return 0;
        }
    }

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

    // ---------------------------------------------------------
    // DUPLICATE GROUP MODEL
    // ---------------------------------------------------------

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
