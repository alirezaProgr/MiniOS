# MiniOS

An in-memory file system simulator and dark-themed JavaFX OS dashboard built in Java. MiniOS models a hierarchical directory tree, a 128×128 block-based storage grid, a FIFO print spooler, and an undo history stack—paired with a live visual memory allocator and interactive terminal console.

## Key Features

- **Hierarchical In-Memory File System**: Supports root `/` navigation, nested directories and files (up to 1,000 nodes), and relative/absolute path resolution including `..` parent traversal.
- **Block-Based Storage Engine (`128 × 128` Grid)**: Manages `16,384` blocks of `32` bytes each (`512 KB` total capacity), tracking per-file block ownership and dynamically freeing or reallocating blocks on edits and deletions.
- **Interactive JavaFX Dashboard**:
  - **Live File System Tree**: Displays the directory hierarchy, file sizes, and current working directory (`PWD`).
  - **Real-Time Memory Grid Visualizer**: Renders all `128 × 128` storage blocks, coloring allocated blocks deterministically by file name.
  - **Built-in Terminal Console**: Executes commands directly and logs responses in real time.
- **Custom Data Structures (From Scratch)**:
  - Singly-linked `NodeList` for directory children with in-place alphabetical bubble sort (`ls`).
  - FIFO Print Queue (`print` / `printjob`) that automatically cleans up queued entries if a file is deleted.
  - LIFO Undo Stack (`undo`) supporting rollback for `mkdir`, `mkfile`, `rm`, and `write`.

## Supported Commands

| Command | Description |
| :--- | :--- |
| `mkfs` | Format and reset the file system, clearing all storage blocks and undo history. |
| `mkdir <name>` | Create a new directory inside the current directory. |
| `ls` | List contents of the current directory sorted alphabetically. |
| `cd <path>` | Change working directory (supports `/`, relative paths, and `..`). |
| `mkfile <name> <size>` | Create an empty file and allocate the required 32-byte blocks. |
| `rm <name>` | Remove a file (freeing its blocks and print queue entries) or an empty directory. |
| `write <file> <content>` | Write text content to a file and dynamically resize its allocated blocks. |
| `read <file>` | Display the text content of a file. |
| `size <file>` | Show a file's size in bytes and allocated block count. |
| `find <name>` | Search the entire tree and print absolute paths matching `<name>`. |
| `print <file>` | Enqueue a file into the FIFO print queue. |
| `printjob` | Dequeue and print the next file from the print queue. |
| `undo` | Revert the most recent `mkdir`, `mkfile`, `rm`, or `write` operation. |
| `biggest` | Report the largest file in the file system (tie-broken lexicographically by path). |
| `smallest` | Report the smallest file in the file system (tie-broken lexicographically by path). |

## Tech Stack

- **Language:** Java 21
- **GUI Framework:** JavaFX 21 (`javafx.controls`, `javafx.graphics`)
- **Build Tool:** Gradle 9.2.0 (Kotlin DSL) with Gradle Wrapper
- **Testing Framework:** JUnit 5 (configured in `build.gradle.kts`)

## Project Structure

```text
MiniOS/
├── build.gradle.kts                 # Gradle & OpenJFX configuration
├── settings.gradle.kts              # Gradle project settings
├── gradlew / gradlew.bat            # Gradle wrapper scripts
├── gradle/wrapper/                  # Gradle wrapper JAR and properties
└── src/main/java/org/filesystem/
    ├── AppLauncher.java             # Non-modular JavaFX entry point wrapper
    ├── MainGUI.java                 # JavaFX dashboard, memory grid, and terminal UI
    ├── Main.java                    # Standalone stdin command-loop entry point
    ├── FileSystem.java              # Core file system commands, print queue, and undo stack
    ├── Storage.java                 # 128x128 block allocator (32 bytes/block)
    ├── Item.java                    # File/directory node model
    └── NodeList.java                # Custom singly-linked list with sorting
```

## How to Build & Run

### Prerequisites
- **JDK 21** (matching the configured JavaFX 21 dependency)

### Run the JavaFX Dashboard
On Windows (PowerShell / CMD):
```powershell
.\gradlew.bat run
```

On macOS / Linux:
```bash
./gradlew run
```

### Build Only
```powershell
.\gradlew.bat build
```
