package com.cgvsu.math;

public class Matrix4x4 {
    private static final int SIZE = 4;
    public float[][] data;

    public Matrix4x4() {
        data = new float[SIZE][SIZE];
    }

    public Matrix4x4(float[][] inputData) {
        validateInput(inputData);
        data = new float[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(inputData[row], 0, data[row], 0, SIZE);
        }
    }

    public static Matrix4x4 zeros() {
        return new Matrix4x4();
    }

    public static Matrix4x4 ones() {
        Matrix4x4 result = new Matrix4x4();
        for (int row = 0; row < result.data.length; row++) {
            for (int col = 0; col < result.data[0].length; col++) {
                result.data[row][col] = 1.0f;
            }
        }
        return result;
    }

    public static Matrix4x4 identity() {
        Matrix4x4 result = new Matrix4x4();
        for (int i = 0; i < result.data.length; i++) {
            result.data[i][i] = 1.0f;
        }
        return result;
    }

    public Matrix4x4 add(Matrix4x4 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[SIZE][SIZE];

        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                result[row][col] = data[row][col] + matrix.data[row][col];
            }
        }

        return new Matrix4x4(result);
    }

    public void addInPlace(Matrix4x4 matrix) {
        requireMatrix(matrix);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                data[row][col] += matrix.data[row][col];
            }
        }
    }

    public Matrix4x4 sub(Matrix4x4 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }

        float[][] result = new float[SIZE][SIZE];
        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[0].length; col++) {
                result[row][col] = data[row][col] - matrix.data[row][col];
            }
        }

        return new Matrix4x4(result);
    }

    public void subInPlace(Matrix4x4 matrix) {
        requireMatrix(matrix);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                data[row][col] -= matrix.data[row][col];
            }
        }
    }

    public Matrix4x4 multiply(Matrix4x4 matrix) {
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
        return new Matrix4x4(result);
    }

    public void multiplyInPlace(Matrix4x4 matrix) {
        requireMatrix(matrix);
        float[][] result = multiply(matrix).data;
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(result[row], 0, data[row], 0, SIZE);
        }
    }

    public Vector4f multiply(Vector4f vec) {
        if (vec == null) {
            throw new IllegalArgumentException("vector must not be null");
        }

        float x = data[0][0] * vec.x + data[0][1] * vec.y + data[0][2] * vec.z + data[0][3] * vec.w;
        float y = data[1][0] * vec.x + data[1][1] * vec.y + data[1][2] * vec.z + data[1][3] * vec.w;
        float z = data[2][0] * vec.x + data[2][1] * vec.y + data[2][2] * vec.z + data[2][3] * vec.w;
        float w = data[3][0] * vec.x + data[3][1] * vec.y + data[3][2] * vec.z + data[3][3] * vec.w;

        return new Vector4f(x, y, z, w);
    }

    public void multiplyInPlace(Vector4f vector) {
        Vector4f result = multiply(vector);
        vector.x = result.x;
        vector.y = result.y;
        vector.z = result.z;
        vector.w = result.w;
    }

    public Matrix4x4 transpose() {
        Matrix4x4 result = new Matrix4x4();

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

    private static void requireMatrix(Matrix4x4 matrix) {
        if (matrix == null) {
            throw new IllegalArgumentException("matrix must not be null");
        }
    }

    private static void validateInput(float[][] inputData) {
        if (inputData == null || inputData.length != SIZE) {
            throw new IllegalArgumentException("Matrix must be 4 by 4");
        }
        for (float[] row : inputData) {
            if (row == null || row.length != SIZE) {
                throw new IllegalArgumentException("Matrix must be 4 by 4");
            }
        }
    }
}
