package com.example.myapplication.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.data.model.CinemaHall;
import com.example.myapplication.data.model.Seat;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.model.SeatType;
import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel quản lý trạng thái dữ liệu rạp phim, giữ trạng thái khi xoay màn hình (orientation change)
 */
public class CinemaViewModel extends ViewModel {

    private final MutableLiveData<CinemaHall> cinemaHallLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Seat>> selectedSeatsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<SeatType> filterTypeLiveData = new MutableLiveData<>(null);
    private final MutableLiveData<SeatStatus> filterStatusLiveData = new MutableLiveData<>(null);

    public LiveData<CinemaHall> getCinemaHallLiveData() {
        return cinemaHallLiveData;
    }

    public LiveData<List<Seat>> getSelectedSeatsLiveData() {
        return selectedSeatsLiveData;
    }

    public LiveData<SeatType> getFilterTypeLiveData() {
        return filterTypeLiveData;
    }

    public LiveData<SeatStatus> getFilterStatusLiveData() {
        return filterStatusLiveData;
    }

    public void toggleSeatSelection(Seat seat) {
        // Cập nhật trạng thái chọn / bỏ chọn ghế và đồng bộ hai chiều
    }

    public void applyFilter(SeatType type, SeatStatus status) {
        filterTypeLiveData.setValue(type);
        filterStatusLiveData.setValue(status);
    }

    public void clearFilter() {
        filterTypeLiveData.setValue(null);
        filterStatusLiveData.setValue(null);
    }
}
