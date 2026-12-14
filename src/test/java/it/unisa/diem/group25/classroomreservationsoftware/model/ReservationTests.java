package it.unisa.diem.group25.classroomreservationsoftware.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

public class ReservationTests {

    @Test
    void testEquals1() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(2, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertFalse(reservation1.equals(reservation2));
    }

    @Test
    void testEquals2() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertFalse(reservation1.equals(null));
    }

    @Test
    void testEquals3() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        String reservation2 = new String("tst");

        assertFalse(reservation1.equals(reservation2));
    }

    @Test
    void testEquals4() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertTrue(reservation1.equals(reservation2));
    }

    @Test 
    void compareToTest1() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-02"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertTrue(reservation1.compareTo(reservation2) < 0);
    }

    @Test 
    void compareToTest2() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-02"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertTrue(reservation2.compareTo(reservation1) > 0);
    }

    @Test 
    void compareToTest3() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-02"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-02"), LocalTime.parse("00:01:00"), LocalTime.parse("00:00:00"));

        assertTrue(reservation1.compareTo(reservation2) < 0);
    }

    @Test 
    void compareToTest4() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-02"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-02"), LocalTime.parse("00:01:00"), LocalTime.parse("00:00:00"));

        assertTrue(reservation2.compareTo(reservation1) > 0);
    }

    @Test 
    void compareToTest5() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(2, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertTrue(reservation2.compareTo(reservation1) > 0);
    }

    @Test 
    void compareToTest6() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(2, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertTrue(reservation1.compareTo(reservation2) < 0);
    }
    
    @Test 
    void compareToTest7() {
        Reservation reservation1 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));
        Reservation reservation2 = new Reservation(1, 1, 1, "m", "a", "g", LocalDate.parse("2007-12-03"), LocalTime.parse("00:00:00"), LocalTime.parse("00:00:00"));

        assertEquals(reservation2.compareTo(reservation1), 0);
    }
}
