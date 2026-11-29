package com.example.myapplication;

import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.myapplication.data.model.CinemaHall;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.repository.CinemaRepository;
import com.example.myapplication.data.repository.MockCinemaRepositoryImpl;
import com.example.myapplication.ui.canvas.CinemaCanvasView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private CinemaCanvasView cinemaCanvasView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        cinemaCanvasView = findViewById(R.id.cinemaCanvasView);
        MaterialButton btnResetView = findViewById(R.id.btnResetView);

        CinemaRepository cinemaRepository = new MockCinemaRepositoryImpl();
        CinemaHall cinemaHall = cinemaRepository.getCinemaHallData();
        cinemaCanvasView.setCinemaHall(cinemaHall);

        cinemaCanvasView.setOnSeatClickListener(seat -> {
            if (seat.getStatus() == SeatStatus.AVAILABLE) {
                seat.setStatus(SeatStatus.SELECTED);
                Toast.makeText(this, "Đã chọn ghế: " + seat.getId(), Toast.LENGTH_SHORT).show();
            } else if (seat.getStatus() == SeatStatus.SELECTED) {
                seat.setStatus(SeatStatus.AVAILABLE);
                Toast.makeText(this, "Đã bỏ chọn ghế: " + seat.getId(), Toast.LENGTH_SHORT).show();
            }
            cinemaCanvasView.invalidate();
        });

        btnResetView.setOnClickListener(v -> cinemaCanvasView.resetView());
    }
}
