package vn.edu.vhu.ltdd.a14test;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Xuất danh sách sinh viên ra tệp CSV — một trong hai lựa chọn nâng cao của A13.
 *
 * Ba điểm quan trọng:
 *   - Ghi BOM \uFEFF ở đầu tệp để Excel nhận đúng bảng mã UTF-8 (tiếng Việt không lỗi).
 *   - Bọc giá trị trong dấu nháy kép nếu nó chứa dấu phẩy, dấu nháy kép hoặc xuống dòng;
 *     dấu nháy kép bên trong được nhân đôi theo chuẩn CSV (RFC 4180).
 *   - Ghi vào getExternalFilesDir(null) — thư mục riêng của app, không cần xin quyền
 *     trên mọi phiên bản Android.
 */
public final class XuatCsv {

    private XuatCsv() {
    }

    public static File xuat(Context context, List<SinhVien> danhSach) throws IOException {
        File dir = context.getExternalFilesDir(null);
        if (dir == null) dir = context.getFilesDir();
        if (dir != null && !dir.exists() && !dir.mkdirs()) {
            throw new IOException("Không tạo được thư mục " + dir.getAbsolutePath());
        }

        String ten = "sinhvien_"
                + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date())
                + ".csv";
        File file = new File(dir, ten);

        try (Writer w = new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8)) {
            // BOM: ba byte đánh dấu UTF-8 để Excel mở đúng tiếng Việt.
            w.write('\uFEFF');
            w.write("Mã SV,Họ tên,Lớp,Điểm,Email\r\n");

            for (SinhVien sv : danhSach) {
                w.write(o(sv.getMaSv()));
                w.write(',');
                w.write(o(sv.getHoTen()));
                w.write(',');
                w.write(o(sv.getLop()));
                w.write(',');
                w.write(String.format(Locale.US, "%.2f", sv.getDiem()));
                w.write(',');
                w.write(o(sv.getEmail()));
                w.write("\r\n");
            }
        }
        return file;
    }

    /** Bọc trường trong dấu nháy kép khi cần, và nhân đôi dấu nháy kép bên trong. */
    private static String o(String giaTri) {
        if (giaTri == null) return "";
        boolean phaiBoc = giaTri.indexOf(',') >= 0
                || giaTri.indexOf('"') >= 0
                || giaTri.indexOf('\n') >= 0
                || giaTri.indexOf('\r') >= 0;
        if (!phaiBoc) return giaTri;
        return '"' + giaTri.replace("\"", "\"\"") + '"';
    }
}
