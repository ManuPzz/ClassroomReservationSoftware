/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package it.unisa.diem.group25.classroomreservationsoftware.archive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import it.unisa.diem.group25.classroomreservationsoftware.model.Teacher;

/**
 *
 * @author gianc
 */

public class TeacherFileHandlerTests {

    @TempDir
    Path tempDir;

    @Test
    void formatParseTest1() {
        TeacherFileHandler handler = new TeacherFileHandler(tempDir.resolve("teachers.txt"));
        Teacher teacher = new Teacher("Ermano", "Lestofanti", "e.lestofanti@studenti.unisa.it");

        Teacher result = handler.parse(handler.format(teacher));

        assertEquals(teacher.getName(), result.getName());
        assertEquals(teacher.getLastName(), result.getLastName());
        assertEquals(teacher.getMailAddr(), result.getMailAddr());
    }

    @Test
    void parseTest1() {
        TeacherFileHandler handler = new TeacherFileHandler(tempDir.resolve("teachers.txt"));

        assertThrows(IllegalArgumentException.class, () -> handler.parse("Ermano;Lestofanti"));
    }

    @Test
    void writeReadTest1() throws ArchiveException {
        TeacherFileHandler handler = new TeacherFileHandler(tempDir.resolve("teachers.txt"));
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "e.lestofanti@studenti.unisa.it");
        Teacher teacher2 = new Teacher("Carlo", "Manigoldi", "c.manigoldi@studenti.unisa.it");

        handler.write(Arrays.asList(teacher1, teacher2));
        Collection<Teacher> result = handler.read();

        assertEquals(2, result.size());
    }

    @Test
    void readTest1() throws IOException {
        Path file = tempDir.resolve("teachers.txt");
        Files.write(file, Arrays.asList(
                "Ermano;Lestofanti;e.lestofanti@studenti.unisa.it",
                "riga;rotta"));
        TeacherFileHandler handler = new TeacherFileHandler(file);

        assertThrows(CorruptedArchiveException.class, () -> handler.read());
    }

    @Test
    void readTest2() {
        TeacherFileHandler handler = new TeacherFileHandler(tempDir.resolve("manca.txt"));

        assertThrows(ArchiveReadException.class, () -> handler.read());
    }

    @Test
    void constructorTest1() {
        assertThrows(NullPointerException.class, () -> new TeacherFileHandler(null));
    }
}