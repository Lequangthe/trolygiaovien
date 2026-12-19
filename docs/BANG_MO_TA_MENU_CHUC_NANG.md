# Đặc tả Hệ thống Menu & Chức năng (Bản Rút gọn Chuẩn Tiểu học) — Dự án `TroLyGiaoVien`

> [!NOTE]
> **Phiên bản đặc tả:** v1.0 — Đã tinh gọn từ khảo sát app mẫu cho đúng nghiệp vụ **Giáo viên Tiểu học & GVCN (Thông tư 27/2020/TT-BGDĐT)**.
> - **Màu chủ đạo & Icon:** Tím `#6A3DE8` — Bộ icon 2D Flat / Duotone tại `icons/`.
> - **Định hướng kỹ thuật:** Android Native (Kotlin, Jetpack Compose Material 3, Room SQLite 100% Offline-first, không quảng cáo, không khóa bản quyền, không server trung gian).

---

## 1. Tóm tắt các điều chỉnh Rút gọn đã chốt

| Hạng mục gốc trên app mẫu | Quyết định điều chỉnh | Kết quả sau tinh gọn |
|---|---|---|
| `M2.6` Điểm danh toàn trường | **Bỏ hẳn** | Chỉ giữ **1 luồng Điểm danh chuyên cần** duy nhất cho lớp mình quản lý (`T2.5`), bỏ 2 bảng DB trùng lặp. |
| `M2.2` Sổ điểm hệ số 1–2–3 (cấp 2/3) | **Đổi sang chuẩn Tiểu học (Thông tư 27)** | Thành **`T2.3` Sổ đánh giá TT27** theo 4 kỳ (`GK1`, `HK1`, `GK2`, `CN`): Điểm KTĐK + Môn học & HĐGD (**`T` / `H` / `C`**) + Năng lực – Phẩm chất (**`T` / `Đ` / `C`**). |
| `M2.3` Kế hoạch CM + `M2.4` Cuộc họp + `M2.10` Kế hoạch lớp + `M2.13` Việc & lịch | **Gộp 4 thành 1** | Thành **`T2.4` Nhắc việc & Ghi chép** duy nhất, phân loại bằng thẻ lọc nhanh (`Tất cả` / `Chuyên môn` / `Chủ nhiệm` / `Cuộc họp`). |
| `M4.4` Trung tâm hướng dẫn từng bước | **Bỏ hẳn** | Giao diện trực quan dùng ngay, bỏ toàn bộ hộp thoại hướng dẫn 4–5 bước rườm rà. |
| `M4.7` Chia sẻ / Đánh giá CH Play / Góp ý + Khóa `pairip` | **Bỏ hẳn** | Sạch 100% mã kiểm tra bản quyền Play Store và mục quảng bá; chỉ để dòng phiên bản nhỏ ở cuối tab Cá nhân. |

---

## 2. Sơ đồ Kiến trúc Menu sau Rút gọn

```mermaid
flowchart TD
    APP["App Cá Nhân: Trợ lý Giáo viên Tiểu học"]

    APP --> N0["N0. Ngoài App & Chạy nền"]
    APP --> T1["T1. Tab Hôm nay (Lịch dạy trong ngày)"]
    APP --> T2["T2. Tab Công việc (9 mô-đun cốt lõi)"]
    APP --> T3["T3. Tab Lớp học (Dữ liệu gốc)"]
    APP --> T4["T4. Tab Cá nhân (Hồ sơ & Sao lưu)"]

    N0 --> N01["N0.1 Widget Lịch dạy & Widget Nhắc việc"]
    N0 --> N02["N0.2 Lịch tiết học trên màn hình khóa"]
    N0 --> N03["N0.3 Nhắc tự động: Vào tiết, Điểm danh, LBG, Hạn việc"]

    T1 --> T11["T1.1 Đầu trang: Lời chào, Lối tắt Hồ sơ, Chuông Thông báo"]
    T1 --> T12["T1.2 Điều hướng Tuần + Dải ngày T2..CN + Về hôm nay"]
    T1 --> T13["T1.3 Tiết Sáng / Chiều (Sửa, Nghỉ, Đổi / Dạy bù, Nhường tiết)"]
    T1 --> T14["T1.4 Nút + Thêm tiết bù & Menu nhanh (Điểm danh, Báo giảng, TKB)"]
    T1 --> T15["T1.5 Bánh răng Cài đặt lịch dạy (Mốc Tuần 1 & Giờ vào tiết)"]

    T2 --> NHOM_GD["Nhóm 1: Giảng dạy & Kế hoạch"]
    T2 --> NHOM_CN["Nhóm 2: Công tác Chủ nhiệm"]

    NHOM_GD --> T21["T2.1 Lịch báo giảng & PPCT"]
    NHOM_GD --> T22["T2.2 Thời khóa biểu (Theo mốc tuần)"]
    NHOM_GD --> T23["T2.3 Sổ đánh giá TT27 (KTĐK, T/H/C, T/Đ/C)"]
    NHOM_GD --> T24["T2.4 Nhắc việc & Ghi chép (Thẻ: Chuyên môn / Chủ nhiệm / Họp)"]

    NHOM_CN --> T25["T2.5 Điểm danh chuyên cần"]
    NHOM_CN --> T26["T2.6 Nhắc nhở & Vi phạm (+ Biên bản)"]
    NHOM_CN --> T27["T2.7 Thi đua & Khen thưởng"]
    NHOM_CN --> T28["T2.8 Hoạt động lớp (Họp CMHS / Ngoại khóa)"]
    NHOM_CN --> T29["T2.9 Quỹ lớp (Thu / Chi)"]

    T3 --> T31["T3.1 Trường và năm học (Đơn vị, Kỳ học, Lớp CN)"]
    T3 --> T32["T3.2 Lớp & học sinh (Nhập / Xuất Excel DS lớp)"]
    T3 --> T33["T3.3 Hồ sơ học sinh 360 (Dòng thời gian từng em)"]

    T4 --> T41["T4.1 Hồ sơ giáo viên (Ảnh, Họ tên, Lớp/Môn)"]
    T4 --> T42["T4.2 Sao lưu & Khôi phục trọn gói 1 tệp"]
    T4 --> T43["T4.3 Chữ ký báo cáo (PNG 240x160 chèn PDF/JPG)"]
    T4 --> T44["T4.4 Đồng bộ Google Calendar (Tùy chọn)"]
    T4 --> T45["T4.5 Giao diện (Sáng / Tối, Cỡ chữ, Phiên bản)"]
```

---

## 3. Cây Menu phẳng (Chuẩn 4 Tab — Gọn nhẹ)

```text
TRỢ LÝ GIÁO VIÊN TIỂU HỌC (APP CÁ NHÂN)
├── [N0] NGOÀI MÀN HÌNH CHÍNH & CHẠY NỀN
│   ├── N0.1. Widget màn hình chính: Widget Lịch dạy hôm nay + Widget Việc sắp đến hạn
│   ├── N0.2. Thông báo màn hình khóa: Tiết đang dạy / tiết tiếp theo & số phút còn lại
│   └── N0.3. Nhắc việc tự động: Nhắc trước giờ vào tiết, nhắc điểm danh đầu buổi, nhắc lên LBG tuần mới, nhắc deadline
│
├── [T1] TAB 1: HÔM NAY (Mặc định khi mở app)
│   ├── T1.1. Thanh tiêu đề: Lời chào ("Chào thầy Thế") | Ảnh Hồ sơ | Chuông Thông báo chưa đọc
│   ├── T1.2. Thanh chọn ngày: Tuần trước / Khoảng ngày (Tuần N) / Tuần sau + Dải T2..CN + Nút "Về hôm nay"
│   ├── T1.3. Danh sách tiết Buổi sáng & Buổi chiều:
│   │         Hiển thị Tiết, Khung giờ, Lớp · Môn, Tên bài dạy PPCT (hoặc "Chưa báo giảng")
│   │         └── Menu thao tác tiết: Sửa tên bài / Nghỉ tiết / Đổi tiết – Dạy bù / Nhường tiết / Khôi phục TKB gốc
│   ├── T1.4. Nút (+) Thêm tiết thủ công / dạy bù & Menu nhanh (Điểm danh | Báo giảng | TKB tuần sau)
│   └── T1.5. Bánh răng Cài đặt lịch dạy: Mốc năm học (Thứ Hai Tuần 1, Ngày kết thúc) & Khung giờ tiết Sáng/Chiều
│
├── [T2] TAB 2: CÔNG VIỆC (9 ô chức năng chia 2 nhóm rõ ràng)
│   ├── [Nhóm 1] GIẢNG DẠY & KẾ HOẠCH
│   │   ├── T2.1. Lịch báo giảng & PPCT        [ic_01_lich_bao_giang]
│   │   ├── T2.2. Thời khóa biểu               [ic_05_thoi_khoa_bieu]
│   │   ├── T2.3. Sổ đánh giá TT27             [ic_02_so_diem]
│   │   └── T2.4. Nhắc việc & Ghi chép         [ic_12_viec_va_lich]  (Thẻ lọc: Tất cả | Chuyên môn | Chủ nhiệm | Cuộc họp)
│   │
│   └── [Nhóm 2] CÔNG TÁC CHỦ NHIỆM (Gắn với Lớp chủ nhiệm, VD: 3A6)
│       ├── T2.5. Điểm danh chuyên cần         [ic_06_diem_danh_hoc_sinh]
│       ├── T2.6. Nhắc nhở & Vi phạm           [ic_07_xu_ly_vi_pham]
│       ├── T2.7. Thi đua & Khen thưởng        [ic_08_thi_dua_khen_thuong]
│       ├── T2.8. Hoạt động lớp                [ic_10_hop_hoat_dong_lop]
│       └── T2.9. Quỹ lớp                      [ic_11_quy_lop]
│
├── [T3] TAB 3: LỚP HỌC (Quản trị dữ liệu gốc dùng chung toàn app)
│   ├── T3.1. Trường và năm học                [ic_22_truong_va_nam_hoc]
│   ├── T3.2. Lớp & học sinh                   [ic_23_lop_va_hoc_sinh]
│   └── T3.3. Hồ sơ học sinh 360°              [ic_24_ho_so_hoc_sinh]
│
└── [T4] TAB 4: CÁ NHÂN
    ├── T4.1. Thẻ Hồ sơ giáo viên (Ảnh đại diện, Họ tên, Giới tính, Lớp/Môn phụ trách)
    ├── T4.2. Sao lưu & Khôi phục              [ic_17_sao_luu_khoi_phuc]
    ├── T4.3. Chữ ký báo cáo                   [ic_13_chu_ky_bao_cao]
    ├── T4.4. Đồng bộ Google Calendar          [ic_15_dong_bo_calendar]
    └── T4.5. Giao diện & Phiên bản            [ic_16_giao_dien]
```

---

## 4. Bảng Đặc tả Chi tiết Nghiệp vụ & Cơ sở dữ liệu (16 Bảng Room SQLite)

> [!IMPORTANT]
> **Quy tắc bất biến về bộ mã đánh giá Tiểu học (Thông tư 27) trong `T2.3`:**
> - **Môn học & Hoạt động giáo dục:** chỉ dùng **`T`** (Hoàn thành tốt) / **`H`** (Hoàn thành) / **`C`** (Chưa hoàn thành), kèm Điểm KTĐK (0–10, số nguyên hoặc thập phân theo môn có bài KTĐK ở kỳ đó).
> - **Năng lực chung, Năng lực đặc thù & Phẩm chất chủ yếu (NLPC):** chỉ dùng **`T`** (Tốt) / **`Đ`** (Đạt) / **`C`** (Cần cố gắng).
> - **Tuyệt đối không trộn** `H` sang NLPC và không trộn `Đ` sang Môn học.

| Mã | Phân hệ | Icon Resource | Đầu vào | Nghiệp vụ xử lý cốt lõi | Đầu ra | Bảng Room SQLite |
|---|---|---|---|---|---|---|
| **T1.1–T1.5** | **Lịch dạy Hôm nay & Cài đặt giờ học** | Material Icons | TKB hiệu lực, LBG tuần, Giờ tiết học | Tự tính số thứ tự Tuần học từ mốc Thứ Hai Tuần 1; thao tác nhanh **Nghỉ tiết / Đổi tiết – Dạy bù / Nhường tiết** kèm tùy chọn *Tính đã dạy* hoặc *Chưa dạy* để tự động giữ hoặc lùi bài PPCT. | Lịch ngày, Widget, Notification màn hình khóa | `school_settings`, `timetable_overrides` |
| **T2.1** | **Lịch báo giảng & PPCT** | `ic_01_lich_bao_giang` | File Excel PPCT (`Tuần`, `Tiết PPCT`, `Tên bài`, `Ghi chú tích hợp`) + TKB | Tự ghép `Lớp + Môn` trên TKB với bài PPCT kế tiếp; cho sửa tay tên bài/ghi chú tích hợp (NLS, AI, QCN...) và bật cờ **Khóa tiết** (`isLocked`) để không bị ghi đè khi nối lại tiến độ. | Xuất LBG tuần `.xlsx`, `.pdf`, `.jpg` (chèn chữ ký) | `curricula`, `curriculum_lessons`, `teaching_weeks`, `teaching_plan_entries` |
| **T2.2** | **Thời khóa biểu** | `ic_05_thoi_khoa_bieu` | Nhập tay trên lưới Thứ/Buổi/Tiết hoặc nhập file Excel 5 cột | Quản lý nhiều phiên bản TKB theo mốc ngày hiệu lực (`effectiveFrom` → `effectiveTo`); đổi TKB mới giữa kỳ vẫn bảo toàn nguyên vẹn LBG các tuần trước. | TKB tuần hiện hành & tuần tới | `timetable_schedules`, `timetable_entries` |
| **T2.3** | **Sổ đánh giá TT27 (Tiểu học)** | `ic_02_so_diem` | DS học sinh + Chọn kỳ (`GK1`, `HK1`, `GK2`, `CN`) hoặc nhập Excel bảng tổng hợp | **Tab 1 — Môn học & HĐGD:** Chạm chọn nhanh chip `T` / `H` / `C` + ô nhập Điểm KTĐK (Toán, TV, KH, LS&ĐL, Tin, Công nghệ, Ngoại ngữ theo khối/kỳ) + ghi chú nhận xét ngắn.<br>**Tab 2 — NLPC:** Chạm chọn nhanh `T` / `Đ` / `C` cho 10 tiêu chí Năng lực & 5 Phẩm chất (có nút *Điền nhanh mặc định Đ/T* cho cả lớp rồi chỉ chỉnh riêng vài em). | Xem tra cứu offline tức thì, xuất `.xlsx` chuẩn bảng tổng hợp lớp | `tt27_subject_assessments`, `tt27_nlpc_assessments` |
| **T2.4** | **Nhắc việc & Ghi chép** *(Gộp 4 mục cũ)* | `ic_12_viec_va_lich` | Tiêu đề, Thẻ (`Chuyên môn`, `Chủ nhiệm`, `Cuộc họp`), hạn giờ, nội dung ghi chép | Một danh sách thống nhất có thanh chip lọc theo thẻ; hỗ trợ đặt chuông nhắc deadline, nhấn giữ để **Ghim lên đầu**, mở khung ghi chép dài cho biên bản họp tổ/trường/lớp, đánh dấu hoàn thành. | Chuông nhắc hạn, Widget công việc, lưu trữ ghi chép họp | `work_notes_tasks` |
| **T2.5** | **Điểm danh chuyên cần** | `ic_06_diem_danh_hoc_sinh` | DS học sinh lớp CN + Ngày + Buổi (`Sáng` / `Chiều`) | Mặc định cả lớp *Có mặt*; chỉ chạm vào học sinh vắng/muộn để gắn nhãn (`Có phép`, `Không phép`, `Đi muộn`, `Về sớm`, `Ốm`) và ghi lý do. Hỗ trợ điểm danh bù ngày trước. | Thống kê số buổi nghỉ từng em, báo cáo sĩ số `.pdf` / `.jpg` / `.xlsx` | `attendance_sessions`, `attendance_records` |
| **T2.6** | **Nhắc nhở & Vi phạm** | `ic_07_xu_ly_vi_pham` | Học sinh, ngày, sự việc, biện pháp nhắc nhở/giáo dục, trạng thái khắc phục | Ghi sổ theo dõi rèn luyện riêng của GVCN (từ *Mới ghi nhận → Đang theo dõi → Đã tiến bộ*); hỗ trợ kết xuất nhanh mẫu văn bản khi cần phối hợp phụ huynh. | Lịch sử rèn luyện, mẫu biên bản/cam kết `.pdf` | `student_incidents` |
| **T2.7** | **Thi đua & Khen thưởng** | `ic_08_thi_dua_khen_thuong` | Học sinh, lời khen/thành tích + Quy tắc cộng/trừ điểm thi đua | Ghi nhận hoa điểm tốt / lời khen tuần; tự tổng hợp bảng xếp hạng thi đua tổ/cá nhân từ chuyên cần + khen thưởng + nhắc nhở. | Bảng tổng kết thi đua tuần/tháng (`.jpg` / `.pdf`) | `student_achievements` |
| **T2.8** | **Hoạt động lớp** | `ic_10_hop_hoat_dong_lop` | Tên hoạt động (Sinh hoạt, Họp CMHS, Ngoại khóa, Phong trào), ngày, danh sách tham gia | Theo dõi sĩ số và mức độ tham gia của từng học sinh (`Đầy đủ`, `Một phần`, `Vắng có lý do`, `Vắng KP`, `Được miễn`). | Thống kê phong trào lớp, đẩy vào Hồ sơ HS 360° | `class_activities`, `class_activity_participants` |
| **T2.9** | **Quỹ lớp** | `ic_11_quy_lop` | Đợt thu (mức thu/em) & Các khoản chi (ngày, nội dung, số tiền) | Tích nhanh học sinh đã đóng/chưa đóng trong từng đợt thu; tự tính `Tổng thu - Tổng chi = Tồn quỹ hiện tại` rõ ràng khi báo cáo CMHS. | Bảng công khai thu chi & danh sách đóng quỹ (`.xlsx` / `.pdf`) | `class_collections`, `class_collection_payments`, `class_expenses` |
| **T3.1–T3.3** | **Lớp học & Hồ sơ học sinh 360°** | `ic_22`, `ic_23`, `ic_24` | Thông tin trường/năm học + File Excel danh sách học sinh | Nhập Excel danh sách lớp 1 lần (chuẩn hóa Unicode NFC, ngày sinh `dd/MM/yyyy`, SĐT cha/mẹ dạng chuỗi). Chạm vào 1 học sinh mở ra **Hồ sơ 360°**: thông tin gia đình (nút gọi nhanh SĐT phụ huynh) + dòng thời gian mọi ghi nhận từ đầu năm. | Xuất DS lớp `.xlsx`, gọi/nhắn nhanh CMHS | `school_classes`, `students` |
| **T4.1–T4.5** | **Hồ sơ GV, Chữ ký, Sao lưu & Giao diện** | `ic_17`, `ic_13`, `ic_15`, `ic_16` | Thông tin GV, Ảnh chữ ký, Tệp backup `.zip`, Tài khoản Gmail | Sao lưu trọn gói 1 file duy nhất (DB Room + cài đặt + avatar + chữ ký PNG `240×160`) ra bộ nhớ máy/chia sẻ Zalo, xem trước thông tin trước khi khôi phục; đồng bộ lịch dạy lên Google Calendar (tùy chọn); đổi Sáng/Tối & cỡ chữ. | File backup an toàn, Lịch Google Calendar | `teacher_profile`, `calendar_event_links` |

---

## 5. Phân loại Bộ Icon trong `icons/` theo Bản Rút gọn

- **16 Icon sử dụng chính thức trong App rút gọn:**
  - App Launcher Icon: `ic_launcher` (`app_icon/ic_launcher_squircle_512.png` + `mipmap-*`)
  - Tab Công việc (9 icon): `ic_01_lich_bao_giang`, `ic_02_so_diem` *(dùng cho Sổ đánh giá TT27)*, `ic_05_thoi_khoa_bieu`, `ic_06_diem_danh_hoc_sinh`, `ic_07_xu_ly_vi_pham`, `ic_08_thi_dua_khen_thuong`, `ic_10_hop_hoat_dong_lop`, `ic_11_quy_lop`, `ic_12_viec_va_lich` *(dùng cho Nhắc việc & Ghi chép)*.
  - Tab Lớp học (3 icon): `ic_22_truong_va_nam_hoc`, `ic_23_lop_va_hoc_sinh`, `ic_24_ho_so_hoc_sinh`.
  - Tab Cá nhân (4 icon): `ic_13_chu_ky_bao_cao`, `ic_15_dong_bo_calendar`, `ic_16_giao_dien`, `ic_17_sao_luu_khoi_phuc`.
- **09 Icon giữ làm kho dự phòng (không cần đóng gói vào APK khi build bản gọn):**
  - `ic_03_ke_hoach_tuan_thang`, `ic_04_cuoc_hop_ghi_chep`, `ic_09_ke_hoach_lop` *(đã gộp vào `T2.4` — có thể lấy làm icon thẻ phân loại bên trong `T2.4` nếu thích)*; `ic_14_huong_dan_su_dung`, `ic_18_chia_se`, `ic_19_danh_gia`, `ic_20_gop_y`, `ic_21_ve_ung_dung`.
