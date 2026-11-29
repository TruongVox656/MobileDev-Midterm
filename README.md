# ĐỀ TÀI 2: SƠ ĐỒ PHÒNG CHIẾU RẠP PHIM (CINEMA THEATER SEAT LAYOUT)

**Học phần:** Phát triển phần mềm cho thiết bị di động  
**Bài thi:** Giữa kỳ - Khóa CNTN2024  
**Hình thức:** Bài làm cá nhân  

---

## 1. Mô Tả Đề Tài

Ứng dụng sơ đồ phòng chiếu rạp phim tương tác (Interactive Cinema Seat Map) cho phép người dùng xem toàn cảnh bố cục phòng chiếu, thực hiện di chuyển (Pan), phóng to/thu nhỏ (Pinch-to-Zoom), lọc loại ghế/trạng thái và chọn/bỏ chọn ghế ngồi theo thời gian thực với đồng bộ 2 chiều trên Expandable Bottom Sheet.

### Cấu trúc phân khu rạp phim:
- **Màn hình chiếu (Screen Area):** Nằm ở vị trí phía trên cùng phòng chiếu với đường cong đặc trưng.
- **Lối đi (Aisles):** Lối đi chính giữa và lối đi 2 bên giúp phân chia các cụm ghế.
- **Ghế thường (Standard Seat):** Vị trí các hàng ghế phía trên/hai bên.
- **Ghế VIP (VIP Seat):** Vị trí trung tâm có góc nhìn tốt nhất.
- **Ghế đôi (Sweetbox Seat):** Hàng ghế đôi nằm ở vị trí cuối phòng chiếu.
- **Quy mô:** Từ 150 đến 250 đối tượng trên một bề mặt Canvas duy nhất.

### Trạng thái trực quan của ghế (03 trạng thái):
1. **Trống (Available):** Ghế có sẵn để chọn (Màu xám nhạt / Viền xám).
2. **Đang chọn (Selected):** Ghế người dùng đang chọn (Màu xanh lam / Viền sáng).
3. **Đã đặt / Không khả dụng (Unavailable):** Ghế đã được đặt hoặc bị khóa/bảo trì (Màu đỏ sẫm / Không thể chọn).

---

## 2. Hướng Dẫn Chạy Dự Án

### Yêu cầu môi trường:
- **Android Studio:** 2024.1.1+ (Ladybug / Jellyfish)
- **JDK:** Java 11 hoặc mới hơn
- **Android SDK:** Min SDK 24 (Android 7.0), Target SDK 37
- **Thiết bị chạy:** Emulator hoặc thiết bị thật (Android 7.0 trở lên)

### Các bước biên dịch & khởi chạy:
1. Clone hoặc mở thư mục dự án trong Android Studio.
2. Đồng bộ dự án với Gradle (Gradle Sync).
3. Chạy lệnh Gradle build kiểm tra:
   ```bash
   ./gradlew assembleDebug
   ```
4. Nhấn **Run 'app'** (`Shift + F10`) để chạy ứng dụng trên Emulator hoặc thiết bị Android.

---

## 3. Kiến Trúc Mã Nguồn & Cấu Trúc Thư Mục

Dự án áp dụng kiến trúc **MVVM (Model - View - ViewModel)** kết hợp tách biệt hoàn toàn dữ liệu, logic xử lý tọa độ và lớp vẽ Canvas.

```
com.example.myapplication
├── data
│   ├── model
│   │   ├── Seat.java                    # Model ghế ngồi (id, loại, trạng thái, vị trí RectF)
│   │   ├── SeatType.java                # Enum loại ghế (STANDARD, VIP, SWEETBOX)
│   │   ├── SeatStatus.java              # Enum trạng thái ghế (AVAILABLE, BOOKED, SELECTED, LOCKED)
│   │   ├── ScreenArea.java              # Model màn hình chiếu
│   │   ├── AisleArea.java               # Model lối đi
│   │   └── CinemaHall.java              # Model tổng thể phòng chiếu
│   └── repository
│       ├── CinemaRepository.java        # Interface dữ liệu rạp phim
│       └── MockCinemaRepositoryImpl.java# Dữ liệu giả lập (150-250 ghế)
├── ui
│   ├── canvas
│   │   ├── CinemaCanvasView.java        # Custom View vẽ toàn bộ sơ đồ trên Canvas
│   │   ├── TransformMatrixHandler.java  # Quản lý ma trận Pan/Zoom & giới hạn tỷ lệ
│   │   └── HitTestHelper.java           # Thuật toán Hit-testing chuyển đổi tọa độ
│   ├── viewmodel
│   │   └── CinemaViewModel.java         # Quản lý State, giữ dữ liệu khi xoay màn hình
│   ├── bottomsheet
│   │   └── SeatBottomSheetDialogFragment.java # Bottom Sheet đồng bộ 2 chiều
│   ├── filter
│   │   └── SeatFilter.java              # Logic lọc ghế theo Loại/Trạng thái
│   └── legend
│       └── LegendItem.java              # Model bảng chú thích trạng thái
└── util
    └── Constants.java                   # Các hằng số tỷ lệ Zoom và cấu hình
```

---

## 4. Cách Tổ Chức Dữ Liệu

- **Quản lý đối tượng độc lập:** Toàn bộ dữ liệu ghế ngồi, lối đi và màn hình được lưu trữ dưới dạng các Object Java (`Seat`, `ScreenArea`, `AisleArea`) độc lập với lớp vẽ.
- **Tọa độ thực (World Coordinates):** Mỗi đối tượng lưu vị trí tuyệt đối (`RectF bounds`) trong không gian World Coordinates của sơ đồ rạp phim.
- **Nguồn dữ liệu duy nhất (Single Source of Truth):** `CinemaViewModel` quản lý danh sách ghế và trạng thái chọn. Cả Canvas View và Bottom Sheet đều quan sát (Observe) thay đổi từ ViewModel.

---

## 5. Công Thức Chuyển Đổi Tọa Độ

Ứng dụng thực hiện biến đổi giữa **Tọa độ Màn hình (Screen Coordinates)** và **Tọa độ Sơ đồ Canvas (World Coordinates)** thông qua Ma trận chuyển đổi 2D (Android `Matrix`).

### 1. Ma trận chuyển đổi (Transform Matrix $M$):
Ma trận $M$ tổng hợp các phép tịnh tiến (Pan) và phóng to/thu nhỏ (Zoom):
$$M = \text{Translate}(tx, ty) \times \text{Scale}(s, s, focusX, focusY)$$

### 2. Chuyển đổi từ Screen Point $P_{screen}(x, y)$ sang World Point $P_{world}(x', y')$:
Sử dụng Ma trận nghịch đảo $M^{-1}$ (`transformMatrix.invert(invertedMatrix)`):
$$\begin{bmatrix} x' \\ y' \\ 1 \end{bmatrix} = M^{-1} \times \begin{bmatrix} x \\ y \\ 1 \end{bmatrix}$$

### 3. Giới hạn tỷ lệ và vị trí (Viewport Boundaries):
- **Tỷ lệ Zoom:** $0.5x \le s \le 3.0x$ (`MIN_ZOOM_SCALE` đến `MAX_ZOOM_SCALE`).
- **Giới hạn Pan:** Tọa độ tịnh tiến $(tx, ty)$ được ràng buộc sao cho sơ đồ rạp phim không bị kéo hoàn toàn out khỏi vùng nhìn thấy của màn hình.

---

## 6. Phương Pháp Hit-Testing (Chạm Chọn Ghế)

Khi người dùng chạm vào màn hình tại điểm $(x_{touch}, y_{touch})$:

1. **Nhận tọa độ màn hình:** Lấy $(x_{touch}, y_{touch})$ từ sự kiện `MotionEvent.ACTION_UP` hoặc `GestureListener.onSingleTapUp`.
2. **Nghịch đảo tọa độ:** Chuyển điểm chạm sang không gian sơ đồ Canvas bằng `invertedMatrix.mapPoints(pts)`.
3. **Kiểm tra giao điểm (Bounds Intersection Check):** Duyệt qua danh sách danh sách các ghế $S_i \in \text{seats}$, kiểm tra:
   $$\text{seat.getBounds().contains}(x_{world}, y_{world})$$
4. **Kết quả:** Trả về đối tượng `Seat` chính xác tại vị trí chạm. Kết quả này đảm bảo đúng $100\%$ kể cả sau khi đã Pan hoặc Pinch-to-Zoom nhiều lần.

---

## 7. Quản Lý Trạng Thái & Xoay Màn Hình

- **Lưu trữ trạng thái:** ViewModel lưu trữ danh sách ghế chọn (`selectedSeatsLiveData`), điều kiện lọc (`filterTypeLiveData`, `filterStatusLiveData`) và vị trí góc nhìn.
- **Xoay màn hình (Orientation Change):** Do dữ liệu được quản lý bởi `ViewModel`, danh sách ghế đã chọn và vị trí lọc không bị mất khi ứng dụng chuyển đổi giữa chế độ dọc (Portrait) và ngang (Landscape).
- **Đồng bộ 2 chiều (Two-way Synchronization):**
  - Khi chọn/bỏ chọn ghế trên Canvas $\rightarrow$ ViewModel cập nhật $\rightarrow$ Bottom Sheet tự động re-render danh sách các ghế đã chọn.
  - Khi xóa/bỏ chọn mục ghế trên Bottom Sheet $\rightarrow$ ViewModel cập nhật $\rightarrow$ Canvas tự động đổi màu trạng thái ghế tương ứng.

---

## 8. Tối Ưu Hiệu Năng Canvas

Để đạt tốc độ dựng hình mượt mà $60 - 120\text{ FPS}$ với 150-250 đối tượng:

1. **Zero Memory Allocation in `onDraw()`:**
   - Các đối tượng `Paint`, `Path`, `RectF`, `Matrix`, `float[]` được khởi tạo cố định 1 lần duy nhất trong hàm `init()` hoặc Constructor.
   - Tuyệt đối không gọi `new Paint()`, `new RectF()`, `new Path()` bên trong hàm `onDraw()`.
2. **Tái sử dụng nét vẽ:** Sử dụng duy nhất các bộ Paint dùng chung (Paint cho Ghế thường, Ghế VIP, Ghế Sweetbox, Ghế đang chọn, v.v.).
3. **Vẽ theo đợt (Batch Rendering):** Gom nhóm các đối tượng cùng loại/trạng thái để hạn chế số lần đổi trạng thái nét vẽ của Canvas.
4. **Kiểm soát `invalidate()`:** Chỉ kích hoạt vẽ lại khi thực sự có thay đổi về thao tác cử chỉ (Pan/Zoom) hoặc trạng thái dữ liệu.

---

## 9. Đường Dẫn Video Minh Họa

- **Google Drive Video Link:** [Link Video Minh Họa Ứng Dụng (Google Drive)](https://drive.google.com/drive/folders/1K9eM4swjxfOpMcfC196fbO5cpiHZkyY8?usp=drive_link)  

---

## 10. Nhật Ký Sử Dụng AI Agent

| AI Agent         | Nhiệm vụ giao cho AI Agent                                                                                                                                                                                                                                                                                        | Kết quả do AI đề xuất                                                      | Kiểm tra & Điều chỉnh của Sinh viên                                                                                                                                                                                                                |
|:-----------------|:------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|:---------------------------------------------------------------------------|:---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Gemini 3.6 Flash | Phân tích đề bài Đề tài 2, đề xuất kiến trúc package và cấu trúc thư mục.                                                                                                                                                                                                                                         | Đề xuất cấu trúc package MVVM tách biệt data, ui, util.                    | Kiểm tra sự phù hợp với đề thi, duyệt cấu trúc thư mục không code và hoàn thiện README.md.                                                                                                                                                         |
| Gemini 3.6 Flash | Bổ sung các mẫu loại trừ vào .gitignore                                                                                                                                                                                                                                                                           | Thêm vào tệp .gitignore loại trừ .gradle/, build/, .idea/, *.apk, *.class. | Xác nhận các tệp tạm thời không bị commit vào Git repository.                                                                                                                                                                                      |
| Gemini 3.6 Flash | Gợi ý và hướng dẫn khởi tạo dữ liệu giả lập sơ đồ rạp phim lưới 13 hàng(A-M) x 10 cột, hàng A-E là ghế thường, F-L là hàng ghế VIP, hàng cuối là ghế đôi. Có 3 lối đi nằm 2 bên và giữa cột 5,6. Khởi tạo trạng thái mặc định là ghế trống, các ghế trong (hàng H-J, cột 4-7), C3, C4, ghế đôi M5-M6 đã được đặt. | Đề xuất thiết kế lớp `MockCinemaRepositoryImpl` mô hình hóa không gian rạp phim (`ScreenArea`, `AisleArea`, `Seat`), tính toán ma trận tọa độ thực (`RectF`) cho lưới 13x10, định nghĩa phân loại loại ghế và gán trạng thái khởi tạo. | Rà soát thuật toán phân bổ tọa độ không gian, xác minh tính chuẩn xác về hình học của ghế đôi Sweetbox trên hệ tọa độ World Canvas, kiểm thử độc lập cấu trúc dữ liệu và xác nhận biên dịch thành công.                                            |
| Gemini 3.6 Flash | Tìm hiểu nguyên lý vẽ Canvas 2D trong Android, ma trận chuyển đổi tọa độ (Matrix) cho Pan/Zoom và thuật toán Hit-testing chạm ngón tay. | Đề xuất kiến trúc lớp `CinemaCanvasView`, `TransformMatrixHandler`, `HitTestHelper`; hướng dẫn khởi tạo trước `Paint`/`Path` (Zero Allocation in `onDraw`) và tích hợp gesture detectors. | Nghiên cứu nguyên lý ma trận nghịch đảo, tự tùy chỉnh phối màu trực quan (viền Xanh nước cho ghế Thường, viền Đỏ cho VIP, viền Hồng cho Sweetbox, Full Xanh cho Đang chọn), tinh chỉnh tỷ lệ `autoCenterContent` và bổ sung Bảng chú thích Legend. |
| Gemini 3.6 Flash | Hướng dẫn liên kết Custom Canvas View với Activity, lắng nghe sự kiện chạm chọn ghế và tích hợp chức năng Reset View. | Đề xuất cài đặt `MainActivity` và `activity_main.xml` nhúng `CinemaCanvasView`, nạp dữ liệu `CinemaHall` và xử lý `OnSeatClickListener` cập nhật trạng thái ghế. | Kiểm thử trực tiếp trên máy ảo/thiết bị thật, rà soát vòng đời đo kích thước View (`onSizeChanged`), xác minh tính đúng đắn của luồng chọn/bỏ chọn ghế và hoàn thiện giao diện.                                                                    |
| Gemini 3.6 Flash | Hướng dẫn cài đặt CinemaViewModel quản lý trạng thái dữ liệu rạp phim, bộ lọc và danh sách ghế đã chọn bảo toàn qua các sự kiện xoay màn hình. | Đề xuất thiết kế `CinemaViewModel` kết nối với `CinemaRepository`, định nghĩa các `MutableLiveData` (`cinemaHallLiveData`, `selectedSeatsLiveData`, `filterTypeLiveData`, `filterStatusLiveData`) và hàm nghiệp vụ `toggleSeatSelection`. | Kiểm thử tính toàn vẹn của dữ liệu chọn ghế và bộ lọc khi xoay màn hình (orientation change), xác minh vòng đời ViewModel trong `MainActivity` và xác nhận biên dịch ứng dụng thành công.                                                          |
| Gemini 3.6 Flash | Thiết kế Thanh công cụ Lọc (Filter Toolbar) bằng Material Chips cho phép người dùng lọc ghế theo loại và trạng thái. | Đề xuất `layout_filter_toolbar.xml` dùng ChipGroup chứa các chip lọc (Tất cả, Thường, VIP, Đôi, Đã đặt) và tích hợp sự kiện áp dụng bộ lọc trong `MainActivity`. | Kiểm thử cơ chế làm mờ ghế không khớp bộ lọc, chỉnh sửa logic để các ghế Đã đặt (`UNAVAILABLE`) và Đang chọn (`SELECTED`) luôn giữ độ sáng 100%.                                                                                                   |
| Gemini 3.6 Flash | Cài đặt Expandable Bottom Sheet hiển thị tóm tắt và danh sách chi tiết các ghế đang chọn, hỗ trợ đồng bộ hai chiều với Canvas. | Đề xuất `dialog_seat_bottom_sheet.xml`, `item_selected_seat.xml`, `SelectedSeatAdapter` và `SeatBottomSheetDialogFragment` quan sát `selectedSeatsLiveData` từ `CinemaViewModel`. | Kiểm thử luồng tương tác đồng bộ hai chiều: chọn/bỏ chọn trên Canvas tự cập nhật Bottom Sheet; bấm nút xóa trên Bottom Sheet lập tức hủy chọn ghế và re-render `CinemaCanvasView`. |
| Gemini 3.6 Flash | Gợi ý cách giới hạn khoảng cách mà người dùng có thể kéo đi. | Đề xuất bổ sung hàm `clampTranslation` trong `TransformMatrixHandler` tính toán biên tịnh tiến `minTransX`/`maxTransX` và `minTransY`/`maxTransY` dựa trên kích thước Viewport và ma trận Scale. | Kiểm thử thực tế thao tác vuốt kéo sơ đồ trên thiết bị, tinh chỉnh khoảng margin biên đệm (80f) giúp sơ đồ luôn nằm trong tầm mắt người dùng mà không thể kéo lệch trôi hoàn toàn khỏi màn hình. |
| Gemini 3.6 Flash | Sửa lỗi khi chạm chọn 1 ghế làm ma trận thu phóng (Zoom/Pan) tự động reset về trạng thái ban đầu. | Phân tích nguyên nhân do hàm `setCinemaHall` liên tục gọi `autoCenterContent()` khi `LiveData` cập nhật; đề xuất chỉ kích hoạt `autoCenterContent()` ở lần nạp sơ đồ đầu tiên. | Kiểm thử thực tế tương tác chạm ghế khi đang Zoom in/Pan: xác nhận góc nhìn và tỷ lệ Zoom hiện tại của người dùng được giữ nguyên 100%, không còn bị giật nhảy hay reset vị trí. |
| Gemini 3.6 Flash | Sửa lỗi ở chế độ màn hình ngang (Landscape), khi mở Bottom Sheet danh sách ghế đã chọn bị thu gọn không hiển thị trực tiếp. | Phân tích nguyên nhân do giới hạn chiều cao viewport màn hình ngang; đề xuất ghi đè `onStart()` trong `SeatBottomSheetDialogFragment` ép trạng thái `BottomSheetBehavior.STATE_EXPANDED` và bật `setSkipCollapsed(true)`. | Kiểm thử trên màn hình ngang: xác nhận Bottom Sheet tự động mở rộng hiển thị đầy đủ danh sách ghế chọn ngay lập tức mà không cần thao tác vuốt kéo thủ công. |
| Gemini 3.6 Flash | Gợi ý tối ưu trải nghiệm phản hồi tương tác, loại bỏ các thông báo Toast tạm thời khi chọn hoặc bỏ chọn ghế. | Đề xuất tối ưu `setOnSeatClickListener` trong `MainActivity`, loại bỏ các lệnh `Toast.makeText` để tập trung phản hồi trực quan trên CanvasView và thanh tóm tắt BottomBar. | Kiểm thử phản hồi chọn ghế: xác nhận màu sắc ghế trên Canvas và danh sách tóm tắt cập nhật mượt mà theo thời gian thực mà không bị gián đoạn bởi các thông báo Toast. |
| Gemini 3.6 Flash | Nhờ AI rà soát toàn bộ dự án và so sánh với danh mục kiểm tra (Checklist) trong đề bài. | Thực hiện kiểm tra, rà soát đối chiếu từng tiêu chí trong đề bài (Canvas, Pan/Zoom, Hit-testing, Legend, Filter, Bottom Sheet đồng bộ 2 chiều, xoay màn hình) và xuất Báo cáo rà soát dự án (Project Audit Report). | Đánh giá độc lập kết quả rà soát, đối chiếu lại toàn bộ 12 mục kiểm tra trong danh mục nộp bài (Section 8 Checklist), xác nhận ứng dụng đạt 100% yêu cầu đề thi và hoàn thiện tài liệu báo cáo. |
