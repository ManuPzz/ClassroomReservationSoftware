package it.unisa.diem.group25.classroomreservationsoftware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class JUnitTestClassTests {

    @Test
    void testGetParameter1() {
        JUnitTestClass unit = new JUnitTestClass();

        assertEquals(2, unit.getParameter(2));
    }
}
