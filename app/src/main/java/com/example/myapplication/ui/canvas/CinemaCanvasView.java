package com.example.myapplication.ui.canvas;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.myapplication.data.model.AisleArea;
import com.example.myapplication.data.model.CinemaHall;
import com.example.myapplication.data.model.ScreenArea;
import com.example.myapplication.data.model.Seat;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.model.SeatType;
import com.example.myapplication.util.Constants;
import java.util.List;

/**
 * Custom View vẽ sơ đồ phòng chiếu rạp phim trên Canvas duy nhất
 * - Màn hình chiếu: TextSize 36f
 * - Chữ mã ghế: TextSize 24f
 * - Bảng chú thích: TextSize 21f
 */
public class CinemaCanvasView extends View {

    private static final String TAG = "CinemaAppCanvas";

    public interface OnSeatClickListener {
        void onSeatClick(Seat seat);
    }

    private final TransformMatrixHandler transformHandler = new TransformMatrixHandler();
    private CinemaHall cinemaHall;
    private OnSeatClickListener seatClickListener;

    private SeatType filterType = null;
    private SeatStatus filterStatus = null;

    // Gesture Detectors
    private ScaleGestureDetector scaleGestureDetector;
    private GestureDetector gestureDetector;

    // Bộ Paint tái sử dụng (Zero Memory Allocation trong onDraw)
    private Paint paintScreenBg;
    private Paint paintScreenText;
    private Path screenArcPath;

    private Paint paintAisleBg;
    private Paint paintAisleText;

    private Paint paintSeatFillWhite;
    private Paint paintSeatStandardBorder;
    private Paint paintSeatVipBorder;
    private Paint paintSeatSweetboxBorder;

    private Paint paintSeatSelectedBg;

    private Paint paintSeatUnavailableBg;

    private Paint paintSeatBorder;
    private Paint paintSeatText;

    private Paint paintLegendText;
    private final RectF tempLegendRect = new RectF();

    public CinemaCanvasView(Context context) {
        super(context);
        init(context);
    }

    public CinemaCanvasView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CinemaCanvasView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        // 1. Màn hình chiếu: Màu XÁM (#64748B)
        paintScreenBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintScreenBg.setColor(Color.parseColor("#64748B"));
        paintScreenBg.setStyle(Paint.Style.STROKE);
        paintScreenBg.setStrokeWidth(10f);

        paintScreenText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintScreenText.setColor(Color.parseColor("#475569"));
        paintScreenText.setTextSize(36f);
        paintScreenText.setTextAlign(Paint.Align.CENTER);
        paintScreenText.setFakeBoldText(true);

        screenArcPath = new Path();

        paintAisleBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintAisleBg.setColor(Color.parseColor("#E2E8F0"));
        paintAisleBg.setStyle(Paint.Style.FILL);

        paintAisleText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintAisleText.setColor(Color.parseColor("#64748B"));
        paintAisleText.setTextSize(20f);
        paintAisleText.setTextAlign(Paint.Align.CENTER);

        // 2. Bên trong ghế trống: Màu TRẮNG (#FFFFFF)
        paintSeatFillWhite = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatFillWhite.setColor(Color.WHITE);
        paintSeatFillWhite.setStyle(Paint.Style.FILL);

        // 3. Viền ghế thường: Màu XANH NƯỚC (#0284C7)
        paintSeatStandardBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatStandardBorder.setColor(Color.parseColor("#0284C7"));
        paintSeatStandardBorder.setStyle(Paint.Style.STROKE);
        paintSeatStandardBorder.setStrokeWidth(3.5f);

        // 4. Viền ghế VIP: Màu CAM (#F97316)
        paintSeatVipBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatVipBorder.setColor(Color.parseColor("#F97316"));
        paintSeatVipBorder.setStyle(Paint.Style.STROKE);
        paintSeatVipBorder.setStrokeWidth(3.5f);

        // 5. Viền ghế đôi Sweetbox: Màu HỒNG (#FF85A2)
        paintSeatSweetboxBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatSweetboxBorder.setColor(Color.parseColor("#FF85A2"));
        paintSeatSweetboxBorder.setStyle(Paint.Style.STROKE);
        paintSeatSweetboxBorder.setStrokeWidth(3.5f);

        // 6. Ghế đang chọn: FULL XANH LÁ Emerald sáng (#10B981) - KHÔNG VẼ VIỀN
        paintSeatSelectedBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatSelectedBg.setColor(Color.parseColor("#10B981"));
        paintSeatSelectedBg.setStyle(Paint.Style.FILL);

        // 7. Ghế đã đặt / khóa (Unavailable): Màu XÁM SẪM (#475569) - KHÔNG CÓ MÀU VIỀN
        paintSeatUnavailableBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatUnavailableBg.setColor(Color.parseColor("#475569"));
        paintSeatUnavailableBg.setStyle(Paint.Style.FILL);

        // Viền dùng chung
        paintSeatBorder = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatBorder.setColor(Color.parseColor("#64748B"));
        paintSeatBorder.setStyle(Paint.Style.STROKE);
        paintSeatBorder.setStrokeWidth(2f);

        // Text mã ghế: TextSize 24f
        paintSeatText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintSeatText.setColor(Color.parseColor("#0F172A"));
        paintSeatText.setTextSize(24f); // Tăng 50%
        paintSeatText.setTextAlign(Paint.Align.CENTER);
        paintSeatText.setFakeBoldText(true);

        // Paint cho Bảng chú thích Legend: TextSize 21f
        paintLegendText = new Paint(Paint.ANTI_ALIAS_FLAG);
        paintLegendText.setColor(Color.parseColor("#1E293B"));
        paintLegendText.setTextSize(21f); // Tăng 50%
        paintLegendText.setTextAlign(Paint.Align.LEFT);
        paintLegendText.setFakeBoldText(true);

        // Khởi tạo các GestureDetector cho cử chỉ Pan & Zoom
        scaleGestureDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(@NonNull ScaleGestureDetector detector) {
                float scaleFactor = detector.getScaleFactor();
                float focusX = detector.getFocusX();
                float focusY = detector.getFocusY();

                transformHandler.scale(scaleFactor, focusX, focusY);
                transformHandler.clampTranslation(getWidth(), getHeight(), 800f, 1050f);
                invalidate();
                return true;
            }
        });

        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onScroll(@Nullable MotionEvent e1, @NonNull MotionEvent e2, float distanceX, float distanceY) {
                transformHandler.pan(-distanceX, -distanceY);
                transformHandler.clampTranslation(getWidth(), getHeight(), 800f, 1050f);
                invalidate();
                return true;
            }

            @Override
            public boolean onSingleTapUp(@NonNull MotionEvent e) {
                performClick();
                handleHitTest(e.getX(), e.getY());
                return true;
            }
        });
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        autoCenterContent();
    }

    public void setCinemaHall(CinemaHall cinemaHall) {
        boolean isFirstLoad = (this.cinemaHall == null);
        this.cinemaHall = cinemaHall;
        if (isFirstLoad) {
            autoCenterContent();
        }
        invalidate();
    }

    private void autoCenterContent() {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        float contentWidth = 780f;
        float contentHeight = 1120f;

        boolean isLandscape = (w > h);
        float fitScale;

        if (isLandscape) {
            // Khi xoay màn hình ngang: Ưu tiên zoom to (1.45x) để đọc rõ nét từng mã ghế (A1, E5, M1-M2)
            float scaleX = (w - 60f) / contentWidth;
            fitScale = Math.max(1.45f, scaleX * 1.25f);
            fitScale = Math.min(fitScale, Constants.MAX_ZOOM_SCALE);
        } else {
            // Chế độ dọc: Căn vừa vặn toàn cảnh
            float scaleX = (w - 60f) / contentWidth;
            float scaleY = (h - 80f) / contentHeight;
            fitScale = Math.min(scaleX, scaleY);
            fitScale = Math.max(0.8f, Math.min(fitScale, 1.8f));
            fitScale = fitScale * 1.08f;
        }

        float offsetX = (w - contentWidth * fitScale) / 2f;
        float offsetY = Math.max(15f, (h - contentHeight * fitScale) / 2f);

        transformHandler.setInitialTransform(fitScale, offsetX, offsetY);
    }

    public void setOnSeatClickListener(OnSeatClickListener listener) {
        this.seatClickListener = listener;
    }

    public void applyFilter(SeatType type, SeatStatus status) {
        this.filterType = type;
        this.filterStatus = status;
        invalidate();
    }

    public void resetView() {
        autoCenterContent();
        invalidate();
    }

    private void handleHitTest(float screenX, float screenY) {
        if (cinemaHall == null || seatClickListener == null) return;

        List<Seat> seats = cinemaHall.getSeats();
        Seat targetSeat = HitTestHelper.findSeatAtPoint(screenX, screenY, transformHandler.getInvertedMatrix(), seats);

        // Chỉ cho phép tương tác nếu ghế không bị UNAVAILABLE (Đã đặt / Khóa)
        if (targetSeat != null && targetSeat.getStatus() != SeatStatus.UNAVAILABLE) {
            seatClickListener.onSeatClick(targetSeat);
            invalidate();
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        boolean scaleHandled = scaleGestureDetector.onTouchEvent(event);
        boolean gestureHandled = gestureDetector.onTouchEvent(event);
        return scaleHandled || gestureHandled || super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        Log.d(TAG, "onDraw called. cinemaHall=" + (cinemaHall != null ? cinemaHall.getSeats().size() : "null"));

        // Vẽ nền sáng chuẩn
        canvas.drawColor(Color.parseColor("#F5F7FA"));

        if (cinemaHall == null) return;

        canvas.save();
        // Áp dụng ma trận biến đổi tọa độ (Pan & Zoom)
        canvas.concat(transformHandler.getTransformMatrix());

        // 1. Vẽ Màn hình chiếu
        drawScreenArea(canvas, cinemaHall.getScreenArea());

        // 2. Vẽ Lối đi
        drawAisleAreas(canvas, cinemaHall.getAisles());

        // 3. Vẽ danh sách Ghế ngồi
        drawSeats(canvas, cinemaHall.getSeats());

        // 4. Vẽ Bảng chú thích (Legend) ở phía dưới
        drawLegend(canvas);

        canvas.restore();
    }

    private void drawScreenArea(Canvas canvas, ScreenArea screenArea) {
        if (screenArea == null) return;
        RectF bounds = screenArea.getBounds();
        if (bounds == null) return;

        // Vẽ đường cong Màn hình chiếu
        screenArcPath.reset();
        screenArcPath.moveTo(bounds.left, bounds.bottom);
        screenArcPath.quadTo(bounds.centerX(), bounds.top, bounds.right, bounds.bottom);
        canvas.drawPath(screenArcPath, paintScreenBg);

        // Nhãn màn hình (Chữ to 36f)
        canvas.drawText(screenArea.getName(), bounds.centerX(), bounds.bottom + 36f, paintScreenText);
    }

    private void drawAisleAreas(Canvas canvas, List<AisleArea> aisles) {
        if (aisles == null) return;

        for (AisleArea aisle : aisles) {
            RectF bounds = aisle.getBounds();
            if (bounds != null) {
                canvas.drawRoundRect(bounds, 8f, 8f, paintAisleBg);
                if (aisle.getLabel() != null) {
                    canvas.drawText(aisle.getLabel(), bounds.centerX(), bounds.centerY() + 5f, paintAisleText);
                }
            }
        }
    }

    private void drawSeats(Canvas canvas, List<Seat> seats) {
        if (seats == null) return;

        for (Seat seat : seats) {
            RectF bounds = seat.getBounds();
            if (bounds == null) continue;

            SeatStatus status = seat.getStatus();
            SeatType type = seat.getType();

            // Kiểm tra bộ lọc: nếu chọn lọc theo loại hoặc trạng thái, bất kỳ ghế nào (bao gồm Đã đặt hay Đang chọn) không thuộc nhóm bị lọc đều sẽ bị làm mờ (alpha = 60)
            boolean matchesFilter = (filterType == null || type == filterType)
                    && (filterStatus == null || status == filterStatus);

            // Đặt độ trong suốt (Alpha) dựa trên bộ lọc
            int alpha = matchesFilter ? 255 : 60;

            if (status == SeatStatus.SELECTED) {
                // Ghế đang chọn: FULL XANH LÁ Emerald sáng (KHÔNG VẼ VIỀN)
                paintSeatSelectedBg.setAlpha(alpha);
                canvas.drawRoundRect(bounds, 10f, 10f, paintSeatSelectedBg);

                paintSeatText.setColor(Color.WHITE);
                paintSeatText.setAlpha(alpha);
            } else if (status == SeatStatus.UNAVAILABLE) {
                // Ghế đã đặt / không khả dụng: Tô màu XÁM SẪM đơn thuần (KHÔNG VẼ VIỀN)
                paintSeatUnavailableBg.setAlpha(alpha);
                canvas.drawRoundRect(bounds, 10f, 10f, paintSeatUnavailableBg);

                paintSeatText.setColor(Color.WHITE);
                paintSeatText.setAlpha(alpha);
            } else {
                // Ghế trống (AVAILABLE): Bên trong màu TRẮNG, viền màu phân biệt theo loại ghế
                paintSeatFillWhite.setAlpha(alpha);
                canvas.drawRoundRect(bounds, 10f, 10f, paintSeatFillWhite);

                Paint borderPaint;
                if (type == SeatType.VIP) {
                    borderPaint = paintSeatVipBorder; // Viền CAM (#F97316)
                } else if (type == SeatType.SWEETBOX) {
                    borderPaint = paintSeatSweetboxBorder; // Viền HỒNG (#FF85A2)
                } else {
                    borderPaint = paintSeatStandardBorder; // Viền XANH NƯỚC (#0284C7)
                }

                borderPaint.setAlpha(alpha);
                canvas.drawRoundRect(bounds, 10f, 10f, borderPaint);

                paintSeatText.setColor(Color.parseColor("#0F172A"));
                paintSeatText.setAlpha(alpha);
            }

            // Vẽ nhãn mã ghế
            float textY = bounds.centerY() - ((paintSeatText.descent() + paintSeatText.ascent()) / 2f);
            canvas.drawText(seat.getId(), bounds.centerX(), textY, paintSeatText);
        }
    }

    /**
     * Vẽ Bảng chú thích (Legend) ở phía dưới (Đã xóa dấu hai chấm ":", luôn giữ độ sáng 100%)
     */
    private void drawLegend(Canvas canvas) {
        float legendY = 1055f;
        float boxSize = 25f;
        float textOffsetY = legendY + 20f;

        // Đảm bảo tất cả các Paint trong Bảng chú thích luôn giữ độ sáng 100% (alpha = 255)
        paintSeatFillWhite.setAlpha(255);
        paintSeatStandardBorder.setAlpha(255);
        paintSeatVipBorder.setAlpha(255);
        paintSeatSweetboxBorder.setAlpha(255);
        paintSeatUnavailableBg.setAlpha(255);
        paintSeatSelectedBg.setAlpha(255);
        paintLegendText.setAlpha(255);

        // 1. Thường (Bên trong Trắng, Viền Xanh Nước - Căn lề 60f)
        tempLegendRect.set(60f, legendY, 60f + boxSize, legendY + boxSize);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatFillWhite);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatStandardBorder);
        canvas.drawText("Thường", 92f, textOffsetY, paintLegendText);

        // 2. VIP (Bên trong Trắng, Viền Cam)
        tempLegendRect.set(200f, legendY, 200f + boxSize, legendY + boxSize);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatFillWhite);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatVipBorder);
        canvas.drawText("VIP", 232f, textOffsetY, paintLegendText);

        // 3. Đôi (Bên trong Trắng, Viền Hồng)
        tempLegendRect.set(300f, legendY, 300f + boxSize, legendY + boxSize);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatFillWhite);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatSweetboxBorder);
        canvas.drawText("Đôi", 332f, textOffsetY, paintLegendText);

        // 4. Đã đặt (Màu Xám Sẫm, KHÔNG viền - Luôn sáng 100%)
        tempLegendRect.set(405f, legendY, 405f + boxSize, legendY + boxSize);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatUnavailableBg);
        canvas.drawText("Đã đặt", 437f, textOffsetY, paintLegendText);

        // 5. Đang chọn (Full Xanh Lá, KHÔNG viền - Luôn sáng 100%)
        tempLegendRect.set(545f, legendY, 545f + boxSize, legendY + boxSize);
        canvas.drawRoundRect(tempLegendRect, 5f, 5f, paintSeatSelectedBg);
        canvas.drawText("Đang chọn", 577f, textOffsetY, paintLegendText);
    }
}
