
package com.digitalmess;

import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ComputerScanService;
import com.digitalmess.service.ScanService;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class ComputerScanExecutionTest {

    public static void main(String[] args) throws IOException {

        System.out.println("======================================");
        System.out.println("       COMPUTER STORAGE SCAN");
        System.out.println("======================================");

        // Create the computer scan service.
        ComputerScanService computerScanService =
                new ComputerScanService();

        // Cancellation flag.
        AtomicBoolean cancellationRequested =
                new AtomicBoolean(false);

        // Discover the user's folders.
        System.out.println("\nDiscovering user folders...");

        List<Path> folders =
                computerScanService.discoverUserFolders();

        System.out.println("\nFolders selected for scanning:");

        for (Path folder : folders) {
            System.out.println(" - " + folder);
        }

        // Prevent repeated identical progress messages.
        AtomicInteger lastDisplayedProgress =
                new AtomicInteger(-1);

        System.out.println("\nStarting computer scan...");
        System.out.println("Please wait. This may take some time.");

        // Start the actual computer scan.
        ScanResult result = computerScanService.scanComputer(
                progress -> {

                    int currentTotal = progress.totalProcessed();

                    if (lastDisplayedProgress.getAndSet(currentTotal)
                            != currentTotal) {

                        System.out.println(
                                "Processed: " + currentTotal
                                + " | Files: " + progress.processedFiles()
                                + " | Folders: " + progress.processedFolders()
                        );
                    }
                },
                cancellationRequested
        );

        // Final scan summary.
        System.out.println("\n======================================");
        System.out.println("           SCAN SUMMARY");
        System.out.println("======================================");

        System.out.println("Scan status: " + result.getScanStatus());

        System.out.println("Total files: "
                + result.getTotalFiles());

        System.out.println("Total folders: "
                + result.getTotalFolders());

        System.out.println("Total storage: "
                + ScanService.formatFileSize(result.getTotalStorage()));

        // File analysis.
        System.out.println("\n========== FILE ANALYSIS ==========");

        System.out.println("Duplicate files: "
                + result.getDuplicateFiles());

        System.out.println("Duplicate groups: "
                + result.getDuplicateGroups().size());

        System.out.println("Large files: "
                + result.getLargeFiles());

        System.out.println("Large files storage: "
                + ScanService.formatFileSize(
                        result.getLargeFilesStorage()
                ));

        System.out.println("Empty files: "
                + result.getEmptyFiles());

        System.out.println("Empty folders: "
                + result.getEmptyFolders());

        System.out.println("Hidden files: "
                + result.getHiddenFiles());

        System.out.println("Old files: "
                + result.getOldFiles());

        System.out.println("Mismatched files: "
                + result.getMismatchedFiles());

        // Scan health.
        System.out.println("\n========== SCAN HEALTH ==========");

        System.out.println("Scan errors: "
                + result.getScanErrorsCount());

        // Detailed error information.
        System.out.println("\n========== ERROR DETAILS ==========");

        if (result.getScanErrors().isEmpty()) {

            System.out.println("No scan errors found.");

        } else {

            int errorNumber = 1;

            for (ScanResult.ScanError error : result.getScanErrors()) {

                System.out.println("\nError #" + errorNumber);
                System.out.println("Path: " + error.path());
                System.out.println("Reason: " + error.message());
                System.out.println("--------------------------------------");

                errorNumber++;
            }
        }

        // File age distribution.
        System.out.println("\n========== FILE AGE DISTRIBUTION ==========");

        System.out.println("Under 7 days: "
                + result.getFilesUnder7Days());

        System.out.println("7 to 29 days: "
                + result.getFiles7To29Days());

        System.out.println("30 to 89 days: "
                + result.getFiles30To89Days());

        System.out.println("90 days or more: "
                + result.getFiles90DaysOrMore());

        System.out.println("\n======================================");
        System.out.println("       COMPUTER SCAN FINISHED");
        System.out.println("======================================");
    }
}
