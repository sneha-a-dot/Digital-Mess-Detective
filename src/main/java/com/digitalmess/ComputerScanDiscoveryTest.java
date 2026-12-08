
package com.digitalmess;

import com.digitalmess.service.ComputerScanService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ComputerScanDiscoveryTest {

    public static void main(String[] args) {

        System.out.println("Starting computer folder discovery test...");

        ComputerScanService computerScanService =
                new ComputerScanService();

        // Discover folders belonging to the current user.
        List<Path> folders =
                computerScanService.discoverUserFolders();

        Path homeDirectory = Path.of(
                System.getProperty("user.home")
        ).toAbsolutePath().normalize();

        System.out.println("\nUser home: " + homeDirectory);

        System.out.println("\n========== DISCOVERED FOLDERS ==========");

        for (Path folder : folders) {
            System.out.println("Found: " + folder);
        }

        System.out.println("\nTotal folders discovered: " + folders.size());

        // Validate the discovery results.
        boolean allInsideHome = folders.stream()
                .allMatch(folder -> folder.startsWith(homeDirectory));

        boolean allAreDirectories = folders.stream()
                .allMatch(Files::isDirectory);

        boolean noDuplicates =
                new HashSet<>(folders).size() == folders.size();

        boolean allReadable = folders.stream()
                .allMatch(Files::isReadable);

        System.out.println("\n========== VALIDATION ==========");

        System.out.println("All folders inside user home: " + allInsideHome);
        System.out.println("All paths are directories: " + allAreDirectories);
        System.out.println("No duplicate paths: " + noDuplicates);
        System.out.println("All folders are readable: " + allReadable);

        boolean passed =
                allInsideHome
                && allAreDirectories
                && noDuplicates
                && allReadable;

        System.out.println("\n================================");

        if (passed) {
            System.out.println("COMPUTER FOLDER DISCOVERY TEST PASSED");
        } else {
            System.out.println("COMPUTER FOLDER DISCOVERY TEST FAILED");
        }

        System.out.println("================================");
    }
}
