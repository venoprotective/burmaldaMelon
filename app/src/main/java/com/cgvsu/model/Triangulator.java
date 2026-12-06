package com.cgvsu.model;

import java.util.ArrayList;

/**
 * Триангулирует модель веером
 */

public class Triangulator {
    private Triangulator() {}

    public static void triangulate(Model model) {
        if (model == null) {
            throw new IllegalArgumentException("model must not be null");
        }
        ArrayList<Polygon> result = new ArrayList<>();
        for (Polygon polygon : model.polygons) {
            validatePolygon(polygon);
            triangulatePolygon(polygon, result);
        }
        model.polygons = result;
    }

    private static void validatePolygon(Polygon polygon) {
        if (polygon == null) {
            throw new IllegalArgumentException("polygon can't be null");
        }
        ArrayList<Integer> v = polygon.getVertexIndices();
        ArrayList<Integer> vt = polygon.getTextureVertexIndices();
        ArrayList<Integer> vn = polygon.getNormalIndices();

        if (v == null || v.size() < 3) {
            throw new IllegalArgumentException("polygon can't have less than 3 vertices");
        }

        if (vt != null && !vt.isEmpty() && vt.size() != v.size()) {
            throw new IllegalArgumentException(
                    "texture indices size (" + vt.size() + ") must match vertex indices size (" + v.size() + ")");
        }
        if (vn != null && !vn.isEmpty() && vn.size() != v.size()) {
            throw new IllegalArgumentException(
                    "normal indices size (" + vn.size() + ") must match vertex indices size (" + v.size() + ")");
        }
    }

    private static void triangulatePolygon(Polygon polygon, ArrayList<Polygon> result) {
        ArrayList<Integer> v = polygon.getVertexIndices();
        ArrayList<Integer> vt = polygon.getTextureVertexIndices();
        ArrayList<Integer> vn = polygon.getNormalIndices();

        final boolean hasTexture = vt != null && !vt.isEmpty();
        final boolean hasNormal = vn != null && !vn.isEmpty();

        for (int i = 1; i < v.size() - 1; i++) {
            Polygon tri = new Polygon();

            ArrayList<Integer> triV = new ArrayList<>(3);
            triV.add(v.get(0));
            triV.add(v.get(i));
            triV.add(v.get(i + 1));
            tri.setVertexIndices(triV);

            if (hasTexture) {
                ArrayList<Integer> triVT = new ArrayList<>(3);
                triVT.add(vt.get(0));
                triVT.add(vt.get(i));
                triVT.add(vt.get(i + 1));
                tri.setTextureVertexIndices(triVT);
            }

            if (hasNormal) {
                ArrayList<Integer> triVN = new ArrayList<>(3);
                triVN.add(vn.get(0));
                triVN.add(vn.get(i));
                triVN.add(vn.get(i + 1));
                tri.setNormalIndices(triVN);
            }

            result.add(tri);
        }
    }
}