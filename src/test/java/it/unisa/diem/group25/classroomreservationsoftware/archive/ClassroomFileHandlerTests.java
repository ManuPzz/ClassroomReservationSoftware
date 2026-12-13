package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.model.Classroom;

public class ClassroomFileHandlerTests {

    @TempDir
    Path tempDir;

    @Test
    void formatParseTest1() {
        ClassroomFileHandler handler = new ClassroomFileHandler(tempDir.resolve("classrooms.txt"));
        Classroom classroom = new Classroom(1, "Classe1", "B1", 2, 250);

        Classroom result = handler.parse(handler.format(classroom));

        assertEquals(classroom.getId(), result.getId());
        assertEquals(classroom.getName(), result.getName());
        assertEquals(classroom.getBuilding(), result.getBuilding());
        assertEquals(classroom.getFloor(), result.getFloor());
        assertEquals(classroom.getCapacity(), result.getCapacity());
    }

    @Test
    void parseTest1() {
        ClassroomFileHandler handler = new ClassroomFileHandler(tempDir.resolve("classrooms.txt"));

        assertThrows(IllegalArgumentException.class, () -> handler.parse("1;Classe1;B1;2"));
    }

    @Test
    void parseTest2() {
        ClassroomFileHandler handler = new ClassroomFileHandler(tempDir.resolve("classrooms.txt"));

        assertThrows(IllegalArgumentException.class, () -> handler.parse("x;Classe1;B1;2;250"));
    }

    @Test
    void writeReadTest1() throws ArchiveException {
        ClassroomFileHandler handler = new ClassroomFileHandler(tempDir.resolve("classrooms.txt"));
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        Classroom classroom2 = new Classroom(2, "Classe2", "B2", 3, 100);

        handler.write(Arrays.asList(classroom1, classroom2));
        Collection<Classroom> result = handler.read();

        assertEquals(2, result.size());
        Iterator<Classroom> it = result.iterator();
        assertEquals(1, it.next().getId());
        assertEquals(2, it.next().getId());
    }

    @Test
    void readTest1() throws IOException {
        Path file = tempDir.resolve("classrooms.txt");
        Files.write(file, Arrays.asList(
                "1;Classe1;B1;1;250",
                "riga;rotta"));
        ClassroomFileHandler handler = new ClassroomFileHandler(file);

        assertThrows(CorruptedArchiveException.class, () -> handler.read());
    }

    @Test
    void readTest2() {
        ClassroomFileHandler handler = new ClassroomFileHandler(tempDir.resolve("manca.txt"));

        assertThrows(ArchiveReadException.class, () -> handler.read());
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new ClassroomFileHandler(null));
    }
}