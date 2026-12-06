package com.cgvsu.model;

import com.cgvsu.math.Vector3f;
import java.util.ArrayList;

/**
 * затирает имеющиеся нормали и пересчитывает их
 * модель должна быть уже прогнана через Triangulator
 */
public class NormalsCalculator {
    public static void calculateVertexNormals(Model model) {
        if (model == null) throw new IllegalArgumentException("model can't be null");

        model.normals.clear();
        for (int i = 0; i < model.vertices.size(); i++) {
            model.normals.add(new Vector3f(0, 0, 0));
        }

        for (Polygon polygon : model.polygons) {
            ArrayList<Integer> v = polygon.getVertexIndices();

            Vector3f p0 = model.vertices.get(v.get(0));
            Vector3f p1 = model.vertices.get(v.get(1));
            Vector3f p2 = model.vertices.get(v.get(2));

            Vector3f edge1 = p1.sub(p0);
            Vector3f edge2 = p2.sub(p0);
            Vector3f faceNormal = edge1.cross(edge2);

            model.normals.get(v.get(0)).addInPlace(faceNormal);
            model.normals.get(v.get(1)).addInPlace(faceNormal);
            model.normals.get(v.get(2)).addInPlace(faceNormal);
        }

        for (Vector3f normal : model.normals) {
            if (normal.lengthSquared() > 1e-20f) {
                normal.normalizeInPlace();
            } else {
                normal.x = 0f;
                normal.y = 0f;
                normal.z = 1f;
            }
        }
    }
}