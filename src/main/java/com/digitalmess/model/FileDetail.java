
package com.digitalmess.model;

import java.nio.file.Path;
import java.time.LocalDateTime;

public class FileDetail {

    // Basic file information
    private final Path path;
    private final String extension;
    private final String category;
    private final String actualFileType;
    private final long sizeInBytes;
    private final LocalDateTime lastModified;
    private final int depth;

    // File status
    private final boolean hidden;
    private final boolean empty;
    private final boolean large;
    private final boolean old;

    // File issue detection
    private final boolean duplicateContent;
    private final boolean duplicateFileName;
    private final boolean mismatchedExtension;

    // File permissions
    private final boolean readable;
    private final boolean writable;
    private final boolean executable;

    // File hash
    private final String sha256;

    // Constructor
    public FileDetail(
            Path path,
            String extension,
            String category,
            String actualFileType,
            long sizeInBytes,
            LocalDateTime lastModified,
            int depth,
            boolean hidden,
            boolean empty,
            boolean large,
            boolean old,
            boolean duplicateContent,
            boolean duplicateFileName,
            boolean mismatchedExtension,
            boolean readable,
            boolean writable,
            boolean executable,
            String sha256) {

        this.path = path;
        this.extension = extension;
        this.category = category;
        this.actualFileType = actualFileType;
        this.sizeInBytes = sizeInBytes;
        this.lastModified = lastModified;
        this.depth = depth;

        this.hidden = hidden;
        this.empty = empty;
        this.large = large;
        this.old = old;

        this.duplicateContent = duplicateContent;
        this.duplicateFileName = duplicateFileName;
        this.mismatchedExtension = mismatchedExtension;

        this.readable = readable;
        this.writable = writable;
        this.executable = executable;

        this.sha256 = sha256;
    }

    // Creates a new FileDetail with updated duplicate information
    public FileDetail withDuplicateInfo(
            boolean duplicateContent,
            String sha256) {

        return new FileDetail(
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
                duplicateContent,
                duplicateFileName,
                mismatchedExtension,
                readable,
                writable,
                executable,
                sha256);
    }

    // Getter methods

    public Path getPath() {
        return path;
    }

    public String getExtension() {
        return extension;
    }

    public String getCategory() {
        return category;
    }

    public String getActualFileType() {
        return actualFileType;
    }

    public long getSizeInBytes() {
        return sizeInBytes;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public int getDepth() {
        return depth;
    }

    public boolean isHidden() {
        return hidden;
    }

    public boolean isEmpty() {
        return empty;
    }

    public boolean isLarge() {
        return large;
    }

    public boolean isOld() {
        return old;
    }

    public boolean isDuplicateContent() {
        return duplicateContent;
    }

    public boolean isDuplicateFileName() {
        return duplicateFileName;
    }

    public boolean isMismatchedExtension() {
        return mismatchedExtension;
    }

    public boolean isReadable() {
        return readable;
    }

    public boolean isWritable() {
        return writable;
    }

    public boolean isExecutable() {
        return executable;
    }

    public String getSha256() {
        return sha256;
    }
}
