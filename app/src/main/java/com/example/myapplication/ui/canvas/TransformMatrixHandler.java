package com.example.myapplication.ui.canvas;

import android.graphics.Matrix;

/**
 * Xử lý ma trận chuyển đổi tọa độ Screen Coordinates <-> World Canvas Coordinates
 * Giới hạn tỷ lệ Pan và Pinch-to-Zoom
 */
public class TransformMatrixHandler {
    private final Matrix transformMatrix = new Matrix();
    private final Matrix invertedMatrix = new Matrix();

    public Matrix getTransformMatrix() {
        return transformMatrix;
    }

    public Matrix getInvertedMatrix() {
        transformMatrix.invert(invertedMatrix);
        return invertedMatrix;
    }

    public void resetView() {
        transformMatrix.reset();
    }
}
