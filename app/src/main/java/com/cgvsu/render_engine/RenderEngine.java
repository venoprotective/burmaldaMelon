package com.cgvsu.render_engine;

import java.util.ArrayList;
import java.util.Arrays;

import com.cgvsu.math.Vector3f;
import com.cgvsu.rasterization.Rasterizer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javax.vecmath.*;
import com.cgvsu.model.Model;
import com.cgvsu.model.Polygon;

import static com.cgvsu.rasterization.Rasterizer.drawLineNoZ;
import static com.cgvsu.render_engine.GraphicConveyor.*;

public class RenderEngine {

    private static int cachedWidth = -1;
    private static int cachedHeight = -1;
    private static int[] pixels;
    private static float[] zBuffer;
    private static WritableImage image;

    private static final int LINE_COLOR = 0xFF000000;

    public static void render(
            final GraphicsContext graphicsContext,
            final Camera camera,
            final Model mesh,
            final int width,
            final int height)
    {
        if (width <= 0 || height <= 0) return;

        if (width != cachedWidth || height != cachedHeight) {
            cachedWidth = width;
            cachedHeight = height;
            pixels = new int[width * height];
            zBuffer = new float[width * height];
            image = new WritableImage(width, height);
        }

        Arrays.fill(pixels, 0xEEEEEE);
        Arrays.fill(zBuffer, Float.MAX_VALUE);

        Matrix4f modelMatrix = rotateScaleTranslate();
        Matrix4f viewMatrix = camera.getViewMatrix();
        Matrix4f projectionMatrix = camera.getProjectionMatrix();

        Matrix4f mvp = new Matrix4f(modelMatrix);
        mvp.mul(viewMatrix);
        mvp.mul(projectionMatrix);

        final int nPolygons = mesh.polygons.size();

        renderMesh(nPolygons, mesh, mvp, height, width);
        //renderPolygons(nPolygons, mesh, mvp, height, width);
        //renderMeshWithZBuffer(nPolygons, mesh, mvp, height, width);

        image.getPixelWriter().setPixels(
                0, 0, width, height,
                PixelFormat.getIntArgbInstance(),
                pixels, 0, width);

        graphicsContext.drawImage(image, 0, 0);
    }

    public static void renderPolygons(int nPolygons, Model mesh, Matrix4f mvp, int height, int width){
        for (int polygonInd = 0; polygonInd < nPolygons; ++polygonInd) {
            Polygon polygon = mesh.polygons.get(polygonInd);
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            if (vIndices.size() != 3) continue;

            int[] verX = new int[3];
            int[] verY = new int[3];
            float[] verZ = new float[3];
            boolean skip = false;

            for (int i = 0; i < 3; i++) {
                Vector3f v = mesh.vertices.get(vIndices.get(i));
                Vector4f clip = new Vector4f(
                        v.x * mvp.m00 + v.y * mvp.m10 + v.z * mvp.m20 + mvp.m30,
                        v.x * mvp.m01 + v.y * mvp.m11 + v.z * mvp.m21 + mvp.m31,
                        v.x * mvp.m02 + v.y * mvp.m12 + v.z * mvp.m22 + mvp.m32,
                        v.x * mvp.m03 + v.y * mvp.m13 + v.z * mvp.m23 + mvp.m33);

                if (clip.w <= 0.0001f) { skip = true; break; }

                float ndcX = clip.x / clip.w;
                float ndcY = clip.y / clip.w;
                float ndcZ = clip.z / clip.w;

                verX[i] = Math.round((ndcX * 0.5f + 0.5f) * width);
                verY[i] = Math.round((-ndcY * 0.5f + 0.5f) * height);
                verZ[i] = ndcZ;
            }

            if (skip) continue;

            Rasterizer.fillTriangle(pixels, zBuffer, width, height, verX, verY, verZ);
        }
    }

    public static void renderMeshWithZBuffer(int nPolygons, Model mesh, Matrix4f mvp, int height, int width){
        for (int polygonInd = 0; polygonInd < nPolygons; ++polygonInd) {
            Polygon polygon = mesh.polygons.get(polygonInd);
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            if (vIndices.size() != 3) continue;

            int[] verX = new int[3];
            int[] verY = new int[3];
            float[] verZ = new float[3];
            boolean skip = false;

            for (int i = 0; i < 3; i++) {
                Vector3f v = mesh.vertices.get(vIndices.get(i));
                Vector4f clip = new Vector4f(
                        v.x * mvp.m00 + v.y * mvp.m10 + v.z * mvp.m20 + mvp.m30,
                        v.x * mvp.m01 + v.y * mvp.m11 + v.z * mvp.m21 + mvp.m31,
                        v.x * mvp.m02 + v.y * mvp.m12 + v.z * mvp.m22 + mvp.m32,
                        v.x * mvp.m03 + v.y * mvp.m13 + v.z * mvp.m23 + mvp.m33);

                if (clip.w <= 0.0001f) { skip = true; break; }

                float ndcX = clip.x / clip.w;
                float ndcY = clip.y / clip.w;
                float ndcZ = clip.z / clip.w;

                verX[i] = Math.round((ndcX * 0.5f + 0.5f) * width);
                verY[i] = Math.round((-ndcY * 0.5f + 0.5f) * height);
                verZ[i] = ndcZ;
            }

            if (skip) continue;

            Rasterizer.drawLineWithZ(pixels, zBuffer, width, height,
                    verX[0], verY[0], verZ[0],
                    verX[1], verY[1], verZ[1], LINE_COLOR);

            Rasterizer.drawLineWithZ(pixels, zBuffer, width, height,
                    verX[1], verY[1], verZ[1],
                    verX[2], verY[2], verZ[2], LINE_COLOR);

            Rasterizer.drawLineWithZ(pixels, zBuffer, width, height,
                    verX[2], verY[2], verZ[2],
                    verX[0], verY[0], verZ[0], LINE_COLOR);
        }
    }

    public static void renderMesh(int nPolygons, Model mesh, Matrix4f mvp, int height, int width) {
        for (int polygonInd = 0; polygonInd < nPolygons; ++polygonInd) {
            Polygon polygon = mesh.polygons.get(polygonInd);
            ArrayList<Integer> vIndices = polygon.getVertexIndices();
            if (vIndices.size() != 3) continue;

            int[] verX = new int[3];
            int[] verY = new int[3];
            boolean skip = false;

            for (int i = 0; i < 3; i++) {
                Vector3f v = mesh.vertices.get(vIndices.get(i));
                Vector4f clip = new Vector4f(
                        v.x * mvp.m00 + v.y * mvp.m10 + v.z * mvp.m20 + mvp.m30,
                        v.x * mvp.m01 + v.y * mvp.m11 + v.z * mvp.m21 + mvp.m31,
                        v.x * mvp.m02 + v.y * mvp.m12 + v.z * mvp.m22 + mvp.m32,
                        v.x * mvp.m03 + v.y * mvp.m13 + v.z * mvp.m23 + mvp.m33);

                if (clip.w <= 0.0001f) { skip = true; break; }

                float ndcX = clip.x / clip.w;
                float ndcY = clip.y / clip.w;

                verX[i] = Math.round((ndcX * 0.5f + 0.5f) * width);
                verY[i] = Math.round((-ndcY * 0.5f + 0.5f) * height);
            }

            if (skip) continue;

            drawLineNoZ(pixels, width, height, verX[0], verY[0], verX[1], verY[1], LINE_COLOR);
            drawLineNoZ(pixels, width, height, verX[1], verY[1], verX[2], verY[2], LINE_COLOR);
            drawLineNoZ(pixels, width, height, verX[2], verY[2], verX[0], verY[0], LINE_COLOR);
        }
    }
}