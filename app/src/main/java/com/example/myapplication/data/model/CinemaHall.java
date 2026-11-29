package com.example.myapplication.data.model;

import java.util.List;

/**
 * Quản lý tổng thể cấu trúc phòng chiếu rạp phim (Màn hình, Lối đi, Danh sách ghế)
 */
public class CinemaHall {
    private String hallName;
    private ScreenArea screenArea;
    private List<AisleArea> aisles;
    private List<Seat> seats;

    public CinemaHall(String hallName, ScreenArea screenArea, List<AisleArea> aisles, List<Seat> seats) {
        this.hallName = hallName;
        this.screenArea = screenArea;
        this.aisles = aisles;
        this.seats = seats;
    }

    public String getHallName() {
        return hallName;
    }

    public void setHallName(String hallName) {
        this.hallName = hallName;
    }

    public ScreenArea getScreenArea() {
        return screenArea;
    }

    public void setScreenArea(ScreenArea screenArea) {
        this.screenArea = screenArea;
    }

    public List<AisleArea> getAisles() {
        return aisles;
    }

    public void setAisles(List<AisleArea> aisles) {
        this.aisles = aisles;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }
}
