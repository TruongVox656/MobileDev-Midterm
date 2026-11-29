package com.example.myapplication.data.model;

import android.graphics.RectF;

/**
 * Model biểu diễn lối đi trong phòng chiếu
 */
public class AisleArea {
    private String label;
    private RectF bounds;

    public AisleArea(String label, RectF bounds) {
        this.label = label;
        this.bounds = bounds;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public RectF getBounds() {
        return bounds;
    }

    public void setBounds(RectF bounds) {
        this.bounds = bounds;
    }
}
