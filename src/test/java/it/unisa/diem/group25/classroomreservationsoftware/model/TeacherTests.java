package it.unisa.diem.group25.classroomreservationsoftware.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

public class TeacherTests {

    @Test
    void testEquals1() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti@unisa.it");
        Teacher teacher2 = new Teacher("Carlo", "Manigoldi", "cmanigoldi@unisa.it");

        assertFalse(teacher1.equals(teacher2));
    }

    @Test
    void testEquals2() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti@unisa.it");

        assertFalse(teacher1.equals(null));
    }

    @Test
    void testEquals3() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti@unisa.it");
        String teacher2 = new String("tst");

        assertFalse(teacher1.equals(teacher2));
    }

    @Test
    void testEquals4() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti@unisa.it");
        Teacher teacher2 = new Teacher("Carlo", "Manigoldi", "elestofanti@unisa.it");

        assertTrue(teacher1.equals(teacher2));
    }

    @Test 
    void compareToTest1() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti@unisa.it");
        Teacher teacher2 = new Teacher("Carlo", "Manigoldi", "elestofanti@unisa.it");

        assertTrue(teacher1.compareTo(teacher2) < 0);
    }

    @Test 
    void compareToTest2() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti@unisa.it");
        Teacher teacher2 = new Teacher("Carlo", "Lestofanti", "elestofanti@unisa.it");

        assertTrue(teacher1.compareTo(teacher2) > 0);
    }

    @Test 
    void compareToTest3() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti1@unisa.it");
        Teacher teacher2 = new Teacher("Ermano", "Lestofanti", "elestofanti2@unisa.it");

        assertTrue(teacher1.compareTo(teacher2) < 0);
    }

    @Test 
    void compareToTest4() {
        Teacher teacher1 = new Teacher("Ermano", "Lestofanti", "elestofanti1@unisa.it");
        Teacher teacher2 = new Teacher("Ermano", "Lestofanti", "elestofanti1@unisa.it");

        assertEquals(teacher1.compareTo(teacher2), 0);
    }
}
