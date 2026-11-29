package com.example.myapplication;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import com.example.myapplication.data.model.Seat;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.model.SeatType;
import com.example.myapplication.ui.bottomsheet.SeatBottomSheetDialogFragment;
import com.example.myapplication.ui.canvas.CinemaCanvasView;
import com.example.myapplication.ui.viewmodel.CinemaViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CinemaAppMain";

    private CinemaCanvasView cinemaCanvasView;
    private CinemaViewModel cinemaViewModel;

    private TextView tvMainSelectedCount;
    private TextView tvMainSelectedSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "=== MAINACTIVITY ONCREATE RUNNING ===");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cinemaCanvasView = findViewById(R.id.cinemaCanvasView);
        FloatingActionButton btnResetView = findViewById(R.id.btnResetView);
        tvMainSelectedCount = findViewById(R.id.tvMainSelectedCount);
        tvMainSelectedSummary = findViewById(R.id.tvMainSelectedSummary);
        MaterialButton btnOpenBottomSheet = findViewById(R.id.btnOpenBottomSheet);

        ChipGroup chipGroupFilter = findViewById(R.id.chipGroupFilter);

        // 1. Khởi tạo CinemaViewModel
        cinemaViewModel = new ViewModelProvider(this).get(CinemaViewModel.class);

        // 2. Lắng nghe dữ liệu phòng chiếu từ ViewModel
        cinemaViewModel.getCinemaHallLiveData().observe(this, hall -> {
            if (hall != null) {
                cinemaCanvasView.setCinemaHall(hall);
            }
        });

        // 3. Lắng nghe sự kiện lọc
        cinemaViewModel.getFilterTypeLiveData().observe(this, seatType -> {
            SeatStatus status = cinemaViewModel.getFilterStatusLiveData().getValue();
            cinemaCanvasView.applyFilter(seatType, status);
        });

        cinemaViewModel.getFilterStatusLiveData().observe(this, seatStatus -> {
            SeatType type = cinemaViewModel.getFilterTypeLiveData().getValue();
            cinemaCanvasView.applyFilter(type, seatStatus);
        });

        // 4. Lắng nghe danh sách ghế đang chọn (Đồng bộ 2 chiều)
        cinemaViewModel.getSelectedSeatsLiveData().observe(this, this::updateSelectedSummaryBar);

        // 5. Thiết lập sự kiện chạm chọn ghế trên Canvas
        cinemaCanvasView.setOnSeatClickListener(seat -> {
            if (seat.getStatus() == SeatStatus.AVAILABLE) {
                cinemaViewModel.toggleSeatSelection(seat);
                Toast.makeText(this, "Đã chọn ghế: " + seat.getId(), Toast.LENGTH_SHORT).show();
            } else if (seat.getStatus() == SeatStatus.SELECTED) {
                cinemaViewModel.toggleSeatSelection(seat);
                Toast.makeText(this, "Đã bỏ chọn ghế: " + seat.getId(), Toast.LENGTH_SHORT).show();
            }
        });

        // 6. Xử lý ChipGroup Bộ Lọc
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty() || checkedIds.contains(R.id.chipAll)) {
                cinemaViewModel.clearFilter();
            } else if (checkedIds.contains(R.id.chipStandard)) {
                cinemaViewModel.applyFilter(SeatType.STANDARD, null);
            } else if (checkedIds.contains(R.id.chipVip)) {
                cinemaViewModel.applyFilter(SeatType.VIP, null);
            } else if (checkedIds.contains(R.id.chipSweetbox)) {
                cinemaViewModel.applyFilter(SeatType.SWEETBOX, null);
            } else if (checkedIds.contains(R.id.chipUnavailable)) {
                cinemaViewModel.applyFilter(null, SeatStatus.UNAVAILABLE);
            }
        });

        // 7. Nút Reset View
        btnResetView.setOnClickListener(v -> cinemaCanvasView.resetView());

        // 8. Mở Expandable Bottom Sheet
        btnOpenBottomSheet.setOnClickListener(v -> openBottomSheet());
        findViewById(R.id.layoutBottomBar).setOnClickListener(v -> openBottomSheet());
    }

    private void openBottomSheet() {
        SeatBottomSheetDialogFragment bottomSheet = new SeatBottomSheetDialogFragment();
        bottomSheet.show(getSupportFragmentManager(), "SeatBottomSheetDialogFragment");
    }

    private void updateSelectedSummaryBar(List<Seat> selectedSeats) {
        if (selectedSeats == null) {
            selectedSeats = new ArrayList<>();
        }

        int count = selectedSeats.size();
        tvMainSelectedCount.setText("Đã chọn " + count + " ghế");

        if (count == 0) {
            tvMainSelectedSummary.setText("Chạm vào ghế trên sơ đồ để chọn");
        } else {
            List<String> seatIds = new ArrayList<>();
            for (Seat seat : selectedSeats) {
                seatIds.add(seat.getId());
            }
            tvMainSelectedSummary.setText("Mã ghế: " + TextUtils.join(", ", seatIds));
        }

        // Cập nhật lại vẽ Canvas
        if (cinemaCanvasView != null) {
            cinemaCanvasView.invalidate();
        }
    }
}
