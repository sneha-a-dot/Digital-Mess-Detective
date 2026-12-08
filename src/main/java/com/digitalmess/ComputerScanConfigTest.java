
package com.digitalmess;

import com.digitalmess.service.ComputerScanConfig;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

public class ComputerScanConfigTest {

    public static void main(String[] args) {

        System.out.println("Starting computer scan configuration test...");

        Path home = Path.of(System.getProperty("user.home"));

        Path documents = home.resolve("Documents");
        Path privateFolder = documents.resolve("Private");
        Path privateNotes = privateFolder.resolve("Notes");
        Path projects = documents.resolve("Projects");

        ComputerScanConfig config = new ComputerScanConfig(
                List.of(documents, projects, documents),
                Set.of(privateFolder),
                false
        );

        System.out.println("\n========== CONFIGURATION ==========");

        System.out.println("Included folders: " + config.getIncludedFolders());
        System.out.println("Excluded folders: " + config.getExcludedPaths());
        System.out.println("Include hidden files: " + config.isIncludeHiddenFiles());

        boolean privateExcluded = config.isExcluded(privateFolder);
        boolean nestedFolderExcluded = config.isExcluded(privateNotes);
        boolean projectsAllowed = !config.isExcluded(projects);
        boolean documentsAllowed = !config.isExcluded(documents);
        boolean duplicateRemoved = config.getIncludedFolders().size() == 2;
        boolean hiddenFilesDisabled = !config.isIncludeHiddenFiles();

        System.out.println("\n========== VALIDATION ==========");

        System.out.println("Private folder excluded: " + privateExcluded);
        System.out.println("Nested folder excluded: " + nestedFolderExcluded);
        System.out.println("Projects folder allowed: " + projectsAllowed);
        System.out.println("Documents folder allowed: " + documentsAllowed);
        System.out.println("Duplicate included path removed: " + duplicateRemoved);
        System.out.println("Hidden files disabled: " + hiddenFilesDisabled);

        boolean passed = privateExcluded
                && nestedFolderExcluded
                && projectsAllowed
                && documentsAllowed
                && duplicateRemoved
                && hiddenFilesDisabled;

        System.out.println("\n================================");

        if (passed) {
            System.out.println("COMPUTER SCAN CONFIG TEST PASSED");
        } else {
            System.out.println("COMPUTER SCAN CONFIG TEST FAILED");
        }

        System.out.println("================================");
    }
}
