package com.example.myapplication.ui.filter;

import com.example.myapplication.data.model.Seat;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.model.SeatType;

/**
 * Lớp điều kiện lọc ghế theo Loại ghế (SeatType) hoặc Trạng thái ghế (SeatStatus)
 */
public class SeatFilter {
    private SeatType targetType;
    private SeatStatus targetStatus;

    public SeatFilter(SeatType targetType, SeatStatus targetStatus) {
        this.targetType = targetType;
        this.targetStatus = targetStatus;
    }

    public boolean matches(Seat seat) {
        if (seat == null) return false;
        boolean matchesType = (targetType == null || seat.getType() == targetType);
        boolean matchesStatus = (targetStatus == null || seat.getStatus() == targetStatus);
        return matchesType && matchesStatus;
    }

    public SeatType getTargetType() {
        return targetType;
    }

    public void setTargetType(SeatType targetType) {
        this.targetType = targetType;
    }

    public SeatStatus getTargetStatus() {
        return targetStatus;
    }

    public void setTargetStatus(SeatStatus targetStatus) {
        this.targetStatus = targetStatus;
    }
}
