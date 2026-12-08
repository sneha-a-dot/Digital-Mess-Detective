# 🕵️ Digital Mess Detective

**A JavaFX desktop application for analysing computer storage, detecting duplicate files, and understanding how files and folders use disk space.**

Digital Mess Detective is a Java-based desktop application designed to help users understand and analyse their computer's storage. It scans accessible user folders, identifies duplicate files, analyses storage usage, and presents the results through a graphical dashboard.

The project focuses on efficient file scanning, storage analysis, duplicate detection, and safe, read-only inspection of files.

---

## ✨ Features

### 1. Computer Storage Scanning
- Automatically discovers common macOS user folders, including Desktop, Documents, Downloads, Pictures, Music, Movies, and Public.
- Scans multiple folders in a single operation.
- Tracks scanning progress.
- Supports scan cancellation.
- Handles inaccessible files and folders without stopping the entire scan.
- Records scan errors and reports partial scan results.

### 2. Duplicate File Detection
- Detects files with identical content using SHA-256 hashing.
- Groups identical files across different folders.
- Uses file-size grouping to reduce unnecessary hashing.
- Displays duplicate groups, file locations, and potential recoverable storage.
- Allows users to select extra copies for review.

### 3. Storage Analytics
- Analyses storage usage by file category.
- Calculates recursive folder storage.
- Displays file distribution.
- Identifies the ten largest files.
- Provides an overview of total files, folders, storage usage, and duplicate data.

### 4. File Insights
Identifies files and folders with useful storage information, including:
- Large files
- Old files
- Empty files
- Empty folders
- Hidden files
- Files with mismatched extensions
- File types and extensions

### 5. Desktop Dashboard
- JavaFX-based graphical interface.
- Overview dashboard with summary cards and charts.
- Scan Center for initiating storage scans.
- Duplicate Manager for reviewing duplicate groups.
- Sidebar navigation between available modules.

---

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Core application development |
| JavaFX | Desktop graphical user interface |
| Maven | Dependency and build management |
| Java NIO | File and directory operations |
| SHA-256 | Duplicate content detection |
| Multithreading | Background scanning and responsive UI |
| JUnit | Unit testing framework |
| Git & GitHub | Version control and source code management |

---

## 🏗️ Project Architecture

The application follows a layered structure to separate the user interface, business logic, and data models.

```text
digital-mess-detective/
│
├── pom.xml
├── .gitignore
│
└── src/
    ├── main/
    │   └── java/
    │       └── com/digitalmess/
    │           │
    │           ├── App.java
    │           ├── DesktopApp.java
    │           │
    │           ├── model/
    │           │   ├── FileDetail.java
    │           │   └── ScanResult.java
    │           │
    │           ├── service/
    │           │   ├── ScanService.java
    │           │   ├── ComputerScanService.java
    │           │   └── ComputerScanConfig.java
    │           │
    │           ├── ui/
    │           │   ├── MainLayout.java
    │           │   ├── OverviewView.java
    │           │   ├── ScanCenterView.java
    │           │   └── DuplicateManagerView.java
    │           │
    │           └── validation/
    │               ├── CancellationTest.java
    │               ├── ComputerScanConfigTest.java
    │               ├── ComputerScanDiscoveryTest.java
    │               ├── ComputerScanExecutionTest.java
    │               ├── ComputerScanServiceTest.java
    │               ├── DuplicateGroupingTest.java
    │               ├── ErrorRecoveryTest.java
    │               ├── HashOptimizationTest.java
    │               ├── MultiFolderScanTest.java
    │               ├── RecursiveStorageTest.java
    │               └── TopLargestFilesTest.java
    │
    └── test/
        └── java/
            └── com/digitalmess/
                └── AppTest.java
```

### Architecture Overview

- **UI Layer:** Displays the dashboard, scanning interface, and duplicate management interface.
- **Service Layer:** Handles folder discovery, scanning, hashing, duplicate detection, and storage calculations.
- **Model Layer:** Stores file metadata and scan results.
- **Testing:** Includes tests for scanning, duplicate detection, cancellation, storage calculations, and error recovery.

---

## 🚀 Getting Started

### Prerequisites

Before running the application, make sure you have:

- Java Development Kit (JDK) 21
- Apache Maven
- Git
- macOS

### 1. Clone the repository

```bash
git clone https://github.com/sneha-a-dot/Digital-Mess-Detective.git
```

### 2. Navigate to the project directory

```bash
cd Digital-Mess-Detective
```

### 3. Compile the project

```bash
mvn clean compile
```

### 4. Run the desktop application

```bash
mvn javafx:run
```

The JavaFX application will launch with the Overview dashboard.

---

## 🧪 Testing

The project includes tests and validation scenarios covering:

- Computer folder discovery
- Scan configuration and exclusions
- Multi-folder scanning
- Duplicate file grouping
- SHA-256 hash optimisation
- Recursive folder storage calculation
- Scan cancellation
- Permission and error recovery
- Computer scan execution
- Top largest files calculation

The project can be compiled using:

```bash
mvn clean compile
```

Individual validation classes are available in the project source.

---

## 🔒 Safety and File Handling

Digital Mess Detective currently focuses on read-only storage analysis.

- Scanning does not automatically move or delete files.
- Inaccessible locations are reported rather than forcibly accessed.
- Duplicate files are identified by content rather than filename alone.
- Users can review duplicate locations before any cleanup functionality is introduced.

---

## 🗺️ Future Improvements

Planned enhancements include:

- Safe duplicate removal through macOS Trash.
- Advanced duplicate selection and management.
- Intelligent file organisation with destination previews.
- User-approved file movement.
- Undo and operation history.
- Additional storage analytics.
- More configurable scanning options.
- Support for additional operating systems.

---

## 📌 Project Status

**Currently under active development.**

Digital Mess Detective is being developed incrementally, with a focus on reliable scanning, efficient duplicate detection, useful storage analytics, and a user-friendly desktop experience.

---

## 👩‍💻 Author

**Sneha Rai**

[GitHub](https://github.com/sneha-a-dot)

[Project Repository](https://github.com/sneha-a-dot/Digital-Mess-Detective)
