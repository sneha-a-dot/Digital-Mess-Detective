
package com.digitalmess.service;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Validates duplicate-removal requests and moves verified extra copies
 * to the operating system's Trash. It never performs permanent deletion.
 */
public class DuplicateTrashService {

    @FunctionalInterface
    public interface TrashMover {
        boolean moveToTrash(Path path) throws IOException;
    }

    public enum Status {
        MOVED_TO_TRASH,
        SKIPPED,
        FAILED
    }

    public record FileResult(Path path, Status status, String message) {
    }

    /**
     * Describes one duplicate group at the time the user confirms removal.
     * groupPaths must contain every member of that scanned duplicate group.
     */
    public record GroupRequest(
            String expectedSha256,
            Path retainedPath,
            List<Path> groupPaths,
            List<Path> selectedPaths
    ) {
        public GroupRequest {
            Objects.requireNonNull(expectedSha256, "Expected SHA-256 is required.");
            Objects.requireNonNull(retainedPath, "A retained copy is required.");
            groupPaths = List.copyOf(Objects.requireNonNull(groupPaths));
            selectedPaths = List.copyOf(Objects.requireNonNull(selectedPaths));
        }
    }

    private final TrashMover trashMover;

    /**
     * Production constructor: use the native desktop Trash integration.
     */
    public DuplicateTrashService() {
        this(new DesktopTrashMover());
    }

    /**
     * Injection constructor for isolated tests.
     */
    public DuplicateTrashService(TrashMover trashMover) {
        this.trashMover = Objects.requireNonNull(trashMover);
    }

    public List<FileResult> moveToTrash(List<GroupRequest> requests) {
        Objects.requireNonNull(requests, "Requests cannot be null.");

        List<FileResult> results = new ArrayList<>();
        Set<Path> allSelected = new HashSet<>();

        // Validate every group before moving any file.
        // A malformed later group must not cause partial execution.
        for (GroupRequest request : requests) {
            String validationError = validateGroup(request, allSelected);

            if (validationError != null) {
                for (Path path : request.selectedPaths()) {
                    results.add(new FileResult(
                            path,
                            Status.SKIPPED,
                            validationError
                    ));
                }

                return List.copyOf(results);
            }
        }

        // All groups passed initial validation.
        for (GroupRequest request : requests) {
            for (Path selectedPath : request.selectedPaths()) {
                Path path = normalize(selectedPath);

                try {
                    Path retainedPath = normalize(request.retainedPath());

                    // SAFETY CHECK 1:
                    // The retained copy must still exist.
                    if (!Files.isRegularFile(
                            retainedPath,
                            LinkOption.NOFOLLOW_LINKS
                    )) {
                        results.add(new FileResult(
                                path,
                                Status.SKIPPED,
                                "The retained copy is missing or is not a regular file."
                        ));
                        continue;
                    }

                    // SAFETY CHECK 2:
                    // The retained copy must still match the scanned content.
                    String retainedHash = calculateSha256(retainedPath);

                    if (!retainedHash.equalsIgnoreCase(request.expectedSha256())) {
                        results.add(new FileResult(
                                path,
                                Status.SKIPPED,
                                "The retained copy has changed. Run a new scan."
                        ));
                        continue;
                    }

                    // SAFETY CHECK 3:
                    // Never move the retained copy itself.
                    if (path.equals(retainedPath)) {
                        results.add(new FileResult(
                                path,
                                Status.SKIPPED,
                                "The retained copy is protected."
                        ));
                        continue;
                    }

                    // SAFETY CHECK 4:
                    // The selected file must still exist.
                    if (!Files.isRegularFile(
                            path,
                            LinkOption.NOFOLLOW_LINKS
                    )) {
                        results.add(new FileResult(
                                path,
                                Status.SKIPPED,
                                "File is missing or is not a regular file."
                        ));
                        continue;
                    }

                    // SAFETY CHECK 5:
                    // The selected file must still match the scanned content.
                    String actualHash = calculateSha256(path);

                    if (!actualHash.equalsIgnoreCase(request.expectedSha256())) {
                        results.add(new FileResult(
                                path,
                                Status.SKIPPED,
                                "SHA-256 changed since the scan. Run a new scan."
                        ));
                        continue;
                    }

                    // SAFETY CHECK 6:
                    // Use the operating system's Trash integration.
                    boolean moved = trashMover.moveToTrash(path);

                    if (moved) {
                        results.add(new FileResult(
                                path,
                                Status.MOVED_TO_TRASH,
                                "Moved to system Trash."
                        ));
                    } else {
                        results.add(new FileResult(
                                path,
                                Status.FAILED,
                                "The operating system did not move this file to Trash."
                        ));
                    }

                } catch (Exception exception) {
                    results.add(new FileResult(
                            path,
                            Status.FAILED,
                            safeMessage(exception)
                    ));
                }
            }
        }

        return List.copyOf(results);
    }

    /**
     * Validates the entire duplicate group before any file is moved.
     */
    private String validateGroup(
            GroupRequest request,
            Set<Path> allSelected
    ) {
        if (request == null) {
            return "A duplicate group request is invalid.";
        }

        if (request.expectedSha256().isBlank()) {
            return "Expected SHA-256 is missing.";
        }

        if (request.groupPaths().size() < 2) {
            return "A duplicate group must contain at least two files.";
        }

        Set<Path> group = new HashSet<>();

        for (Path path : request.groupPaths()) {
            if (path == null || !group.add(normalize(path))) {
                return "The duplicate group contains an invalid or repeated path.";
            }
        }

        Path retained = normalize(request.retainedPath());

        if (!group.contains(retained)) {
            return "The retained copy is not a member of this duplicate group.";
        }

        if (request.selectedPaths().isEmpty()) {
            return "No files were selected.";
        }

        Set<Path> selectedInGroup = new HashSet<>();

        for (Path selected : request.selectedPaths()) {
            if (selected == null) {
                return "A selected path is invalid.";
            }

            Path normalized = normalize(selected);

            if (!group.contains(normalized)) {
                return "A selected file is not a member of this duplicate group.";
            }

            if (normalized.equals(retained)) {
                return "The retained copy cannot be moved to Trash.";
            }

            if (!selectedInGroup.add(normalized)
                    || !allSelected.add(normalized)) {
                return "A file was selected more than once.";
            }
        }

        // At least one copy must remain outside Trash.
        if (selectedInGroup.size() >= group.size()) {
            return "At least one copy must remain outside Trash.";
        }

        // Preflight every selected file before moving any file.
        for (Path selected : selectedInGroup) {
            if (!Files.isRegularFile(
                    selected,
                    LinkOption.NOFOLLOW_LINKS
            )) {
                return "A selected file is missing or is not a regular file: "
                        + selected;
            }

            try {
                String actualHash = calculateSha256(selected);

                if (!actualHash.equalsIgnoreCase(request.expectedSha256())) {
                    return "A selected file no longer matches the scanned SHA-256: "
                            + selected;
                }

            } catch (IOException exception) {
                return "Could not verify a selected file: " + selected;
            }
        }

        return null;
    }

    private static Path normalize(Path path) {
        return path.toAbsolutePath().normalize();
    }

    /**
     * Calculates SHA-256 using streaming to avoid loading entire files
     * into memory.
     */
    public static String calculateSha256(Path path) throws IOException {
        final MessageDigest digest;

        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 is unavailable.",
                    exception
            );
        }

        try (InputStream input = Files.newInputStream(path)) {
            byte[] buffer = new byte[8192];
            int read;

            while ((read = input.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }

        return HexFormat.of().formatHex(digest.digest());
    }

    private static String safeMessage(Exception exception) {
        String message = exception.getMessage();

        return message == null || message.isBlank()
                ? exception.getClass().getSimpleName()
                : message;
    }

    /**
     * Uses native operating-system Trash integration.
     * Never falls back to permanent deletion.
     */
    private static class DesktopTrashMover implements TrashMover {

        @Override
        public boolean moveToTrash(Path path) throws IOException {
            if (!Desktop.isDesktopSupported()) {
                throw new UnsupportedOperationException(
                        "Desktop integration is not available on this system."
                );
            }

            Desktop desktop = Desktop.getDesktop();

            if (!desktop.isSupported(Desktop.Action.MOVE_TO_TRASH)) {
                throw new UnsupportedOperationException(
                        "This system does not support moving files to Trash."
                );
            }

            return desktop.moveToTrash(path.toFile());
        }
    }
}
