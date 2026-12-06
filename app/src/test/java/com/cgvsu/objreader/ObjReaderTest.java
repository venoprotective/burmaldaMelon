package com.cgvsu.objreader;

import com.cgvsu.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ObjReaderTest {

    @Test
    void parsesVertex() {
        Vector3f result = ObjReader.parseVertex(
                new ArrayList<>(Arrays.asList("1.01", "1.02", "1.03")), 5);

        assertEquals(1.01f, result.x);
        assertEquals(1.02f, result.y);
        assertEquals(1.03f, result.z);
    }

    @Test
    void rejectsInvalidVertexValue() {
        ObjReaderException exception = assertThrows(ObjReaderException.class, () ->
                ObjReader.parseVertex(new ArrayList<>(Arrays.asList("ab", "o", "ba")), 10));

        assertEquals("Error parsing OBJ file on line: 10. Failed to parse float value.", exception.getMessage());
    }

    @Test
    void rejectsVertexWithTooFewCoordinates() {
        ObjReaderException exception = assertThrows(ObjReaderException.class, () ->
                ObjReader.parseVertex(new ArrayList<>(Arrays.asList("1.0", "2.0")), 10));

        assertEquals("Error parsing OBJ file on line: 10. Too few vertex arguments.", exception.getMessage());
    }

    @Test
    void rejectsVertexWithTooManyCoordinates() {
        ObjReaderException exception = assertThrows(ObjReaderException.class, () ->
                ObjReader.parseVertex(new ArrayList<>(Arrays.asList("1.0", "2.0", "3.0", "4.0")), 10));

        assertEquals("Error parsing OBJ file on line: 10. Too many vertex arguments.", exception.getMessage());
    }
}
