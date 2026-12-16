package vn.edu.vhu.ltdd.a14test;

import java.util.List;

/**
 * Lớp LOGIC THUẦN: không nhắc tới Context, View, Activity hay bất cứ thứ gì
 * của Android. Nhờ vậy nó chạy được trong unit test trên máy tính (thư mục
 * src/test/java) — nhanh, không cần máy ảo.
 *
 * Quy tắc rút ra: muốn kiểm thử được thì phải tách logic ra khỏi màn hình.
 *
 * Lab A13: điểm trung bình / số đạt / điểm cao nhất do SQLite tính (AVG,
 * COUNT, MAX). Lab A14 đưa toàn bộ phép tính thống kê về lớp Java thuần này:
 * MainActivity chỉ còn việc lấy danh sách, gọi DiemUtil và hiển thị.
 */
public final class DiemUtil {

    private DiemUtil() { }   // lớp tiện ích, không cho tạo đối tượng

    /**
     * Điểm trung bình có trọng số.
     *
     * @param diem    mảng điểm thành phần
     * @param trongSo mảng trọng số, cùng độ dài với diem
     * @return trung bình làm tròn 2 chữ số
     * @throws IllegalArgumentException nếu hai mảng khác độ dài, rỗng,
     *                                  hoặc tổng trọng số bằng 0
     */
    public static double trungBinhCoTrongSo(double[] diem, double[] trongSo) {
        if (diem == null || trongSo == null) {
            throw new IllegalArgumentException("Mảng điểm hoặc trọng số null");
        }
        if (diem.length == 0 || diem.length != trongSo.length) {
            throw new IllegalArgumentException("Hai mảng phải khác rỗng và cùng độ dài");
        }
        double tuSo = 0, mauSo = 0;
        for (int i = 0; i < diem.length; i++) {
            tuSo += diem[i] * trongSo[i];
            mauSo += trongSo[i];
        }
        if (mauSo == 0) {
            throw new IllegalArgumentException("Tổng trọng số bằng 0");
        }
        // Math.round trả về long; chia 100.0 (có .0) để KHÔNG bị chia nguyên.
        return Math.round(tuSo / mauSo * 100) / 100.0;
    }

    /**
     * Xếp loại theo quy chế: Xuất sắc ≥ 9, Giỏi ≥ 8, Khá ≥ 7,
     * Trung bình ≥ 5, còn lại Yếu.
     *
     * Chú ý thứ tự so sánh: phải đi từ mốc CAO xuống THẤP.
     * Nếu viết ngược lại, mọi điểm ≥ 5 đều rơi vào "Trung bình".
     */
    public static String xepLoai(double diem) {
        // NaN không so sánh được với bất kỳ số nào: thiếu kiểm tra này thì
        // NaN sẽ lọt xuống nhánh cuối và bị xếp "Yếu" thay vì báo lỗi.
        if (Double.isNaN(diem) || diem < 0 || diem > 10) {
            throw new IllegalArgumentException("Điểm ngoài khoảng 0–10: " + diem);
        }
        if (diem >= 9) return "Xuất sắc";
        if (diem >= 8) return "Giỏi";
        if (diem >= 7) return "Khá";
        if (diem >= 5) return "Trung bình";
        return "Yếu";
    }

    /**
     * Đếm số sinh viên đạt (điểm ≥ 5) trong danh sách.
     * Bỏ qua phần tử null thay vì ném ngoại lệ.
     */
    public static int demDat(List<Double> dsDiem) {
        if (dsDiem == null) return 0;
        int dem = 0;
        for (Double d : dsDiem) {
            if (d != null && d >= 5) dem++;
        }
        return dem;
    }

    /**
     * Tỉ lệ đạt tính theo phần trăm, làm tròn tới 1 chữ số.
     * Danh sách rỗng trả về 0 chứ không chia cho 0.
     */
    public static double tiLeDat(List<Double> dsDiem) {
        if (dsDiem == null || dsDiem.isEmpty()) return 0;
        // 100.0 chứ không phải 100: viết 100 thì phép chia hai số nguyên
        // sẽ cắt mất phần thập phân — đây là lỗi kinh điển.
        double tiLe = demDat(dsDiem) * 100.0 / dsDiem.size();
        return Math.round(tiLe * 10) / 10.0;
    }

    /**
     * Điểm trung bình cộng (mọi môn có trọng số bằng nhau), làm tròn 2 chữ số.
     * Phần tử null bị bỏ qua; danh sách null / rỗng / toàn null trả về 0.
     */
    public static double trungBinh(List<Double> dsDiem) {
        if (dsDiem == null) return 0;
        double tong = 0;
        int dem = 0;
        for (Double d : dsDiem) {
            if (d != null) {
                tong += d;
                dem++;
            }
        }
        if (dem == 0) return 0;
        return Math.round(tong / dem * 100) / 100.0;
    }

    /**
     * Điểm cao nhất trong danh sách. Bỏ qua null; danh sách null / rỗng /
     * toàn null trả về 0. (MAX() của SQLite trả NULL trên bảng rỗng — bản
     * Java thuần này trả 0 và màn hình tự quyết định cách hiển thị.)
     */
    public static double diemCaoNhat(List<Double> dsDiem) {
        if (dsDiem == null) return 0;
        double max = 0;
        boolean coDiem = false;
        for (Double d : dsDiem) {
            if (d == null) continue;
            if (!coDiem || d > max) {
                max = d;
                coDiem = true;
            }
        }
        return coDiem ? max : 0;
    }
}
