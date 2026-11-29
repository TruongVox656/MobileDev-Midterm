package com.example.myapplication.ui.bottomsheet;

import android.app.Dialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.data.model.Seat;
import com.example.myapplication.ui.viewmodel.CinemaViewModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

/**
 * Expandable Bottom Sheet hiển thị thông tin tóm tắt và danh sách chi tiết ghế đang chọn
 * Đồng bộ hai chiều với Canvas qua CinemaViewModel
 */
public class SeatBottomSheetDialogFragment extends BottomSheetDialogFragment {

    private CinemaViewModel cinemaViewModel;
    private SelectedSeatAdapter seatAdapter;

    private TextView tvSelectedCount;
    private TextView tvSelectedSeatsSummary;
    private MaterialButton btnClearAllSeats;

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_seat_bottom_sheet, container, false);

        tvSelectedCount = view.findViewById(R.id.tvSelectedCount);
        tvSelectedSeatsSummary = view.findViewById(R.id.tvSelectedSeatsSummary);
        btnClearAllSeats = view.findViewById(R.id.btnClearAllSeats);
        RecyclerView rvSelectedSeats = view.findViewById(R.id.rvSelectedSeats);

        rvSelectedSeats.setLayoutManager(new LinearLayoutManager(getContext()));
        seatAdapter = new SelectedSeatAdapter(seat -> {
            if (cinemaViewModel != null) {
                cinemaViewModel.removeSelectedSeat(seat);
            }
        });
        rvSelectedSeats.setAdapter(seatAdapter);

        if (getActivity() != null) {
            cinemaViewModel = new ViewModelProvider(getActivity()).get(CinemaViewModel.class);
            cinemaViewModel.getSelectedSeatsLiveData().observe(getViewLifecycleOwner(), this::updateUI);
        }

        btnClearAllSeats.setOnClickListener(v -> {
            if (cinemaViewModel != null) {
                cinemaViewModel.clearSelectedSeats();
            }
        });

        return view;
    }

    private void updateUI(List<Seat> selectedSeats) {
        if (selectedSeats == null) {
            selectedSeats = new ArrayList<>();
        }

        int count = selectedSeats.size();
        tvSelectedCount.setText("Đã chọn " + count + " ghế");

        if (count == 0) {
            tvSelectedSeatsSummary.setText("Chưa chọn ghế nào");
            btnClearAllSeats.setVisibility(View.GONE);
        } else {
            List<String> seatIds = new ArrayList<>();
            for (Seat seat : selectedSeats) {
                seatIds.add(seat.getId());
            }
            tvSelectedSeatsSummary.setText("Mã ghế: " + TextUtils.join(", ", seatIds));
            btnClearAllSeats.setVisibility(View.VISIBLE);
        }

        if (seatAdapter != null) {
            seatAdapter.updateSelectedSeats(selectedSeats);
        }
    }
}
