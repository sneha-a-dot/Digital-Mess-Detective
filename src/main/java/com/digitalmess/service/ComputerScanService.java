
package com.digitalmess.service;

import com.digitalmess.model.ScanResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class ComputerScanService {

    private final ScanService scanService;

    // Create the scanner that will analyse the discovered folders.
    public ComputerScanService() {
        this.scanService = new ScanService();
    }

    // Step 1: Discover common folders belonging to the current macOS user.
    public List<Path> discoverUserFolders() {

        String userHome = System.getProperty("user.home");

        Path homeDirectory = Path.of(userHome)
                .toAbsolutePath()
                .normalize();

        Set<Path> discoveredFolders = new LinkedHashSet<>();

        String[] folderNames = {
                "Desktop",
                "Documents",
                "Downloads",
                "Pictures",
                "Music",
                "Movies",
                "Public"
        };

        for (String folderName : folderNames) {

            Path folderPath = homeDirectory.resolve(folderName)
                    .normalize();

            if (Files.isDirectory(
                    folderPath,
                    LinkOption.NOFOLLOW_LINKS
            ) && Files.isReadable(folderPath)) {

                discoveredFolders.add(folderPath);
            }
        }

        return new ArrayList<>(discoveredFolders);
    }

    // Step 2: Create the default computer scan configuration.
    public ComputerScanConfig createDefaultConfig() {

        List<Path> folders = discoverUserFolders();

        // Do not start a scan if no accessible folders were discovered.
        if (folders.isEmpty()) {
            throw new IllegalStateException(
                    "No accessible user folders were found."
            );
        }

        // By default, skip hidden files and do not exclude any
        // additional folders inside the discovered locations.
        return new ComputerScanConfig(
                folders,
                Set.of(),
                false
        );
    }

    // Step 3: Start a computer scan using the default configuration.
    public ScanResult scanComputer() throws IOException {

        return scanComputer(
                progress -> {},
                new AtomicBoolean(false)
        );
    }

    // Step 4: Start a computer scan with progress and cancellation support.
    public ScanResult scanComputer(
            Consumer<ScanService.ScanProgress> progressListener,
            AtomicBoolean cancellationRequested
    ) throws IOException {

        ComputerScanConfig config = createDefaultConfig();

        return scanService.scanFolders(
                config,
                progressListener,
                cancellationRequested
        );
    }
}
