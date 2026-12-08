package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4x4;
import com.cgvsu.math.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphicConveyorTest {
    private static final float DELTA = 1e-5f;

    @Test
    void lookAtMovesTargetInFrontOfCamera() {
        Matrix4x4 view = GraphicConveyor.lookAt(
                new Vector3f(0, 0, 10), new Vector3f(0, 0, 0));

        Vector3f targetInViewSpace = GraphicConveyor.multiplyMatrix4ByVector3(
                view, new Vector3f(0, 0, 0));

        assertEquals(0f, targetInViewSpace.x, DELTA);
        assertEquals(0f, targetInViewSpace.y, DELTA);
        assertEquals(-10f, targetInViewSpace.z, DELTA);
    }

    @Test
    void perspectiveKeepsPointInFrontOfCamera() {
        Matrix4x4 projection = GraphicConveyor.perspective(1f, 1f, 0.1f, 100f);

        Vector3f projected = GraphicConveyor.multiplyMatrix4ByVector3(
                projection, new Vector3f(0, 0, -10));

        assertEquals(0f, projected.x, DELTA);
        assertEquals(0f, projected.y, DELTA);
        assertTrue(projected.z > -1f && projected.z < 1f);
    }
}
