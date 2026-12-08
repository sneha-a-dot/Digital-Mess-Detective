
package com.digitalmess;

import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ScanService;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

public class CancellationTest {

    public static void main(String[] args) throws Exception {

        ScanService scanService = new ScanService();

        // Use a custom folder if provided; otherwise use the default test folder.
        Path folderPath = args.length > 0 && !args[0].isBlank()
                ? Path.of(args[0]).toAbsolutePath().normalize()
                : Path.of(
                        System.getProperty("user.home"),
                        "Documents",
                        "DigitalMessTest"
                );

        // Shared cancellation flag
        AtomicBoolean cancellationRequested =
                new AtomicBoolean(false);

        System.out.println("Starting cancellation test...");
        System.out.println("Folder location: " + folderPath);
        System.out.println();

        // Start scanning with progress and cancellation support
        ScanResult result = scanService.scanFolder(
                folderPath,

                progress -> {

                    System.out.printf(
                            "Processed: %d | Files: %d | Folders: %d%n",
                            progress.totalProcessed(),
                            progress.processedFiles(),
                            progress.processedFolders()
                    );

                    // Request cancellation after 5 processed entries
                    if (progress.totalProcessed() >= 5) {

                        System.out.println(
                                "\nCancellation requested!"
                        );

                        cancellationRequested.set(true);
                    }
                },

                cancellationRequested
        );

        // Display final results
        System.out.println("\n========== CANCELLATION TEST ==========");

        System.out.println(
                "Scan Status: " + result.getScanStatus()
        );

        System.out.println(
                "Files Analysed: " + result.getTotalFiles()
        );

        System.out.println(
                "Folders Analysed: " + result.getTotalFolders()
        );

        System.out.println(
                "Collected File Details: " + result.getFiles().size()
        );

        System.out.println(
                "Recorded Errors: " + result.getScanErrorsCount()
        );

        System.out.println("=======================================");
    }
}
