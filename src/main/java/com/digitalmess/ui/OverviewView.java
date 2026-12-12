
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
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class OverviewView {

    private static final String BACKGROUND = "#0B0D14";
    private static final String SURFACE = "#141824";
    private static final String BORDER = "#282F40";
    private static final String PRIMARY = "#F1F3F9";
    private static final String SECONDARY = "#9299AB";
    private static final String ACCENT = "#9387FF";

    // MAIN DASHBOARD

    public Parent createView(ScanResult scanResult) {

        VBox dashboard = new VBox(25);

        dashboard.setPadding(new Insets(32, 34, 38, 34));
        dashboard.setStyle("-fx-background-color: " + BACKGROUND + ";");

        VBox heading = createHeader();

        VBox hero = createHeroSection(scanResult);

        GridPane summaryGrid = createSummaryGrid(scanResult);

        VBox analyticsHeading = createSectionHeading(
                "Storage intelligence",
                "Understand how your files occupy storage."
        );

        HBox analyticsCards = new HBox(
                18,
                createStorageAnalyticsCard(scanResult),
                createFileDistributionCard(scanResult)
        );

        analyticsCards.setAlignment(Pos.TOP_CENTER);

        HBox.setHgrow(analyticsCards.getChildren().get(0), Priority.ALWAYS);
        HBox.setHgrow(analyticsCards.getChildren().get(1), Priority.ALWAYS);

        VBox largestFilesHeading = createSectionHeading(
                "Largest files",
                "The files occupying the most space on your computer."
        );

        VBox largestFiles = createLargestFilesCard(scanResult);

        VBox activityHeading = createSectionHeading(
                "Recent activity",
                "Your latest storage analysis."
        );

        VBox activityCard = createActivityCard(scanResult);

        dashboard.getChildren().addAll(
                heading,
                hero,
                summaryGrid,
                analyticsHeading,
                analyticsCards,
                largestFilesHeading,
                largestFiles,
                activityHeading,
                activityCard
        );

        ScrollPane scrollPane = new ScrollPane();

        scrollPane.setContent(dashboard);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);

        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        scrollPane.setStyle(
                "-fx-background: " + BACKGROUND + ";" +
                "-fx-background-color: " + BACKGROUND + ";" +
                "-fx-border-color: transparent;"
        );

        return scrollPane;
    }

    // HEADER

    private VBox createHeader() {

        Label eyebrow = new Label("YOUR DIGITAL ENVIRONMENT");

        eyebrow.setStyle(
                "-fx-text-fill: " + ACCENT + ";" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 2px;"
        );

        Label title = new Label("Storage overview");

        title.setStyle(
                "-fx-text-fill: " + PRIMARY + ";" +
                "-fx-font-size: 31px;" +
                "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
                "A clearer picture of your digital space."
        );

        subtitle.setStyle(
                "-fx-text-fill: " + SECONDARY + ";" +
                "-fx-font-size: 13px;"
        );

        return new VBox(8, eyebrow, title, subtitle);
    }

    // HERO SECTION

    private VBox createHeroSection(ScanResult scanResult) {

        VBox hero = new VBox(17);

        hero.setPadding(new Insets(25, 27, 25, 27));

        hero.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #20223B, #151A2A);" +
                "-fx-background-radius: 17px;" +
                "-fx-border-color: #383858;" +
                "-fx-border-radius: 17px;"
        );

        HBox topRow = new HBox();
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox titleArea = new VBox(7);

        Label eyebrow = new Label("STORAGE INTELLIGENCE");

        eyebrow.setStyle(
                "-fx-text-fill: #B3A9FF;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1.8px;"
        );

        Label title = new Label(
                scanResult == null
                        ? "Your digital space starts here."
                        : "Your storage, understood."
        );

        title.setWrapText(true);

        title.setStyle(
                "-fx-text-fill: white;" +
                "-fx-font-size: 21px;" +
                "-fx-font-weight: bold;"
        );

        Label description = new Label(
                scanResult == null
                        ? "Run your first scan to discover files, duplicates and storage patterns."
                        : "Your latest scan has mapped your accessible files and storage patterns."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: #A9AEC2;" +
                "-fx-font-size: 12px;"
        );

        titleArea.getChildren().addAll(eyebrow, title, description);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox status = createStatusIndicator(scanResult);

        topRow.getChildren().addAll(titleArea, spacer, status);

        hero.getChildren().add(topRow);

        if (scanResult != null) {

            HBox quickStats = new HBox(30);

            quickStats.getChildren().addAll(
                    createHeroStat(
                            "FILES ANALYSED",
                            String.valueOf(scanResult.getTotalFiles())
                    ),
                    createHeroStat(
                            "FOLDERS DISCOVERED",
                            String.valueOf(scanResult.getTotalFolders())
                    ),
                    createHeroStat(
                            "STORAGE INDEXED",
                            formatStorage(scanResult.getTotalStorage())
                    )
            );

            hero.getChildren().add(quickStats);
        }

        return hero;
    }

    private VBox createStatusIndicator(ScanResult scanResult) {

        boolean hasScan = scanResult != null;

        String statusText = hasScan
                ? String.valueOf(scanResult.getScanStatus())
                : "AWAITING FIRST SCAN";

        Label dot = new Label("●");

        dot.setStyle(
                "-fx-text-fill: " +
                (hasScan ? "#55D6A0" : "#E6B65C") +
                ";-fx-font-size: 9px;"
        );

        Label text = new Label(statusText);

        text.setStyle(
                "-fx-text-fill: " +
                (hasScan ? "#A9E5C8" : "#E6C98D") +
                ";-fx-font-size: 9px;" +
                "-fx-font-weight: bold;"
        );

        HBox indicator = new HBox(8, dot, text);

        indicator.setAlignment(Pos.CENTER);
        indicator.setPadding(new Insets(9, 12, 9, 12));

        indicator.setStyle(
                "-fx-background-color: " +
                (hasScan ? "#19332D" : "#38301F") +
                ";-fx-background-radius: 20px;"
        );

        VBox wrapper = new VBox(indicator);
        wrapper.setAlignment(Pos.TOP_RIGHT);

        return wrapper;
    }

    private VBox createHeroStat(String title, String value) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-text-fill: #858CA5;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;"
        );

        Label valueLabel = new Label(value);

        valueLabel.setStyle(
                "-fx-text-fill: #F5F5FF;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;"
        );

        return new VBox(7, titleLabel, valueLabel);
    }

    // SUMMARY CARDS

    private GridPane createSummaryGrid(ScanResult scanResult) {

        GridPane grid = new GridPane();

        grid.setHgap(13);
        grid.setVgap(13);

        for (int i = 0; i < 4; i++) {

            ColumnConstraints column = new ColumnConstraints();

            column.setPercentWidth(25);
            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(column);
        }

        String files = "—";
        String storage = "—";
        String duplicates = "—";
        String issues = "—";

        if (scanResult != null) {

            files = String.valueOf(scanResult.getTotalFiles());

            storage = formatStorage(scanResult.getTotalStorage());

            duplicates = String.valueOf(scanResult.getDuplicateFiles());

            int totalIssues =
                    scanResult.getDuplicateFiles()
                    + scanResult.getDuplicateFileNames()
                    + scanResult.getLargeFiles()
                    + scanResult.getOldFiles()
                    + scanResult.getEmptyFiles()
                    + scanResult.getEmptyFolders()
                    + scanResult.getHiddenFiles()
                    + scanResult.getMismatchedFiles();

            issues = String.valueOf(totalIssues);
        }

        grid.add(createSummaryCard(
                "01", "Total files", files,
                "Files analysed", "#8D83FF"
        ), 0, 0);

        grid.add(createSummaryCard(
                "02", "Storage indexed", storage,
                "Space occupied", "#48C5B1"
        ), 1, 0);

        grid.add(createSummaryCard(
                "03", "Duplicate files", duplicates,
                "Repeated content", "#E8A96B"
        ), 2, 0);

        grid.add(createSummaryCard(
                "04", "Issues detected", issues,
                "Total issue findings", "#E47FA9"
        ), 3, 0);

        return grid;
    }

    private VBox createSummaryCard(
            String number,
            String title,
            String value,
            String description,
            String accent
    ) {

        Label index = new Label(number);

        index.setStyle(
                "-fx-text-fill: " + accent + ";" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;"
        );

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-text-fill: " + SECONDARY + ";" +
                "-fx-font-size: 11px;"
        );

        Label valueLabel = new Label(value);

        valueLabel.setStyle(
                "-fx-text-fill: " + PRIMARY + ";" +
                "-fx-font-size: 23px;" +
                "-fx-font-weight: bold;"
        );

        valueLabel.setMaxWidth(Double.MAX_VALUE);

        Label descriptionLabel = new Label(description);

        descriptionLabel.setStyle(
                "-fx-text-fill: #727B90;" +
                "-fx-font-size: 10px;"
        );

        VBox card = new VBox(
                10,
                index,
                titleLabel,
                valueLabel,
                descriptionLabel
        );

        card.setPadding(new Insets(17));
        card.setMinHeight(145);
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: " + SURFACE + ";" +
                "-fx-background-radius: 14px;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 14px;"
        );

        GridPane.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // SECTION HEADINGS

    private VBox createSectionHeading(String title, String subtitle) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-text-fill: " + PRIMARY + ";" +
                "-fx-font-size: 19px;" +
                "-fx-font-weight: bold;"
        );

        Label subtitleLabel = new Label(subtitle);

        subtitleLabel.setStyle(
                "-fx-text-fill: " + SECONDARY + ";" +
                "-fx-font-size: 11px;"
        );

        return new VBox(5, titleLabel, subtitleLabel);
    }

    // STORAGE CATEGORY DONUT CHART

    private VBox createStorageAnalyticsCard(ScanResult scanResult) {

        VBox content = new VBox(15);

        Label title = createCardTitle("Storage by category");

        if (scanResult == null
                || scanResult.getCategoryStorage().isEmpty()) {

            content.getChildren().add(
                    createEmptyMessage(
                            "Category analytics will appear after your first scan."
                    )
            );

        } else {

            Map<String, Long> categoryStorage =
                    scanResult.getCategoryStorage();

            List<Map.Entry<String, Long>> sortedCategories =
                    categoryStorage.entrySet()
                            .stream()
                            .filter(entry -> entry.getValue() > 0)
                            .sorted(Map.Entry.comparingByValue(
                                    Comparator.reverseOrder()
                            ))
                            .toList();

            List<String> colors = List.of(
                    "#8D83FF", "#48C5B1", "#E8A96B",
                    "#E47FA9", "#76A9EC", "#B18BE8", "#6CC6A0"
            );

            PieChart pieChart = new PieChart();

            pieChart.setLegendVisible(false);
            pieChart.setLabelsVisible(false);
            pieChart.setAnimated(false);
            pieChart.setClockwise(false);
            pieChart.setStartAngle(90);
            pieChart.setPrefSize(250, 230);
            pieChart.setMinSize(200, 210);

            pieChart.setStyle("-fx-background-color: transparent;");

            VBox legend = new VBox(12);

            long total = 0;
            int index = 0;

            for (Map.Entry<String, Long> entry : sortedCategories) {

                String category = entry.getKey();
                long size = entry.getValue();

                total += size;

                String color = colors.get(index % colors.size());

                PieChart.Data slice = new PieChart.Data(category, size);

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

                Circle dot = new Circle(4.5, Color.web(color));

                Label categoryLabel = new Label(category);

                categoryLabel.setStyle(
                        "-fx-text-fill: #CDD2DF;" +
                        "-fx-font-size: 11px;"
                );

                Label sizeLabel = new Label(formatStorage(size));

                sizeLabel.setStyle(
                        "-fx-text-fill: #9299AB;" +
                        "-fx-font-size: 10px;"
                );

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                HBox item = new HBox(
                        8, dot, categoryLabel, spacer, sizeLabel
                );

                item.setAlignment(Pos.CENTER_LEFT);
                legend.getChildren().add(item);

                index++;
            }

            Circle hole = new Circle(49, Color.web(SURFACE));
            hole.setStroke(Color.web(BORDER));

            Label totalTitle = new Label("TOTAL");

            totalTitle.setStyle(
                    "-fx-text-fill: " + SECONDARY + ";" +
                    "-fx-font-size: 9px;" +
                    "-fx-font-weight: bold;"
            );

            Label totalValue = new Label(formatStorage(total));

            totalValue.setStyle(
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 14px;" +
                    "-fx-font-weight: bold;"
            );

            VBox centerLabels = new VBox(5, totalTitle, totalValue);
            centerLabels.setAlignment(Pos.CENTER);

            StackPane center = new StackPane(hole, centerLabels);
            StackPane chart = new StackPane(pieChart, center);

            chart.setAlignment(Pos.CENTER);

            HBox chartLayout = new HBox(10, chart, legend);
            chartLayout.setAlignment(Pos.CENTER_LEFT);

            HBox.setHgrow(legend, Priority.ALWAYS);

            content.getChildren().add(chartLayout);
        }

        return createAnalyticsCard(title, content);
    }

    // FILE DISTRIBUTION CHART

    private VBox createFileDistributionCard(ScanResult scanResult) {

        VBox content = new VBox(15);

        Label title = createCardTitle("File distribution");

        if (scanResult == null
                || scanResult.getFileTypeCounts().isEmpty()) {

            content.getChildren().add(
                    createEmptyMessage(
                            "Your file type breakdown will appear after scanning."
                    )
            );

        } else {

            Map<String, Integer> fileTypeCounts =
                    scanResult.getFileTypeCounts();

            List<Map.Entry<String, Integer>> sortedTypes =
                    fileTypeCounts.entrySet()
                            .stream()
                            .filter(entry -> entry.getValue() > 0)
                            .sorted(Map.Entry.comparingByValue(
                                    Comparator.reverseOrder()
                            ))
                            .limit(8)
                            .toList();

            NumberAxis numberAxis = new NumberAxis();

            numberAxis.setForceZeroInRange(true);
            numberAxis.setTickLabelFill(Color.web(SECONDARY));

            numberAxis.setStyle(
                    "-fx-tick-label-fill: #9299AB;" +
                    "-fx-axis-label-fill: #9299AB;"
            );

            CategoryAxis categoryAxis = new CategoryAxis();

            categoryAxis.setTickLabelFill(Color.web(SECONDARY));

            categoryAxis.setStyle(
                    "-fx-tick-label-fill: #9299AB;"
            );

            BarChart<Number, String> chart =
                    new BarChart<>(numberAxis, categoryAxis);

            chart.setLegendVisible(false);
            chart.setAnimated(false);
            chart.setHorizontalGridLinesVisible(true);
            chart.setVerticalGridLinesVisible(false);
            chart.setBarGap(5);
            chart.setCategoryGap(11);
            chart.setPrefHeight(260);
            chart.setMinHeight(240);

            chart.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-padding: 4px;"
            );

            XYChart.Series<Number, String> series =
                    new XYChart.Series<>();

            List<String> colors = List.of(
                    "#8D83FF", "#48C5B1", "#E8A96B",
                    "#E47FA9", "#76A9EC", "#B18BE8",
                    "#6CC6A0", "#D28A73"
            );

            int index = 0;

            for (Map.Entry<String, Integer> entry : sortedTypes) {

                String color = colors.get(index % colors.size());

                XYChart.Data<Number, String> data =
                        new XYChart.Data<>(
                                entry.getValue(),
                                entry.getKey()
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
                index++;
            }

            chart.getData().add(series);

            Platform.runLater(() -> {

                Node plot = chart.lookup(".chart-plot-background");

                if (plot != null) {
                    plot.setStyle(
                            "-fx-background-color: transparent;"
                    );
                }

                for (Node axis : chart.lookupAll(".axis")) {
                    axis.setStyle(
                            "-fx-tick-label-fill: #9299AB;" +
                            "-fx-tick-mark-stroke: #555D70;"
                    );
                }

                for (Node gridLine :
                        chart.lookupAll(".chart-horizontal-grid-lines")) {

                    gridLine.setStyle(
                            "-fx-stroke: #303749;" +
                            "-fx-stroke-dash-array: 3 4;"
                    );
                }
            });

            content.getChildren().add(chart);
        }

        return createAnalyticsCard(title, content);
    }

    // ANALYTICS CARD

    private VBox createAnalyticsCard(Label title, VBox content) {

        VBox card = new VBox(19, title, content);

        card.setPadding(new Insets(21));
        card.setMinHeight(335);
        card.setPrefHeight(355);

        card.setStyle(
                "-fx-background-color: " + SURFACE + ";" +
                "-fx-background-radius: 15px;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 15px;"
        );

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    // LARGEST FILES

    private VBox createLargestFilesCard(ScanResult scanResult) {

        VBox card = new VBox(14);

        card.setPadding(new Insets(20));

        card.setStyle(
                "-fx-background-color: " + SURFACE + ";" +
                "-fx-background-radius: 15px;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 15px;"
        );

        if (scanResult == null || scanResult.getFiles().isEmpty()) {

            card.getChildren().add(
                    createEmptyMessage(
                            "Your largest files will appear here after scanning."
                    )
            );

            return card;
        }

        List<FileDetail> files = scanResult.getTopLargestFiles();

        HBox header = new HBox(15);

        header.setPadding(new Insets(0, 0, 12, 0));

        Label nameHeading = createTableHeading("FILE NAME");
        Label pathHeading = createTableHeading("LOCATION");
        Label sizeHeading = createTableHeading("SIZE");

        nameHeading.setPrefWidth(180);
        pathHeading.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(pathHeading, Priority.ALWAYS);

        sizeHeading.setMinWidth(90);
        sizeHeading.setAlignment(Pos.CENTER_RIGHT);

        header.getChildren().addAll(
                nameHeading, pathHeading, sizeHeading
        );

        card.getChildren().add(header);

        int limit = Math.min(10, files.size());

        for (int i = 0; i < limit; i++) {

            FileDetail file = files.get(i);

            String fileName = file.getPath()
                    .getFileName()
                    .toString();

            Label name = new Label(fileName);

            name.setStyle(
                    "-fx-text-fill: #E9EBF3;" +
                    "-fx-font-size: 11px;" +
                    "-fx-font-weight: bold;"
            );

            name.setMaxWidth(Double.MAX_VALUE);
            name.setEllipsisString("...");

            Label path = new Label(file.getPath().toString());

            path.setStyle(
                    "-fx-text-fill: #858DA2;" +
                    "-fx-font-size: 10px;"
            );

            path.setMaxWidth(Double.MAX_VALUE);
            path.setEllipsisString("...");

            Label size = new Label(
                    formatStorage(file.getSizeInBytes())
            );

            size.setStyle(
                    "-fx-text-fill: #A99FFF;" +
                    "-fx-font-size: 11px;" +
                    "-fx-font-weight: bold;"
            );

            size.setMinWidth(90);
            size.setAlignment(Pos.CENTER_RIGHT);

            HBox row = new HBox(15, name, path, size);

            row.setAlignment(Pos.CENTER_LEFT);

            name.setPrefWidth(180);
            HBox.setHgrow(path, Priority.ALWAYS);

            row.setPadding(new Insets(11, 0, 11, 0));

            row.setStyle(
                    "-fx-border-color: transparent transparent #282F40 transparent;"
            );

            card.getChildren().add(row);
        }

        return card;
    }

    // RECENT ACTIVITY

    private VBox createActivityCard(ScanResult scanResult) {

        VBox card = new VBox(15);

        card.setPadding(new Insets(21));

        card.setStyle(
                "-fx-background-color: " + SURFACE + ";" +
                "-fx-background-radius: 15px;" +
                "-fx-border-color: " + BORDER + ";" +
                "-fx-border-radius: 15px;"
        );

        if (scanResult == null) {

            card.getChildren().add(
                    createEmptyMessage(
                            "No recent scans yet. Visit Scan Center to analyse your storage."
                    )
            );

            return card;
        }

        Label status = new Label(
                "LATEST SCAN  ·  " + scanResult.getScanStatus()
        );

        status.setStyle(
                "-fx-text-fill: #A99FFF;" +
                "-fx-font-size: 10px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1px;"
        );

        Label description = new Label(
                "Your latest storage analysis has been completed with the following results."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: " + SECONDARY + ";" +
                "-fx-font-size: 12px;"
        );

        HBox details = new HBox(25);

        details.getChildren().addAll(
                createActivityStat(
                        "FILES",
                        String.valueOf(scanResult.getTotalFiles())
                ),
                createActivityStat(
                        "FOLDERS",
                        String.valueOf(scanResult.getTotalFolders())
                ),
                createActivityStat(
                        "SCAN ERRORS",
                        String.valueOf(scanResult.getScanErrorsCount())
                )
        );

        card.getChildren().addAll(status, description, details);

        return card;
    }

    private VBox createActivityStat(String title, String value) {

        Label heading = new Label(title);

        heading.setStyle(
                "-fx-text-fill: #747E94;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;"
        );

        Label result = new Label(value);

        result.setStyle(
                "-fx-text-fill: " + PRIMARY + ";" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;"
        );

        return new VBox(6, heading, result);
    }

    // REUSABLE COMPONENTS

    private Label createCardTitle(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-text-fill: " + PRIMARY + ";" +
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;"
        );

        return label;
    }

    private Label createTableHeading(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-text-fill: #778198;" +
                "-fx-font-size: 9px;" +
                "-fx-font-weight: bold;" +
                "-fx-letter-spacing: 1px;"
        );

        return label;
    }

    private Label createEmptyMessage(String message) {

        Label label = new Label(message);

        label.setWrapText(true);

        label.setStyle(
                "-fx-text-fill: " + SECONDARY + ";" +
                "-fx-font-size: 11px;"
        );

        return label;
    }

    // STORAGE FORMATTING

    private String formatStorage(long bytes) {

        if (bytes < 1024) {
            return bytes + " B";
        }

        double size = bytes;

        String[] units = {
                "B", "KB", "MB", "GB", "TB"
        };

        int unitIndex = 0;

        while (size >= 1024
                && unitIndex < units.length - 1) {

            size /= 1024;
            unitIndex++;
        }

        return String.format(
                "%.2f %s",
                size,
                units[unitIndex]
        );
    }
}
