package com.cgvsu.math;

public class Vector2f {
    private static final float EPSILON = 1e-9f;

    public Vector2f(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public float x;
    public float y;

    public Vector2f add(Vector2f vector) {
        requireVector(vector);
        return new Vector2f(x + vector.x, y + vector.y);
    }

    public Vector2f sub(Vector2f vector) {
        requireVector(vector);
        return new Vector2f(x - vector.x, y - vector.y);
    }

    public void addInPlace(Vector2f vector) {
        requireVector(vector);
        x += vector.x;
        y += vector.y;
    }

    public void subInPlace(Vector2f vector) {
        requireVector(vector);
        x -= vector.x;
        y -= vector.y;
    }

    public float lengthSquared() {
        return x * x + y * y;
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public float distance(Vector2f vector) {
        return sub(vector).length();
    }

    public Vector2f multiply(float scalar) {
        return new Vector2f(x * scalar, y * scalar);
    }

    public void multiplyInPlace(float scalar) {
        x *= scalar;
        y *= scalar;
    }

    public Vector2f divide(float scalar) {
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

    public Vector2f normalized() {
        float length = length();
        if (length < EPSILON) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }
        return divide(length);
    }

    public void normalizeInPlace() {
        float vectorLength = length();
        if (vectorLength < EPSILON) {
            throw new ArithmeticException("Cannot normalize zero vector");
        }
        divideInPlace(vectorLength);
    }

    public float dot(Vector2f vector) {
        requireVector(vector);
        return x * vector.x + y * vector.y;
    }

    private static void requireVector(Vector2f vector) {
        if (vector == null) {
            throw new IllegalArgumentException("Vector must not be null");
        }
    }

    @Override
    public String toString() {
        return String.format("Vector2f {x=%.3f, y=%.3f}", x, y);
    }
}
