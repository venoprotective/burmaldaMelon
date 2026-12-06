package com.cgvsu.model;

import com.cgvsu.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NormalsCalculatorTest {

    private static ArrayList<Integer> ints(Integer... values) {
        return new ArrayList<>(List.of(values));
    }

    private static Polygon triangle(int a, int b, int c) {
        Polygon p = new Polygon();
        p.setVertexIndices(ints(a, b, c));
        return p;
    }

    private static Model modelWithVertices(Vector3f... vertices) {
        Model m = new Model();
        for (Vector3f v : vertices) {
            m.vertices.add(v);
        }
        return m;
    }

    private static void assertVectorEquals(Vector3f expected, Vector3f actual, float eps) {
        assertEquals(expected.x, actual.x, eps, "x");
        assertEquals(expected.y, actual.y, eps, "y");
        assertEquals(expected.z, actual.z, eps, "z");
    }

    @Test
    void singleTriangleInXYPlaneHasNormalAlongZ() {
        Model model = modelWithVertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0));
        model.polygons.add(triangle(0, 1, 2));

        NormalsCalculator.calculateVertexNormals(model);

        for (Vector3f n: model.normals) {
            assertVectorEquals(new Vector3f(0, 0, 1), n, 1e-5f);
        }
    }

    @Test
    void reversedWindingGivesOppositeNormal() {
        Model model = modelWithVertices(
                new Vector3f(0, 0, 0),
                new Vector3f(0, 1, 0),
                new Vector3f(1, 0, 0)); // обход по часовой
        model.polygons.add(triangle(0, 1, 2));

        NormalsCalculator.calculateVertexNormals(model);

        for (Vector3f n : model.normals) {
            assertVectorEquals(new Vector3f(0, 0, -1), n, 1e-5f);
        }
    }

    //Две грани куба — нормали усредняются
    @Test
    void twoAdjacentFacesAverageNormals() {
        // Квадрат в XY (нормаль +Z) + квадрат в YZ (нормаль +X), общая вершина 0.
        // v0 = (0,0,0), v1 = (1,0,0), v2 = (0,1,0)  -> грань в XY, нормаль +Z
        // v0 = (0,0,0), v3 = (0,1,0), v4 = (0,0,1)  -> грань в YZ, нормаль +X
        Model model = modelWithVertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0),
                new Vector3f(0, 1, 0),
                new Vector3f(0, 0, 1));
        model.polygons.add(triangle(0, 1, 2));
        model.polygons.add(triangle(0, 3, 4));

        NormalsCalculator.calculateVertexNormals(model);

        // Вершина 0 общая — её нормаль должна быть усреднённой (1, 0, 1)/sqrt(2)
        float invSqrt2 = (float) (1.0 / Math.sqrt(2));
        assertVectorEquals(new Vector3f(invSqrt2, 0, invSqrt2), model.normals.get(0), 1e-5f);

        // Вершина 1 принадлежит только первой грани -> +Z
        assertVectorEquals(new Vector3f(0, 0, 1), model.normals.get(1), 1e-5f);

        // Вершина 4 принадлежит только второй грани -> +X
        assertVectorEquals(new Vector3f(1, 0, 0), model.normals.get(4), 1e-5f);
    }

    @Test
    void oldNormalsAreOverwritten() {
        Model model = modelWithVertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0));

        model.normals.add(new Vector3f(42, 42, 42));
        model.normals.add(new Vector3f(-7, 3, 5));
        model.normals.add(new Vector3f(0, 0, 0));
        model.polygons.add(triangle(0, 1, 2));

        NormalsCalculator.calculateVertexNormals(model);

        assertEquals(3, model.normals.size());
        for (Vector3f n : model.normals) {
            assertVectorEquals(new Vector3f(0, 0, 1), n, 1e-5f);
        }
    }

    @Test
    void allNormalsAreUnitLength() {
        Model model = modelWithVertices(
                new Vector3f(0, 0, 0),
                new Vector3f(2, 0, 0),
                new Vector3f(0, 5, 0),
                new Vector3f(0, 0, 9));
        model.polygons.add(triangle(0, 1, 2));
        model.polygons.add(triangle(0, 2, 3));
        model.polygons.add(triangle(0, 1, 3));

        NormalsCalculator.calculateVertexNormals(model);

        for (Vector3f n : model.normals) {
            assertEquals(1f, n.length(), 1e-5f);
        }
    }

    @Test
    void degenerateTriangleGivesFallbackNormal() {
        Model model = modelWithVertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(2, 0, 0));
        model.polygons.add(triangle(0, 1, 2));

        NormalsCalculator.calculateVertexNormals(model);

        for (Vector3f n : model.normals) {
            assertVectorEquals(new Vector3f(0, 0, 1), n, 1e-5f);
        }
    }

    @Test
    void isolatedVertexGetsFallbackNormal() {
        Model model = modelWithVertices(
                new Vector3f(0, 0, 0),
                new Vector3f(1, 0, 0),
                new Vector3f(0, 1, 0),
                new Vector3f(99, 99, 99));
        model.polygons.add(triangle(0, 1, 2));

        NormalsCalculator.calculateVertexNormals(model);

        assertEquals(4, model.normals.size());
        assertVectorEquals(new Vector3f(0, 0, 1), model.normals.get(3), 1e-5f);
    }

    @Test
    void emptyModelIsHandled() {
        Model model = new Model();

        assertDoesNotThrow(() -> NormalsCalculator.calculateVertexNormals(model));
        assertTrue(model.normals.isEmpty());
    }

    @Test
    void nullModelThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> NormalsCalculator.calculateVertexNormals(null));
    }
}