package com.cgvsu.math;

public class Vector3f {
    private static final float EPSILON = 1e-9f;

    public Vector3f(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vector3f add(Vector3f vector) {
        requireVector(vector);
        return new Vector3f(x + vector.x, y + vector.y, z + vector.z);
    }

    public void addInPlace(Vector3f vector) {
        requireVector(vector);
        x += vector.x;
        y += vector.y;
        z += vector.z;
    }

    public Vector3f sub(Vector3f vector) {
        requireVector(vector);
        return new Vector3f(x - vector.x, y - vector.y, z - vector.z);
    }

    public void subInPlace(Vector3f vector) {
        requireVector(vector);
        x -= vector.x;
        y -= vector.y;
        z -= vector.z;
    }

    public float lengthSquared() {
        return x * x + y * y + z * z;
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public float distance(Vector3f vector) {
        return sub(vector).length();
    }

    public Vector3f multiply(float scalar) {
        return new Vector3f(x * scalar, y * scalar, z * scalar);
    }

    public void multiplyInPlace(float scalar) {
        x *= scalar;
        y *= scalar;
        z *= scalar;
    }

    public Vector3f divide(float scalar) {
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

    public Vector3f normalized() {
        float length = length();
        if (length < EPSILON) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }
        return divide(length);
    }

    public void normalizeInPlace() {
        float length = length();
        if (length < EPSILON) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }
        divideInPlace(length);
    }

    public float dot(Vector3f vector) {
        requireVector(vector);
        return x * vector.x + y * vector.y + z * vector.z;
    }

    public Vector3f cross(Vector3f vector) {
        requireVector(vector);
        return new Vector3f(
                y * vector.z - z * vector.y,
                z * vector.x - x * vector.z,
                x * vector.y - y * vector.x);
    }

    public void crossInPlace(Vector3f vector) {
        Vector3f result = cross(vector);
        x = result.x;
        y = result.y;
        z = result.z;
    }

    private static void requireVector(Vector3f vector) {
        if (vector == null) {
            throw new IllegalArgumentException("Vector must not be null");
        }
    }

    public float x;
    public float y;
    public float z;

    @Override
    public String toString() {
        return String.format("Vector3f {x=%.3f, y=%.3f, z=%.3f}", x, y, z);
    }
}
