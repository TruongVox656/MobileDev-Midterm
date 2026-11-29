package com.example.myapplication.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.myapplication.data.model.CinemaHall;
import com.example.myapplication.data.model.Seat;
import com.example.myapplication.data.model.SeatStatus;
import com.example.myapplication.data.model.SeatType;
import com.example.myapplication.data.repository.CinemaRepository;
import com.example.myapplication.data.repository.MockCinemaRepositoryImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * ViewModel quản lý trạng thái dữ liệu rạp phim và danh sách ghế đang chọn.
 * Bảo toàn dữ liệu qua các sự kiện xoay màn hình (orientation change / Activity recreation).
 */
public class CinemaViewModel extends ViewModel {

    private final CinemaRepository cinemaRepository;
    private final MutableLiveData<CinemaHall> cinemaHallLiveData = new MutableLiveData<>();
    private final MutableLiveData<List<Seat>> selectedSeatsLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<SeatType> filterTypeLiveData = new MutableLiveData<>(null);
    private final MutableLiveData<SeatStatus> filterStatusLiveData = new MutableLiveData<>(null);

    public CinemaViewModel() {
        this.cinemaRepository = new MockCinemaRepositoryImpl();
        loadCinemaHall();
    }

    public CinemaViewModel(CinemaRepository repository) {
        this.cinemaRepository = repository;
        loadCinemaHall();
    }

    public void loadCinemaHall() {
        if (cinemaHallLiveData.getValue() == null) {
            CinemaHall hall = cinemaRepository.getCinemaHallData();
            cinemaHallLiveData.setValue(hall);
        }
    }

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

    /**
     * Bật/tắt chọn ghế (chuyển đổi giữa AVAILABLE và SELECTED).
     * Cập nhật danh sách selectedSeatsLiveData để báo về View & Bottom Sheet.
     */
    public void toggleSeatSelection(Seat seat) {
        if (seat == null || seat.getStatus() == SeatStatus.UNAVAILABLE) {
            return;
        }

        List<Seat> currentSelectedList = selectedSeatsLiveData.getValue();
        if (currentSelectedList == null) {
            currentSelectedList = new ArrayList<>();
        } else {
            currentSelectedList = new ArrayList<>(currentSelectedList);
        }

        if (seat.getStatus() == SeatStatus.AVAILABLE) {
            seat.setStatus(SeatStatus.SELECTED);
            if (!currentSelectedList.contains(seat)) {
                currentSelectedList.add(seat);
            }
        } else if (seat.getStatus() == SeatStatus.SELECTED) {
            seat.setStatus(SeatStatus.AVAILABLE);
            currentSelectedList.remove(seat);
        }

        selectedSeatsLiveData.setValue(currentSelectedList);
        cinemaHallLiveData.setValue(cinemaHallLiveData.getValue());
    }

    /**
     * Bỏ chọn một ghế cụ thể (dùng khi bấm xóa từ Bottom Sheet)
     */
    public void removeSelectedSeat(Seat seat) {
        if (seat == null) return;

        seat.setStatus(SeatStatus.AVAILABLE);

        List<Seat> currentSelectedList = selectedSeatsLiveData.getValue();
        if (currentSelectedList != null) {
            List<Seat> updatedList = new ArrayList<>(currentSelectedList);
            updatedList.remove(seat);
            selectedSeatsLiveData.setValue(updatedList);
            cinemaHallLiveData.setValue(cinemaHallLiveData.getValue());
        }
    }

    /**
     * Bỏ chọn toàn bộ ghế
     */
    public void clearSelectedSeats() {
        List<Seat> currentSelectedList = selectedSeatsLiveData.getValue();
        if (currentSelectedList != null) {
            for (Seat seat : currentSelectedList) {
                seat.setStatus(SeatStatus.AVAILABLE);
            }
        }
        selectedSeatsLiveData.setValue(new ArrayList<>());
        cinemaHallLiveData.setValue(cinemaHallLiveData.getValue());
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
