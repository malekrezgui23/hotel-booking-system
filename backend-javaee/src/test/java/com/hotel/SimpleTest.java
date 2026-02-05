package com.hotel;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Simple test to verify JUnit is working correctly
 */
public class SimpleTest {

    @Test
    public void testAddition() {
        int result = 2 + 2;
        assertEquals(4, result);
    }

    @Test
    public void testStringConcatenation() {
        String result = "Hello" + " " + "World";
        assertEquals("Hello World", result);
    }

    @Test
    public void testBooleanTrue() {
        assertTrue(true);
    }

    @Test
    public void testBooleanFalse() {
        assertFalse(false);
    }

    @Test
    public void testNotNull() {
        String value = "test";
        assertNotNull(value);
    }
}
