package com.example.myapplication.data.model;

import android.graphics.RectF;

/**
 * Model biểu diễn vị trí Màn hình chiếu phim trên sơ đồ Canvas
 */
public class ScreenArea {
    private String name;
    private RectF bounds;

    public ScreenArea(String name, RectF bounds) {
        this.name = name;
        this.bounds = bounds;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public RectF getBounds() {
        return bounds;
    }

    public void setBounds(RectF bounds) {
        this.bounds = bounds;
    }
}
