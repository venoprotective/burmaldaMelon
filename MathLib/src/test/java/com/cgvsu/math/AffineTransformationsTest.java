package com.cgvsu.math;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AffineTransformationsTest {
    private static final float DELTA = 1e-5f;

    @Test
    void translationMovesColumnVector() {
        Vector4f result = AffineTransformations.translation(5, -2, 3)
                .multiply(new Vector4f(1, 1, 1, 1));

        assertEquals(6, result.x, DELTA);
        assertEquals(-1, result.y, DELTA);
        assertEquals(4, result.z, DELTA);
        assertEquals(1, result.w, DELTA);
    }

    @Test
    void scalingDoesNotMovePosition() {
        Vector4f result = AffineTransformations.scaling(2, 3, 4)
                .multiply(new Vector4f(1, -2, 0.5f, 1));

        assertEquals(2, result.x, DELTA);
        assertEquals(-6, result.y, DELTA);
        assertEquals(2, result.z, DELTA);
        assertEquals(1, result.w, DELTA);
    }

    @Test
    void rotationAroundAxesFollowsRightHandRule() {
        Vector4f aroundX = AffineTransformations.rotationX((float) (Math.PI / 2))
                .multiply(new Vector4f(0, 1, 0, 1));
        Vector4f aroundY = AffineTransformations.rotationY((float) (Math.PI / 2))
                .multiply(new Vector4f(0, 0, 1, 1));
        Vector4f aroundZ = AffineTransformations.rotationZ((float) (Math.PI / 2))
                .multiply(new Vector4f(1, 0, 0, 1));

        assertEquals(1, aroundX.z, DELTA);
        assertEquals(1, aroundY.x, DELTA);
        assertEquals(1, aroundZ.y, DELTA);
    }

    @Test
    void modelMatrixAppliesScaleThenRotationThenTranslation() {
        Matrix4x4 matrix = AffineTransformations.modelMatrix(
                new Vector3f(10, 0, 0),
                new Vector3f(0, 0, (float) (Math.PI / 2)),
                new Vector3f(2, 1, 1));

        Vector4f result = matrix.multiply(new Vector4f(1, 0, 0, 1));

        assertEquals(10, result.x, DELTA);
        assertEquals(2, result.y, DELTA);
        assertEquals(0, result.z, DELTA);
        assertEquals(1, result.w, DELTA);
    }

    @Test
    void modelMatrixRejectsMissingParameters() {
        assertThrows(IllegalArgumentException.class, () -> AffineTransformations.modelMatrix(
                null, new Vector3f(0, 0, 0), new Vector3f(1, 1, 1)));
    }
}
