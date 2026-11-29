package com.example.myapplication.data.model;

/**
 * Định nghĩa trạng thái đặt vé của ghế (03 trạng thái trực quan)
 */
public enum SeatStatus {
    AVAILABLE,    // Ghế trống (có thể đặt)
    SELECTED,     // Ghế đang chọn bởi người dùng
    UNAVAILABLE   // Ghế đã đặt / Không khả dụng (không thể chọn)
}
