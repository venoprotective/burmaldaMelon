package com.cgvsu.render_engine;

import com.cgvsu.math.Matrix4x4;
import com.cgvsu.math.Vector2f;
import com.cgvsu.math.Vector3f;
import com.cgvsu.math.Vector4f;

public class GraphicConveyor {

    public static Matrix4x4 rotateScaleTranslate() {
        return Matrix4x4.identity();
    }

    public static Matrix4x4 lookAt(Vector3f eye, Vector3f target) {
        return lookAt(eye, target, new Vector3f(0F, 1.0F, 0F));
    }

    public static Matrix4x4 lookAt(Vector3f eye, Vector3f target, Vector3f up) {
        Vector3f forward = target.sub(eye).normalized();
        Vector3f right = forward.cross(up).normalized();
        Vector3f correctedUp = right.cross(forward);

        return new Matrix4x4(new float[][]{
                {right.x, right.y, right.z, -right.dot(eye)},
                {correctedUp.x, correctedUp.y, correctedUp.z, -correctedUp.dot(eye)},
                {-forward.x, -forward.y, -forward.z, forward.dot(eye)},
                {0, 0, 0, 1}
        });
    }

    public static Matrix4x4 perspective(
            final float fov,
            final float aspectRatio,
            final float nearPlane,
            final float farPlane) {
        float focalLength = (float) (1.0F / Math.tan(fov * 0.5F));
        return new Matrix4x4(new float[][]{
                {focalLength / aspectRatio, 0, 0, 0},
                {0, focalLength, 0, 0},
                {0, 0, -(farPlane + nearPlane) / (farPlane - nearPlane),
                        -2 * nearPlane * farPlane / (farPlane - nearPlane)},
                {0, 0, -1, 0}
        });
    }

    public static Vector3f multiplyMatrix4ByVector3(final Matrix4x4 matrix, final Vector3f vertex) {
        Vector4f result = new Vector4f(vertex.x, vertex.y, vertex.z, 1);
        matrix.multiplyInPlace(result);
        return new Vector3f(result.x / result.w, result.y / result.w, result.z / result.w);
    }

    public static Vector2f vertexToPoint(final Vector3f vertex, final int width, final int height) {
        return new Vector2f(vertex.x * width + width / 2.0F,
                -vertex.y * height + height / 2.0F);
    }
}
