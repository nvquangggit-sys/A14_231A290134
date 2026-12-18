# Lab A14 — Gỡ lỗi, Kiểm thử đơn vị, Ký & Đóng gói bản Release

**Sinh viên:** Nguyễn Việt Quang — **MSSV:** 231A290134 — **Lớp:** CNTT (LTDD)
**Môn:** INT4211 — Lập trình trên các thiết bị di động
**Namespace:** `vn.edu.vhu.ltdd.a14test` — **applicationId:** `vn.edu.vhu.ltdd.a14test` (bản debug: `.debug`)
**Phiên bản:** `versionCode = 2`, `versionName = "1.1"` (bản debug hiện `1.1-debug (2)`)
**Tên ứng dụng:** `A14 Quản lý SV – 231A290134`

Ứng dụng quản lý sinh viên của A13 (SQLite, CRUD, tìm kiếm, sắp xếp, thùng rác, CSV) được
bổ sung toàn bộ nội dung của A14: **gỡ lỗi bằng breakpoint**, **tách logic ra lớp thuần để
unit test**, **57 test JUnit**, **5 test Espresso**, **ký bản release bằng keystore riêng**
và **rút gọn – đổi tên mã bằng R8**.

![Màn hình chính (bản release)](docs/screenshots/a14_release_00_danh_sach.png)

## Sản phẩm nộp

| Sản phẩm | Vị trí |
|----------|--------|
| Mã nguồn Android — 12 lớp Java, 6 layout, 2 menu | `app/` |
| Unit test — 2 lớp, 57 `@Test` | `app/src/test/java/...` |
| Test Espresso — 5 test trên máy ảo | `app/src/androidTest/java/...` |
| Báo cáo DOCX + PDF | `docs/BaoCao_LabA14_231A290134.docx` / `.pdf` |
| Video demo (1 phút 46, 720 × 1600) | `docs/A14_231A290134_demo.mp4` |
| Ảnh minh chứng | `docs/screenshots/` |
| Nhật ký build / ký / logcat / kết quả test | `docs/logs/` |
| APK release v1.1 (đã ký, R8) | GitHub Release `v1.1` |
| APK release v1.0 (bản trước để thử cài đè) | GitHub Release `v1.0` |
| `mapping.txt` của bản v1.1 | GitHub Release `v1.1` |
| Repo công khai | https://github.com/nvquangggit-sys/A14_231A290134 |

## Nội dung A14

### 1. Gỡ lỗi thật bằng breakpoint

- Đặt breakpoint tại dòng `tvKetQua.setText(...)` trong `TinhDiemActivity.tinh()`.
- Nhập `8.5 7 9.25 4`, bấm **Tính**; chương trình dừng đúng dòng, cửa sổ **Variables** hiện
  `tb = 7.19`, `loai = "Khá"`, `tiLe = 75.0`, `ds` có 4 phần tử.
- **Evaluate Expression** (`Alt+F8`): `DiemUtil.xepLoai(9.0)` → `"Xuất sắc"`.
- Ảnh: `a14_debug_breakpoint.png`, `a14_debug_evaluate.png`.

### 2. Tách logic ra khỏi Activity để test được trên JVM

| Lớp | Hàm công khai | Vai trò |
|-----|----------------|---------|
| `DiemUtil` | `trungBinhCoTrongSo`, `xepLoai`, `demDat`, `tiLeDat`, `trungBinh`, `diemCaoNhat` | Toàn bộ phép tính điểm, không phụ thuộc Android |
| `ValidateUtil` | `kiemTraMaSv`, `kiemTraHoTen`, `kiemTraEmail`, `kiemTraDiem`, `docDiem` | Kiểm tra dữ liệu dùng chung cho Form và test |

`MainActivity` không còn câu SQL thống kê nào: số sinh viên, điểm trung bình, số đạt, điểm
cao nhất đều do `DiemUtil` tính từ danh sách đọc lên.

### 3. Kiểm thử

```bash
./gradlew testDebugUnitTest          # 57 test, chạy trên JVM
./gradlew connectedDebugAndroidTest  # 5 test Espresso, chạy trên máy ảo
```

- `DiemUtilTest`: **27 test** — giá trị thường, biên (0, 10, đúng 5.0), lỗi (mảng rỗng,
  hai mảng khác độ dài, tổng trọng số 0, `NaN`).
- `ValidateUtilTest`: **30 test** — mã sinh viên 10 chữ số, họ tên, email, điểm 0–10,
  dấu phẩy thập phân, `null`/chuỗi rỗng.
- Kết quả: **57/57 xanh**, 0 lỗi, 0 bỏ qua (ảnh `a14_junit_xanh.png`, báo cáo HTML
  `a14_html_test_report.png`, XML trong `docs/logs/`).
- Bài tập 30 giây: sửa `100.0` → `100` trong `tiLeDat()` cho **1 test đỏ**
  (`a14_unit_test_do.txt`), rồi khôi phục nguyên văn.

### 4. Ký bản release

- Kho khóa: `khoa_a14/a14-release.jks` (PKCS12, RSA 2048, hạn 10000 ngày, alias
  `khoa-phat-hanh`) — **nằm ngoài repo**.
- `keystore.properties` (mật khẩu) và `*.jks` đã nằm trong `.gitignore`; **không có bí mật
  nào trong repo hay trong báo cáo**.
- `app/build.gradle` đọc `keystore.properties` nếu có; thiếu tệp thì bản release chỉ được
  build **không ký** (dùng để đo kích thước), không dùng để phát hành.
- `apksigner verify` xác nhận **chữ ký v2**, DN
  `CN=Nguyen Viet Quang, OU=Khoa CNTT, O=Truong Dai hoc Van Hien, L=Cau Giay, ST=Ha Noi, C=VN`,
  SHA-256 `4003c5c023ecc1d0fff76091cfca0b4f20b61bdd0b8068d0e9f05c1452330000`.

### 5. R8 và kích thước APK

| Bản | R8 | Kích thước | Ghi chú |
|-----|----|-----------|---------|
| `app-debug-v1.1.apk` | không | 6.977.586 B | có `applicationIdSuffix .debug` |
| `app-release-v1.1-khongR8.apk` | không | 5.617.731 B | dựng để so sánh |
| `app-release-v1.1.apk` | **có** | **2.383.163 B** | bản phát hành, đã ký |

R8 tiết kiệm **3.234.568 B (57,58 %)** so với bản release không R8 và **4.594.423 B
(65,85 %)** so với bản debug. Bản release giữ `mapping.txt` (17,4 MB) để dịch ngược
stack trace; logcat của bản release cho thấy khung gọi đã bị đổi tên:

```
at qk.onClick(r8-map-id-059759d80763f6e7…:646)
```

`mapping.txt` ghi `vn.edu.vhu.ltdd.a14test.FormActivity$$ExternalSyntheticLambda1 -> qk:` cùng
hai dòng `lambda$onCreate$1(android.view.View):92 -> onClick` và `luu():116:116 -> onClick`,
tức đúng đoạn mã bấm nút **Thêm** (`btnLuu.setOnClickListener(v -> luu())`, dòng 92).

### 6. Kiểm thử thủ công 10 tình huống

Bảng đầy đủ nằm trong báo cáo (mục 7). Tóm tắt: thêm hợp lệ, mã trùng, điểm sai kiểu
(`tám`), sửa tên → tắt hẳn ứng dụng → mở lại vẫn còn, xóa và **Hoàn tác**, tìm `Nguyễn`,
xoay máy khi đang lọc, **đầy bộ nhớ** (bắt `SQLiteFullException`, hiện thông báo, không
crash), bản release lặp lại đúng các bước 1–5, và **cài đè v1.1 lên v1.0 vẫn giữ dữ liệu**.

Hai lỗi thật đã tìm ra và sửa trong quá trình làm A14:

1. **Xoay máy mất từ khóa tìm kiếm** — `MenuItem.expandActionView()` (`mTim.expandActionView()`)
   xóa trắng ô tìm và phát sự kiện tới listener, listener này gán `tuKhoa = ""` trước khi chuỗi
   được khôi phục. Sửa bằng cách chép `final String tuKhoaKhoiPhuc = tuKhoa;`, bật cờ
   `dangKhoiPhuc` để listener bỏ qua sự kiện trong lúc mở ô tìm, rồi gọi
   `sv.setQuery(tuKhoaKhoiPhuc, false)`.
2. **Máy đầy bộ nhớ báo sai "Mã sinh viên này đã tồn tại"** — `db.insert()` nuốt
   `SQLiteFullException` và trả `-1`, trùng với mã lỗi "trùng khóa". Sửa bằng
   `db.insertOrThrow(...)`, chỉ bắt `SQLiteConstraintException`.

## Kiến trúc

```
MainActivity ─┐
FormActivity ─┼→ SinhVienDao → DbHelper → quanlysv.db
TrashActivity ┘

MainActivity ─→ DiemUtil   (thống kê, xếp loại)
FormActivity ─→ ValidateUtil (kiểm tra dữ liệu)
TinhDiemActivity ─→ DiemUtil (tính điểm nhanh)
```

- **Activity** chỉ đọc ô nhập, gọi `ValidateUtil`, rồi gọi DAO — không có SQL trong Activity.
- **`DiemUtil` / `ValidateUtil`** là lớp thuần Java: không `Context`, không `View`, nên
  unit test chạy vài mili giây trên JVM.
- **Ghi log** bằng `Log.d/i/w/e` với `TAG = "A14_231A290134"`; **không có `System.out.println`**
  trong mã nguồn.

## Cấu trúc thư mục

```
app/src/main/java/vn/edu/vhu/ltdd/a14test/
    MainActivity.java (365)      FormActivity.java (204)     SinhVienDao.java (393)
    TrashActivity.java (180)     TinhDiemActivity.java (129)  DbHelper.java (160)
    SinhVien.java (79)           SinhVienAdapter.java (91)    ThungRacAdapter.java (90)
    DiemUtil.java (129)          ValidateUtil.java (88)       XuatCsv.java (75)
app/src/test/java/...            DiemUtilTest.java (218)      ValidateUtilTest.java (202)
app/src/androidTest/java/...     TinhDiemEspressoTest.java (100)
app/src/main/res/layout/         6 layout (main, form, trash, tinh_diem, 2 item)
app/src/main/res/menu/           menu_main.xml, menu_trash.xml
docs/                            báo cáo, video, screenshots, logs
```

## Lệnh thường dùng

```bash
# Build bản debug (applicationId .debug, cài song song bản release)
./gradlew assembleDebug

# Chạy unit test + xem báo cáo HTML
./gradlew testDebugUnitTest
#   app/build/reports/tests/testDebugUnitTest/index.html

# Build bản release đã ký + R8 (cần keystore.properties)
./gradlew assembleRelease
#   app/build/outputs/apk/release/app-release.apk
#   app/build/outputs/mapping/release/mapping.txt

# Kiểm tra chữ ký
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

## Ghi chú về Gradle

Hướng dẫn A14 viết cấu hình bằng **Kotlin DSL** (`build.gradle.kts`); đề tài A12–A13 của
em dùng **Groovy DSL** (`build.gradle`). Nội dung chuyển đổi 1-1: `minifyEnabled true` =
`isMinifyEnabled = true`, `shrinkResources true` = `isShrinkResources = true`,
`signingConfig signingConfigs.release` = `signingConfig = signingConfigs.getByName("release")`.
Toàn bộ phần còn lại (keystore, `keystore.properties`, `.gitignore`, `mapping.txt`) giữ
nguyên như hướng dẫn.

## Ghi công

Xem [CREDITS.md](CREDITS.md). Đồ án môn học INT4211 — Trường Đại học Văn Hiến, tháng 12/2026.
