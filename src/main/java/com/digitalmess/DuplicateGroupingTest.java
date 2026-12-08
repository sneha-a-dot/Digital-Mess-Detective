package com.digitalmess;

import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ScanService;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class DuplicateGroupingTest {

    public static void main(String[] args) throws Exception {

        Path testFolder = Path.of(
                System.getProperty("user.home"),
                "Documents",
                "DuplicateGroupingTest");

        System.out.println("Starting duplicate grouping test...");
        System.out.println("Scanning: " + testFolder);


        ScanService scanService = new ScanService();

        ScanResult result = scanService.scanFolder(testFolder);

        System.out.println("\n========== SCAN RESULTS ==========");
        System.out.println("Total files: " + result.getTotalFiles());
        System.out.println("Duplicate files: " + result.getDuplicateFiles());
        System.out.println("Duplicate groups: " + result.getDuplicateGroups().size());

        System.out.println("\n========== DUPLICATE GROUPS ==========");

        for (Map.Entry<String, List<Path>> entry : result.getDuplicateGroups().entrySet()) {

            System.out.println("\nSHA-256: " + entry.getKey());

            for (Path filePath : entry.getValue()) {
                System.out.println("  File: " + filePath);
            }

            System.out.println(
                    "  Files in this group: " + entry.getValue().size());
        }

        System.out.println("\n========== TEST VALIDATION ==========");

        boolean passed = result.getTotalFiles() == 4
                && result.getDuplicateFiles() == 2
                && result.getDuplicateGroups().size() == 1
                && result.getDuplicateGroups()
                        .values()
                        .iterator()
                        .next()
                        .size() == 3;

        System.out.println(
                passed ? "DUPLICATE GROUPING TEST PASSED"
                        : "DUPLICATE GROUPING TEST FAILED");

        System.out.println("=====================================");
    }
}
