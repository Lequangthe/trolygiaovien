# Danh mục Bộ Icon Dự án `TroLyGiaoVien` (2D Flat / Duotone `#6A3DE8`)

## 1. Cấu trúc thư mục
- `app_icon/`: Biểu tượng chính của ứng dụng (**Duotone Vuông bo** `512×512`, bản tròn `512×512`, và lớp tiền cảnh `1024×1024`).
- `menu_512/`: 24 icon chức năng độ phân giải cao (`512×512` PNG RGBA nền trong suốt).
- `menu_256/`: 24 icon chức năng gọn nhẹ (`256×256` PNG RGBA nền trong suốt).
- `android_res_ready/`: Thư mục chuẩn hóa sẵn tên tài nguyên Android (`R.drawable.ic_01_lich_bao_giang`..., `mipmap-mdpi` → `xxxhdpi`, `mipmap-anydpi-v26`) — chép thẳng vào `app/src/main/res/`.
- `BANG_TONG_HOP_ICON.png`: Ảnh tra cứu nhanh toàn bộ icon.

## 2. Bảng ánh xạ Mã Đặc tả Rút gọn (`T1`–`T4`) ↔ Resource Android

| STT | Mã Đặc tả mới | Trạng thái | Chức năng | Resource Android (`drawable-nodpi`) |
|---|---|---|---|---|
| 01 | **T2.1** | **Dùng chính** | Lịch báo giảng & PPCT | `R.drawable.ic_01_lich_bao_giang` |
| 02 | **T2.3** | **Dùng chính** | Sổ đánh giá TT27 (KTĐK, T/H/C, T/Đ/C) | `R.drawable.ic_02_so_diem` |
| 03 | *(Đã gộp vào T2.4)* | Dự phòng / Icon thẻ | Thẻ Kế hoạch chuyên môn | `R.drawable.ic_03_ke_hoach_tuan_thang` |
| 04 | *(Đã gộp vào T2.4)* | Dự phòng / Icon thẻ | Thẻ Cuộc họp & ghi chép | `R.drawable.ic_04_cuoc_hop_ghi_chep` |
| 05 | **T2.2** | **Dùng chính** | Thời khóa biểu | `R.drawable.ic_05_thoi_khoa_bieu` |
| 06 | **T2.5** | **Dùng chính** | Điểm danh chuyên cần (1 luồng duy nhất) | `R.drawable.ic_06_diem_danh_hoc_sinh` |
| 07 | **T2.6** | **Dùng chính** | Nhắc nhở & Vi phạm | `R.drawable.ic_07_xu_ly_vi_pham` |
| 08 | **T2.7** | **Dùng chính** | Thi đua & Khen thưởng | `R.drawable.ic_08_thi_dua_khen_thuong` |
| 09 | *(Đã gộp vào T2.4)* | Dự phòng / Icon thẻ | Thẻ Kế hoạch chủ nhiệm | `R.drawable.ic_09_ke_hoach_lop` |
| 10 | **T2.8** | **Dùng chính** | Hoạt động lớp (Họp CMHS / Ngoại khóa) | `R.drawable.ic_10_hop_hoat_dong_lop` |
| 11 | **T2.9** | **Dùng chính** | Quỹ lớp | `R.drawable.ic_11_quy_lop` |
| 12 | **T2.4** | **Dùng chính** | Nhắc việc & Ghi chép (Gộp 4 mục) | `R.drawable.ic_12_viec_va_lich` |
| 13 | **T4.3** | **Dùng chính** | Chữ ký báo cáo | `R.drawable.ic_13_chu_ky_bao_cao` |
| 14 | *(Đã bỏ)* | Dự phòng | Hướng dẫn sử dụng | `R.drawable.ic_14_huong_dan_su_dung` |
| 15 | **T4.4** | **Dùng chính** | Đồng bộ Google Calendar | `R.drawable.ic_15_dong_bo_calendar` |
| 16 | **T4.5** | **Dùng chính** | Giao diện & Phiên bản | `R.drawable.ic_16_giao_dien` |
| 17 | **T4.2** | **Dùng chính** | Sao lưu và khôi phục | `R.drawable.ic_17_sao_luu_khoi_phuc` |
| 18 | *(Đã bỏ)* | Dự phòng | Chia sẻ | `R.drawable.ic_18_chia_se` |
| 19 | *(Đã bỏ)* | Dự phòng | Đánh giá | `R.drawable.ic_19_danh_gia` |
| 20 | *(Đã bỏ)* | Dự phòng | Góp ý | `R.drawable.ic_20_gop_y` |
| 21 | *(Đã bỏ)* | Dự phòng | Về ứng dụng | `R.drawable.ic_21_ve_ung_dung` |
| 22 | **T3.1** | **Dùng chính** | Trường và năm học | `R.drawable.ic_22_truong_va_nam_hoc` |
| 23 | **T3.2** | **Dùng chính** | Lớp & học sinh | `R.drawable.ic_23_lop_va_hoc_sinh` |
| 24 | **T3.3** | **Dùng chính** | Hồ sơ học sinh 360° | `R.drawable.ic_24_ho_so_hoc_sinh` |
