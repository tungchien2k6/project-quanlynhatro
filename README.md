# ỨNG DỤNG QUẢN LÝ THÔNG TIN NHÀ TRỌ — NHÓM 8

**Môn:** Lập trình thiết bị di động (Android Studio, Java)
**Thành viên:** Phạm Phúc Hùng · Nguyễn Trần Duy Lâm · Nguyễn Thanh Tùng · Nguyễn Đăng Quang
**Ngày giao:** 12/11/2026 · **Ngày nộp và bảo vệ dự kiến:** 24/12/2026

Ứng dụng quản lý danh sách phòng cho thuê, khách thuê và hóa đơn. CSDL SQLite gồm 3 bảng
**KhuTro**, **PhongTro**, **HoaDon**; có tính tổng tiền và xuất hóa đơn (PDF, chia sẻ văn bản).

---

## 1. Nội dung thư mục

```
NopBai_Nhom8_QuanLyNhaTro/
├── README.md                  ← tệp hướng dẫn này
├── 1_MaNguon/QuanLyNhaTro/    ← dự án Android Studio (.java, .xml)
├── 2_DuLieuMau/
│   ├── du_lieu_mau.sql        ← dữ liệu mẫu: 3 khu, 12 phòng, 15 hóa đơn
│   ├── quanlynhatro.db        ← CSDL SQLite có sẵn lược đồ + dữ liệu mẫu
│   └── luoc_do_csdl.sql       ← câu lệnh tạo 3 bảng
└── 3_APK/                     ← đặt app-debug.apk vào đây sau khi build (mục 3)
```

| Yêu cầu của đề | Ở đâu |
| --- | --- |
| Tệp thiết kế .xml | `1_MaNguon/QuanLyNhaTro/app/src/main/res/` (13 layout, values, menu, drawable) và `AndroidManifest.xml` |
| Tệp .java | `1_MaNguon/QuanLyNhaTro/app/src/main/java/com/nhom8/quanlynhatro/` (25 lớp) |
| Tệp .apk | `3_APK/` — tạo theo mục 3 |
| Tệp dữ liệu mẫu | `2_DuLieuMau/` (bản giống hệt nằm trong `app/src/main/assets/du_lieu_mau.sql`) |

---

## 2. Cần cài trước

- **Android Studio** (bản mới, có sẵn JDK đi kèm).
- Trong Android Studio › **Tools › SDK Manager**: cài **Android 15.0 (API 35)** — dự án biên dịch với compileSdk 35.
- Máy ảo hoặc điện thoại chạy **Android 8.0 trở lên**.
- Có Internet ở **lần mở dự án đầu tiên** (Gradle 8.9 và thư viện AppCompat, Material, RecyclerView được tải tự động).

---

## 3. Mở dự án, chạy thử và tạo tệp APK

### 3.1. Mở dự án
1. Giải nén file zip.
2. Android Studio › **File › Open** › chọn thư mục `1_MaNguon/QuanLyNhaTro`
   (thư mục có chứa `settings.gradle`, **không** chọn thư mục ngoài cùng).
3. Bấm **Trust Project** nếu được hỏi, chờ thanh trạng thái báo *Gradle sync finished* (lần đầu mất vài phút).

### 3.2. Chạy thử
1. **Device Manager** › tạo máy ảo (ví dụ Pixel, Android 8.0 trở lên) hoặc cắm điện thoại đã bật *USB debugging*.
2. Chọn thiết bị ở thanh công cụ › bấm **Run ▶** (Shift + F10).
3. Lần chạy đầu, ứng dụng tự tạo CSDL và nạp dữ liệu mẫu.

### 3.3. Tạo tệp APK
1. **Build › Build App Bundle(s) / APK(s) › Build APK(s)**.
2. Khi góc phải báo *APK(s) generated successfully*, bấm **locate**.
3. Tệp nằm ở `1_MaNguon/QuanLyNhaTro/app/build/outputs/apk/debug/app-debug.apk`.
4. Chép tệp đó vào thư mục `3_APK/` rồi nén lại để nộp.

Cách khác (dòng lệnh, trong thư mục `QuanLyNhaTro`): `gradlew assembleDebug` (Windows) hoặc `./gradlew assembleDebug` (macOS/Linux).

**Cài APK lên điện thoại thật:** chép `app-debug.apk` vào máy, mở tệp, cho phép *Cài ứng dụng không rõ nguồn gốc* khi được hỏi.

### 3.4. Chạy kiểm thử đơn vị (không cần máy ảo)
Mở `app/src/test/java/com/nhom8/quanlynhatro/TinhTienTest.java` › chuột phải › **Run 'TinhTienTest'**.
Kết quả mong đợi: 7/7 bài kiểm thử đạt (tính tiền điện, nước, tổng tiền, đọc số thành chữ, định dạng tiền và ngày).

---

## 4. Xử lý lỗi thường gặp

| Thông báo / hiện tượng | Cách xử lý |
| --- | --- |
| `Failed to find target with hash string 'android-35'` | SDK Manager › tích **Android 15.0 (API 35)** › Apply |
| `SDK location not found` | File › Project Structure › SDK Location › chọn thư mục Android SDK (Android Studio sẽ tạo `local.properties`) |
| Android Studio đề nghị nâng cấp **Android Gradle Plugin** | Có thể bấm *Upgrade* hoặc bỏ qua; dự án chạy được với bản 8.7.3 đã khai báo |
| Lỗi về phiên bản JDK / Java | Settings › Build, Execution, Deployment › Build Tools › Gradle › **Gradle JDK** = *jbr-17* hoặc *jbr-21* (JDK đi kèm Android Studio) |
| Gradle tải chậm / lỗi mạng | Kiểm tra Internet, bấm **File › Sync Project with Gradle Files** để thử lại |
| Muốn xem dữ liệu đang có trong máy ảo | **View › Tool Windows › App Inspection › Database Inspector** |
| Dữ liệu demo bị thay đổi, muốn làm lại từ đầu | Trong app: trang chủ › menu ⋮ › **Khôi phục dữ liệu mẫu** |

---

## 5. Chức năng chính

| Màn hình | Làm được gì |
| --- | --- |
| **Trang chủ** | Thống kê theo kỳ (‹ › đổi tháng): tổng phải thu, đã thu, còn phải thu, số hóa đơn chưa thanh toán; số khu, số phòng, đang thuê, phòng trống |
| **Quản lý khu trọ** | Thêm, sửa, xóa khu; mỗi khu có giá điện, giá nước, phí dịch vụ riêng. Chạm vào khu để xem phòng của khu đó |
| **Phòng trọ & khách thuê** | Lọc theo khu và trạng thái; tìm theo tên phòng, tên khách, SĐT. Thêm / sửa phòng và khách thuê; tắt công tắc *Phòng đang có người thuê* để trả phòng |
| **Lập hóa đơn** | Chọn phòng (chỉ phòng đang thuê) và tháng: tự điền tiền phòng, đơn giá, **chỉ số cũ lấy từ hóa đơn tháng trước**; khung *Tạm tính* cập nhật ngay khi gõ |
| **Danh sách hóa đơn** | Lọc theo kỳ và trạng thái thanh toán; dòng tổng tiền, tiền chưa thu |
| **Chi tiết hóa đơn** | Xác nhận đã thanh toán, **Xuất PDF** (khổ A5, có số tiền bằng chữ), **Chia sẻ** qua Zalo / Messenger / SMS, sửa, xóa |

Công thức:
`Tổng tiền = Tiền phòng + (Điện mới − Điện cũ) × Giá điện + (Nước mới − Nước cũ) × Giá nước + Phí dịch vụ`

---

## 6. Kịch bản demo khi bảo vệ (khoảng 5 phút)

Dữ liệu mẫu có sẵn hóa đơn tháng 10 và 11/2026. Các con số dưới đây là kết quả đúng để đối chiếu.

1. **Trang chủ** (mặc định kỳ 11/2026): Tổng phải thu **33.743.400 đ**, đã thu **23.981.400 đ**,
   còn phải thu **9.762.000 đ**, hóa đơn chưa thanh toán **3 / 10**. Có 3 khu, 12 phòng, 10 đang thuê, 2 trống.
   Bấm ‹ để xem kỳ 10/2026 (5 hóa đơn, đã thu đủ 16.580.600 đ).
2. **Phòng trọ & khách thuê** › lọc *Còn trống* → thấy **P202** và **S3**. Gõ "Mai" vào ô tìm → ra phòng **S2**.
3. **Lập hóa đơn mới** › chọn phòng **P101**, tháng **12**, năm **2026**:
   chỉ số cũ tự điền **1440** (điện) và **227** (nước). Nhập chỉ số mới **1550** và **235**
   → Tạm tính: tiền điện 385.000 đ, tiền nước 120.000 đ, **tổng 3.105.000 đ**. Bấm *Lưu hóa đơn*.
4. Ở **Chi tiết hóa đơn**: bấm **Xuất PDF** › chọn nơi lưu › *Mở tệp*; bấm **Chia sẻ** để gửi dạng tin nhắn.
5. **Hóa đơn** › lọc kỳ 11/2026, *Chưa thanh toán* › mở hóa đơn **A04** (4.043.000 đ) › *Xác nhận đã thanh toán*.
   Quay về trang chủ: còn phải thu giảm còn **5.719.000 đ**, chưa thanh toán **2 / 10**.
6. Thử kiểm tra dữ liệu:
   - Lập lại hóa đơn tháng 11/2026 cho P101 → báo **trùng hóa đơn**.
   - Nhập chỉ số điện mới nhỏ hơn chỉ số cũ → báo lỗi ngay tại ô.
   - Thêm phòng tên **P101** vào *Khu trọ Hòa Bình* → báo **trùng tên phòng**.
7. Kết thúc: menu ⋮ › **Khôi phục dữ liệu mẫu**.

---

## 7. Dữ liệu mẫu

| Bảng | Số bản ghi | Ghi chú |
| --- | --- | --- |
| KhuTro | 3 | Khu trọ Hòa Bình, Khu trọ An Phú, Ký túc xá mini Sinh Viên Xanh |
| PhongTro | 12 | 10 phòng đang thuê, 2 phòng trống (P202, S3) |
| HoaDon | 15 | Tháng 10/2026: 5 hóa đơn (đã thanh toán); tháng 11/2026: 10 hóa đơn (7 đã, 3 chưa thanh toán) |

- Tên, số điện thoại, CCCD đều là **dữ liệu giả lập**.
- Chỉ số tháng 11 nối tiếp đúng chỉ số tháng 10; tổng tiền mọi hóa đơn khớp công thức.
- Xem bằng **DB Browser for SQLite** (miễn phí): mở `2_DuLieuMau/quanlynhatro.db`.
- Ứng dụng tự đọc `app/src/main/assets/du_lieu_mau.sql` khi tạo CSDL lần đầu. Sửa tệp đó rồi gỡ cài đặt app (hoặc *Khôi phục dữ liệu mẫu*) để nạp lại.

---

## 8. Cấu trúc mã nguồn

```
app/src/main/java/com/nhom8/quanlynhatro/
├── MainActivity.java              Trang chủ, thống kê
├── model/   KhuTro, PhongTro, HoaDon (HoaDon chứa công thức tính tiền)
├── data/    DbContract (tên bảng, cột, CREATE TABLE), DatabaseHelper (tạo CSDL, nạp dữ liệu mẫu),
│            BaseDao, KhuTroDao, PhongTroDao, HoaDonDao (toàn bộ câu SQL)
├── ui/      BaseActivity, 7 Activity chức năng, 3 Adapter cho RecyclerView
└── util/    FormatUtils (tiền, ngày), FormUtils (đọc ô nhập), DocSo (số thành chữ),
             InvoiceExporter (vẽ PDF, tạo nội dung chia sẻ)

app/src/main/res/layout/           13 tệp giao diện .xml
app/src/main/assets/du_lieu_mau.sql
app/src/test/.../TinhTienTest.java 7 kiểm thử JUnit
```

Kiến trúc phân lớp: **Giao diện (ui) → DAO (data) → DatabaseHelper → SQLite**. Giao diện không viết SQL;
mọi câu truy vấn nằm trong DAO và dùng tham số `?`.

---

## 9. Thông số kỹ thuật

| Mục | Giá trị |
| --- | --- |
| Ngôn ngữ | Java 11 |
| minSdk / targetSdk / compileSdk | 26 (Android 8.0) / 34 / 35 |
| Android Gradle Plugin / Gradle | 8.7.3 / 8.9 |
| Thư viện | AppCompat 1.7.0, Material Components 1.12.0, RecyclerView 1.3.2, JUnit 4.13.2 (kiểm thử) |
| Quyền hệ thống | Không xin quyền nào (lưu PDF qua hộp thoại chọn tệp của hệ thống) |
| Package | `com.nhom8.quanlynhatro` |
