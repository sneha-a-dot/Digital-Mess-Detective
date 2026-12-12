package com.digitalmess.service;

import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class DuplicateTrashServiceTest {

    @Test
    public void movesVerifiedExtraCopyThroughInjectedTrashMover() throws Exception {
        Path root = Files.createTempDirectory("dmd-trash-test");
        Path first = Files.writeString(root.resolve("first.txt"), "same content");
        Path retained = Files.writeString(root.resolve("retained.txt"), "same content");
        Path trash = Files.createDirectory(root.resolve("test-trash"));
        AtomicInteger calls = new AtomicInteger();

        DuplicateTrashService service = new DuplicateTrashService(path -> {
            calls.incrementAndGet();
            Files.move(path, trash.resolve(path.getFileName()));
            return true;
        });

        String hash = DuplicateTrashService.calculateSha256(first);
        var request = new DuplicateTrashService.GroupRequest(
                hash, retained, List.of(first, retained), List.of(first));

        List<DuplicateTrashService.FileResult> results =
                service.moveToTrash(List.of(request));

        assertEquals(1, calls.get());
        assertEquals(DuplicateTrashService.Status.MOVED_TO_TRASH,
                results.get(0).status());
        assertFalse(Files.exists(first));
        assertTrue(Files.exists(retained));
        assertTrue(Files.exists(trash.resolve("first.txt")));
    }

    @Test
    public void refusesToMoveRetainedCopy() throws Exception {
        Path root = Files.createTempDirectory("dmd-trash-retained");
        Path first = Files.writeString(root.resolve("first.txt"), "same");
        Path second = Files.writeString(root.resolve("second.txt"), "same");
        AtomicInteger calls = new AtomicInteger();

        DuplicateTrashService service =
                new DuplicateTrashService(path -> {
                    calls.incrementAndGet();
                    return true;
                });

        String hash = DuplicateTrashService.calculateSha256(first);
        var request = new DuplicateTrashService.GroupRequest(
                hash, first, List.of(first, second), List.of(first));

        List<DuplicateTrashService.FileResult> results =
                service.moveToTrash(List.of(request));

        assertEquals(0, calls.get());
        assertEquals(DuplicateTrashService.Status.SKIPPED,
                results.get(0).status());
        assertTrue(Files.exists(first));
        assertTrue(Files.exists(second));
    }

    @Test
    public void refusesWhenFileContentChangedAfterScan() throws Exception {
        Path root = Files.createTempDirectory("dmd-trash-hash");
        Path first = Files.writeString(root.resolve("first.txt"), "original");
        Path second = Files.writeString(root.resolve("second.txt"), "original");
        String scannedHash = DuplicateTrashService.calculateSha256(first);
        Files.writeString(first, "changed after scan");

        AtomicInteger calls = new AtomicInteger();
        DuplicateTrashService service = new DuplicateTrashService(path -> {
            calls.incrementAndGet();
            return true;
        });

        var request = new DuplicateTrashService.GroupRequest(
                scannedHash, second, List.of(first, second), List.of(first));

        List<DuplicateTrashService.FileResult> results =
                service.moveToTrash(List.of(request));

        assertEquals(0, calls.get());
        assertEquals(DuplicateTrashService.Status.SKIPPED,
                results.get(0).status());
        assertTrue(Files.exists(first));
        assertTrue(Files.exists(second));
    }

    @Test
    public void refusesWhenSelectedFileIsMissing() throws Exception {
        Path root = Files.createTempDirectory("dmd-trash-missing");
        Path retained = Files.writeString(root.resolve("retained.txt"), "same");
        Path missing = root.resolve("missing.txt");
        String hash = DuplicateTrashService.calculateSha256(retained);

        AtomicInteger calls = new AtomicInteger();
        DuplicateTrashService service = new DuplicateTrashService(path -> {
            calls.incrementAndGet();
            return true;
        });

        var request = new DuplicateTrashService.GroupRequest(
                hash, retained, List.of(missing, retained), List.of(missing));

        List<DuplicateTrashService.FileResult> results =
                service.moveToTrash(List.of(request));

        assertEquals(0, calls.get());
        assertEquals(DuplicateTrashService.Status.SKIPPED,
                results.get(0).status());
        assertTrue(Files.exists(retained));
    }

    @Test
    public void refusesWhenRequestWouldRemoveEveryCopy() throws Exception {
        Path root = Files.createTempDirectory("dmd-trash-last");
        Path first = Files.writeString(root.resolve("first.txt"), "same");
        Path second = Files.writeString(root.resolve("second.txt"), "same");
        String hash = DuplicateTrashService.calculateSha256(first);

        AtomicInteger calls = new AtomicInteger();
        DuplicateTrashService service = new DuplicateTrashService(path -> {
            calls.incrementAndGet();
            return true;
        });

        var request = new DuplicateTrashService.GroupRequest(
                hash, first, List.of(first, second), List.of(first, second));

        List<DuplicateTrashService.FileResult> results =
                service.moveToTrash(List.of(request));

        assertEquals(0, calls.get());
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(
                result -> result.status() == DuplicateTrashService.Status.SKIPPED));
        assertTrue(Files.exists(first));
        assertTrue(Files.exists(second));
    }
}
