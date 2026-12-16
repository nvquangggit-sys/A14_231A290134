# CREDITS — Lab A14

**Sinh viên:** Nguyễn Việt Quang
**MSSV:** 231A290134
**Lớp:** CNTT — LTDD
**Môn:** INT4211 — Lập trình trên các thiết bị di động
**Bài:** Lab A14 — Gỡ lỗi, kiểm thử đơn vị, ký và đóng gói bản release

## Nguồn tham khảo

- Đề bài và hướng dẫn thực hành Lab A14, khoa CNTT (tệp `Lab_A14_HuongDanThucHanh.docx`).
- Android Developers — *Debug your app* (breakpoint, Variables, Evaluate Expression):
  https://developer.android.com/studio/debug
- Android Developers — *Test your app locally* (unit test trên JVM):
  https://developer.android.com/training/testing/local-tests
- Android Developers — *Build local unit tests* (JUnit 4, `testDebugUnitTest`):
  https://developer.android.com/training/testing/unit-testing/local-unit-tests
- Android Developers — *Espresso* (ViewMatchers, ViewActions, ViewAssertions):
  https://developer.android.com/training/testing/espresso
- Android Developers — *Sign your app* (keystore, `signingConfig`, `keystore.properties`):
  https://developer.android.com/studio/publish/app-signing
- Android Developers — *Shrink, obfuscate, and optimize your app* (R8, `mapping.txt`):
  https://developer.android.com/build/shrink-code
- Android Developers — *Configure build variants* (`applicationIdSuffix`, `versionNameSuffix`):
  https://developer.android.com/build/build-variants
- Android Developers — *`versionCode` & `versionName`*:
  https://developer.android.com/studio/publish/versioning
- Android Developers — *Logcat* và các mức log `Log.d/i/w/e`:
  https://developer.android.com/studio/debug/logcat
- Android Developers — *`SQLiteDatabase.insertOrThrow`* (ném `SQLiteFullException`):
  https://developer.android.com/reference/android/database/sqlite/SQLiteDatabase
- JetBrains — *IntelliJ IDEA: Examine suspended program, Evaluate expression*:
  https://www.jetbrains.com/help/idea/examining-suspended-program.html
- JUnit 4 — *Assertions* (`assertEquals` với sai số, `assertThrows`):
  https://junit.org/junit4/javadoc/latest/org/junit/Assert.html
- Oracle — *keytool* (tạo kho khóa, `-list -v`):
  https://docs.oracle.com/en/java/javase/17/docs/specs/man/keytool.html

## Công cụ

- Android Studio Quail 3 | 2026.1.3, JDK 17 (JBR đi kèm Android Studio)
- Gradle 9.5.0, Android Gradle Plugin 9.3.3, compileSdk 36 / minSdk 24 / targetSdk 36
- Emulator Pixel 6 API 34 (1080 × 2400, 420 dpi, Android 14)
- `adb` (screencap, screenrecord, install, uninstall, force-stop, shell, logcat)
- `apksigner`, `aapt2` (build-tools 36.0.0), `keytool` (JBR 17)
- Word (DOCX → PDF), Python (`python-docx`) tạo báo cáo, ffmpeg kiểm tra thông số video
- Ảnh minh chứng là ảnh chụp thật từ emulator và từ cửa sổ Android Studio; không chỉnh sửa nội dung.

## Thư viện dùng trong project

- AndroidX AppCompat 1.8.0 (AppCompatActivity, AlertDialog, SearchView, Toolbar)
- Material Components 1.14.0 (MaterialToolbar, FloatingActionButton, Snackbar, TextInputLayout;
  theme `Theme.Material3.Light.NoActionBar`)
- AndroidX RecyclerView 1.3.2
- JUnit 4.13.2 (unit test)
- AndroidX Test Ext JUnit 1.2.1 + Espresso Core 3.6.1 (instrumentation test)
- Không dùng ORM hay thư viện SQLite bên thứ ba; toàn bộ SQL viết tay trong `SinhVienDao`.

## Ghi chú

Toàn bộ mã nguồn, bài test, ảnh minh chứng, video và báo cáo do sinh viên tự thực hiện trên
máy cá nhân. Kho khóa ký ứng dụng (`a14-release.jks`) và mật khẩu (`keystore.properties`)
**không** được đưa lên Git.
