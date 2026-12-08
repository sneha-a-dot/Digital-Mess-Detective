
package com.digitalmess;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;
import com.digitalmess.model.ScanResult.ScanError;
import com.digitalmess.service.ScanService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) {

        // Folder that we want to scan.
        // A custom folder can be provided as a command-line argument.
        // Otherwise, Documents/DigitalMessTest is used by default.
        Path folderPath = args.length > 0 && !args[0].isBlank()
                ? Path.of(args[0]).toAbsolutePath().normalize()
                : Path.of(
                        System.getProperty("user.home"),
                        "Documents",
                        "DigitalMessTest"
                );

        // Location where the report will be saved
        Path reportPath = Path.of(
                System.getProperty("user.home"),
                "Documents",
                "DigitalMessScanReport.txt"
        );

        String scanDate = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        );

        long scanStartNanos = System.nanoTime();

        System.out.println("Welcome to Digital Mess Detective!");
        System.out.println("Folder exists: " + Files.exists(folderPath));
        System.out.println("Folder location: " + folderPath);
        System.out.println();

        System.out.println("Starting file scan...");
        System.out.println();

        try {

            // STEP 1: Create the scanning service
            ScanService scanService = new ScanService();

            // STEP 2: Scan the folder and receive live progress updates
            ScanResult result = scanService.scanFolder(
                    folderPath,
                    progress -> {

                        System.out.printf(
                                "\rProcessed: %d | Files: %d | Folders: %d | Current: %s",
                                progress.totalProcessed(),
                                progress.processedFiles(),
                                progress.processedFolders(),
                                progress.currentPath().getFileName()
                        );

                        System.out.flush();
                    }
            );

            // Move to a new line after progress updates finish
            System.out.println();
            System.out.println();
            System.out.println("Folder scanning completed!");

            // STEP 3: Calculate scan duration
            long scanEndNanos = System.nanoTime();

            double durationSeconds =
                    (scanEndNanos - scanStartNanos) / 1_000_000_000.0;

            String completionDate = LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
            );

            // STEP 4: Display scan summary
            displaySummary(result, durationSeconds);

            // STEP 5: Display scan errors
            displayScanErrors(result);

            // STEP 6: Generate the report
            String report = generateReport(
                    result,
                    folderPath,
                    scanDate,
                    completionDate,
                    durationSeconds
            );

            // STEP 7: Export the report
            exportReport(reportPath, report);

        } catch (IOException e) {

            System.out.println("Scan failed: " + e.getMessage());

        } catch (Exception e) {

            System.out.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Display the main scanning statistics
    private static void displaySummary(
            ScanResult result,
            double durationSeconds
    ) {

        System.out.println();
        System.out.println("========== SCAN SUMMARY ==========");

        System.out.println("Scan Status: " + result.getScanStatus());

        System.out.println("Total Files: " + result.getTotalFiles());
        System.out.println("Total Folders: " + result.getTotalFolders());

        System.out.println("Duplicate Files: "
                + result.getDuplicateFiles());

        System.out.println("Duplicate File Names: "
                + result.getDuplicateFileNames());

        System.out.println("Large Files: "
                + result.getLargeFiles());

        System.out.println("Old Files: "
                + result.getOldFiles());

        System.out.println("Empty Files: "
                + result.getEmptyFiles());

        System.out.println("Empty Folders: "
                + result.getEmptyFolders());

        System.out.println("Hidden Files: "
                + result.getHiddenFiles());

        System.out.println("Mismatched Extensions: "
                + result.getMismatchedFiles());

        System.out.println("Final Version Files: "
                + result.getFinalVersionFiles());

        System.out.println("Version Number Files: "
                + result.getVersionNumberFiles());

        System.out.println("Copy Files: "
                + result.getCopyFiles());

        System.out.println("Numbered Duplicate Files: "
                + result.getNumberedDuplicateFiles());

        System.out.println("Recorded Scan Errors: "
                + result.getScanErrors().size());

        System.out.println("Total Storage: "
                + ScanService.formatFileSize(result.getTotalStorage()));

        System.out.printf(
                "Scan Duration: %.2f seconds%n",
                durationSeconds
        );

        System.out.println("==================================");

        displayFileAnalysis(result);
        displayStorageAnalysis(result);
        displayAgeAnalysis(result);
        displayDepthAnalysis(result);
    }

    // Display details of errors encountered during scanning
    private static void displayScanErrors(ScanResult result) {

        System.out.println();
        System.out.println("========== SCAN ERROR DETAILS ==========");

        List<ScanError> scanErrors = result.getScanErrors();

        if (scanErrors.isEmpty()) {

            System.out.println("No scan errors encountered.");

        } else {

            for (ScanError error : scanErrors) {

                System.out.println("Path: " + error.path());
                System.out.println("Reason: " + error.message());
                System.out.println("----------------------------------------");
            }
        }

        System.out.println("========================================");
    }

    // Display file type and extension statistics
    private static void displayFileAnalysis(ScanResult result) {

        System.out.println();
        System.out.println("========== FILE TYPE STATISTICS ==========");

        for (Map.Entry<String, Integer> entry :
                result.getFileTypeCounts().entrySet()) {

            System.out.println(
                    entry.getKey() + ": " + entry.getValue()
            );
        }

        System.out.println();
        System.out.println("========== EXTENSION STATISTICS ==========");

        List<Map.Entry<String, Integer>> extensions =
                new ArrayList<>(
                        result.getExtensionCounts().entrySet()
                );

        extensions.sort((a, b) ->
                Integer.compare(b.getValue(), a.getValue())
        );

        for (Map.Entry<String, Integer> entry : extensions) {

            System.out.println(
                    entry.getKey() + ": " + entry.getValue() + " files"
            );
        }
    }

    // Display storage statistics
    private static void displayStorageAnalysis(ScanResult result) {

        System.out.println();
        System.out.println("========== STORAGE BY CATEGORY ==========");

        for (Map.Entry<String, Long> entry :
                result.getCategoryStorage().entrySet()) {

            System.out.println(
                    entry.getKey() + ": "
                            + ScanService.formatFileSize(entry.getValue())
            );
        }

        System.out.println();
        System.out.println("========== STORAGE BY FOLDER ==========");

        for (Map.Entry<Path, Long> entry :
                result.getFolderStorage().entrySet()) {

            System.out.println(
                    entry.getKey() + ": "
                            + ScanService.formatFileSize(entry.getValue())
            );
        }

        System.out.println();
        System.out.println("Large Files Storage: "
                + ScanService.formatFileSize(
                        result.getLargeFilesStorage()
                ));
    }

    // Display file age distribution
    private static void displayAgeAnalysis(ScanResult result) {

        System.out.println();
        System.out.println("========== FILE AGE DISTRIBUTION ==========");

        System.out.println(
                "Less than 7 days: " + result.getFilesUnder7Days()
        );

        System.out.println(
                "7 to 29 days: " + result.getFiles7To29Days()
        );

        System.out.println(
                "30 to 89 days: " + result.getFiles30To89Days()
        );

        System.out.println(
                "90 days or more: " + result.getFiles90DaysOrMore()
        );
    }

    // Display folder depth analysis
    private static void displayDepthAnalysis(ScanResult result) {

        System.out.println();
        System.out.println("========== FOLDER DEPTH ANALYSIS ==========");

        System.out.println(
                "Deepest Folder Depth: " + result.getDeepestFolderDepth()
        );

        System.out.println("Files by Depth:");

        for (Map.Entry<Integer, Integer> entry :
                result.getFilesByDepth().entrySet()) {

            System.out.println(
                    "Depth " + entry.getKey() + ": "
                            + entry.getValue() + " files"
            );
        }

        System.out.println("Folders by Depth:");

        for (Map.Entry<Integer, Integer> entry :
                result.getFoldersByDepth().entrySet()) {

            System.out.println(
                    "Depth " + entry.getKey() + ": "
                            + entry.getValue() + " folders"
            );
        }
    }

    // Build the text report using ScanResult
    private static String generateReport(
            ScanResult result,
            Path folderPath,
            String scanDate,
            String completionDate,
            double durationSeconds
    ) {

        StringBuilder report = new StringBuilder();

        report.append("==================================================\n");
        report.append("              DIGITAL MESS DETECTIVE\n");
        report.append("                   SCAN REPORT\n");
        report.append("==================================================\n\n");

        report.append("SCAN INFORMATION\n");
        report.append("Scan Started: ").append(scanDate).append("\n");
        report.append("Scanned Folder: ").append(folderPath).append("\n\n");

        report.append("SCAN SUMMARY\n");

        report.append("Scan Status: ")
                .append(result.getScanStatus())
                .append("\n");

        report.append("Total Files: ").append(result.getTotalFiles()).append("\n");
        report.append("Total Folders: ").append(result.getTotalFolders()).append("\n");

        report.append("Duplicate Files: ")
                .append(result.getDuplicateFiles()).append("\n");

        report.append("Duplicate File Names: ")
                .append(result.getDuplicateFileNames()).append("\n");

        report.append("Large Files: ")
                .append(result.getLargeFiles()).append("\n");

        report.append("Old Files: ")
                .append(result.getOldFiles()).append("\n");

        report.append("Empty Files: ")
                .append(result.getEmptyFiles()).append("\n");

        report.append("Empty Folders: ")
                .append(result.getEmptyFolders()).append("\n");

        report.append("Hidden Files: ")
                .append(result.getHiddenFiles()).append("\n");

        report.append("Mismatched Extensions: ")
                .append(result.getMismatchedFiles()).append("\n");

        report.append("Final Version Files: ")
                .append(result.getFinalVersionFiles()).append("\n");

        report.append("Version Number Files: ")
                .append(result.getVersionNumberFiles()).append("\n");

        report.append("Copy Files: ")
                .append(result.getCopyFiles()).append("\n");

        report.append("Numbered Duplicate Files: ")
                .append(result.getNumberedDuplicateFiles()).append("\n");

        report.append("Recorded Scan Errors: ")
                .append(result.getScanErrors().size()).append("\n");

        report.append("Total Storage: ")
                .append(ScanService.formatFileSize(result.getTotalStorage()))
                .append("\n\n");

        report.append("FILE AGE DISTRIBUTION\n");
        report.append("Less than 7 days: ")
                .append(result.getFilesUnder7Days()).append("\n");

        report.append("7 to 29 days: ")
                .append(result.getFiles7To29Days()).append("\n");

        report.append("30 to 89 days: ")
                .append(result.getFiles30To89Days()).append("\n");

        report.append("90 days or more: ")
                .append(result.getFiles90DaysOrMore()).append("\n\n");

        report.append("FILE TYPE STATISTICS\n");

        for (Map.Entry<String, Integer> entry :
                result.getFileTypeCounts().entrySet()) {

            report.append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append("\n");
        }

        report.append("\nEXTENSION STATISTICS\n");

        for (Map.Entry<String, Integer> entry :
                result.getExtensionCounts().entrySet()) {

            report.append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append(" files\n");
        }

        report.append("\nSTORAGE BY CATEGORY\n");

        for (Map.Entry<String, Long> entry :
                result.getCategoryStorage().entrySet()) {

            report.append(entry.getKey())
                    .append(": ")
                    .append(ScanService.formatFileSize(entry.getValue()))
                    .append("\n");
        }

        report.append("\nSTORAGE BY FOLDER\n");

        for (Map.Entry<Path, Long> entry :
                result.getFolderStorage().entrySet()) {

            report.append(entry.getKey())
                    .append(": ")
                    .append(ScanService.formatFileSize(entry.getValue()))
                    .append("\n");
        }

        report.append("\nTOP 5 LARGEST FILES\n");

        List<FileDetail> largestFiles = new ArrayList<>(result.getFiles());

        largestFiles.sort((a, b) ->
                Long.compare(b.getSizeInBytes(), a.getSizeInBytes())
        );

        int topCount = Math.min(5, largestFiles.size());

        for (int i = 0; i < topCount; i++) {

            FileDetail file = largestFiles.get(i);

            report.append(i + 1)
                    .append(". ")
                    .append(file.getPath())
                    .append(" - ")
                    .append(ScanService.formatFileSize(file.getSizeInBytes()))
                    .append("\n");
        }

        report.append("\nINDIVIDUAL FILE DETAILS\n");

        for (FileDetail file : result.getFiles()) {

            report.append("\n----------------------------------------\n");
            report.append("File: ").append(file.getPath()).append("\n");
            report.append("Extension: ").append(file.getExtension()).append("\n");
            report.append("Category: ").append(file.getCategory()).append("\n");
            report.append("Actual Type: ").append(file.getActualFileType()).append("\n");

            report.append("Size: ")
                    .append(ScanService.formatFileSize(file.getSizeInBytes()))
                    .append("\n");

            report.append("Last Modified: ")
                    .append(file.getLastModified()).append("\n");

            report.append("Depth: ").append(file.getDepth()).append("\n");
            report.append("Hidden: ").append(file.isHidden()).append("\n");
            report.append("Empty: ").append(file.isEmpty()).append("\n");
            report.append("Large: ").append(file.isLarge()).append("\n");
            report.append("Old: ").append(file.isOld()).append("\n");
            report.append("Duplicate Content: ")
                    .append(file.isDuplicateContent()).append("\n");

            report.append("Duplicate File Name: ")
                    .append(file.isDuplicateFileName()).append("\n");

            report.append("Mismatched Extension: ")
                    .append(file.isMismatchedExtension()).append("\n");

            report.append("Readable: ").append(file.isReadable()).append("\n");
            report.append("Writable: ").append(file.isWritable()).append("\n");
            report.append("Executable: ").append(file.isExecutable()).append("\n");
            report.append("SHA-256: ").append(file.getSha256()).append("\n");
        }

        // Add recorded scan errors to the report
        report.append("\nSCAN ERROR DETAILS\n");

        List<ScanError> scanErrors = result.getScanErrors();

        if (scanErrors.isEmpty()) {

            report.append("No scan errors encountered.\n");

        } else {

            for (ScanError error : scanErrors) {

                report.append("\nPath: ")
                        .append(error.path()).append("\n");

                report.append("Reason: ")
                        .append(error.message()).append("\n");
            }
        }

        report.append("\nSCAN COMPLETION\n");
        report.append("Scan Completed: ").append(completionDate).append("\n");

        report.append("Scan Status: ")
                .append(result.getScanStatus())
                .append("\n");

        report.append(String.format(
                "Total Scan Duration: %.2f seconds%n",
                durationSeconds
        ));

        report.append("\n==================================================\n");
        report.append("             END OF SCAN REPORT\n");
        report.append("==================================================\n");

        return report.toString();
    }

    // Export report to the Documents folder
    private static void exportReport(
            Path reportPath,
            String report
    ) {

        try {

            Files.createDirectories(reportPath.getParent());

            Files.writeString(reportPath, report);

            System.out.println();
            System.out.println("========================================");
            System.out.println("Scan report exported successfully!");
            System.out.println("Report location: " + reportPath);
            System.out.println("========================================");

        } catch (IOException e) {

            System.out.println(
                    "Could not export scan report: " + e.getMessage()
            );
        }
    }
}
