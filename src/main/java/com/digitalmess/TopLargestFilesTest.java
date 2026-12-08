
package com.digitalmess;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class TopLargestFilesTest {

    public static void main(String[] args) throws Exception {

        System.out.println("Starting Top Largest Files Test...");

        Path testFolder = Files.createTempDirectory("largest-files-test");

        try {
            // Create five files with different sizes.
            Path file1 = createFile(testFolder, "small.txt", 100);
            Path file2 = createFile(testFolder, "medium.txt", 500);
            Path file3 = createFile(testFolder, "large.txt", 2000);
            Path file4 = createFile(testFolder, "largest.txt", 5000);
            Path file5 = createFile(testFolder, "tiny.txt", 50);

            List<FileDetail> files = List.of(
                    createFileDetail(file1, 100),
                    createFileDetail(file2, 500),
                    createFileDetail(file3, 2000),
                    createFileDetail(file4, 5000),
                    createFileDetail(file5, 50)
            );

            ScanResult result = new ScanResult(
                    5, 0, 7650,
                    0, 0, 0, 0, 0, 0, 0, 0,
                    0, 0, 0, 5,
                    Map.of(), Map.of(), 0,
                    Map.of(), Map.of(),
                    Map.of(), Map.of(), 0,
                    0, 0, 0, 0,
                    Map.of(),
                    files,
                    List.of(),
                    ScanResult.ScanStatus.COMPLETED
            );

            // Test 1: Default top 10.
            List<FileDetail> top10 = result.getTopLargestFiles();

            System.out.println("Default result count: " + top10.size());

            if (top10.size() != 5) {
                throw new AssertionError("Expected 5 files.");
            }

            // Test 2: Verify descending order.
            long previousSize = Long.MAX_VALUE;

            for (FileDetail file : top10) {

                if (file.getSizeInBytes() > previousSize) {
                    throw new AssertionError("Files are not sorted correctly.");
                }

                previousSize = file.getSizeInBytes();

                System.out.println(
                        file.getPath().getFileName()
                                + " | "
                                + file.getSizeInBytes()
                                + " bytes"
                );
            }

            // Test 3: Custom limit.
            List<FileDetail> top3 = result.getTopLargestFiles(3);

            if (top3.size() != 3) {
                throw new AssertionError("Custom limit failed.");
            }

            if (!top3.get(0).getPath().equals(file4)) {
                throw new AssertionError("Largest file is incorrect.");
            }

            // Test 4: Original list remains unchanged.
            if (result.getFiles().get(0).getPath().equals(file4)) {
                throw new AssertionError("Original list was modified.");
            }

            System.out.println("\nTOP LARGEST FILES TEST PASSED");

        } finally {
            // Remove only the temporary test files and directory.
            try (var paths = Files.walk(testFolder)) {
                paths.sorted(java.util.Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (Exception exception) {
                                throw new RuntimeException(exception);
                            }
                        });
            }
        }
    }

    private static Path createFile(
            Path folder,
            String name,
            int size
    ) throws Exception {

        Path file = folder.resolve(name);
        Files.write(file, new byte[size]);
        return file;
    }

    private static FileDetail createFileDetail(
            Path path,
            long size
    ) {

        return new FileDetail(
                path,
                ".txt",
                "Documents",
                "Unknown / Unsupported",
                size,
                LocalDateTime.now(),
                0,
                false,
                size == 0,
                size >= 1024 * 1024,
                false,
                false,
                false,
                false,
                true,
                true,
                false,
                null
        );
    }
}
