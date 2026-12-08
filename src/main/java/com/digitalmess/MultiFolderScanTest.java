package com.digitalmess;

import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ComputerScanConfig;
import com.digitalmess.service.ScanService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public class MultiFolderScanTest {

    public static void main(String[] args) throws IOException {

        System.out.println("Starting multi-folder scan test...");

        // Create a temporary test directory.
        Path testRoot = Files.createTempDirectory("digital-mess-test-");

        try {
            // Create two folders to scan.
            Path folderA = Files.createDirectories(
                    testRoot.resolve("FolderA")
            );

            Path folderB = Files.createDirectories(
                    testRoot.resolve("FolderB")
            );

            // Create an excluded folder inside FolderA.
            Path privateFolder = Files.createDirectories(
                    folderA.resolve("Private")
            );

            // Create test files.
            Files.writeString(
                    folderA.resolve("shared.txt"),
                    "same content"
            );

            Files.writeString(
                    folderB.resolve("copy.txt"),
                    "same content"
            );

            Files.writeString(
                    folderA.resolve("unique.txt"),
                    "only in Folder A"
            );

            Files.writeString(
                    privateFolder.resolve("secret.txt"),
                    "should not be scanned"
            );

            Files.writeString(
                    folderA.resolve(".hidden-note.txt"),
                    "hidden file"
            );

            // Configure the multi-folder scan.
            ComputerScanConfig config = new ComputerScanConfig(
                    List.of(folderA, folderB),
                    Set.of(privateFolder),
                    false
            );

            // Run the scanner.
            ScanService scanService = new ScanService();

            ScanResult result = scanService.scanFolders(config);

            // Validate the results.
            boolean correctFileCount = result.getTotalFiles() == 3;

            boolean duplicateDetected =
                    result.getDuplicateFiles() == 1
                    && result.getDuplicateGroups().size() == 1;

            boolean correctStatus =
                    result.getScanStatus() == ScanResult.ScanStatus.COMPLETED;

            boolean noScanErrors = result.getScanErrors().isEmpty();

            System.out.println("\n========== SCAN RESULTS ==========");

            System.out.println("Total files: " + result.getTotalFiles());
            System.out.println("Duplicate files: " + result.getDuplicateFiles());
            System.out.println("Duplicate groups: " + result.getDuplicateGroups().size());
            System.out.println("Scan status: " + result.getScanStatus());
            System.out.println("Scan errors: " + result.getScanErrors().size());

            System.out.println("\n========== VALIDATION ==========");

            System.out.println("Both folders scanned: " + correctFileCount);
            System.out.println("Cross-folder duplicate detected: " + duplicateDetected);
            System.out.println("Scan completed: " + correctStatus);
            System.out.println("No scan errors: " + noScanErrors);

            boolean passed = correctFileCount
                    && duplicateDetected
                    && correctStatus
                    && noScanErrors;

            System.out.println("\n================================");

            if (passed) {
                System.out.println("MULTI-FOLDER SCAN TEST PASSED");
            } else {
                System.out.println("MULTI-FOLDER SCAN TEST FAILED");
                throw new AssertionError("Multi-folder scan validation failed.");
            }

            System.out.println("================================");

        } finally {
            // Remove the temporary test files and folders.
            deleteTestDirectory(testRoot);
        }
    }

    private static void deleteTestDirectory(Path root) throws IOException {

        try (var paths = Files.walk(root)) {

            for (Path path : paths
                    .sorted(Comparator.reverseOrder())
                    .toList()) {

                Files.deleteIfExists(path);
            }
        }
    }
}