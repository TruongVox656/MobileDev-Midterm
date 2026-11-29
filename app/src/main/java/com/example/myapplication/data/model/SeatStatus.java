package com.example.myapplication.data.model;

/**
 * Định nghĩa trạng thái đặt vé của ghế
 */
public enum SeatStatus {
    AVAILABLE,  // Ghế trống (có thể đặt)
    BOOKED,     // Ghế đã được đặt
    SELECTED,   // Ghế đang được chọn bởi người dùng
    LOCKED      // Ghế bị khóa / không khả dụng
}
