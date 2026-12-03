package com.halukkilincer.notepad.service;

import com.halukkilincer.notepad.model.Note;
import com.halukkilincer.notepad.AppBranding;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * In-memory note collection with simple file persistence.
 */
public class NoteService {

    private static final Logger LOGGER = Logger.getLogger(NoteService.class.getName());
    private static final String SAVE_FILE_NAME = "notes.ser";

    private final List<Note> notes = new ArrayList<>();
    private final Path saveFile;

    public NoteService() {
        this(defaultSaveFile());
    }

    public NoteService(Path saveFile) {
        this.saveFile = Objects.requireNonNull(saveFile, "saveFile must not be null");
    }

    public List<Note> getNotes() {
        return Collections.unmodifiableList(notes);
    }

    public void addNote(Note note) {
        notes.add(Objects.requireNonNull(note, "note must not be null"));
    }

    public void removeNote(Note note) {
        notes.remove(note);
    }

    public void updateNote(int index, Note note) {
        if (index < 0 || index >= notes.size()) {
            throw new IndexOutOfBoundsException("note index out of range: " + index);
        }
        notes.set(index, Objects.requireNonNull(note, "note must not be null"));
    }

    /**
     * Suggests an unused default title for a newly created note.
     */
    public String nextUntitledTitle() {
        return uniqueTitle("New Note");
    }

    /**
     * Returns {@code preferred} when unused; otherwise appends {@code (2)}, {@code (3)}, ...
     */
    public String uniqueTitle(String preferred) {
        Objects.requireNonNull(preferred, "preferred must not be null");
        String base = preferred.trim();
        if (base.isEmpty()) {
            throw new IllegalArgumentException("preferred title must not be blank");
        }
        if (notes.stream().noneMatch(note -> note.getTitle().equals(base))) {
            return base;
        }
        int suffix = 2;
        while (true) {
            String candidate = base + " (" + suffix + ")";
            if (notes.stream().noneMatch(note -> note.getTitle().equals(candidate))) {
                return candidate;
            }
            suffix++;
        }
    }

    /**
     * Inserts a copy of the note at {@code index} with a collision-free title.
     *
     * @return the duplicated note
     */
    public Note duplicateNote(int index) {
        if (index < 0 || index >= notes.size()) {
            throw new IndexOutOfBoundsException("note index out of range: " + index);
        }
        Note source = notes.get(index);
        Note copy = Note.of(uniqueTitle(source.getTitle()), source.getContent());
        notes.add(index + 1, copy);
        return copy;
    }

    /**
     * Finds the first note whose title equals {@code title} ignoring case.
     *
     * @return index, or {@code -1} when not found
     */
    public int findIndexByTitleIgnoreCase(String title) {
        Objects.requireNonNull(title, "title must not be null");
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getTitle().equalsIgnoreCase(title)) {
                return i;
            }
        }
        return -1;
    }

    public int indexOf(Note note) {
        return notes.indexOf(note);
    }

    public Note getNote(int index) {
        return notes.get(index);
    }

    public int getNoteCount() {
        return notes.size();
    }

    public void saveAllNotes() {
        try {
            Path parent = saveFile.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(saveFile))) {
                out.writeObject(new ArrayList<>(notes));
            }
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to save notes to " + saveFile, e);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadAllNotes() {
        Path source = Files.exists(saveFile) ? saveFile : legacySaveFile();
        if (!Files.exists(source)) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(source))) {
            Object raw = in.readObject();
            if (raw instanceof List<?> loaded) {
                notes.clear();
                for (Object item : loaded) {
                    if (item instanceof Note note) {
                        notes.add(note);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            LOGGER.log(Level.WARNING, "Failed to load notes from " + source, e);
        }
    }

    public Path getSaveFile() {
        return saveFile;
    }

    private static Path defaultSaveFile() {
        return Path.of(System.getProperty("user.home"), AppBranding.STORAGE_DIR, SAVE_FILE_NAME);
    }

    private static Path legacySaveFile() {
        return Path.of(System.getProperty("user.home"), AppBranding.LEGACY_STORAGE_DIR, SAVE_FILE_NAME);
    }
}
