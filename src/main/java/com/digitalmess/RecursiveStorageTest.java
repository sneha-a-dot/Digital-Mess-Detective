
package com.digitalmess;

import com.digitalmess.model.ScanResult;
import com.digitalmess.service.ScanService;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class RecursiveStorageTest {

    public static void main(String[] args) throws Exception {

        System.out.println("Starting recursive storage test...");

        Path root = Files.createTempDirectory("RecursiveStorageTest");

        try {

            Path college = Files.createDirectory(root.resolve("College"));
            Path projects = Files.createDirectory(college.resolve("Projects"));
            Path notes = Files.createDirectory(college.resolve("Notes"));
            Path personal = Files.createDirectory(root.resolve("Personal"));

            // Create files with predictable sizes.
            Files.write(projects.resolve("project.txt"), new byte[400]);
            Files.write(notes.resolve("notes.txt"), new byte[200]);
            Files.write(personal.resolve("photo.txt"), new byte[300]);
            Files.write(root.resolve("root-file.txt"), new byte[100]);

            // Empty directory should also be included.
            Files.createDirectory(root.resolve("EmptyFolder"));

            ScanService scanService = new ScanService();

            ScanResult result = scanService.scanFolder(root);

            Map<Path, Long> storage = result.getFolderStorage();

            System.out.println("\n========== RECURSIVE STORAGE RESULTS ==========");

            printStorage(storage, root, "Root");
            printStorage(storage, college, "College");
            printStorage(storage, projects, "Projects");
            printStorage(storage, notes, "Notes");
            printStorage(storage, personal, "Personal");

            Path emptyFolder = root.resolve("EmptyFolder");
            printStorage(storage, emptyFolder, "EmptyFolder");

            System.out.println("\n========== VALIDATION ==========");

            boolean rootCorrect = storage.get(root) == 1000L;
            boolean collegeCorrect = storage.get(college) == 600L;
            boolean projectsCorrect = storage.get(projects) == 400L;
            boolean notesCorrect = storage.get(notes) == 200L;
            boolean personalCorrect = storage.get(personal) == 300L;
            boolean emptyCorrect = storage.get(emptyFolder) == 0L;

            System.out.println("Root total is 1000 bytes: " + rootCorrect);
            System.out.println("College total is 600 bytes: " + collegeCorrect);
            System.out.println("Projects total is 400 bytes: " + projectsCorrect);
            System.out.println("Notes total is 200 bytes: " + notesCorrect);
            System.out.println("Personal total is 300 bytes: " + personalCorrect);
            System.out.println("Empty folder is 0 bytes: " + emptyCorrect);

            boolean passed =
                    rootCorrect
                    && collegeCorrect
                    && projectsCorrect
                    && notesCorrect
                    && personalCorrect
                    && emptyCorrect;

            System.out.println("\n================================");

            if (passed) {
                System.out.println("RECURSIVE STORAGE TEST PASSED");
            } else {
                System.out.println("RECURSIVE STORAGE TEST FAILED");
            }

            System.out.println("================================");

        } finally {

            // Delete the temporary test directory and its contents.
            try (var paths = Files.walk(root)) {
                paths.sorted((a, b) -> b.getNameCount() - a.getNameCount())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (Exception exception) {
                                System.err.println(
                                        "Could not delete: " + path
                                );
                            }
                        });
            }

            System.out.println("\nTemporary test files cleaned up.");
        }
    }

    private static void printStorage(
            Map<Path, Long> storage,
            Path folder,
            String name
    ) {

        Long size = storage.get(folder);

        System.out.println(
                name + ": "
                        + (size == null ? "MISSING" : size + " bytes")
        );
    }
}
