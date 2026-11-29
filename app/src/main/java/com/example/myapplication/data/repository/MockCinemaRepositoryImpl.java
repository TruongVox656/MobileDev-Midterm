package com.example.myapplication.data.repository;

import android.graphics.RectF;
import com.example.myapplication.data.model.AisleArea;
import com.example.myapplication.data.model.CinemaHall;
import com.example.myapplication.data.model.ScreenArea;
import com.example.myapplication.data.model.Seat;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.model.SeatType;

import java.util.ArrayList;
import java.util.List;

/**
 * Triển khai Mock Data khởi tạo sơ đồ rạp phim lưới 13 hàng x 10 cột:
 * - Hàng A - E (5 hàng): Ghế thường (Standard)
 * - Hàng F - L (7 hàng): Ghế VIP (VIP)
 * - Hàng M (Hàng 13 - cuối cùng): Ghế đôi Sweetbox (Sweetbox)
 */
public class MockCinemaRepositoryImpl implements CinemaRepository {

    @Override
    public CinemaHall getCinemaHallData() {
        String hallName = "Phòng chiếu 01 - Cinema IMAX";

        // 1. Màn hình chiếu
        ScreenArea screenArea = new ScreenArea("MÀN HÌNH CHIẾU", new RectF(100f, 40f, 750f, 85f));

        // 2. Lối đi giữa (Aisle) nằm giữa cột 5 và cột 6
        List<AisleArea> aisles = new ArrayList<>();
        aisles.add(new AisleArea("Lối đi chính", new RectF(395f, 130f, 435f, 950f)));

        // 3. Khởi tạo danh sách ghế (Grid 13 hàng x 10 cột)
        List<Seat> seats = new ArrayList<>();
        String[] rowLabels = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M"};

        float startX = 60f;
        float startY = 140f;
        float seatWidth = 50f;
        float seatHeight = 50f;
        float gapX = 12f;
        float gapY = 16f;
        float centerAisleWidth = 40f;

        for (int r = 0; r < rowLabels.length; r++) {
            String row = rowLabels[r];
            float top = startY + r * (seatHeight + gapY);
            float bottom = top + seatHeight;

            // Phân loại ghế theo hàng
            SeatType seatType;
            if (r < 5) {
                // Hàng A, B, C, D, E (5 hàng đầu): Ghế thường
                seatType = SeatType.STANDARD;
            } else if (r < 12) {
                // Hàng F, G, H, I, J, K, L (7 hàng giữa): Ghế VIP
                seatType = SeatType.VIP;
            } else {
                // Hàng M (Hàng 13 - cuối cùng): Ghế đôi Sweetbox
                seatType = SeatType.SWEETBOX;
            }

            if (seatType == SeatType.SWEETBOX) {
                // Hàng M (Hàng 13 cuối cùng): 5 ghế đôi ghép các cặp cột (M1-M2, M3-M4, M5-M6, M7-M8, M9-M10)
                int col = 1;
                while (col <= 10) {
                    float left = calculateSeatX(col, startX, seatWidth, gapX, centerAisleWidth);
                    float right = calculateSeatX(col + 1, startX, seatWidth, gapX, centerAisleWidth) + seatWidth;
                    RectF bounds = new RectF(left, top, right, bottom);
                    String seatId = row + col + "-" + row + (col + 1);
                    SeatStatus status = getMockStatus(row, col);
                    seats.add(new Seat(seatId, row, col, seatType, status, bounds));
                    col += 2; // Mỗi ghế đôi chiếm 2 vị trí cột
                }
            } else {
                // Hàng A - L: 10 ghế đơn mỗi hàng
                for (int c = 1; c <= 10; c++) {
                    float left = calculateSeatX(c, startX, seatWidth, gapX, centerAisleWidth);
                    float right = left + seatWidth;
                    RectF bounds = new RectF(left, top, right, bottom);
                    String seatId = row + c;
                    SeatStatus status = getMockStatus(row, c);
                    seats.add(new Seat(seatId, row, c, seatType, status, bounds));
                }
            }
        }

        return new CinemaHall(hallName, screenArea, aisles, seats);
    }

    /**
     * Tính toán tọa độ X của ghế có xét đến lối đi trung tâm giữa cột 5 và cột 6
     */
    private float calculateSeatX(int colIndex, float startX, float seatWidth, float gapX, float centerAisleWidth) {
        float x = startX + (colIndex - 1) * (seatWidth + gapX);
        if (colIndex > 5) {
            x += centerAisleWidth; // Cộng thêm độ rộng lối đi ở giữa
        }
        return x;
    }

    /**
     * Giả lập một số vị trí ghế Đã đặt / Không khả dụng (UNAVAILABLE)
     */
    private SeatStatus getMockStatus(String row, int col) {
        // Một số vị trí tiêu biểu bị đặt trước ở khu VIP (hàng H, I, J cột 4, 5, 6, 7)
        if ((row.equals("H") || row.equals("I") || row.equals("J")) && (col >= 4 && col <= 7)) {
            return SeatStatus.UNAVAILABLE;
        }
        if (row.equals("C") && (col == 3 || col == 4)) {
            return SeatStatus.UNAVAILABLE;
        }
        if (row.equals("M") && (col == 5 || col == 6)) {
            return SeatStatus.UNAVAILABLE;
        }
        return SeatStatus.AVAILABLE;
    }
}
