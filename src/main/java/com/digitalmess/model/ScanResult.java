
package com.digitalmess.model;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ScanResult {

    public enum ScanStatus {
        COMPLETED,
        PARTIALLY_COMPLETED,
        FAILED,
        CANCELLED
    }

    private final int totalFiles;
    private final int totalFolders;
    private final long totalStorage;

    private final int duplicateFiles;
    private final int duplicateFileNames;
    private final int largeFiles;
    private final int oldFiles;
    private final int emptyFiles;
    private final int emptyFolders;
    private final int hiddenFiles;
    private final int mismatchedFiles;

    private final int filesUnder7Days;
    private final int files7To29Days;
    private final int files30To89Days;
    private final int files90DaysOrMore;

    private final Map<String, Long> categoryStorage;
    private final Map<Path, Long> folderStorage;
    private final long largeFilesStorage;

    private final Map<String, Integer> fileTypeCounts;
    private final Map<String, Integer> extensionCounts;

    private final Map<Integer, Integer> filesByDepth;
    private final Map<Integer, Integer> foldersByDepth;
    private final int deepestFolderDepth;

    private final int finalVersionFiles;
    private final int versionNumberFiles;
    private final int copyFiles;
    private final int numberedDuplicateFiles;

    private final Map<String, List<Path>> duplicateGroups;

    private final List<FileDetail> files;

    private final List<ScanError> scanErrors;

    private final ScanStatus scanStatus;

    public record ScanError(Path path, String message) {
    }

    // Existing constructor retained for compatibility.
    public ScanResult(
            int totalFiles,
            int totalFolders,
            long totalStorage,
            int duplicateFiles,
            int duplicateFileNames,
            int largeFiles,
            int oldFiles,
            int emptyFiles,
            int emptyFolders,
            int hiddenFiles,
            int mismatchedFiles,
            int filesUnder7Days,
            int files7To29Days,
            int files30To89Days,
            int files90DaysOrMore,
            Map<String, Long> categoryStorage,
            Map<Path, Long> folderStorage,
            long largeFilesStorage,
            Map<String, Integer> fileTypeCounts,
            Map<String, Integer> extensionCounts,
            Map<Integer, Integer> filesByDepth,
            Map<Integer, Integer> foldersByDepth,
            int deepestFolderDepth,
            int finalVersionFiles,
            int versionNumberFiles,
            int copyFiles,
            int numberedDuplicateFiles,
            List<FileDetail> files,
            List<ScanError> scanErrors) {

        this(
                totalFiles,
                totalFolders,
                totalStorage,
                duplicateFiles,
                duplicateFileNames,
                largeFiles,
                oldFiles,
                emptyFiles,
                emptyFolders,
                hiddenFiles,
                mismatchedFiles,
                filesUnder7Days,
                files7To29Days,
                files30To89Days,
                files90DaysOrMore,
                categoryStorage,
                folderStorage,
                largeFilesStorage,
                fileTypeCounts,
                extensionCounts,
                filesByDepth,
                foldersByDepth,
                deepestFolderDepth,
                finalVersionFiles,
                versionNumberFiles,
                copyFiles,
                numberedDuplicateFiles,
                Map.of(),
                files,
                scanErrors,
                scanErrors.isEmpty()
                        ? ScanStatus.COMPLETED
                        : ScanStatus.PARTIALLY_COMPLETED
        );
    }

    // Existing constructor with explicit scan status retained.
    public ScanResult(
            int totalFiles,
            int totalFolders,
            long totalStorage,
            int duplicateFiles,
            int duplicateFileNames,
            int largeFiles,
            int oldFiles,
            int emptyFiles,
            int emptyFolders,
            int hiddenFiles,
            int mismatchedFiles,
            int filesUnder7Days,
            int files7To29Days,
            int files30To89Days,
            int files90DaysOrMore,
            Map<String, Long> categoryStorage,
            Map<Path, Long> folderStorage,
            long largeFilesStorage,
            Map<String, Integer> fileTypeCounts,
            Map<String, Integer> extensionCounts,
            Map<Integer, Integer> filesByDepth,
            Map<Integer, Integer> foldersByDepth,
            int deepestFolderDepth,
            int finalVersionFiles,
            int versionNumberFiles,
            int copyFiles,
            int numberedDuplicateFiles,
            List<FileDetail> files,
            List<ScanError> scanErrors,
            ScanStatus scanStatus) {

        this(
                totalFiles,
                totalFolders,
                totalStorage,
                duplicateFiles,
                duplicateFileNames,
                largeFiles,
                oldFiles,
                emptyFiles,
                emptyFolders,
                hiddenFiles,
                mismatchedFiles,
                filesUnder7Days,
                files7To29Days,
                files30To89Days,
                files90DaysOrMore,
                categoryStorage,
                folderStorage,
                largeFilesStorage,
                fileTypeCounts,
                extensionCounts,
                filesByDepth,
                foldersByDepth,
                deepestFolderDepth,
                finalVersionFiles,
                versionNumberFiles,
                copyFiles,
                numberedDuplicateFiles,
                Map.of(),
                files,
                scanErrors,
                scanStatus
        );
    }

    // Constructor with complete duplicate groups.
    public ScanResult(
            int totalFiles,
            int totalFolders,
            long totalStorage,
            int duplicateFiles,
            int duplicateFileNames,
            int largeFiles,
            int oldFiles,
            int emptyFiles,
            int emptyFolders,
            int hiddenFiles,
            int mismatchedFiles,
            int filesUnder7Days,
            int files7To29Days,
            int files30To89Days,
            int files90DaysOrMore,
            Map<String, Long> categoryStorage,
            Map<Path, Long> folderStorage,
            long largeFilesStorage,
            Map<String, Integer> fileTypeCounts,
            Map<String, Integer> extensionCounts,
            Map<Integer, Integer> filesByDepth,
            Map<Integer, Integer> foldersByDepth,
            int deepestFolderDepth,
            int finalVersionFiles,
            int versionNumberFiles,
            int copyFiles,
            int numberedDuplicateFiles,
            Map<String, List<Path>> duplicateGroups,
            List<FileDetail> files,
            List<ScanError> scanErrors,
            ScanStatus scanStatus) {

        this.totalFiles = totalFiles;
        this.totalFolders = totalFolders;
        this.totalStorage = totalStorage;

        this.duplicateFiles = duplicateFiles;
        this.duplicateFileNames = duplicateFileNames;
        this.largeFiles = largeFiles;
        this.oldFiles = oldFiles;
        this.emptyFiles = emptyFiles;
        this.emptyFolders = emptyFolders;
        this.hiddenFiles = hiddenFiles;
        this.mismatchedFiles = mismatchedFiles;

        this.filesUnder7Days = filesUnder7Days;
        this.files7To29Days = files7To29Days;
        this.files30To89Days = files30To89Days;
        this.files90DaysOrMore = files90DaysOrMore;

        this.categoryStorage = Map.copyOf(categoryStorage);
        this.folderStorage = Map.copyOf(folderStorage);
        this.largeFilesStorage = largeFilesStorage;

        this.fileTypeCounts = Map.copyOf(fileTypeCounts);
        this.extensionCounts = Map.copyOf(extensionCounts);

        this.filesByDepth = Map.copyOf(filesByDepth);
        this.foldersByDepth = Map.copyOf(foldersByDepth);
        this.deepestFolderDepth = deepestFolderDepth;

        this.finalVersionFiles = finalVersionFiles;
        this.versionNumberFiles = versionNumberFiles;
        this.copyFiles = copyFiles;
        this.numberedDuplicateFiles = numberedDuplicateFiles;

        this.duplicateGroups = duplicateGroups.entrySet()
                .stream()
                .filter(entry -> entry.getValue().size() > 1)
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> List.copyOf(entry.getValue())
                ));

        this.files = List.copyOf(files);
        this.scanErrors = List.copyOf(scanErrors);

        this.scanStatus = scanStatus;
    }

    // Returns the 10 largest files by default.
    public List<FileDetail> getTopLargestFiles() {
        return getTopLargestFiles(10);
    }

    // Returns the requested number of largest files.
    public List<FileDetail> getTopLargestFiles(int limit) {

        if (limit < 0) {
            throw new IllegalArgumentException(
                    "Limit cannot be negative."
            );
        }

        return files.stream()
                .sorted(
                        Comparator.comparingLong(
                                FileDetail::getSizeInBytes
                        ).reversed()
                )
                .limit(limit)
                .toList();
    }

    public int getTotalFiles() {
        return totalFiles;
    }

    public int getTotalFolders() {
        return totalFolders;
    }

    public long getTotalStorage() {
        return totalStorage;
    }

    public int getDuplicateFiles() {
        return duplicateFiles;
    }

    public int getDuplicateFileNames() {
        return duplicateFileNames;
    }

    public int getLargeFiles() {
        return largeFiles;
    }

    public int getOldFiles() {
        return oldFiles;
    }

    public int getEmptyFiles() {
        return emptyFiles;
    }

    public int getEmptyFolders() {
        return emptyFolders;
    }

    public int getHiddenFiles() {
        return hiddenFiles;
    }

    public int getMismatchedFiles() {
        return mismatchedFiles;
    }

    public int getFilesUnder7Days() {
        return filesUnder7Days;
    }

    public int getFiles7To29Days() {
        return files7To29Days;
    }

    public int getFiles30To89Days() {
        return files30To89Days;
    }

    public int getFiles90DaysOrMore() {
        return files90DaysOrMore;
    }

    public Map<String, Long> getCategoryStorage() {
        return categoryStorage;
    }

    public Map<Path, Long> getFolderStorage() {
        return folderStorage;
    }

    public long getLargeFilesStorage() {
        return largeFilesStorage;
    }

    public Map<String, Integer> getFileTypeCounts() {
        return fileTypeCounts;
    }

    public Map<String, Integer> getExtensionCounts() {
        return extensionCounts;
    }

    public Map<Integer, Integer> getFilesByDepth() {
        return filesByDepth;
    }

    public Map<Integer, Integer> getFoldersByDepth() {
        return foldersByDepth;
    }

    public int getDeepestFolderDepth() {
        return deepestFolderDepth;
    }

    public int getFinalVersionFiles() {
        return finalVersionFiles;
    }

    public int getVersionNumberFiles() {
        return versionNumberFiles;
    }

    public int getCopyFiles() {
        return copyFiles;
    }

    public int getNumberedDuplicateFiles() {
        return numberedDuplicateFiles;
    }

    public Map<String, List<Path>> getDuplicateGroups() {
        return duplicateGroups;
    }

    public List<FileDetail> getFiles() {
        return files;
    }

    public List<ScanError> getScanErrors() {
        return scanErrors;
    }

    public int getScanErrorsCount() {
        return scanErrors.size();
    }

    public ScanStatus getScanStatus() {
        return scanStatus;
    }

    @Deprecated
    public int getFailedFilesCount() {
        return scanErrors.size();
    }
}
