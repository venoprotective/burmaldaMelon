package com.cgvsu.math;

public class Matrix3x3 {
    private static final int SIZE = 3;
    public float[][] data;

    public Matrix3x3() {
        data = new float[SIZE][SIZE];
    }

    public Matrix3x3(float[][] inputData) {
        validateInput(inputData);
        data = new float[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(inputData[row], 0, data[row], 0, SIZE);
        }
    }

    public static Matrix3x3 zeros() {
        return new Matrix3x3();
    }

    public static Matrix3x3 ones() {
        Matrix3x3 result = new Matrix3x3();
        for (int row = 0; row < result.data.length; row++) {
            for (int col = 0; col < result.data[0].length; col++) {
                result.data[row][col] = 1.0f;
            }
        }
        return result;
    }

    public static Matrix3x3 identity() {
        Matrix3x3 result = new Matrix3x3();
        for (int i = 0; i < result.data.length; i++) {
            result.data[i][i] = 1.0f;
        }
        return result;
    }

    public Matrix3x3 add(Matrix3x3 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[SIZE][SIZE];

        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                result[row][col] = data[row][col] + matrix.data[row][col];
            }
        }

        return new Matrix3x3(result);
    }

    public void addInPlace(Matrix3x3 matrix) {
        requireMatrix(matrix);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                data[row][col] += matrix.data[row][col];
            }
        }
    }

    public Matrix3x3 sub(Matrix3x3 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[SIZE][SIZE];
        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                result[row][col] = data[row][col] - matrix.data[row][col];
            }
        }

        return new Matrix3x3(result);
    }

    public void subInPlace(Matrix3x3 matrix) {
        requireMatrix(matrix);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                data[row][col] -= matrix.data[row][col];
            }
        }
    }

    public Matrix3x3 multiply(Matrix3x3 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                float sum = 0f;
                for (int k = 0; k < SIZE; k++) {
                    sum += data[i][k] * matrix.data[k][j];
                }
                result[i][j] = sum;
            }
        }
        return new Matrix3x3(result);
    }

    public void multiplyInPlace(Matrix3x3 matrix) {
        requireMatrix(matrix);
        float[][] result = multiply(matrix).data;
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(result[row], 0, data[row], 0, SIZE);
        }
    }

    public Vector3f multiply(Vector3f vec) {
        if (vec == null) {
            throw new IllegalArgumentException("vector must not be null");
        }

        float x = data[0][0] * vec.x + data[0][1] * vec.y + data[0][2] * vec.z;
        float y = data[1][0] * vec.x + data[1][1] * vec.y + data[1][2] * vec.z;
        float z = data[2][0] * vec.x + data[2][1] * vec.y + data[2][2] * vec.z;

        return new Vector3f(x, y, z);
    }

    public void multiplyInPlace(Vector3f vector) {
        Vector3f result = multiply(vector);
        vector.x = result.x;
        vector.y = result.y;
        vector.z = result.z;
    }

    public Matrix3x3 transpose() {
        Matrix3x3 result = new Matrix3x3();

        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[0].length; j++) {
                result.data[i][j] = data[j][i];
            }
        }
        return result;
    }

    public void transposeInPlace() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = row + 1; col < SIZE; col++) {
                float value = data[row][col];
                data[row][col] = data[col][row];
                data[col][row] = value;
            }
        }
    }

    private static void requireMatrix(Matrix3x3 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }
    }

    private static void validateInput(float[][] inputData) {
        if (inputData == null || inputData.length != SIZE) {
            throw new IllegalArgumentException("Matrix must be 3 by 3");
        }
        for (float[] row : inputData) {
            if (row == null || row.length != SIZE) {
                throw new IllegalArgumentException("Matrix must be 3 by 3");
            }
        }
    }
}
