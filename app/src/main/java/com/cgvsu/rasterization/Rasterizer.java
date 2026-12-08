package com.cgvsu.rasterization;

import java.util.Arrays;

public class Rasterizer {

    private static final int TRIANGLE_COLOR = 0xFFB3B3B3;

    public static void fillTriangle(
            int[] pixels,
            float[] zBuffer,
            int width,
            int height,
            int[] verX,
            int[] verY,
            float[] verZ
    ) {
        int leftBorder  = Arrays.stream(verX).min().getAsInt();
        int rightBorder = Arrays.stream(verX).max().getAsInt();
        int upperBorder = Arrays.stream(verY).min().getAsInt();
        int lowerBorder = Arrays.stream(verY).max().getAsInt();

        leftBorder  = Math.max(0, leftBorder);
        upperBorder = Math.max(0, upperBorder);
        rightBorder = Math.min(width - 1, rightBorder);
        lowerBorder = Math.min(height - 1, lowerBorder);

        int middleLine = getMiddle(verY);
        middleLine = Math.max(upperBorder, Math.min(lowerBorder, middleLine));

        drawHalfOfTriangle(pixels, zBuffer, width, height, upperBorder, middleLine,
                leftBorder, rightBorder, verX, verY, verZ);
        drawHalfOfTriangle(pixels, zBuffer, width, height, middleLine + 1, lowerBorder,
                leftBorder, rightBorder, verX, verY, verZ);
    }

    private static void drawHalfOfTriangle(
            int[] pixels, float[] zBuffer, int width, int height,
            int y1, int y2, int leftBorder, int rightBorder,
            int[] verX, int[] verY, float[] verZ
    ) {
        if (y1 > y2) return;

        for (int y = y1; y <= y2; y++) {
            int[] bordersX = getBorders(verX, verY, y);
            int leftX  = Math.max(0, bordersX[0]);
            int rightX = Math.min(width - 1, bordersX[1]);

            for (int x = leftX; x <= rightX; x++) {
                float[] bary = barycentric(x, y, verX, verY);
                if (bary == null) continue;

                float b0 = bary[0];
                float b1 = bary[1];
                float b2 = bary[2];

                float z = b0 * verZ[0] + b1 * verZ[1] + b2 * verZ[2];
                int idx = y * width + x;

                if (z < zBuffer[idx]) {
                    zBuffer[idx] = z;
                    pixels[idx] = TRIANGLE_COLOR;
                }
            }
        }
    }

    private static float[] barycentric(int px, int py, int[] verX, int[] verY) {
        float x0 = verX[0], y0 = verY[0];
        float x1 = verX[1], y1 = verY[1];
        float x2 = verX[2], y2 = verY[2];

        float det = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2);
        if (Math.abs(det) < 1e-9f) return null;

        float w0 = ((y1 - y2) * (px - x2) + (x2 - x1) * (py - y2)) / det;
        float w1 = ((y2 - y0) * (px - x2) + (x0 - x2) * (py - y2)) / det;
        float w2 = 1f - w0 - w1;

        return new float[]{w0, w1, w2};
    }

    private static int[] getBorders(int[] verX, int[] verY, int y) {
        int leftX = Integer.MAX_VALUE;
        int rightX = Integer.MIN_VALUE;
        boolean found = false;

        for (int i = 0; i < 3; i++) {
            int j = (i + 1) % 3;
            int x1 = verX[i], y1 = verY[i];
            int x2 = verX[j], y2 = verY[j];

            if (y1 == y2) {
                if (y == y1) {
                    leftX  = Math.min(leftX,  Math.min(x1, x2));
                    rightX = Math.max(rightX, Math.max(x1, x2));
                    found = true;
                }
                continue;
            }

            if (y < Math.min(y1, y2) || y > Math.max(y1, y2)) {
                continue;
            }

            double t = (double) (y - y1) / (y2 - y1);
            int x = (int) Math.round(x1 + (x2 - x1) * t);
            leftX  = Math.min(leftX, x);
            rightX = Math.max(rightX, x);
            found = true;
        }

        if (!found) return new int[]{1, 0}; // пустой диапазон
        return new int[]{leftX, rightX};
    }

    private static int getMiddle(int[] coordsY) {
        int min = Arrays.stream(coordsY).min().getAsInt();
        int max = Arrays.stream(coordsY).max().getAsInt();

        for (int i = 0; i < 3; i++) {
            int y = coordsY[i];
            if (y > min && y < max) {
                return y;
            }
        }
        return min;
    }

    public static void drawLineWithZ(
            int[] pixels, float[] zBuffer, int width, int height,
            int x1, int y1, float z1,
            int x2, int y2, float z2,
            int color
    ) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int steps = Math.max(dx, dy);

        if (steps == 0) {
            if (x1 >= 0 && x1 < width && y1 >= 0 && y1 < height) {
                int idx = y1 * width + x1;
                if (z1 <= zBuffer[idx] + 1e-6f) {
                    zBuffer[idx] = z1;
                    pixels[idx] = color;
                }
            }
            return;
        }

        float dz = (z2 - z1) / steps;
        float bias = Math.abs(dz) * 2f + 1e-6f;

        int err = dx - dy;
        int x = x1, y = y1;
        float z = z1;

        while (true) {
            if (x >= 0 && x < width && y >= 0 && y < height) {
                int idx = y * width + x;
                if (z <= zBuffer[idx] + bias) {
                    zBuffer[idx] = z;
                    pixels[idx] = color;
                }
            }

            if (x == x2 && y == y2) break;

            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x += sx; }
            if (e2 <  dx) { err += dx; y += sy; }

            z += dz;
        }
    }

    private static void drawLineNoZ(
            int[] pixels, int width, int height,
            int x1, int y1, int x2, int y2, int color) {

        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;

        int x = x1, y = y1;
        while (true) {
            if (x >= 0 && x < width && y >= 0 && y < height) {
                pixels[y * width + x] = color;
            }

            if (x == x2 && y == y2) break;

            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x += sx; }
            if (e2 <  dx) { err += dx; y += sy; }
        }
    }
}