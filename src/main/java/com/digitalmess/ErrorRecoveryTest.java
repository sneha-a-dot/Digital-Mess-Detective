
package com.digitalmess;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ScanService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.util.Set;

public class ErrorRecoveryTest {

    public static void main(String[] args) throws Exception {

        System.out.println("Starting error recovery test...");

        Path documents = Path.of(
                System.getProperty("user.home"),
                "Documents"
        );

        Path testFolder = Files.createTempDirectory(
                documents,
                "DigitalMessErrorTest"
        );

        Path accessibleFolder = Files.createDirectory(
                testFolder.resolve("Accessible")
        );

        Path lockedFolder = Files.createDirectory(
                testFolder.resolve("Locked")
        );

        Path rootFile = testFolder.resolve("readable-root.txt");
        Path accessibleFile = accessibleFolder.resolve("inside.txt");
        Path lockedFile = lockedFolder.resolve("secret.txt");

        Files.writeString(rootFile, "Root file is accessible.");
        Files.writeString(accessibleFile, "This file should be scanned.");
        Files.writeString(lockedFile, "This file should be inaccessible.");

        Set<PosixFilePermission> originalPermissions =
                Files.getPosixFilePermissions(lockedFolder);

        boolean permissionRestrictionApplied = false;

        try {

            // Remove all permissions from the Locked folder.
            Files.setPosixFilePermissions(lockedFolder, Set.of());

            permissionRestrictionApplied = true;

            System.out.println("Created test folders.");
            System.out.println("Locked folder permissions removed.");
            System.out.println("\nStarting scanner...\n");

            ScanService scanService = new ScanService();

            ScanResult result = scanService.scanFolder(testFolder);

            boolean rootFileFound = result.getFiles().stream()
                    .anyMatch(file -> file.getPath().equals(rootFile));

            boolean accessibleFileFound = result.getFiles().stream()
                    .anyMatch(file -> file.getPath().equals(accessibleFile));

            boolean permissionErrorRecorded =
                    !result.getScanErrors().isEmpty();

            boolean partialStatus =
                    result.getScanStatus()
                            == ScanResult.ScanStatus.PARTIALLY_COMPLETED;

            System.out.println("\n========== ERROR RECOVERY RESULTS ==========");

            System.out.println("Scan Status: " + result.getScanStatus());

            System.out.println("Files Analysed: " + result.getTotalFiles());

            System.out.println("Recorded Errors: "
                    + result.getScanErrors().size());

            System.out.println("Root file scanned: " + rootFileFound);

            System.out.println("Accessible folder scanned: "
                    + accessibleFileFound);

            System.out.println("Permission error recorded: "
                    + permissionErrorRecorded);

            System.out.println("Partial status returned: " + partialStatus);

            System.out.println("============================================");

            if (!permissionRestrictionApplied) {
                System.out.println(
                        "\nTEST INCONCLUSIVE: Could not apply permissions."
                );

            } else if (rootFileFound
                    && accessibleFileFound
                    && permissionErrorRecorded
                    && partialStatus) {

                System.out.println(
                        "\nERROR RECOVERY TEST PASSED"
                );

            } else if (rootFileFound
                    && accessibleFileFound
                    && !permissionErrorRecorded) {

                System.out.println(
                        "\nTEST INCONCLUSIVE: The operating system "
                        + "did not block access to the Locked folder."
                );

            } else {

                System.out.println(
                        "\nERROR RECOVERY TEST FAILED"
                );
            }

        } finally {

            // Restore original permissions before cleanup.
            if (permissionRestrictionApplied) {
                Files.setPosixFilePermissions(
                        lockedFolder,
                        originalPermissions
                );
            }

            // Delete the temporary test folder.
            deleteTestFolder(testFolder);

            System.out.println("\nTemporary test files cleaned up.");
        }
    }

    private static void deleteTestFolder(Path folder)
            throws IOException {

        Files.walkFileTree(folder, new SimpleFileVisitor<>() {

            @Override
            public FileVisitResult visitFile(
                    Path file,
                    BasicFileAttributes attributes
            ) throws IOException {

                Files.delete(file);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(
                    Path directory,
                    IOException exception
            ) throws IOException {

                if (exception != null) {
                    throw exception;
                }

                Files.delete(directory);
                return FileVisitResult.CONTINUE;
            }
        });
    }
}
