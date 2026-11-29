package com.example.myapplication.ui.canvas;

import android.graphics.Matrix;
import android.graphics.RectF;
import com.example.myapplication.data.model.Seat;
import java.util.List;

/**
 * Xử lý Hit-testing xác định ghế được chọn từ tọa độ chạm ngón tay trên màn hình
 */
public class HitTestHelper {

    /**
     * Chuyển đổi tọa độ màn hình (screen touch point) sang tọa độ sơ đồ canvas (world position)
     * và kiểm tra xem vị trí chạm có nằm trong bounds của ghế nào không
     */
    public static Seat findSeatAtPoint(float screenX, float screenY, Matrix invertedMatrix, List<Seat> seats) {
        float[] points = new float[]{screenX, screenY};
        invertedMatrix.mapPoints(points);
        float worldX = points[0];
        float worldY = points[1];

        if (seats != null) {
            for (Seat seat : seats) {
                RectF bounds = seat.getBounds();
                if (bounds != null && bounds.contains(worldX, worldY)) {
                    return seat;
                }
            }
        }
        return null;
    }
}
