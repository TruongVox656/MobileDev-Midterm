package com.example.myapplication.ui.canvas;

import android.graphics.Matrix;
import com.example.myapplication.util.Constants;

/**
 * Xử lý ma trận chuyển đổi tọa độ Screen Coordinates <-> World Canvas Coordinates
 * Giới hạn tỷ lệ Pan và Pinch-to-Zoom
 */
public class TransformMatrixHandler {
    private final Matrix transformMatrix = new Matrix();
    private final Matrix invertedMatrix = new Matrix();
    private final float[] matrixValues = new float[9];

    private float currentScale = 1.0f;

    public Matrix getTransformMatrix() {
        return transformMatrix;
    }

    public Matrix getInvertedMatrix() {
        transformMatrix.invert(invertedMatrix);
        return invertedMatrix;
    }

    public float getScaleFactor() {
        return currentScale;
    }

    /**
     * Thiết lập vị trí và tỷ lệ khởi tạo ban đầu để căn giữa sơ đồ
     */
    public void setInitialTransform(float scale, float transX, float transY) {
        currentScale = scale;
        transformMatrix.reset();
        transformMatrix.postScale(scale, scale);
        transformMatrix.postTranslate(transX, transY);
    }

    /**
     * Thực hiện thu phóng quanh điểm tâm hai ngón tay (focusX, focusY)
     */
    public void scale(float scaleFactor, float focusX, float focusY) {
        float newScale = currentScale * scaleFactor;
        newScale = Math.max(Constants.MIN_ZOOM_SCALE, Math.min(newScale, Constants.MAX_ZOOM_SCALE));
        float effectiveFactor = newScale / currentScale;

        currentScale = newScale;
        transformMatrix.postScale(effectiveFactor, effectiveFactor, focusX, focusY);
    }

    /**
     * Thực hiện tịnh tiến di chuyển sơ đồ (Pan)
     */
    public void pan(float dx, float dy) {
        transformMatrix.postTranslate(dx, dy);
    }

    /**
     * Giới hạn phạm vi tịnh tiến để sơ đồ không bị kéo hoàn toàn ra khỏi màn hình (Viewport Clamping)
     * Mở rộng biên Y ở màn hình ngang giúp người dùng cuộn xem được hết các hàng ghế dưới cùng và Legend
     */
    public void clampTranslation(float viewWidth, float viewHeight, float contentWidth, float contentHeight) {
        if (viewWidth <= 0 || viewHeight <= 0) return;

        transformMatrix.getValues(matrixValues);
        float transX = matrixValues[Matrix.MTRANS_X];
        float transY = matrixValues[Matrix.MTRANS_Y];

        float scaledWidth = contentWidth * currentScale;
        float scaledHeight = contentHeight * currentScale;

        boolean isLandscape = (viewWidth > viewHeight);
        float marginX = 80f;
        float marginY = isLandscape ? 220f : 100f; // Mở rộng lề cuộn Y ở chế độ ngang

        float minTransX, maxTransX;
        if (scaledWidth > viewWidth) {
            minTransX = viewWidth - scaledWidth - marginX;
            maxTransX = marginX;
        } else {
            float centerX = (viewWidth - scaledWidth) / 2f;
            minTransX = centerX - marginX;
            maxTransX = centerX + marginX;
        }

        float minTransY, maxTransY;
        if (scaledHeight > viewHeight) {
            minTransY = viewHeight - scaledHeight - marginY;
            maxTransY = marginY;
        } else {
            float centerY = (viewHeight - scaledHeight) / 2f;
            minTransY = centerY - marginY;
            maxTransY = centerY + marginY;
        }

        float clampedX = Math.max(minTransX, Math.min(transX, maxTransX));
        float clampedY = Math.max(minTransY, Math.min(transY, maxTransY));

        if (transX != clampedX || transY != clampedY) {
            matrixValues[Matrix.MTRANS_X] = clampedX;
            matrixValues[Matrix.MTRANS_Y] = clampedY;
            transformMatrix.setValues(matrixValues);
        }
    }

    /**
     * Đặt lại sơ đồ về vị trí và tỷ lệ mặc định (1.0x)
     */
    public void resetView() {
        transformMatrix.reset();
        currentScale = 1.0f;
    }
}
