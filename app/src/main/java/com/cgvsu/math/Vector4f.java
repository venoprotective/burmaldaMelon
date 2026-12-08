package com.cgvsu.math;

public class Vector4f {
    public float x;
    public float y;
    public float z;
    public float w;
    private static final float EPSILON = 1e-9f;


    public Vector4f(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Vector4f add(Vector4f vector) {
        requireVector(vector);
        return new Vector4f(x + vector.x, y + vector.y, z + vector.z, w + vector.w);
    }

    public void addInPlace(Vector4f vector) {
        requireVector(vector);
        x += vector.x;
        y += vector.y;
        z += vector.z;
        w += vector.w;
    }

    public Vector4f sub(Vector4f vector) {
        requireVector(vector);
        return new Vector4f(x - vector.x, y - vector.y, z - vector.z, w - vector.w);
    }

    public void subInPlace(Vector4f vector) {
        requireVector(vector);
        x -= vector.x;
        y -= vector.y;
        z -= vector.z;
        w -= vector.w;
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public float lengthSquared() {
        return x * x + y * y + z * z + w * w;
    }

    public float distance(Vector4f vector) {
        return sub(vector).length();
    }

    public Vector4f multiply(float scalar) {
        return new Vector4f(scalar * x, scalar * y, scalar * z, scalar * w);
    }

    public void multiplyInPlace(float scalar) {
        x *= scalar;
        y *= scalar;
        z *= scalar;
        w *= scalar;
    }

    public Vector4f divide(float scalar) {
        if (scalar == 0.0f) {
            throw new IllegalArgumentException("Cannot divide vector by zero");
        }

        return multiply(1.0f / scalar);
    }

    public void divideInPlace(float scalar) {
        if (scalar == 0.0f) {
            throw new IllegalArgumentException("Cannot divide vector by zero");
        }
        multiplyInPlace(1.0f / scalar);
    }

    public Vector4f normalized() {
        float len = length();
        if (len < EPSILON) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }

        return divide(len);
    }

    public void normalizeInPlace() {
        float vectorLength = length();
        if (vectorLength < EPSILON) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }
        divideInPlace(vectorLength);
    }

    public float dot(Vector4f vector) {
        requireVector(vector);
        return x * vector.x + y * vector.y + z * vector.z + w * vector.w;
    }

    public Vector4f cross(Vector4f vector) {
        requireVector(vector);
        return new Vector4f(
                y * vector.z - z * vector.y,
                z * vector.x - x * vector.z,
                x * vector.y - y * vector.x,
                0.0f);
    }

    public void crossInPlace(Vector4f vector) {
        Vector4f result = cross(vector);
        x = result.x;
        y = result.y;
        z = result.z;
        w = result.w;
    }

    private static void requireVector(Vector4f vector) {
        if (vector == null) {
            throw new IllegalArgumentException("Vector must not be null");
        }
    }

    @Override
    public String toString() {
        return String.format("Vector4f {x=%.3f, y=%.3f, z=%.3f, w=%.3f}", x, y, z, w);
    }
}
