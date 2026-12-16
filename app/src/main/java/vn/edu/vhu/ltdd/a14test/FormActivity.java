package vn.edu.vhu.ltdd.a14test;

import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteFullException;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * MỘT màn hình dùng cho CẢ hai việc: thêm mới và sửa.
 *
 * Phân biệt bằng dữ liệu nhận qua Intent:
 *   - không có EXTRA_SINH_VIEN  → đang thêm mới
 *   - có EXTRA_SINH_VIEN        → đang sửa dòng đó
 *
 * Lab A14: toàn bộ luật kiểm tra dữ liệu đã chuyển sang ValidateUtil (lớp Java
 * thuần, có unit test). Activity chỉ còn: lấy chuỗi từ ô nhập → gọi
 * ValidateUtil → setError nếu có lỗi → ghi CSDL. Đúng nguyên tắc
 * "Activity chỉ làm ba việc" của hướng dẫn.
 */
public class FormActivity extends AppCompatActivity {

    private static final String TAG = "A14_231A290134";

    public static final String EXTRA_SINH_VIEN = "extra_sinh_vien";

    /** Hàm tiện ích để màn hình gọi không phải nhớ tên khóa Intent. */
    public static Intent intentThemMoi(Context ctx) {
        return new Intent(ctx, FormActivity.class);
    }

    public static Intent intentSua(Context ctx, SinhVien sv) {
        Intent i = new Intent(ctx, FormActivity.class);
        i.putExtra(EXTRA_SINH_VIEN, sv);
        return i;
    }

    private SinhVienDao dao;
    private SinhVien dangSua;          // null = thêm mới

    private EditText edtMaSv, edtHoTen, edtLop, edtDiem, edtEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_form);

        // Keyboard có thể che ô cuối: cộng thêm chiều cao bàn phím (IME) vào padding dưới.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.form_root), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        dao = new SinhVienDao(this);

        edtMaSv = findViewById(R.id.edtMaSv);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtLop = findViewById(R.id.edtLop);
        edtDiem = findViewById(R.id.edtDiem);
        edtEmail = findViewById(R.id.edtEmail);
        TextView tvTieuDe = findViewById(R.id.tvTieuDe);
        Button btnLuu = findViewById(R.id.btnLuu);
        Button btnHuy = findViewById(R.id.btnHuy);

        // getSerializableExtra(String) bị đánh dấu lỗi thời từ API 33, nhưng bản
        // hai tham số lại chỉ có từ API 33. minSdk của môn là 24 nên ta dùng bản cũ.
        Object nhan = getIntent().getSerializableExtra(EXTRA_SINH_VIEN);
        if (nhan instanceof SinhVien) {
            dangSua = (SinhVien) nhan;
            tvTieuDe.setText(R.string.tieu_de_sua);
            btnLuu.setText(R.string.nut_cap_nhat);
            dienLenMan(dangSua);
            Log.d(TAG, "onCreate: mở form SỬA id=" + dangSua.getId() + ", mã=" + dangSua.getMaSv());
        } else {
            tvTieuDe.setText(R.string.tieu_de_them);
            btnLuu.setText(R.string.nut_them);
            Log.d(TAG, "onCreate: mở form THÊM MỚI");
        }

        btnLuu.setOnClickListener(v -> luu());
        btnHuy.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void dienLenMan(SinhVien sv) {
        edtMaSv.setText(sv.getMaSv());
        edtHoTen.setText(sv.getHoTen());
        edtLop.setText(sv.getLop());
        // Dùng String.valueOf (không dùng diemHienThi %.1f) để không làm tròn
        // điểm 2 chữ số (ví dụ 8.55) khi mở form sửa rồi bấm Cập nhật.
        edtDiem.setText(String.valueOf(sv.getDiem()));
        edtEmail.setText(sv.getEmail() == null ? "" : sv.getEmail());
    }

    /**
     * Kiểm tra dữ liệu rồi ghi xuống CSDL.
     *
     * Luật kiểm tra nằm trong ValidateUtil (trả về thông báo lỗi hoặc null).
     * Mọi lỗi đều báo bằng setError ngay trên ô nhập sai và đặt con trỏ vào đó.
     */
    private void luu() {
        String maSv = edtMaSv.getText().toString().trim();
        String hoTen = edtHoTen.getText().toString().trim();
        String lop = edtLop.getText().toString().trim();
        String sDiem = edtDiem.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();

        // ---- Lớp 2: luật nghiệp vụ thuần Java, đã có unit test ở ValidateUtilTest ----
        String loi = ValidateUtil.kiemTraMaSv(maSv);
        if (loi != null) { baoLoi(edtMaSv, loi); return; }

        loi = ValidateUtil.kiemTraHoTen(hoTen);
        if (loi != null) { baoLoi(edtHoTen, loi); return; }

        loi = ValidateUtil.kiemTraDiem(sDiem);
        if (loi != null) { baoLoi(edtDiem, loi); return; }

        loi = ValidateUtil.kiemTraEmail(email);
        if (loi != null) { baoLoi(edtEmail, loi); return; }

        double diem = ValidateUtil.docDiem(sDiem);
        Log.d(TAG, "luu(): dữ liệu hợp lệ, mã=" + maSv + ", điểm=" + diem
                + ", chế độ=" + (dangSua == null ? "THÊM" : "SỬA id=" + dangSua.getId()));

        long idHienTai = (dangSua == null) ? -1 : dangSua.getId();

        // Kiểm tra trùng mã TRƯỚC khi ghi, để báo lỗi ngay trên ô nhập.
        // (Ràng buộc UNIQUE trong CSDL vẫn là lớp chặn cuối cùng.)
        if (dao.trungMaSv(maSv, idHienTai)) {
            String thongBao = dao.maSvNamTrongThungRac(maSv)
                    ? getString(R.string.loi_ma_trung_thung_rac)
                    : getString(R.string.loi_ma_trung);
            Log.w(TAG, "luu(): trùng mã " + maSv);
            baoLoi(edtMaSv, thongBao);
            return;
        }

        String emailLuu = email.isEmpty() ? null : email;

        if (dangSua == null) {
            SinhVien moi = new SinhVien(maSv, hoTen, lop, diem, emailLuu);
            long id;
            try {
                id = dao.themMoi(moi);
            } catch (SQLiteFullException e) {
                // Lớp chặn cuối: đĩa đầy → báo lỗi thân thiện thay vì crash.
                Log.e(TAG, "luu(): CSDL đầy khi thêm mới", e);
                baoLoi(edtMaSv, getString(R.string.loi_het_bo_nho));
                return;
            }
            if (id == -1) {
                baoLoi(edtMaSv, getString(R.string.loi_ma_trung));
                return;
            }
        } else {
            dangSua.setMaSv(maSv);
            dangSua.setHoTen(hoTen);
            dangSua.setLop(lop);
            dangSua.setDiem(diem);
            dangSua.setEmail(emailLuu);
            int soDong;
            try {
                soDong = dao.capNhat(dangSua);
            } catch (SQLiteFullException e) {
                Log.e(TAG, "luu(): CSDL đầy khi cập nhật id=" + dangSua.getId(), e);
                baoLoi(edtMaSv, getString(R.string.loi_het_bo_nho));
                return;
            }
            if (soDong == 0) {
                // Không có dòng nào khớp id — bản ghi đã bị xóa ở nơi khác.
                baoLoi(edtMaSv, getString(R.string.loi_khong_con));
                return;
            }
        }

        setResult(RESULT_OK);
        finish();
    }

    private void baoLoi(EditText o, String thongBao) {
        o.setError(thongBao);
        o.requestFocus();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.dong();
    }
}
