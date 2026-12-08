
package com.digitalmess.service;

import com.digitalmess.model.FileDetail;
import com.digitalmess.model.ScanResult;
import com.digitalmess.model.ScanResult.ScanError;
import com.digitalmess.model.ScanResult.ScanStatus;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

public class ScanService {

    public record ScanProgress(
            int processedFiles,
            int processedFolders,
            int totalProcessed,
            Path currentPath
    ) {
    }

    // Holds all data collected during a scan.
    private static class ScanState {

        final List<FileDetail> fileDetails = new ArrayList<>();
        final List<ScanError> scanErrors = new ArrayList<>();

        final Map<Long, List<Integer>> filesBySize = new HashMap<>();
        final Map<String, List<Path>> duplicateGroups = new HashMap<>();
        final Map<String, Path> fileNameMap = new HashMap<>();

        final Map<String, Long> categoryStorage = new HashMap<>();
        final Map<Path, Long> folderStorage = new HashMap<>();

        final Map<String, Integer> fileTypeCounts = new HashMap<>();
        final Map<String, Integer> extensionCounts = new HashMap<>();

        final Map<Integer, Integer> filesByDepth = new HashMap<>();
        final Map<Integer, Integer> foldersByDepth = new HashMap<>();

        // Tracks immediate children of directories currently being visited.
        final Map<Path, Integer> directoryChildCounts = new HashMap<>();

        // Stores every directory successfully entered during traversal.
        final Set<Path> visitedDirectories = new HashSet<>();

        int totalFiles;
        int totalFolders;
        long totalStorage;

        int duplicateFiles;
        int duplicateFileNames;
        int largeFiles;
        int oldFiles;
        int emptyFiles;
        int emptyFolders;
        int hiddenFiles;
        int mismatchedFiles;

        int filesUnder7Days;
        int files7To29Days;
        int files30To89Days;
        int files90DaysOrMore;

        int finalVersionFiles;
        int versionNumberFiles;
        int copyFiles;
        int numberedDuplicateFiles;

        long largeFilesStorage;

        int deepestFolderDepth;

        final LocalDateTime scanTime = LocalDateTime.now();

        boolean cancelled;
    }

    // =========================================================
    // SINGLE-FOLDER SCANNING
    // =========================================================

    // Normal scanning without progress updates.
    public ScanResult scanFolder(Path folderPath) throws IOException {

        return scanFolder(
                folderPath,
                progress -> {
                },
                new AtomicBoolean(false)
        );
    }

    // Scanning with progress updates.
    public ScanResult scanFolder(
            Path folderPath,
            Consumer<ScanProgress> progressListener
    ) throws IOException {

        return scanFolder(
                folderPath,
                progressListener,
                new AtomicBoolean(false)
        );
    }

    // Scanning with progress tracking and cancellation.
    public ScanResult scanFolder(
            Path folderPath,
            Consumer<ScanProgress> progressListener,
            AtomicBoolean cancellationRequested
    ) throws IOException {

        Objects.requireNonNull(
                progressListener,
                "Progress listener cannot be null."
        );

        Objects.requireNonNull(
                cancellationRequested,
                "Cancellation flag cannot be null."
        );

        // 1. Validate the selected folder.
        if (folderPath == null || !Files.exists(folderPath)) {
            throw new IOException("The selected folder does not exist.");
        }

        if (!Files.isDirectory(folderPath)) {
            throw new IOException("The selected path is not a directory.");
        }

        if (!Files.isReadable(folderPath)) {
            throw new IOException("The selected folder is not readable.");
        }

        Path root = folderPath.toAbsolutePath().normalize();

        ScanState state = new ScanState();

        // 2. FIRST PASS: Traverse and analyse file metadata.
        state.directoryChildCounts.put(root, 0);

        try {

            Files.walkFileTree(
                    root,
                    new SimpleFileVisitor<>() {

                        @Override
                        public FileVisitResult preVisitDirectory(
                                Path directory,
                                BasicFileAttributes attributes
                        ) {

                            if (cancellationRequested.get()) {
                                state.cancelled = true;
                                return FileVisitResult.TERMINATE;
                            }

                            state.visitedDirectories.add(directory);

                            if (!directory.equals(root)) {

                                markParentAsNonEmpty(directory, state);

                                int depth = root.relativize(directory)
                                        .getNameCount();

                                state.totalFolders++;

                                state.deepestFolderDepth = Math.max(
                                        state.deepestFolderDepth,
                                        depth
                                );

                                state.foldersByDepth.merge(
                                        depth,
                                        1,
                                        Integer::sum
                                );
                            }

                            state.directoryChildCounts.put(directory, 0);

                            sendProgress(
                                    progressListener,
                                    state,
                                    directory
                            );

                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFile(
                                Path file,
                                BasicFileAttributes attributes
                        ) {

                            if (cancellationRequested.get()) {
                                state.cancelled = true;
                                return FileVisitResult.TERMINATE;
                            }

                            markParentAsNonEmpty(file, state);

                            if (attributes.isRegularFile()) {

                                try {
                                    analyseFile(file, root, state);

                                } catch (IOException | SecurityException exception) {

                                    recordScanError(
                                            file,
                                            exception,
                                            state.scanErrors
                                    );
                                }
                            }

                            sendProgress(
                                    progressListener,
                                    state,
                                    file
                            );

                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult visitFileFailed(
                                Path file,
                                IOException exception
                        ) {

                            markParentAsNonEmpty(file, state);

                            recordScanError(
                                    file,
                                    exception,
                                    state.scanErrors
                            );

                            return FileVisitResult.CONTINUE;
                        }

                        @Override
                        public FileVisitResult postVisitDirectory(
                                Path directory,
                                IOException exception
                        ) {

                            if (exception != null) {

                                recordScanError(
                                        directory,
                                        exception,
                                        state.scanErrors
                                );
                            }

                            int children = state.directoryChildCounts
                                    .getOrDefault(directory, 0);

                            if (!directory.equals(root) && children == 0) {
                                state.emptyFolders++;
                            }

                            state.directoryChildCounts.remove(directory);

                            sendProgress(
                                    progressListener,
                                    state,
                                    directory
                            );

                            if (cancellationRequested.get()) {
                                state.cancelled = true;
                                return FileVisitResult.TERMINATE;
                            }

                            return FileVisitResult.CONTINUE;
                        }
                    }
            );

        } catch (IOException | SecurityException exception) {

            recordScanError(
                    root,
                    exception,
                    state.scanErrors
            );
        }

        if (cancellationRequested.get()) {
            state.cancelled = true;
        }

        // 3. Calculate recursive storage.
        calculateRecursiveFolderStorage(root, state);

        // 4. SECOND PASS: Hash files sharing the same size.
        Map<String, List<Integer>> hashIndexes = new HashMap<>();

        outerLoop:
        for (Map.Entry<Long, List<Integer>> sizeGroup
                : state.filesBySize.entrySet()) {

            List<Integer> indexes = sizeGroup.getValue();

            if (indexes.size() < 2) {
                continue;
            }

            for (int fileIndex : indexes) {

                if (cancellationRequested.get()) {
                    state.cancelled = true;
                    break outerLoop;
                }

                FileDetail file = state.fileDetails.get(fileIndex);

                try {

                    String sha256 = calculateHash(file.getPath());

                    state.fileDetails.set(
                            fileIndex,
                            file.withDuplicateInfo(false, sha256)
                    );

                    hashIndexes.computeIfAbsent(
                            sha256,
                            hash -> new ArrayList<>()
                    ).add(fileIndex);

                } catch (IOException | NoSuchAlgorithmException
                         | SecurityException exception) {

                    recordScanError(
                            file.getPath(),
                            exception,
                            state.scanErrors
                    );
                }

                progressListener.accept(
                        new ScanProgress(
                                state.totalFiles,
                                state.totalFolders,
                                state.totalFiles + state.totalFolders,
                                file.getPath()
                        )
                );
            }
        }

        // 5. Build complete duplicate groups.
        buildDuplicateGroups(state, hashIndexes);

        // 6. Determine final scan status.
        ScanStatus scanStatus = determineScanStatus(state);

        // 7. Return all collected results.
        return createScanResult(state, scanStatus);
    }

    // =========================================================
    // MULTI-FOLDER SCANNING
    // =========================================================

    // Multi-folder scanning without progress updates.
    public ScanResult scanFolders(
            ComputerScanConfig config
    ) throws IOException {

        return scanFolders(
                config,
                progress -> {
                },
                new AtomicBoolean(false)
        );
    }

    // Multi-folder scanning with progress and cancellation support.
    public ScanResult scanFolders(
            ComputerScanConfig config,
            Consumer<ScanProgress> progressListener,
            AtomicBoolean cancellationRequested
    ) throws IOException {

        Objects.requireNonNull(
                config,
                "Scan configuration cannot be null."
        );

        Objects.requireNonNull(
                progressListener,
                "Progress listener cannot be null."
        );

        Objects.requireNonNull(
                cancellationRequested,
                "Cancellation flag cannot be null."
        );

        ScanState state = new ScanState();

        // Sort selected folders from shallowest to deepest.
        List<Path> sortedFolders = new ArrayList<>(
                config.getIncludedFolders()
        );

        sortedFolders.sort(
                Comparator.comparingInt(Path::getNameCount)
        );

        // Avoid scanning nested selected folders twice.
        Set<Path> selectedRoots = new LinkedHashSet<>();

        for (Path folder : sortedFolders) {

            Path root = folder.toAbsolutePath().normalize();

            if (config.isExcluded(root)) {
                continue;
            }

            boolean alreadyCovered = selectedRoots.stream()
                    .anyMatch(root::startsWith);

            if (!alreadyCovered) {
                selectedRoots.add(root);
            }
        }

        // FIRST PASS: Traverse every selected root.
        for (Path root : selectedRoots) {

            if (cancellationRequested.get()) {
                state.cancelled = true;
                break;
            }

            // Validate each selected folder independently.
            if (!Files.exists(root)) {

                recordScanError(
                        root,
                        new IOException("Included folder does not exist."),
                        state.scanErrors
                );

                continue;
            }

            if (!Files.isDirectory(root)) {

                recordScanError(
                        root,
                        new IOException("Included path is not a directory."),
                        state.scanErrors
                );

                continue;
            }

            if (!Files.isReadable(root)) {

                recordScanError(
                        root,
                        new IOException("Included folder is not readable."),
                        state.scanErrors
                );

                continue;
            }

            try {

                // Skip a hidden root when hidden files are disabled.
                if (!config.isIncludeHiddenFiles() && Files.isHidden(root)) {
                    continue;
                }

                state.directoryChildCounts.put(root, 0);

                Files.walkFileTree(
                        root,
                        new SimpleFileVisitor<>() {

                            @Override
                            public FileVisitResult preVisitDirectory(
                                    Path directory,
                                    BasicFileAttributes attributes
                            ) throws IOException {

                                if (cancellationRequested.get()) {
                                    state.cancelled = true;
                                    return FileVisitResult.TERMINATE;
                                }

                                // Mark parent as non-empty before skipping.
                                if (!directory.equals(root)) {
                                    markParentAsNonEmpty(directory, state);
                                }

                                // Skip excluded folders and their contents.
                                if (config.isExcluded(directory)) {
                                    return FileVisitResult.SKIP_SUBTREE;
                                }

                                // Skip hidden folders when disabled.
                                if (!config.isIncludeHiddenFiles()
                                        && Files.isHidden(directory)) {

                                    return FileVisitResult.SKIP_SUBTREE;
                                }

                                state.visitedDirectories.add(directory);

                                if (!directory.equals(root)) {

                                    int depth = root.relativize(directory)
                                            .getNameCount();

                                    state.totalFolders++;

                                    state.deepestFolderDepth = Math.max(
                                            state.deepestFolderDepth,
                                            depth
                                    );

                                    state.foldersByDepth.merge(
                                            depth,
                                            1,
                                            Integer::sum
                                    );
                                }

                                state.directoryChildCounts.put(
                                        directory,
                                        0
                                );

                                sendProgress(
                                        progressListener,
                                        state,
                                        directory
                                );

                                return FileVisitResult.CONTINUE;
                            }

                            @Override
                            public FileVisitResult visitFile(
                                    Path file,
                                    BasicFileAttributes attributes
                            ) {

                                if (cancellationRequested.get()) {
                                    state.cancelled = true;
                                    return FileVisitResult.TERMINATE;
                                }

                                markParentAsNonEmpty(file, state);

                                // Ignore explicitly excluded paths.
                                if (config.isExcluded(file)) {
                                    return FileVisitResult.CONTINUE;
                                }

                                if (!attributes.isRegularFile()) {
                                    return FileVisitResult.CONTINUE;
                                }

                                try {

                                    // Respect the hidden-file setting.
                                    if (!config.isIncludeHiddenFiles()
                                            && Files.isHidden(file)) {

                                        return FileVisitResult.CONTINUE;
                                    }

                                    analyseFile(file, root, state);

                                } catch (IOException | SecurityException exception) {

                                    recordScanError(
                                            file,
                                            exception,
                                            state.scanErrors
                                    );
                                }

                                sendProgress(
                                        progressListener,
                                        state,
                                        file
                                );

                                return FileVisitResult.CONTINUE;
                            }

                            @Override
                            public FileVisitResult visitFileFailed(
                                    Path file,
                                    IOException exception
                            ) {

                                markParentAsNonEmpty(file, state);

                                recordScanError(
                                        file,
                                        exception,
                                        state.scanErrors
                                );

                                return FileVisitResult.CONTINUE;
                            }

                            @Override
                            public FileVisitResult postVisitDirectory(
                                    Path directory,
                                    IOException exception
                            ) {

                                if (exception != null) {

                                    recordScanError(
                                            directory,
                                            exception,
                                            state.scanErrors
                                    );
                                }

                                // Only count directories that were actually
                                // entered and tracked by preVisitDirectory.
                                boolean wasTracked = state.directoryChildCounts
                                        .containsKey(directory);

                                int children = state.directoryChildCounts
                                        .getOrDefault(directory, 0);

                                if (wasTracked
                                        && !directory.equals(root)
                                        && children == 0) {

                                    state.emptyFolders++;
                                }

                                state.directoryChildCounts.remove(directory);

                                if (wasTracked) {
                                    sendProgress(
                                            progressListener,
                                            state,
                                            directory
                                    );
                                }

                                if (cancellationRequested.get()) {
                                    state.cancelled = true;
                                    return FileVisitResult.TERMINATE;
                                }

                                return FileVisitResult.CONTINUE;
                            }
                        }
                );

            } catch (IOException | SecurityException exception) {

                recordScanError(
                        root,
                        exception,
                        state.scanErrors
                );
            }
        }

        if (cancellationRequested.get()) {
            state.cancelled = true;
        }

        // SECOND PASS: Calculate storage for every selected root.
        calculateRecursiveFolderStorage(selectedRoots, state);

        // THIRD PASS: Hash same-size files across all selected folders.
        Map<String, List<Integer>> hashIndexes = new HashMap<>();

        outerLoop:
        for (Map.Entry<Long, List<Integer>> sizeGroup
                : state.filesBySize.entrySet()) {

            List<Integer> indexes = sizeGroup.getValue();

            if (indexes.size() < 2) {
                continue;
            }

            for (int fileIndex : indexes) {

                if (cancellationRequested.get()) {
                    state.cancelled = true;
                    break outerLoop;
                }

                FileDetail file = state.fileDetails.get(fileIndex);

                try {

                    String sha256 = calculateHash(file.getPath());

                    state.fileDetails.set(
                            fileIndex,
                            file.withDuplicateInfo(false, sha256)
                    );

                    hashIndexes.computeIfAbsent(
                            sha256,
                            hash -> new ArrayList<>()
                    ).add(fileIndex);

                } catch (IOException | NoSuchAlgorithmException
                         | SecurityException exception) {

                    recordScanError(
                            file.getPath(),
                            exception,
                            state.scanErrors
                    );
                }

                progressListener.accept(
                        new ScanProgress(
                                state.totalFiles,
                                state.totalFolders,
                                state.totalFiles + state.totalFolders,
                                file.getPath()
                        )
                );
            }
        }

        // FOURTH PASS: Build duplicate groups across all roots.
        buildDuplicateGroups(state, hashIndexes);

        // Determine final scan status.
        ScanStatus scanStatus = determineScanStatus(state);

        // Return one combined result.
        return createScanResult(state, scanStatus);
    }

    // =========================================================
    // DUPLICATE GROUPING
    // =========================================================

    private static void buildDuplicateGroups(
            ScanState state,
            Map<String, List<Integer>> hashIndexes
    ) {

        for (Map.Entry<String, List<Integer>> hashGroup
                : hashIndexes.entrySet()) {

            List<Integer> matchingIndexes = hashGroup.getValue();

            if (matchingIndexes.size() < 2) {
                continue;
            }

            List<Path> matchingPaths = new ArrayList<>();

            for (int fileIndex : matchingIndexes) {

                FileDetail file = state.fileDetails.get(fileIndex);

                state.fileDetails.set(
                        fileIndex,
                        file.withDuplicateInfo(
                                true,
                                hashGroup.getKey()
                        )
                );

                matchingPaths.add(file.getPath());
            }

            state.duplicateGroups.put(
                    hashGroup.getKey(),
                    matchingPaths
            );

            // Count extra copies, not the original file.
            state.duplicateFiles += matchingIndexes.size() - 1;
        }
    }

    // =========================================================
    // SCAN STATUS AND RESULT
    // =========================================================

    private static ScanStatus determineScanStatus(ScanState state) {

        if (state.cancelled) {
            return ScanStatus.CANCELLED;
        }

        if (state.scanErrors.isEmpty()
                && !state.visitedDirectories.isEmpty()) {

            return ScanStatus.COMPLETED;
        }

        if (state.totalFiles + state.totalFolders > 0) {
            return ScanStatus.PARTIALLY_COMPLETED;
        }

        return ScanStatus.FAILED;
    }

    private static ScanResult createScanResult(
            ScanState state,
            ScanStatus scanStatus
    ) {

        return new ScanResult(
                state.totalFiles,
                state.totalFolders,
                state.totalStorage,
                state.duplicateFiles,
                state.duplicateFileNames,
                state.largeFiles,
                state.oldFiles,
                state.emptyFiles,
                state.emptyFolders,
                state.hiddenFiles,
                state.mismatchedFiles,
                state.filesUnder7Days,
                state.files7To29Days,
                state.files30To89Days,
                state.files90DaysOrMore,
                state.categoryStorage,
                state.folderStorage,
                state.largeFilesStorage,
                state.fileTypeCounts,
                state.extensionCounts,
                state.filesByDepth,
                state.foldersByDepth,
                state.deepestFolderDepth,
                state.finalVersionFiles,
                state.versionNumberFiles,
                state.copyFiles,
                state.numberedDuplicateFiles,
                state.duplicateGroups,
                state.fileDetails,
                state.scanErrors,
                scanStatus
        );
    }

    // =========================================================
    // RECURSIVE FOLDER STORAGE
    // =========================================================

    // Calculate recursive storage for one selected folder.
    private static void calculateRecursiveFolderStorage(
            Path root,
            ScanState state
    ) {

        state.folderStorage.clear();

        for (Path directory : state.visitedDirectories) {
            state.folderStorage.put(directory, 0L);
        }

        for (FileDetail file : state.fileDetails) {

            long fileSize = file.getSizeInBytes();

            Path currentDirectory = file.getPath().getParent();

            while (currentDirectory != null
                    && currentDirectory.startsWith(root)) {

                state.folderStorage.merge(
                        currentDirectory,
                        fileSize,
                        Long::sum
                );

                if (currentDirectory.equals(root)) {
                    break;
                }

                currentDirectory = currentDirectory.getParent();
            }
        }
    }

    // Calculate recursive storage across multiple selected folders.
    private static void calculateRecursiveFolderStorage(
            Set<Path> roots,
            ScanState state
    ) {

        state.folderStorage.clear();

        for (Path directory : state.visitedDirectories) {
            state.folderStorage.put(directory, 0L);
        }

        for (FileDetail file : state.fileDetails) {

            long fileSize = file.getSizeInBytes();

            Path currentDirectory = file.getPath().getParent();

            while (currentDirectory != null) {

                state.folderStorage.merge(
                        currentDirectory,
                        fileSize,
                        Long::sum
                );

                // Stop after adding the selected root containing this file.
                if (roots.contains(currentDirectory)) {
                    break;
                }

                currentDirectory = currentDirectory.getParent();
            }
        }
    }

    // =========================================================
    // DIRECTORY HELPERS
    // =========================================================

    private static void markParentAsNonEmpty(
            Path path,
            ScanState state
    ) {

        Path parent = path.getParent();

        if (parent != null
                && state.directoryChildCounts.containsKey(parent)) {

            state.directoryChildCounts.merge(
                    parent,
                    1,
                    Integer::sum
            );
        }
    }

    // =========================================================
    // FILE ANALYSIS
    // =========================================================

    private static void analyseFile(
            Path path,
            Path root,
            ScanState state
    ) throws IOException {

        String fileName = path.getFileName().toString();

        String extension = getFileExtension(fileName);

        long sizeInBytes = Files.size(path);

        FileTime modifiedTime = Files.getLastModifiedTime(path);

        LocalDateTime lastModified = LocalDateTime.ofInstant(
                modifiedTime.toInstant(),
                ZoneId.systemDefault()
        );

        int depth = root.relativize(path).getNameCount() - 1;

        boolean hidden = Files.isHidden(path);
        boolean empty = sizeInBytes == 0;
        boolean large = sizeInBytes >= 1024 * 1024;

        boolean readable = Files.isReadable(path);
        boolean writable = Files.isWritable(path);
        boolean executable = Files.isExecutable(path);

        long ageInDays = Math.max(
                0,
                ChronoUnit.DAYS.between(
                        lastModified,
                        state.scanTime
                )
        );

        boolean old = ageInDays >= 30;

        String category = categorizeFile(extension);

        String actualFileType = detectFileType(path);

        boolean mismatchedExtension = !extensionMatchesFileType(
                extension,
                actualFileType
        );

        String normalizedName = fileName.toLowerCase(Locale.ROOT);

        boolean duplicateFileName =
                state.fileNameMap.containsKey(normalizedName);

        if (duplicateFileName) {
            state.duplicateFileNames++;
        } else {
            state.fileNameMap.put(normalizedName, path);
        }

        boolean finalVersion = containsFinalVersion(fileName);
        boolean versionNumber = containsVersionNumber(fileName);
        boolean copy = containsCopy(fileName);
        boolean numberedDuplicate = containsNumberedDuplicate(fileName);

        FileDetail fileDetail = new FileDetail(
                path,
                extension,
                category,
                actualFileType,
                sizeInBytes,
                lastModified,
                depth,
                hidden,
                empty,
                large,
                old,
                false,
                duplicateFileName,
                mismatchedExtension,
                readable,
                writable,
                executable,
                null
        );

        int fileIndex = state.fileDetails.size();

        state.fileDetails.add(fileDetail);

        state.filesBySize.computeIfAbsent(
                sizeInBytes,
                size -> new ArrayList<>()
        ).add(fileIndex);

        state.totalFiles++;
        state.totalStorage += sizeInBytes;

        if (hidden) {
            state.hiddenFiles++;
        }

        if (empty) {
            state.emptyFiles++;
        }

        if (large) {
            state.largeFiles++;
            state.largeFilesStorage += sizeInBytes;
        }

        if (old) {
            state.oldFiles++;
        }

        if (ageInDays < 7) {
            state.filesUnder7Days++;
        } else if (ageInDays < 30) {
            state.files7To29Days++;
        } else if (ageInDays < 90) {
            state.files30To89Days++;
        } else {
            state.files90DaysOrMore++;
        }

        state.categoryStorage.merge(
                category,
                sizeInBytes,
                Long::sum
        );

        state.fileTypeCounts.merge(
                category,
                1,
                Integer::sum
        );

        state.extensionCounts.merge(
                extension,
                1,
                Integer::sum
        );

        if (mismatchedExtension) {
            state.mismatchedFiles++;
        }

        if (finalVersion) {
            state.finalVersionFiles++;
        }

        if (versionNumber) {
            state.versionNumberFiles++;
        }

        if (copy) {
            state.copyFiles++;
        }

        if (numberedDuplicate) {
            state.numberedDuplicateFiles++;
        }

        state.filesByDepth.merge(
                depth,
                1,
                Integer::sum
        );
    }

    // =========================================================
    // PROGRESS AND ERROR HELPERS
    // =========================================================

    private static void sendProgress(
            Consumer<ScanProgress> progressListener,
            ScanState state,
            Path currentPath
    ) {

        progressListener.accept(
                new ScanProgress(
                        state.totalFiles,
                        state.totalFolders,
                        state.totalFiles + state.totalFolders,
                        currentPath
                )
        );
    }

    private static void recordScanError(
            Path path,
            Throwable exception,
            List<ScanError> scanErrors
    ) {

        String errorMessage = exception.getMessage();

        if (errorMessage == null || errorMessage.isBlank()) {
            errorMessage = exception.getClass().getSimpleName();
        }

        scanErrors.add(
                new ScanError(path, errorMessage)
        );

        System.err.println(
                "Could not analyse: " + path
                        + " | " + errorMessage
        );
    }

    // =========================================================
    // FILE NAME HELPERS
    // =========================================================

    private static String getFileExtension(String fileName) {

        int lastDot = fileName.lastIndexOf('.');

        if (lastDot <= 0 || lastDot == fileName.length() - 1) {
            return "No Extension";
        }

        return fileName.substring(lastDot).toLowerCase(Locale.ROOT);
    }

    private static String categorizeFile(String extension) {

        return switch (extension) {

            case ".java", ".py", ".js", ".html", ".css",
                 ".cpp", ".c", ".php", ".sql" -> "Programming";

            case ".jpg", ".jpeg", ".png", ".gif" -> "Images";

            case ".pdf", ".docx", ".txt" -> "Documents";

            case ".mp4", ".mkv" -> "Videos";

            case ".mp3", ".wav" -> "Audio";

            default -> "Other";
        };
    }

    private static boolean containsFinalVersion(String fileName) {

        return fileName.toLowerCase(Locale.ROOT).matches(
                ".*(?:^|[^a-z0-9])(?:final|finalized)(?:[^a-z0-9]|$).*"
        );
    }

    private static boolean containsVersionNumber(String fileName) {

        return fileName.toLowerCase(Locale.ROOT).matches(
                ".*(?:^|[^a-z0-9])v[0-9]+(?:[^a-z0-9]|$).*"
        );
    }

    private static boolean containsCopy(String fileName) {

        return fileName.toLowerCase(Locale.ROOT).matches(
                ".*(?:^|[^a-z0-9])copy(?:[^a-z0-9]|$).*"
        );
    }

    private static boolean containsNumberedDuplicate(String fileName) {

        return fileName.toLowerCase(Locale.ROOT).matches(
                ".*\\(\\d+\\).*"
        );
    }

    // =========================================================
    // FILE SIZE AND TYPE DETECTION
    // =========================================================

    public static String formatFileSize(long sizeInBytes) {

        if (sizeInBytes >= 1024 * 1024) {

            return String.format(
                    "%.2f MB",
                    sizeInBytes / (1024.0 * 1024.0)
            );
        }

        return String.format(
                "%.2f KB",
                sizeInBytes / 1024.0
        );
    }

    public static String detectFileType(Path path) throws IOException {

        try (InputStream inputStream = Files.newInputStream(path)) {

            byte[] header = inputStream.readNBytes(8);

            if (matchesSignature(header, 0xFF, 0xD8, 0xFF)) {
                return "JPEG";
            }

            if (matchesSignature(header, 0x89, 0x50, 0x4E, 0x47)) {
                return "PNG";
            }

            if (matchesSignature(header, 0x25, 0x50, 0x44, 0x46)) {
                return "PDF";
            }

            if (matchesSignature(header, 0x50, 0x4B, 0x03, 0x04)) {
                return "ZIP";
            }

            if (matchesSignature(header, 0x47, 0x49, 0x46, 0x38)) {
                return "GIF";
            }

            return "Unknown / Unsupported";
        }
    }

    public static boolean matchesSignature(
            byte[] header,
            int... signature
    ) {

        if (header.length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {

            if ((header[i] & 0xFF) != signature[i]) {
                return false;
            }
        }

        return true;
    }

    public static boolean extensionMatchesFileType(
            String extension,
            String actualFileType
    ) {

        return switch (actualFileType) {

            case "JPEG" ->
                    extension.equals(".jpg") || extension.equals(".jpeg");

            case "PNG" -> extension.equals(".png");

            case "PDF" -> extension.equals(".pdf");

            case "ZIP" ->
                    extension.equals(".zip")
                            || extension.equals(".docx")
                            || extension.equals(".xlsx")
                            || extension.equals(".pptx");

            case "GIF" -> extension.equals(".gif");

            default -> true;
        };
    }

    // =========================================================
    // SHA-256 HASHING
    // =========================================================

    public static String calculateHash(Path path)
            throws IOException, NoSuchAlgorithmException {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        try (InputStream inputStream = Files.newInputStream(path)) {

            byte[] buffer = new byte[8192];

            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }

        byte[] hashBytes = digest.digest();

        StringBuilder hexString = new StringBuilder();

        for (byte b : hashBytes) {
            hexString.append(String.format("%02x", b));
        }

        return hexString.toString();
    }
}
