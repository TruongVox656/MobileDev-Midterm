package com.example.myapplication.data.model;

import android.graphics.RectF;

/**
 * Model biểu diễn một ghế ngồi trong phòng chiếu
 */
public class Seat {
    private String id;
    private String rowLabel;
    private int columnIndex;
    private double price;
    private SeatType type;
    private SeatStatus status;
    private RectF bounds;

    public Seat(String id, String rowLabel, int columnIndex, double price, SeatType type, SeatStatus status, RectF bounds) {
        this.id = id;
        this.rowLabel = rowLabel;
        this.columnIndex = columnIndex;
        this.price = price;
        this.type = type;
        this.status = status;
        this.bounds = bounds;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRowLabel() {
        return rowLabel;
    }

    public void setRowLabel(String rowLabel) {
        this.rowLabel = rowLabel;
    }

    public int getColumnIndex() {
        return columnIndex;
    }

    public void setColumnIndex(int columnIndex) {
        this.columnIndex = columnIndex;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public SeatType getType() {
        return type;
    }

    public void setType(SeatType type) {
        this.type = type;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public RectF getBounds() {
        return bounds;
    }

    public void setBounds(RectF bounds) {
        this.bounds = bounds;
    }
}
