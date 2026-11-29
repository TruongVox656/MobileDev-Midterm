package com.example.myapplication.ui.bottomsheet;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.myapplication.R;
import com.example.myapplication.data.model.Seat;
import com.example.myapplication.data.model.SeatType;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter danh sách ghế đã chọn hiển thị trên Expandable Bottom Sheet
 */
public class SelectedSeatAdapter extends RecyclerView.Adapter<SelectedSeatAdapter.SeatViewHolder> {

    public interface OnRemoveSeatClickListener {
        void onRemoveSeatClick(Seat seat);
    }

    private final List<Seat> selectedSeats = new ArrayList<>();
    private final OnRemoveSeatClickListener removeClickListener;

    public SelectedSeatAdapter(OnRemoveSeatClickListener listener) {
        this.removeClickListener = listener;
    }

    public void updateSelectedSeats(List<Seat> newSeats) {
        selectedSeats.clear();
        if (newSeats != null) {
            selectedSeats.addAll(newSeats);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_selected_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        Seat seat = selectedSeats.get(position);
        holder.bind(seat, removeClickListener);
    }

    @Override
    public int getItemCount() {
        return selectedSeats.size();
    }

    static class SeatViewHolder extends RecyclerView.ViewHolder {

        private final View viewSeatIndicator;
        private final TextView tvSeatName;
        private final TextView tvSeatType;
        private final ImageButton btnRemoveSeat;

        public SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            viewSeatIndicator = itemView.findViewById(R.id.viewSeatIndicator);
            tvSeatName = itemView.findViewById(R.id.tvSeatName);
            tvSeatType = itemView.findViewById(R.id.tvSeatType);
            btnRemoveSeat = itemView.findViewById(R.id.btnRemoveSeat);
        }

        public void bind(Seat seat, OnRemoveSeatClickListener listener) {
            if (seat == null) return;

            tvSeatName.setText("Ghế " + seat.getId());

            String typeStr = "Loại: Ghế Thường";
            int indicatorColor = Color.parseColor("#0284C7");

            if (seat.getType() == SeatType.VIP) {
                typeStr = "Loại: Ghế VIP";
                indicatorColor = Color.parseColor("#DC2626");
            } else if (seat.getType() == SeatType.SWEETBOX) {
                typeStr = "Loại: Ghế Đôi Sweetbox";
                indicatorColor = Color.parseColor("#EC4899");
            }

            tvSeatType.setText(typeStr);

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(indicatorColor);
            viewSeatIndicator.setBackground(drawable);

            btnRemoveSeat.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onRemoveSeatClick(seat);
                }
            });
        }
    }
}
