# NoteShelf

A focused multi-note desktop editor built with **Java Swing**.

Repository: [Erwinya/noteshelf](https://github.com/Erwinya/noteshelf)

## Features

- Multi-note sidebar (add, remove, rename, duplicate) with unique default titles and blank-title guard
- Case-insensitive title lookup helpers for service-layer search
- Modern formatting toolbar (fonts, styles, colors, alignment, lists)
- File open/save and export (TXT, RTF, HTML)
- Undo / redo, find & replace
- Light / dark / high-contrast themes
- HK brand icon; notes auto-saved under your user profile (`~/.noteshelf` on Linux/macOS, `%USERPROFILE%\.noteshelf` on Windows)

## Requirements

- Java 17+
- Maven 3.9+ (optional if you only run a packaged JAR)
- GitHub Actions CI runs `mvn test` on Ubuntu and Windows

## Run

```bash
mvn -q test
mvn -q package
java -jar target/noteshelf-1.0.0.jar
```

On Windows PowerShell:

```powershell
mvn -q test
mvn -q package
java -jar target\noteshelf-1.0.0.jar
```

`NoteService.uniqueTitle`, `duplicateNote`, and `findIndexByTitleIgnoreCase` keep sidebar titles collision-free when cloning notes.

## Project structure

```text
src/main/java/com/halukkilincer/notepad/
├── AppBranding.java
├── Main.java
├── NotepadApp.java
├── NotepadFrame.java
├── model/Note.java
├── service/NoteService.java
└── ui/
    ├── MenuBarFactory.java
    ├── NoteListPanel.java
    ├── TextEditorPanel.java
    ├── ThemeManager.java
    └── ToolbarIcons.java
src/main/resources/
└── logo-hk.png
```

## Notes storage

Linux / macOS:

```text
~/.noteshelf/notes.ser
```

Windows:

```text
%USERPROFILE%\.noteshelf\notes.ser
```

Existing data from `~/.swing-notepad/` (or `%USERPROFILE%\.swing-notepad\`) is loaded automatically on first run, then rewritten to the new location on save.

## License

MIT
