
package com.digitalmess;

import com.digitalmess.service.ComputerScanConfig;
import com.digitalmess.service.ComputerScanService;

import java.nio.file.Path;
import java.util.List;

public class ComputerScanServiceTest {

    public static void main(String[] args) {

        System.out.println("Starting computer scan service test...");

        ComputerScanService computerScanService =
                new ComputerScanService();

        // Test 1: Discover user folders.
        List<Path> folders =
                computerScanService.discoverUserFolders();

        System.out.println("\n========== DISCOVERED FOLDERS ==========");

        for (Path folder : folders) {
            System.out.println(folder);
        }

        boolean foldersDiscovered = !folders.isEmpty();

        // Test 2: Create default configuration.
        ComputerScanConfig config =
                computerScanService.createDefaultConfig();

        boolean configurationCreated =
                config != null && !config.getIncludedFolders().isEmpty();

        // Test 3: Check that hidden files are disabled.
        boolean hiddenFilesDisabled =
                !config.isIncludeHiddenFiles();

        // Test 4: Check that discovered folders match
        // the folders included in the configuration.
        boolean foldersIncluded =
                config.getIncludedFolders().equals(folders);

        System.out.println("\n========== VALIDATION ==========");

        System.out.println("Folders discovered: " + foldersDiscovered);
        System.out.println("Configuration created: " + configurationCreated);
        System.out.println("Hidden files disabled: " + hiddenFilesDisabled);
        System.out.println("Discovered folders included: " + foldersIncluded);

        boolean passed = foldersDiscovered
                && configurationCreated
                && hiddenFilesDisabled
                && foldersIncluded;

        System.out.println("\n================================");

        if (passed) {
            System.out.println("COMPUTER SCAN SERVICE TEST PASSED");
        } else {
            System.out.println("COMPUTER SCAN SERVICE TEST FAILED");
            throw new AssertionError(
                    "Computer scan service validation failed."
            );
        }

        System.out.println("================================");
    }
}
