package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class TextFileHandlerTests {

    /**
     * Handler minimale di sole stringhe, usato per provare la classe base
     * senza dipendere dal formato di Teacher, Classroom o Reservation.
     * La riga "BAD" simula una riga non valida.
     */
    private static class StringHandler extends TextFileHandler<String> {

        StringHandler(Path path) {
            super(path);
        }

        @Override
        protected String parse(String line) {
            if (line.equals("BAD")) {
                throw new IllegalArgumentException("riga non valida");
            }
            return line;
        }

        @Override
        protected String format(String item) {
            return item;
        }
    }

    @TempDir
    Path tempDir;

    @Test
    void writeReadTest1() throws ArchiveException {
        StringHandler handler = new StringHandler(tempDir.resolve("file.txt"));

        handler.write(Arrays.asList("a", "b", "c"));
        Collection<String> result = handler.read();

        assertEquals(Arrays.asList("a", "b", "c"), new ArrayList<>(result));
    }

    @Test
    void writeTest1() throws ArchiveException, IOException {
        Path file = tempDir.resolve("file.txt");
        StringHandler handler = new StringHandler(file);

        handler.write(Arrays.asList("a", "b"));

        assertEquals(Arrays.asList("a", "b"), Files.readAllLines(file));
    }

    @Test
    void writeTest2() throws ArchiveException {
        StringHandler handler = new StringHandler(tempDir.resolve("file.txt"));

        handler.write(Arrays.asList("a", "b", "c"));
        handler.write(Arrays.asList("x"));

        assertEquals(Arrays.asList("x"), new ArrayList<>(handler.read()));
    }

    @Test
    void writeTest3() throws ArchiveException, IOException {
        Path file = tempDir.resolve("file.txt");
        StringHandler handler = new StringHandler(file);

        handler.write(new ArrayList<String>());

        assertEquals(0, Files.size(file));
        assertTrue(handler.read().isEmpty());
    }

    @Test
    void writeTest4() {
        StringHandler handler = new StringHandler(tempDir.resolve("nonesiste").resolve("file.txt"));

        assertThrows(ArchiveWriteException.class, () -> handler.write(Arrays.asList("a")));
    }

    @Test
    void readTest1() throws ArchiveException, IOException {
        Path file = tempDir.resolve("file.txt");
        Files.write(file, Collections.<String>emptyList());
        StringHandler handler = new StringHandler(file);

        assertTrue(handler.read().isEmpty());
    }

    @Test
    void readTest2() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.write(file, Arrays.asList("a", "BAD"));
        StringHandler handler = new StringHandler(file);

        CorruptedArchiveException e = assertThrows(CorruptedArchiveException.class, () -> handler.read());

        assertTrue(e.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void readTest3() {
        StringHandler handler = new StringHandler(tempDir.resolve("manca.txt"));

        assertThrows(ArchiveReadException.class, () -> handler.read());
    }

    @Test
    void readTest4() throws ArchiveException {
        StringHandler handler = new StringHandler(tempDir.resolve("file.txt"));

        handler.write(Arrays.asList("Nicol\u00f2 Per\u00f9"));

        assertEquals(Arrays.asList("Nicol\u00f2 Per\u00f9"), new ArrayList<>(handler.read()));
    }

    @Test
    void readTest5() throws ArchiveException, IOException {
        Path file = tempDir.resolve("file.txt");
        Files.write(file, Arrays.asList("a", "", "   ", "b", ""));
        StringHandler handler = new StringHandler(file);
        assertEquals(Arrays.asList("a", "b"), new ArrayList<>(handler.read()));
    }

    @Test
    void readTest6() throws ArchiveException, IOException {
        Path file = tempDir.resolve("file.txt");
        Files.write(file, "\uFEFFa\nb\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        StringHandler handler = new StringHandler(file);
        assertEquals(Arrays.asList("a", "b"), new ArrayList<>(handler.read()));
    }

    @Test
    void readTest7() throws IOException {
        Path file = tempDir.resolve("file.txt");
        Files.write(file, Arrays.asList("a", "BAD", ""));
        StringHandler handler = new StringHandler(file);
        assertThrows(CorruptedArchiveException.class, () -> handler.read());
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new StringHandler(null));
    }
}