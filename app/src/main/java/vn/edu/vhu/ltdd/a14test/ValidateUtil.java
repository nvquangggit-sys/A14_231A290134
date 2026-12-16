package vn.edu.vhu.ltdd.a14test;

/**
 * Kiểm tra dữ liệu nhập. Cũng là logic thuần để unit test được.
 *
 * Trả về chuỗi THÔNG BÁO LỖI, hoặc null khi hợp lệ.
 * Kiểu trả về này tiện hơn boolean vì màn hình cần biết sai ở đâu để setError.
 *
 * Lab A13: các luật kiểm tra nằm rải trong FormActivity.luu() — muốn thử một
 * luật phải dựng cả Activity. Lab A14 chuyển toàn bộ luật về lớp này; mỗi
 * luật có test riêng chạy trên JVM.
 *
 * Hai chỗ bài làm siết thêm so với mã mẫu trong hướng dẫn:
 *   - kiemTraDiem: "NaN" từng lọt qua vì mọi phép so sánh với NaN đều sai.
 *   - kiemTraEmail: chặn khoảng trắng bên trong địa chỉ.
 */
public final class ValidateUtil {

    private ValidateUtil() { }

    /** MSSV của trường: đúng 10 chữ số. */
    public static String kiemTraMaSv(String ma) {
        if (ma == null || ma.trim().isEmpty()) return "Chưa nhập mã sinh viên";
        String s = ma.trim();
        if (s.length() != 10) return "Mã sinh viên phải có đúng 10 chữ số";
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) return "Mã sinh viên chỉ gồm chữ số";
        }
        return null;
    }

    /** Họ tên: ít nhất 2 từ, không chứa chữ số. */
    public static String kiemTraHoTen(String ten) {
        if (ten == null || ten.trim().isEmpty()) return "Chưa nhập họ tên";
        String s = ten.trim().replaceAll("\\s+", " ");
        if (!s.contains(" ")) return "Họ tên phải có ít nhất hai từ";
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) return "Họ tên không được chứa chữ số";
        }
        return null;
    }

    /**
     * Email: rất đơn giản, chỉ cần có @ và có dấu chấm phía sau @.
     * Không cố viết biểu thức chính quy "đúng chuẩn RFC" — nó dài hàng trăm
     * ký tự và vẫn sai; cách duy nhất chắc chắn là gửi thư xác nhận.
     * Để trống được (trả về null).
     */
    public static String kiemTraEmail(String email) {
        if (email == null || email.trim().isEmpty()) return null;   // để trống được
        String s = email.trim();
        if (s.contains(" ")) return "Email không được chứa khoảng trắng";
        int at = s.indexOf('@');
        if (at <= 0) return "Email phải có ký tự @";
        if (s.indexOf('@', at + 1) >= 0) return "Email chỉ được có một ký tự @";
        String mien = s.substring(at + 1);
        if (!mien.contains(".") || mien.startsWith(".") || mien.endsWith(".")) {
            return "Phần sau @ chưa hợp lệ";
        }
        return null;
    }

    /** Điểm: số thực trong khoảng 0–10, chấp nhận cả dấu phẩy thập phân. */
    public static String kiemTraDiem(String diem) {
        if (diem == null || diem.trim().isEmpty()) return "Chưa nhập điểm";
        double d;
        try {
            d = Double.parseDouble(diem.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return "Điểm phải là số";
        }
        // Double.parseDouble("NaN") không ném ngoại lệ; NaN < 0 và NaN > 10
        // đều sai nên nếu thiếu dòng dưới, "NaN" sẽ được coi là hợp lệ.
        if (Double.isNaN(d)) return "Điểm phải là số";
        if (d < 0 || d > 10) return "Điểm phải trong khoảng 0–10";
        return null;
    }

    /**
     * Đọc điểm sau khi kiemTraDiem đã trả về null. Tách riêng để FormActivity
     * không phải lặp lại cách đổi dấu phẩy thành dấu chấm.
     *
     * @throws NumberFormatException nếu chuỗi không phải số
     */
    public static double docDiem(String diem) {
        return Double.parseDouble(diem.trim().replace(',', '.'));
    }
}
