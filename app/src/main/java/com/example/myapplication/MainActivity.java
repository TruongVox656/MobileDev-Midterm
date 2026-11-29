package com.example.myapplication;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.model.SeatType;
import com.example.myapplication.ui.canvas.CinemaCanvasView;
import com.example.myapplication.ui.viewmodel.CinemaViewModel;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "CinemaAppMain";
    private CinemaCanvasView cinemaCanvasView;
    private CinemaViewModel cinemaViewModel;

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
        MaterialButton btnResetView = findViewById(R.id.btnResetView);

        // Khởi tạo CinemaViewModel (Tự động quản lý và bảo toàn State khi xoay màn hình)
        cinemaViewModel = new ViewModelProvider(this).get(CinemaViewModel.class);

        // Lắng nghe dữ liệu phòng chiếu từ ViewModel
        cinemaViewModel.getCinemaHallLiveData().observe(this, hall -> {
            if (hall != null) {
                cinemaCanvasView.setCinemaHall(hall);
            }
        });

        // Lắng nghe sự kiện lọc từ ViewModel
        cinemaViewModel.getFilterTypeLiveData().observe(this, seatType -> {
            SeatStatus status = cinemaViewModel.getFilterStatusLiveData().getValue();
            cinemaCanvasView.applyFilter(seatType, status);
        });

        cinemaViewModel.getFilterStatusLiveData().observe(this, seatStatus -> {
            SeatType type = cinemaViewModel.getFilterTypeLiveData().getValue();
            cinemaCanvasView.applyFilter(type, seatStatus);
        });

        // Lắng nghe danh sách ghế đang chọn từ ViewModel
        cinemaViewModel.getSelectedSeatsLiveData().observe(this, selectedSeats -> {
            Log.d(TAG, "Selected seats updated. Total: " + (selectedSeats != null ? selectedSeats.size() : 0));
        });

        // Tương tác chọn ghế trên Canvas
        cinemaCanvasView.setOnSeatClickListener(seat -> {
            if (seat.getStatus() == SeatStatus.AVAILABLE) {
                cinemaViewModel.toggleSeatSelection(seat);
                Toast.makeText(this, "Đã chọn ghế: " + seat.getId(), Toast.LENGTH_SHORT).show();
            } else if (seat.getStatus() == SeatStatus.SELECTED) {
                cinemaViewModel.toggleSeatSelection(seat);
                Toast.makeText(this, "Đã bỏ chọn ghế: " + seat.getId(), Toast.LENGTH_SHORT).show();
            }
        });

        btnResetView.setOnClickListener(v -> cinemaCanvasView.resetView());
    }
}
