
package com.digitalmess;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ScanService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class HashOptimizationTest {

    public static void main(String[] args) throws Exception {

        // 1. Create a temporary folder for testing
        Path testFolder = Files.createTempDirectory(
                "DigitalMessHashTest");

        System.out.println("Starting hash optimization test...");
        System.out.println("Test folder: " + testFolder);

        // 2. Create three files with exactly the same size
        Path original = testFolder.resolve("original.txt");
        Path copy = testFolder.resolve("copy.txt");
        Path different = testFolder.resolve(
                "same-size-different.txt");

        Files.writeString(original, "same content\n");
        Files.writeString(copy, "same content\n");
        Files.writeString(different, "diff content\n");

        // 3. Create one file with a unique size
        Path unique = testFolder.resolve("unique-size.txt");

        Files.writeString(
                unique,
                "This file has a much longer unique content.\n");

        // 4. Run the scanner
        ScanService scanService = new ScanService();

        ScanResult result = scanService.scanFolder(testFolder);

        // 5. Display the hash information
        System.out.println("\n========== HASH RESULTS ==========");

        for (FileDetail file : result.getFiles()) {

            String fileName = file.getPath()
                    .getFileName()
                    .toString();

            System.out.println("\nFile: " + fileName);
            System.out.println("Size: " + file.getSizeInBytes());
            System.out.println("SHA-256: " + file.getSha256());
            System.out.println(
                    "Duplicate: " + file.isDuplicateContent());
        }

        // 6. Find the unique-size file
        FileDetail uniqueFile = result.getFiles()
                .stream()
                .filter(file -> file.getPath()
                        .getFileName()
                        .toString()
                        .equals("unique-size.txt"))
                .findFirst()
                .orElseThrow();

        // 7. Find the same-size, different-content file
        FileDetail differentFile = result.getFiles()
                .stream()
                .filter(file -> file.getPath()
                        .getFileName()
                        .toString()
                        .equals("same-size-different.txt"))
                .findFirst()
                .orElseThrow();

        // 8. Validate the optimization
        boolean uniqueFileSkippedHashing =
                uniqueFile.getSha256() == null;

        boolean sameSizeFileWasHashed =
                differentFile.getSha256() != null;

        boolean differentContentNotDuplicate =
                !differentFile.isDuplicateContent();

        boolean duplicateGroupCorrect =
                result.getDuplicateFiles() == 1
                && result.getDuplicateGroups().size() == 1
                && result.getDuplicateGroups()
                        .values()
                        .iterator()
                        .next()
                        .size() == 2;

        boolean passed =
                result.getTotalFiles() == 4
                && uniqueFileSkippedHashing
                && sameSizeFileWasHashed
                && differentContentNotDuplicate
                && duplicateGroupCorrect;

        // 9. Display validation results
        System.out.println("\n========== TEST VALIDATION ==========");

        System.out.println(
                "Unique-size file skipped hashing: "
                        + uniqueFileSkippedHashing);

        System.out.println(
                "Same-size file was hashed: "
                        + sameSizeFileWasHashed);

        System.out.println(
                "Different content not marked duplicate: "
                        + differentContentNotDuplicate);

        System.out.println(
                "Duplicate group correctly identified: "
                        + duplicateGroupCorrect);

        System.out.println("\n=====================================");

        System.out.println(
                passed
                        ? "HASH OPTIMIZATION TEST PASSED"
                        : "HASH OPTIMIZATION TEST FAILED");

        System.out.println("=====================================");
    }
}
