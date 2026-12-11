package it.unisa.diem.group25.classroomreservationsoftware.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

public class ClassroomTests {

    @Test
    void testEquals1() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        Classroom classroom2 = new Classroom(2, "Classe2", "B2", 1, 250);

        assertFalse(classroom1.equals(classroom2));
    }

    @Test
    void testEquals2() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);

        assertFalse(classroom1.equals(null));
    }

    @Test
    void testEquals3() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        String classroom2 = new String("tst");

        assertFalse(classroom1.equals(classroom2));
    }

    @Test
    void testEquals4() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        Classroom classroom2 = new Classroom(1, "Classe2", "B2", 1, 250);

        assertTrue(classroom1.equals(classroom2));
    }

    @Test 
    void compareToTest1() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        Classroom classroom2 = new Classroom(2, "Classe2", "B2", 1, 250);

        assertTrue(classroom1.compareTo(classroom2) < 0);
    }

    @Test 
    void compareToTest2() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        Classroom classroom2 = new Classroom(2, "Classe2", "B2", 1, 250);

        assertTrue(classroom2.compareTo(classroom1) > 0);
    }

    @Test 
    void compareToTest3() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        Classroom classroom2 = new Classroom(2, "Classe1", "B2", 1, 250);

        assertTrue(classroom2.compareTo(classroom1) > 0);
    }
    
    @Test 
    void compareToTest4() {
        Classroom classroom1 = new Classroom(1, "Classe1", "B1", 1, 250);
        Classroom classroom2 = new Classroom(1, "Classe1", "B2", 1, 250);

        assertEquals(classroom2.compareTo(classroom1), 0);
    }
}
