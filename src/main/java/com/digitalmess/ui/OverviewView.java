
package com.digitalmess.ui;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class OverviewView {

    // Main dashboard content
    public Parent createView(ScanResult scanResult) {

        // 1. Dashboard heading
        Label heading = new Label("Overview");

        heading.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #F5F5F7;"
        );

        Label subtitle = new Label(
                "Here's an overview of your digital storage."
        );

        subtitle.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #A1A1AA;"
        );

        VBox header = new VBox(7, heading, subtitle);

        // 2. Prepare dashboard values
        String totalFiles = "—";
        String totalStorage = "—";
        String duplicateFiles = "—";
        String issuesDetected = "—";

        String activityMessage =
                "No recent scans yet. Scan a folder to get started.";

        // 3. Populate values from the latest scan
        if (scanResult != null) {

            totalFiles = String.valueOf(
                    scanResult.getTotalFiles()
            );

            totalStorage = formatStorage(
                    scanResult.getTotalStorage()
            );

            duplicateFiles = String.valueOf(
                    scanResult.getDuplicateFiles()
            );

            int totalIssues =
                    scanResult.getDuplicateFiles()
                    + scanResult.getDuplicateFileNames()
                    + scanResult.getLargeFiles()
                    + scanResult.getOldFiles()
                    + scanResult.getEmptyFiles()
                    + scanResult.getEmptyFolders()
                    + scanResult.getHiddenFiles()
                    + scanResult.getMismatchedFiles();

            issuesDetected = String.valueOf(totalIssues);

            activityMessage =
                    "Latest scan: " + scanResult.getScanStatus()
                    + " | Files: " + scanResult.getTotalFiles()
                    + " | Folders: " + scanResult.getTotalFolders()
                    + " | Errors: " + scanResult.getScanErrorsCount();
        }

        // 4. Summary cards
        GridPane summaryGrid = new GridPane();

        summaryGrid.setHgap(16);
        summaryGrid.setVgap(16);

        summaryGrid.add(
                createSummaryCard(
                        "Total Files",
                        totalFiles,
                        "Files analysed"
                ), 0, 0
        );

        summaryGrid.add(
                createSummaryCard(
                        "Total Storage",
                        totalStorage,
                        "Space occupied"
                ), 1, 0
        );

        summaryGrid.add(
                createSummaryCard(
                        "Duplicate Files",
                        duplicateFiles,
                        "Repeated content"
                ), 0, 1
        );

        summaryGrid.add(
                createSummaryCard(
                        "Issues Detected",
                        issuesDetected,
                        "Total issue findings"
                ), 1, 1
        );

        // 5. Analytics section
        Label analyticsHeading = new Label("Storage Analytics");

        analyticsHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #F5F5F7;"
        );

        HBox analyticsCards = new HBox(
                16,
                createStorageAnalyticsCard(scanResult),
                createFileDistributionCard(scanResult)
        );

        HBox.setHgrow(
                analyticsCards.getChildren().get(0),
                Priority.ALWAYS
        );

        HBox.setHgrow(
                analyticsCards.getChildren().get(1),
                Priority.ALWAYS
        );

        // 6. Top 10 largest files section
        Label largestFilesHeading = new Label(
                "Top 10 Largest Files"
        );

        largestFilesHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #F5F5F7;"
        );

        VBox largestFilesCard = createLargestFilesCard(scanResult);

        // 7. Recent activity section
        Label activityHeading = new Label("Recent Activity");

        activityHeading.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #F5F5F7;"
        );

        Label activityLabel = new Label(activityMessage);

        activityLabel.setWrapText(true);

        activityLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #A1A1AA;"
        );

        VBox activityCard = new VBox(
                12,
                activityLabel
        );

        activityCard.setPadding(new Insets(20));

        activityCard.setStyle(
                "-fx-background-color: #24242D;" +
                "-fx-background-radius: 14px;"
        );

        // 8. Arrange all dashboard sections
        VBox dashboardContent = new VBox(
                25,
                header,
                summaryGrid,
                analyticsHeading,
                analyticsCards,
                largestFilesHeading,
                largestFilesCard,
                activityHeading,
                activityCard
        );

        dashboardContent.setPadding(new Insets(32));

        dashboardContent.setStyle(
                "-fx-background-color: #17171F;"
        );

        // 9. Create a scrollable dashboard
        ScrollPane scrollPane = new ScrollPane();

        scrollPane.setContent(dashboardContent);
        scrollPane.setFitToWidth(true);

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setPannable(true);

        scrollPane.setStyle(
                "-fx-background: #17171F;" +
                "-fx-background-color: #17171F;"
        );

        return scrollPane;
    }

    // 10. Creates the Top 10 Largest Files card
    private VBox createLargestFilesCard(ScanResult scanResult) {

        VBox cardContent = new VBox(12);

        if (scanResult == null || scanResult.getFiles().isEmpty()) {

            Label emptyLabel = new Label(
                    "Your largest files will appear here after scanning."
            );

            emptyLabel.setWrapText(true);

            emptyLabel.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #A1A1AA;"
            );

            cardContent.getChildren().add(emptyLabel);

        } else {

            List<FileDetail> largestFiles =
                    scanResult.getTopLargestFiles();

            // Column headings
            Label nameHeading = createTableHeading("File Name");
            Label pathHeading = createTableHeading("Location");
            Label sizeHeading = createTableHeading("Size");

            HBox headingRow = new HBox(
                    15,
                    nameHeading,
                    pathHeading,
                    sizeHeading
            );

            headingRow.setAlignment(Pos.CENTER_LEFT);

            HBox.setHgrow(nameHeading, Priority.SOMETIMES);
            HBox.setHgrow(pathHeading, Priority.ALWAYS);

            sizeHeading.setMinWidth(100);
            sizeHeading.setAlignment(Pos.CENTER_RIGHT);

            cardContent.getChildren().add(headingRow);

            // Add a row for each large file
            for (FileDetail file : largestFiles) {

                String fileName = file.getPath()
                        .getFileName()
                        .toString();

                Label nameLabel = new Label(fileName);

                nameLabel.setStyle(
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #F5F5F7;"
                );

                nameLabel.setMaxWidth(Double.MAX_VALUE);
                nameLabel.setEllipsisString("...");

                Label pathLabel = new Label(
                        file.getPath().toString()
                );

                pathLabel.setStyle(
                        "-fx-font-size: 11px;" +
                        "-fx-text-fill: #A1A1AA;"
                );

                pathLabel.setMaxWidth(Double.MAX_VALUE);
                pathLabel.setEllipsisString("...");

                Label sizeLabel = new Label(
                        formatStorage(file.getSizeInBytes())
                );

                sizeLabel.setStyle(
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #7C8CFF;"
                );

                sizeLabel.setMinWidth(100);
                sizeLabel.setAlignment(Pos.CENTER_RIGHT);

                HBox fileRow = new HBox(
                        15,
                        nameLabel,
                        pathLabel,
                        sizeLabel
                );

                fileRow.setAlignment(Pos.CENTER_LEFT);

                HBox.setHgrow(nameLabel, Priority.SOMETIMES);
                HBox.setHgrow(pathLabel, Priority.ALWAYS);

                VBox rowContainer = new VBox(
                        8,
                        fileRow
                );

                rowContainer.setPadding(
                        new Insets(10, 0, 10, 0)
                );

                rowContainer.setStyle(
                        "-fx-border-color: transparent transparent #353540 transparent;"
                );

                cardContent.getChildren().add(rowContainer);
            }
        }

        VBox card = new VBox(
                15,
                cardContent
        );

        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: #24242D;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-color: #353540;" +
                "-fx-border-radius: 14px;"
        );

        return card;
    }

    // Creates consistent table headings
    private Label createTableHeading(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #8B8B98;"
        );

        return label;
    }

    // 11. Storage by Category donut chart
    private VBox createStorageAnalyticsCard(ScanResult scanResult) {

        Label titleLabel = new Label("Storage by Category");

        titleLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFFFFF;"
        );

        VBox cardContent = new VBox(15);
        cardContent.setAlignment(Pos.CENTER_LEFT);

        if (scanResult == null
                || scanResult.getCategoryStorage().isEmpty()) {

            Label emptyLabel = new Label(
                    "Your category storage chart will appear here after scanning."
            );

            emptyLabel.setWrapText(true);

            emptyLabel.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #A1A1AA;"
            );

            cardContent.getChildren().add(emptyLabel);

        } else {

            Map<String, Long> categoryStorage =
                    scanResult.getCategoryStorage();

            List<String> chartColors = List.of(
                    "#7C8CFF",
                    "#45C4B0",
                    "#F5B85C",
                    "#E879A9",
                    "#A78BFA",
                    "#65A7E8",
                    "#F08065"
            );

            PieChart pieChart = new PieChart();

            pieChart.setLegendVisible(false);
            pieChart.setLabelsVisible(false);
            pieChart.setAnimated(false);
            pieChart.setClockwise(false);
            pieChart.setStartAngle(90);

            pieChart.setPrefSize(300, 250);
            pieChart.setMinSize(280, 220);

            pieChart.setStyle(
                    "-fx-background-color: transparent;"
            );

            VBox legend = new VBox(13);

            long categoryTotal = 0;
            int colorIndex = 0;

            List<Map.Entry<String, Long>> sortedCategories =
                    categoryStorage.entrySet()
                            .stream()
                            .filter(entry -> entry.getValue() > 0)
                            .sorted(
                                    Map.Entry.comparingByValue(
                                            Comparator.reverseOrder()
                                    )
                            )
                            .toList();

            for (Map.Entry<String, Long> entry :
                    sortedCategories) {

                String category = entry.getKey();
                long storage = entry.getValue();

                categoryTotal += storage;

                String color = chartColors.get(
                        colorIndex % chartColors.size()
                );

                PieChart.Data slice = new PieChart.Data(
                        category,
                        storage
                );

                slice.nodeProperty().addListener(
                        (observable, oldNode, newNode) -> {

                            if (newNode != null) {
                                newNode.setStyle(
                                        "-fx-pie-color: " + color + ";"
                                );
                            }
                        }
                );

                pieChart.getData().add(slice);

                Circle colorDot = new Circle(
                        5,
                        Color.web(color)
                );

                Label categoryLabel = new Label(category);

                categoryLabel.setStyle(
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #D4D4DC;"
                );

                Label storageLabel = new Label(
                        formatStorage(storage)
                );

                storageLabel.setStyle(
                        "-fx-font-size: 12px;" +
                        "-fx-text-fill: #A1A1AA;"
                );

                HBox legendItem = new HBox(
                        9,
                        colorDot,
                        categoryLabel,
                        storageLabel
                );

                legendItem.setAlignment(Pos.CENTER_LEFT);

                legend.getChildren().add(legendItem);

                colorIndex++;
            }

            Circle donutHole = new Circle(
                    57,
                    Color.web("#24242D")
            );

            donutHole.setStroke(
                    Color.web("#353540")
            );

            Label totalLabel = new Label("TOTAL");

            totalLabel.setStyle(
                    "-fx-font-size: 10px;" +
                    "-fx-text-fill: #A1A1AA;"
            );

            Label totalValue = new Label(
                    formatStorage(categoryTotal)
            );

            totalValue.setStyle(
                    "-fx-font-size: 16px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: #FFFFFF;"
            );

            VBox centerLabels = new VBox(
                    5,
                    totalLabel,
                    totalValue
            );

            centerLabels.setAlignment(Pos.CENTER);

            StackPane centerContent = new StackPane(
                    donutHole,
                    centerLabels
            );

            StackPane donutContainer = new StackPane(
                    pieChart,
                    centerContent
            );

            donutContainer.setAlignment(Pos.CENTER);

            HBox chartAndLegend = new HBox(
                    20,
                    donutContainer,
                    legend
            );

            chartAndLegend.setAlignment(Pos.CENTER_LEFT);

            cardContent.getChildren().add(chartAndLegend);
        }

        VBox card = new VBox(
                15,
                titleLabel,
                cardContent
        );

        card.setPadding(new Insets(20));

        card.setPrefHeight(370);
        card.setMinHeight(350);

        card.setStyle(
                "-fx-background-color: #24242D;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-color: #353540;" +
                "-fx-border-radius: 14px;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // 12. File Distribution horizontal bar chart
    private VBox createFileDistributionCard(ScanResult scanResult) {

        Label titleLabel = new Label("File Distribution");

        titleLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFFFFF;"
        );

        VBox cardContent = new VBox(15);

        if (scanResult == null
                || scanResult.getFileTypeCounts().isEmpty()) {

            Label emptyLabel = new Label(
                    "Your file distribution chart will appear here after scanning."
            );

            emptyLabel.setWrapText(true);

            emptyLabel.setStyle(
                    "-fx-font-size: 12px;" +
                    "-fx-text-fill: #A1A1AA;"
            );

            cardContent.getChildren().add(emptyLabel);

        } else {

            Map<String, Integer> fileTypeCounts =
                    scanResult.getFileTypeCounts();

            List<Map.Entry<String, Integer>> sortedFileTypes =
                    fileTypeCounts.entrySet()
                            .stream()
                            .filter(entry -> entry.getValue() > 0)
                            .sorted(
                                    Map.Entry.comparingByValue(
                                            Comparator.reverseOrder()
                                    )
                            )
                            .toList();

            NumberAxis numberAxis = new NumberAxis();

            numberAxis.setLabel("Number of Files");
            numberAxis.setForceZeroInRange(true);

            numberAxis.setTickLabelFill(
                    Color.web("#A1A1AA")
            );

            numberAxis.setStyle(
                    "-fx-tick-label-fill: #A1A1AA;" +
                    "-fx-axis-label-fill: #D4D4DC;"
            );

            CategoryAxis categoryAxis = new CategoryAxis();

            categoryAxis.setLabel("File Type");

            categoryAxis.setTickLabelFill(
                    Color.web("#A1A1AA")
            );

            categoryAxis.setStyle(
                    "-fx-tick-label-fill: #A1A1AA;" +
                    "-fx-axis-label-fill: #D4D4DC;"
            );

            BarChart<Number, String> barChart =
                    new BarChart<>(
                            numberAxis,
                            categoryAxis
                    );

            barChart.setLegendVisible(false);
            barChart.setAnimated(false);

            barChart.setHorizontalGridLinesVisible(true);
            barChart.setVerticalGridLinesVisible(false);

            barChart.setBarGap(5);
            barChart.setCategoryGap(12);

            barChart.setPrefSize(450, 260);
            barChart.setMinHeight(250);

            barChart.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-padding: 8px;"
            );

            XYChart.Series<Number, String> series =
                    new XYChart.Series<>();

            List<String> barColors = List.of(
                    "#7C8CFF",
                    "#45C4B0",
                    "#F5B85C",
                    "#E879A9",
                    "#A78BFA",
                    "#65A7E8",
                    "#F08065"
            );

            int colorIndex = 0;

            for (Map.Entry<String, Integer> entry :
                    sortedFileTypes) {

                String fileType = entry.getKey();
                int count = entry.getValue();

                String color = barColors.get(
                        colorIndex % barColors.size()
                );

                XYChart.Data<Number, String> data =
                        new XYChart.Data<>(
                                count,
                                fileType
                        );

                data.nodeProperty().addListener(
                        (observable, oldNode, newNode) -> {

                            if (newNode != null) {
                                newNode.setStyle(
                                        "-fx-bar-fill: " + color + ";"
                                );
                            }
                        }
                );

                series.getData().add(data);

                colorIndex++;
            }

            barChart.getData().add(series);

            Platform.runLater(() -> {

                Node plotBackground =
                        barChart.lookup(".chart-plot-background");

                if (plotBackground != null) {
                    plotBackground.setStyle(
                            "-fx-background-color: #1E1E28;"
                    );
                }

                for (Node gridLine :
                        barChart.lookupAll(".chart-horizontal-grid-lines")) {

                    gridLine.setStyle(
                            "-fx-stroke: #383844;" +
                            "-fx-stroke-dash-array: 3 3;"
                    );
                }

                for (Node gridLine :
                        barChart.lookupAll(".chart-vertical-grid-lines")) {

                    gridLine.setStyle(
                            "-fx-stroke: #383844;"
                    );
                }

                for (Node axisLine :
                        barChart.lookupAll(".axis")) {

                    axisLine.setStyle(
                            "-fx-tick-label-fill: #A1A1AA;" +
                            "-fx-tick-mark-stroke: #555562;" +
                            "-fx-minor-tick-visible: false;"
                    );
                }
            });

            cardContent.getChildren().add(barChart);
        }

        VBox card = new VBox(
                15,
                titleLabel,
                cardContent
        );

        card.setPadding(new Insets(20));

        card.setPrefHeight(370);
        card.setMinHeight(350);

        card.setStyle(
                "-fx-background-color: #24242D;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-color: #353540;" +
                "-fx-border-radius: 14px;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // 13. Converts bytes into a readable storage format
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

            size = size / 1024;
            unitIndex++;
        }

        return String.format(
                "%.2f %s",
                size,
                units[unitIndex]
        );
    }

    // 14. Creates an individual summary card
    private VBox createSummaryCard(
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
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #FFFFFF;"
        );

        Label descriptionLabel = new Label(description);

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

        card.setPrefWidth(250);
        card.setMinHeight(125);

        card.setStyle(
                "-fx-background-color: #24242D;" +
                "-fx-background-radius: 14px;" +
                "-fx-border-color: #353540;" +
                "-fx-border-radius: 14px;"
        );

        return card;
    }
}
