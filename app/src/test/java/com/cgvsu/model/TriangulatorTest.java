package com.cgvsu.model;

import com.cgvsu.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TriangulatorTest {
    private static ArrayList<Integer> ints(Integer... values) {
        return new ArrayList<>(List.of(values));
    }

    private static Polygon polygon(List<Integer> v, List<Integer> t, List<Integer> n) {
        Polygon p = new Polygon();
        if (v != null) p.setVertexIndices(new ArrayList<>(v));
        if (t != null && !t.isEmpty()) p.setTextureVertexIndices(new ArrayList<>(t));
        if (n != null && !n.isEmpty()) p.setNormalIndices(new ArrayList<>(n));
        return p;
    }

    private static Model modelWithVertices(int count) {
        Model m = new Model();
        for (int i = 0; i < count; i++) {
            m.vertices.add(new Vector3f(i, 0, 0));
        }
        return m;
    }

    @Test
    void triangleStaysTriangle() {
        Model model = modelWithVertices(3);
        model.polygons.add(polygon(ints(0, 1, 2), null, null));

        Triangulator.triangulate(model);

        assertEquals(1, model.polygons.size());
        assertEquals(ints(0, 1, 2), model.polygons.get(0).getVertexIndices());
    }

    @Test
    void quadBecomesTwoTriangles() {
        Model model = modelWithVertices(4);
        model.polygons.add(polygon(ints(0, 1, 2, 3), null, null));

        Triangulator.triangulate(model);

        assertEquals(2, model.polygons.size());
        assertEquals(ints(0, 1, 2), model.polygons.get(0).getVertexIndices());
        assertEquals(ints(0, 2, 3), model.polygons.get(1).getVertexIndices());
    }

    @Test
    void pentagonBecomesThreeTriangles() {
        Model model = modelWithVertices(5);
        model.polygons.add(polygon(ints(0, 1, 2, 3, 4), null, null));

        Triangulator.triangulate(model);

        assertEquals(3, model.polygons.size());
        assertEquals(ints(0, 1, 2), model.polygons.get(0).getVertexIndices());
        assertEquals(ints(0, 2, 3), model.polygons.get(1).getVertexIndices());
        assertEquals(ints(0, 3, 4), model.polygons.get(2).getVertexIndices());
    }

    @Test
    void textureIndicesAreSplitConsistently() {
        Model model = modelWithVertices(4);
        model.polygons.add(polygon(
                ints(0, 1, 2, 3),
                ints(10, 11, 12, 13),
                null));

        Triangulator.triangulate(model);

        assertEquals(2, model.polygons.size());
        assertEquals(ints(10, 11, 12), model.polygons.get(0).getTextureVertexIndices());
        assertEquals(ints(10, 12, 13), model.polygons.get(1).getTextureVertexIndices());
    }

    @Test
    void normalIndicesAreSplitConsistently() {
        Model model = modelWithVertices(4);
        model.polygons.add(polygon(
                ints(0, 1, 2, 3),
                null,
                ints(20, 21, 22, 23)));

        Triangulator.triangulate(model);

        assertEquals(2, model.polygons.size());
        assertEquals(ints(20, 21, 22), model.polygons.get(0).getNormalIndices());
        assertEquals(ints(20, 22, 23), model.polygons.get(1).getNormalIndices());
    }

    @Test
    void polygonWithoutTextureAndNormalsProducesEmptyLists() {
        Model model = modelWithVertices(4);
        model.polygons.add(polygon(ints(0, 1, 2, 3), null, null));

        Triangulator.triangulate(model);

        for (Polygon tri : model.polygons) {
            assertTrue(tri.getTextureVertexIndices().isEmpty());
            assertTrue(tri.getNormalIndices().isEmpty());
        }
    }

    @Test
    void polygonWithLessThanThreeVerticesThrows() {
        Model model = modelWithVertices(2);
        Polygon bad = new Polygon();
        bad.getVertexIndices().add(0);
        bad.getVertexIndices().add(1);
        model.polygons.add(bad);

        assertThrows(IllegalArgumentException.class, () -> Triangulator.triangulate(model));
    }

    @Test
    void mismatchedTextureIndicesSizeThrows() {
        Model model = modelWithVertices(4);
        Polygon p = new Polygon();
        p.setVertexIndices(ints(0, 1, 2, 3));
        p.setTextureVertexIndices(ints(10, 11, 12));
        model.polygons.add(p);

        assertThrows(IllegalArgumentException.class, () -> Triangulator.triangulate(model));
    }

    @Test
    void mismatchedNormalIndicesSizeThrows() {
        Model model = modelWithVertices(4);
        Polygon p = new Polygon();
        p.setVertexIndices(ints(0, 1, 2, 3));
        p.setNormalIndices(ints(20, 21));
        model.polygons.add(p);

        assertThrows(IllegalArgumentException.class, () -> Triangulator.triangulate(model));
    }

    @Test
    void multiplePolygonsAreAllTriangulatedInOrder() {
        Model model = modelWithVertices(8);
        model.polygons.add(polygon(ints(0, 1, 2), null, null));
        model.polygons.add(polygon(ints(3, 4, 5, 6), null, null));

        Triangulator.triangulate(model);

        assertEquals(3, model.polygons.size());
        assertEquals(ints(0, 1, 2), model.polygons.get(0).getVertexIndices());
        assertEquals(ints(3, 4, 5), model.polygons.get(1).getVertexIndices());
        assertEquals(ints(3, 5, 6), model.polygons.get(2).getVertexIndices());
    }

    @Test
    void nullModelThrows() {
        assertThrows(IllegalArgumentException.class, () -> Triangulator.triangulate(null));
    }
}