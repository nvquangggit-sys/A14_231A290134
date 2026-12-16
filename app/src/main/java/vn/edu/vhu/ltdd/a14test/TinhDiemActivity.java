package vn.edu.vhu.ltdd.a14test;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.pm.PackageInfoCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Màn hình nhỏ "Tính điểm nhanh" (Phần 3 của hướng dẫn A14) — mở từ menu
 * "Tính điểm nhanh (A14)" của màn hình chính.
 *
 * Người dùng gõ các điểm thành phần, bấm Tính; app hiện trung bình, xếp loại
 * và tỉ lệ đạt. Toàn bộ phép tính nằm trong DiemUtil để unit test chạy được
 * mà không cần máy ảo. Đây cũng là chỗ thực hành đặt breakpoint, xem biến
 * trong cửa sổ Variables và dùng Evaluate Expression (Phần 1 của hướng dẫn).
 */
public class TinhDiemActivity extends AppCompatActivity {

    private static final String TAG = "A14_231A290134";

    private EditText edtDiem;
    private TextView tvKetQua;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tinh_diem);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        edtDiem = findViewById(R.id.edtDiem);
        tvKetQua = findViewById(R.id.tvKetQua);
        Button btnTinh = findViewById(R.id.btnTinh);

        btnTinh.setOnClickListener(v -> tinh());
        hienPhienBan();
    }

    /** Hiện tên phiên bản + versionCode ở cuối màn hình (tiện đối chiếu bản debug/release). */
    private void hienPhienBan() {
        TextView tvPhienBan = findViewById(R.id.tvPhienBan);
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            long ma = PackageInfoCompat.getLongVersionCode(info);
            tvPhienBan.setText(getString(R.string.phien_ban, info.versionName, ma));
        } catch (PackageManager.NameNotFoundException e) {
            Log.w(TAG, "Không đọc được thông tin phiên bản", e);
        }
    }

    private void tinh() {
        String nhap = edtDiem.getText().toString().trim();

        // Log.d chỉ xuất hiện trong Logcat, không làm phiền người dùng.
        // KHÔNG in ra stdout: nó không có nhãn, không lọc được theo TAG,
        // và bị bỏ qua ở một số thiết bị.
        Log.d(TAG, "tinh() chuỗi nhập = \"" + nhap + "\"");

        if (nhap.isEmpty()) {
            tvKetQua.setText(R.string.chua_nhap);
            Log.w(TAG, "tinh() chuỗi nhập rỗng — không có gì để tính");
            return;
        }

        List<Double> ds = new ArrayList<>();
        for (String phan : nhap.split("[,;\\s]+")) {
            if (phan.isEmpty()) continue;
            try {
                ds.add(Double.parseDouble(phan.replace(',', '.')));
            } catch (NumberFormatException e) {
                // Log.w cho cảnh báo, Log.e cho lỗi nghiêm trọng.
                // Truyền cả đối tượng e để Logcat in ra stack trace.
                Log.w(TAG, "Bỏ qua phần tử không phải số: " + phan, e);
            }
        }

        if (ds.isEmpty()) {
            tvKetQua.setText(R.string.khong_co_so_hop_le);
            Log.w(TAG, "tinh() không đọc được số nào từ chuỗi đã nhập");
            return;
        }

        double[] diem = new double[ds.size()];
        double[] trongSo = new double[ds.size()];
        for (int i = 0; i < ds.size(); i++) {
            diem[i] = ds.get(i);
            trongSo[i] = 1;   // trọng số bằng nhau
        }

        try {
            double tb = DiemUtil.trungBinhCoTrongSo(diem, trongSo);
            String loai = DiemUtil.xepLoai(tb);
            double tiLe = DiemUtil.tiLeDat(ds);

            // Đặt BREAKPOINT ở dòng dưới rồi chạy Debug để xem giá trị
            // của tb, loai, tiLe trong cửa sổ Variables.
            tvKetQua.setText(String.format(Locale.US,
                    "%s: %.2f\n%s: %s\n%s: %.1f%% (%d/%d)",
                    getString(R.string.trung_binh), tb,
                    getString(R.string.xep_loai), loai,
                    getString(R.string.ti_le_dat), tiLe,
                    DiemUtil.demDat(ds), ds.size()));

            Log.i(TAG, "Kết quả: tb=" + tb + ", loai=" + loai + ", tiLe=" + tiLe
                    + ", dat=" + DiemUtil.demDat(ds) + "/" + ds.size());
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Dữ liệu không hợp lệ", e);
            tvKetQua.setText(getString(R.string.loi_du_lieu, e.getMessage()));
        }
    }
}
