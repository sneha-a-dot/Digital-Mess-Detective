
package com.digitalmess.service;

import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ComputerScanConfig {

    // Folders that the scanner is allowed to scan.
    private final List<Path> includedFolders;

    // Folders that the scanner must skip.
    private final Set<Path> excludedPaths;

    // Whether hidden files should be included.
    private final boolean includeHiddenFiles;


    // Constructor
    public ComputerScanConfig(
            List<Path> includedFolders,
            Set<Path> excludedPaths,
            boolean includeHiddenFiles
    ) {

        Objects.requireNonNull(includedFolders, "Included folders cannot be null");
        Objects.requireNonNull(excludedPaths, "Excluded paths cannot be null");

        // Convert all included folders to normalised absolute paths.
        this.includedFolders = includedFolders.stream()
                .map(path -> Objects.requireNonNull(path).toAbsolutePath().normalize())
                .distinct()
                .toList();

        // Convert excluded paths to normalised absolute paths.
        Set<Path> normalisedExclusions = new LinkedHashSet<>();

        for (Path path : excludedPaths) {
            normalisedExclusions.add(
                    Objects.requireNonNull(path).toAbsolutePath().normalize()
            );
        }

        this.excludedPaths = Set.copyOf(normalisedExclusions);

        this.includeHiddenFiles = includeHiddenFiles;
    }


    // Get all folders included in the scan.
    public List<Path> getIncludedFolders() {
        return includedFolders;
    }


    // Get all excluded paths.
    public Set<Path> getExcludedPaths() {
        return excludedPaths;
    }


    // Check whether hidden files are allowed.
    public boolean isIncludeHiddenFiles() {
        return includeHiddenFiles;
    }


    // Check whether a path should be excluded.
    public boolean isExcluded(Path path) {

        Path normalisedPath = path.toAbsolutePath().normalize();

        for (Path excludedPath : excludedPaths) {

            // Exclude the specified folder and everything inside it.
            if (normalisedPath.startsWith(excludedPath)) {
                return true;
            }
        }

        return false;
    }
}
