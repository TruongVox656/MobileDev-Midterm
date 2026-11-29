package com.example.myapplication.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Custom View chịu trách nhiệm vẽ sơ đồ phòng chiếu rạp phim trên Canvas
 * Xử lý Pan (kéo), Pinch-to-Zoom (phóng to/thu nhỏ) và Hit-testing (chạm chọn ghế)
 */
public class CinemaCanvasView extends View {

    public CinemaCanvasView(Context context) {
        super(context);
        init();
    }

    public CinemaCanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CinemaCanvasView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Tối ưu hóa khởi tạo Paint, Path, Matrix ở đây (tránh khởi tạo trong onDraw)
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        // Logic vẽ màn hình, lối đi, ghế ngồi và trạng thái tương tác trên Canvas
    }
}
