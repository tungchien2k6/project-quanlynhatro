# Ứng dụng Quản lý thông tin nhà trọ — Nhóm 8

Môn: Lập trình thiết bị di động (Android Studio, Java)

Thành viên: Phạm Phúc Hùng · Nguyễn Trần Duy Lâm · Nguyễn Thanh Tùng · Nguyễn Đăng Quang

## Chức năng
- Quản lý **khu trọ** (tên, địa chỉ, chủ trọ, đơn giá điện / nước / phí dịch vụ).
- Quản lý **phòng trọ và khách thuê**: lọc theo khu, trạng thái; tìm theo tên phòng, tên khách, SĐT; trả phòng.
- Lập **hóa đơn** hằng tháng: tự điền chỉ số cũ từ kỳ trước, tự điền đơn giá, tính tạm tổng tiền ngay khi nhập.
- **Xuất hóa đơn**: xem chi tiết, xuất PDF (khổ A5), chia sẻ dạng văn bản (Zalo, Messenger, SMS…), xác nhận thanh toán.
- **Trang chủ thống kê** theo kỳ: tổng phải thu, đã thu, còn nợ, số phòng trống / đang thuê.

## CSDL SQLite (3 bảng)
`KhuTro (1) —< PhongTro (1) —< HoaDon`

Công thức: `Tổng = Tiền phòng + (Điện mới − Điện cũ) × Giá điện + (Nước mới − Nước cũ) × Giá nước + Phí dịch vụ`

## Cấu trúc mã nguồn
```
app/src/main/
├── AndroidManifest.xml
├── assets/du_lieu_mau.sql          ← dữ liệu mẫu, tự nạp khi chạy lần đầu
├── java/com/nhom8/quanlynhatro/
│   ├── MainActivity.java           ← trang chủ, thống kê
│   ├── data/                       ← DbContract, DatabaseHelper, BaseDao, KhuTroDao, PhongTroDao, HoaDonDao
│   ├── model/                      ← KhuTro, PhongTro, HoaDon (chứa công thức tính tiền)
│   ├── ui/                         ← các Activity + Adapter của RecyclerView
│   └── util/                       ← FormatUtils, FormUtils, DocSo, InvoiceExporter (PDF / văn bản)
└── res/layout/                     ← 13 tệp giao diện .xml
app/src/test/.../TinhTienTest.java  ← 7 kiểm thử đơn vị JUnit
```

## Cách mở và tạo tệp APK
1. Mở Android Studio → **File › Open** → chọn thư mục `QuanLyNhaTro` (thư mục chứa `settings.gradle`).
2. Chờ Gradle đồng bộ (lần đầu cần Internet để tải Gradle 8.9 và thư viện). Nếu Android Studio hỏi nâng cấp Android Gradle Plugin, có thể đồng ý.
3. Chạy thử: chọn máy ảo hoặc điện thoại (Android 8.0 trở lên) → bấm **Run ▶**.
4. Tạo APK: **Build › Build App Bundle(s) / APK(s) › Build APK(s)**. Tệp nằm ở
   `app/build/outputs/apk/debug/app-debug.apk`.
5. Chạy kiểm thử đơn vị: chuột phải `TinhTienTest.java` → **Run 'TinhTienTest'**.

Lần đầu mở ứng dụng, CSDL được tạo và nạp sẵn 3 khu, 12 phòng, 15 hóa đơn (tháng 10 và 11/2026).
Muốn trở lại dữ liệu mẫu sau khi demo: trang chủ › menu ⋮ › **Khôi phục dữ liệu mẫu**.

## Thông số
minSdk 26 (Android 8.0) · targetSdk 34 · compileSdk 35 · Java 11 · AGP 8.7.3 · Gradle 8.9
Thư viện: AppCompat 1.7.0, Material Components 1.12.0, RecyclerView 1.3.2 (không dùng thư viện ngoài cho PDF).
