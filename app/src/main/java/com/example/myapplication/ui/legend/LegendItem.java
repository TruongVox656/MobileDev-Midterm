package com.example.myapplication.ui.legend;

/**
 * Model cho bảng chú thích (Legend) màu sắc và ký hiệu ghế
 */
public class LegendItem {
    private String label;
    private int colorHex;

    public LegendItem(String label, int colorHex) {
        this.label = label;
        this.colorHex = colorHex;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getColorHex() {
        return colorHex;
    }

    public void setColorHex(int colorHex) {
        this.colorHex = colorHex;
    }
}
