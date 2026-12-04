package com.cgvsu.math;

/**
 * Builds affine transformation matrices for homogeneous column vectors.
 */
public final class AffineTransformations {
    private AffineTransformations() {
    }

    public static Matrix4x4 translation(float x, float y, float z) {
        Matrix4x4 result = Matrix4x4.identity();
        result.data[0][3] = x;
        result.data[1][3] = y;
        result.data[2][3] = z;
        return result;
    }

    public static Matrix4x4 scaling(float x, float y, float z) {
        Matrix4x4 result = Matrix4x4.identity();
        result.data[0][0] = x;
        result.data[1][1] = y;
        result.data[2][2] = z;
        return result;
    }

    public static Matrix4x4 rotationX(float angleRadians) {
        float cos = (float) Math.cos(angleRadians);
        float sin = (float) Math.sin(angleRadians);
        Matrix4x4 result = Matrix4x4.identity();
        result.data[1][1] = cos;
        result.data[1][2] = -sin;
        result.data[2][1] = sin;
        result.data[2][2] = cos;
        return result;
    }

    public static Matrix4x4 rotationY(float angleRadians) {
        float cos = (float) Math.cos(angleRadians);
        float sin = (float) Math.sin(angleRadians);
        Matrix4x4 result = Matrix4x4.identity();
        result.data[0][0] = cos;
        result.data[0][2] = sin;
        result.data[2][0] = -sin;
        result.data[2][2] = cos;
        return result;
    }

    public static Matrix4x4 rotationZ(float angleRadians) {
        float cos = (float) Math.cos(angleRadians);
        float sin = (float) Math.sin(angleRadians);
        Matrix4x4 result = Matrix4x4.identity();
        result.data[0][0] = cos;
        result.data[0][1] = -sin;
        result.data[1][0] = sin;
        result.data[1][1] = cos;
        return result;
    }

    public static Matrix4x4 modelMatrix(
            Vector3f translation,
            Vector3f rotationRadians,
            Vector3f scale) {
        if (translation == null || rotationRadians == null || scale == null) {
            throw new IllegalArgumentException("Transformation parameters must not be null");
        }

        return translation(translation.x, translation.y, translation.z)
                .multiply(rotationZ(rotationRadians.z))
                .multiply(rotationY(rotationRadians.y))
                .multiply(rotationX(rotationRadians.x))
                .multiply(scaling(scale.x, scale.y, scale.z));
    }
}
