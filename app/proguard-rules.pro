# app/proguard-rules.pro
#
# R8 (bộ rút gọn mã của Android) xóa mọi thứ nó cho là không ai gọi tới,
# và đổi tên những gì còn lại thành a, b, c… Việc đó làm APK nhẹ đi đáng kể
# nhưng cũng làm hỏng mọi đoạn mã gọi bằng PHẢN CHIẾU (reflection):
# Serializable, các lớp nạp bằng Class.forName, View thổi phồng từ XML…
#
# Vì R8 chỉ bật ở bản release, lỗi do nó gây ra KHÔNG bao giờ xuất hiện
# lúc bạn bấm Run. Đó là lý do bài lab bắt buộc phải thử chạy bản release.

# ------------------------------------------------------------- Serializable
# SinhVien được truyền qua Intent bằng Serializable (FormActivity nhận lại
# bằng getSerializableExtra). Lớp Serializable cần giữ lại các thành viên
# đặc biệt, nếu không việc đọc lại đối tượng sẽ ném ngoại lệ.
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# Giữ thêm tên lớp + tên trường của mô hình SinhVien để mapping.txt dễ đọc
# và log/stack trace còn nhận ra được lớp này.
-keep class vn.edu.vhu.ltdd.a14test.SinhVien { *; }

# ------------------------------------------------------------------- Views
# Giữ hàm dựng mà hệ thống gọi khi thổi phồng (inflate) View từ XML.
-keepclasseswithmembers class * {
    public <init>(android.content.Context, android.util.AttributeSet);
}

# Giữ các hàm được gọi qua thuộc tính android:onClick trong XML.
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}

# --------------------------------------------------------- bản đồ giải mã
# Khi bản release crash, stack trace toàn chữ a.b.c. Tệp mapping.txt ở
# app/build/outputs/mapping/release/ là bản đồ dịch ngược.
# LƯU LẠI tệp đó cho mỗi bản phát hành, nếu không bạn không đọc nổi báo lỗi.
-printmapping mapping.txt
