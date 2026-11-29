package com.example.myapplication.ui.bottomsheet;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/**
 * Expandable Bottom Sheet hiển thị thông tin tóm tắt và chi tiết các ghế đang được chọn
 * Hỗ trợ định vị ghế trên Canvas và đồng bộ 2 chiều
 */
public class SeatBottomSheetDialogFragment extends BottomSheetDialogFragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Layout cho Bottom Sheet sẽ được cài đặt trong res/layout/dialog_seat_bottom_sheet.xml
        return null;
    }
}
