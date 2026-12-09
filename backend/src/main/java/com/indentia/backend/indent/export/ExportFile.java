package com.indentia.backend.indent.export;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A finished workbook on disk. {@link #writeTo} streams it and deletes it in every case, so a temp file never
 * outlives the response (or the failure of it).
 */
public record ExportFile(Path path, String fileName) {

    public static final String CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    public long size() throws IOException {
        return Files.size(path);
    }

    public void writeTo(OutputStream out) throws IOException {
        try {
            Files.copy(path, out);
        } finally {
            discard();
        }
    }

    /** Removes the file; safe to call twice. */
    public void discard() {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // nothing more to do: the OS temp directory is cleaned eventually
        }
    }
}
