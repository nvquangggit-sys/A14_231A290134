package vn.edu.vhu.ltdd.a14test;

import android.content.Intent;
import android.database.sqlite.SQLiteFullException;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Lab A14 — Gỡ lỗi, kiểm thử & đóng gói ứng dụng (tiếp nối A13).
 *
 * Màn hình chính chỉ lo giao diện và điều phối. Mọi câu SQL nằm trong
 * SinhVienDao; mọi phép tính thống kê (trung bình, số đạt, điểm cao nhất,
 * tỉ lệ đạt, xếp loại) nằm trong DiemUtil — lớp Java thuần, test được trên
 * máy tính. Màn hình này không có SELECT / UPDATE / DELETE và không tự tính
 * điểm trung bình.
 */
public class MainActivity extends AppCompatActivity implements SinhVienAdapter.OnSuKien {

    private static final String TAG = "A14_231A290134";

    private static final String KEY_TU_KHOA = "tu_khoa";
    private static final String KEY_SAP_XEP = "kieu_sap_xep";

    private SinhVienDao dao;
    private final List<SinhVien> danhSach = new ArrayList<>();
    private SinhVienAdapter adapter;

    private RecyclerView rv;
    private TextView tvTrong, tvThongKe;

    private String tuKhoa = "";
    private int kieuSapXep = SinhVienDao.SX_HO_TEN;

    /**
     * Cờ tạm khi khôi phục ô tìm kiếm sau khi xoay máy. expandActionView()
     * làm SearchView xóa trắng ô nhập (bắn onQueryTextChange("")), nên phải
     * bỏ qua callback đó để không ghi đè từ khóa vừa khôi phục.
     */
    private boolean dangKhoiPhuc = false;

    /**
     * Activity Result API (đã học ở A5): đăng ký MỘT LẦN khi khai báo trường,
     * dùng lại cho cả thêm mới lẫn sửa. Khi màn hình Form đóng với RESULT_OK
     * thì báo đã lưu; danh sách được nạp lại trong onResume.
     */
    private final ActivityResultLauncher<Intent> moForm =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), kq -> {
                if (kq.getResultCode() == RESULT_OK) {
                    Snackbar.make(findViewById(R.id.main), R.string.da_luu,
                            Snackbar.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        // Khôi phục từ khóa + kiểu sắp xếp sau khi xoay máy.
        if (savedInstanceState != null) {
            tuKhoa = savedInstanceState.getString(KEY_TU_KHOA, "");
            kieuSapXep = savedInstanceState.getInt(KEY_SAP_XEP, SinhVienDao.SX_HO_TEN);
        }

        // Template Empty Views Activity dùng theme NoActionBar, nên phải tự
        // khai báo Toolbar làm thanh hành động. Thiếu dòng này thì menu
        // (ô tìm kiếm, sắp xếp) KHÔNG hiện ra dù onCreateOptionsMenu vẫn chạy.
        setSupportActionBar(findViewById(R.id.toolbar));

        dao = new SinhVienDao(this);

        rv = findViewById(R.id.rvSinhVien);
        tvTrong = findViewById(R.id.tvTrong);
        tvThongKe = findViewById(R.id.tvThongKe);
        FloatingActionButton fab = findViewById(R.id.fabThem);

        adapter = new SinhVienAdapter(danhSach, this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rv.setAdapter(adapter);

        fab.setOnClickListener(v -> moForm.launch(FormActivity.intentThemMoi(this)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Nạp lại mỗi lần quay về: dữ liệu có thể đã đổi ở Form hoặc Thùng rác.
        napLai();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_TU_KHOA, tuKhoa);
        outState.putInt(KEY_SAP_XEP, kieuSapXep);
    }

    // ------------------------------------------------------------- menu ----

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        // SearchView nằm trong thanh công cụ. Lấy ra từ MenuItem để gắn sự kiện.
        MenuItem mTim = menu.findItem(R.id.action_tim);
        SearchView sv = (SearchView) mTim.getActionView();
        if (sv != null) {
            sv.setQueryHint(getString(R.string.goi_y_tim));
            sv.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    return false;   // false = để hệ thống đóng bàn phím như bình thường
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    if (dangKhoiPhuc) return true;
                    tuKhoa = newText;   // lọc ngay khi gõ
                    napLai();
                    return true;
                }
            });

            // Sau khi xoay máy, khôi phục cả từ khóa đang gõ dở. Phải chép ra
            // biến tạm trước khi expandActionView(): hàm đó xóa trắng ô tìm.
            if (!tuKhoa.isEmpty()) {
                final String tuKhoaKhoiPhuc = tuKhoa;
                dangKhoiPhuc = true;
                mTim.expandActionView();
                dangKhoiPhuc = false;
                sv.setQuery(tuKhoaKhoiPhuc, false);
            }
        }
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        MenuItem mThungRac = menu.findItem(R.id.action_thung_rac);
        if (mThungRac != null && dao != null) {
            mThungRac.setTitle(getString(R.string.thung_rac_co_so, dao.demThungRac()));
        }
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        // Từ AGP 8, R.id KHÔNG còn là hằng số nên không dùng switch-case được nữa.
        if (id == R.id.action_sx_ten) {
            kieuSapXep = SinhVienDao.SX_HO_TEN;
            napLai();
            return true;
        } else if (id == R.id.action_sx_diem) {
            kieuSapXep = SinhVienDao.SX_DIEM_GIAM;
            napLai();
            return true;
        } else if (id == R.id.action_sx_ma) {
            kieuSapXep = SinhVienDao.SX_MA_SV;
            napLai();
            return true;
        } else if (id == R.id.action_thung_rac) {
            startActivity(new Intent(this, TrashActivity.class));
            return true;
        } else if (id == R.id.action_tinh_diem) {
            startActivity(new Intent(this, TinhDiemActivity.class));
            return true;
        } else if (id == R.id.action_xuat_csv) {
            xuatCsv();
            return true;
        } else if (id == R.id.action_xoa_het) {
            hoiXoaHet();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------- sự kiện của adapter --

    @Override
    public void onBam(SinhVien sv) {
        moForm.launch(FormActivity.intentSua(this, sv));
    }

    @Override
    public void onBamGiu(SinhVien sv) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_tieu_de)
                .setMessage(getString(R.string.hoi_xoa_noi_dung, sv.getHoTen()))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa, (d, w) -> xoaCoHoanTac(sv))
                .show();
    }

    /**
     * Xóa mềm + Hoàn tác.
     *
     * Nhờ cột da_xoa, dòng không bị xóa khỏi bảng: Hoàn tác chỉ là đặt cờ
     * về 0, nên bản ghi giữ nguyên id và toàn bộ nội dung — khác cách chèn lại
     * (SQLite sẽ cấp id mới).
     */
    private void xoaCoHoanTac(SinhVien sv) {
        int soDong;
        try {
            soDong = dao.xoa(sv.getId());
        } catch (SQLiteFullException e) {
            Log.e(TAG, "xoa mềm id=" + sv.getId() + ": CSDL đầy", e);
            Snackbar.make(findViewById(R.id.main), R.string.loi_het_bo_nho,
                    Snackbar.LENGTH_LONG).show();
            return;
        }
        Log.d(TAG, "xoa mềm id=" + sv.getId() + " → " + soDong + " dòng");
        napLai();

        Snackbar.make(findViewById(R.id.main),
                        getString(R.string.da_xoa, sv.getHoTen()), Snackbar.LENGTH_LONG)
                .setAction(R.string.hoan_tac, v -> {
                    int kq = dao.khoiPhuc(sv.getId());
                    napLai();
                    if (kq == 0) {
                        Snackbar.make(findViewById(R.id.main),
                                R.string.loi_khong_con, Snackbar.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void hoiXoaHet() {
        if (danhSach.isEmpty()) {
            Snackbar.make(findViewById(R.id.main),
                    R.string.khong_co_gi_de_xoa, Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Chụp lại danh sách id trước khi xóa, để nút Hoàn tác biết cần khôi phục gì.
        final List<Long> ids = new ArrayList<>();
        for (SinhVien sv : danhSach) ids.add(sv.getId());
        final int soLuong = ids.size();

        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_het_tieu_de)
                .setMessage(getString(R.string.hoi_xoa_het_noi_dung, soLuong))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa_het_nut, (d, w) -> {
                    int n;
                    try {
                        n = dao.xoaNhieu(ids);          // một giao dịch duy nhất
                    } catch (SQLiteFullException e) {
                        Log.e(TAG, "xoaNhieu: CSDL đầy", e);
                        Snackbar.make(findViewById(R.id.main), R.string.loi_het_bo_nho,
                                Snackbar.LENGTH_LONG).show();
                        return;
                    }
                    napLai();
                    Snackbar.make(findViewById(R.id.main),
                                    getString(R.string.da_xoa_n, n), Snackbar.LENGTH_LONG)
                            .setAction(R.string.hoan_tac, v -> {
                                dao.khoiPhucNhieu(ids);      // giao dịch theo chiều ngược lại
                                napLai();
                            })
                            .show();
                })
                .show();
    }

    /** Xuất danh sách đang hiển thị ra CSV UTF-8 (có BOM) trong thư mục riêng của app. */
    private void xuatCsv() {
        if (danhSach.isEmpty()) {
            Snackbar.make(findViewById(R.id.main),
                    R.string.khong_co_gi_de_xuat, Snackbar.LENGTH_SHORT).show();
            return;
        }
        try {
            File f = XuatCsv.xuat(this, danhSach);
            Log.i(TAG, "Đã xuất CSV " + danhSach.size() + " dòng: " + f.getAbsolutePath());
            new AlertDialog.Builder(this)
                    .setTitle(R.string.csv_xong_tieu_de)
                    .setMessage(getString(R.string.csv_xong_noi_dung, danhSach.size(),
                            f.getAbsolutePath()))
                    .setPositiveButton(R.string.dong, null)
                    .show();
        } catch (IOException e) {
            Log.e(TAG, "Xuất CSV thất bại", e);
            Snackbar.make(findViewById(R.id.main),
                    getString(R.string.csv_loi, e.getMessage()), Snackbar.LENGTH_LONG).show();
        }
    }

    // ----------------------------------------------------------- nạp lại ---

    /** Đọc lại từ CSDL theo từ khóa + kiểu sắp xếp hiện tại, rồi vẽ lại màn hình. */
    private void napLai() {
        List<SinhVien> moi = dao.danhSach(tuKhoa, kieuSapXep);
        danhSach.clear();
        danhSach.addAll(moi);
        adapter.notifyDataSetChanged();

        boolean trong = danhSach.isEmpty();
        tvTrong.setVisibility(trong ? View.VISIBLE : View.GONE);
        rv.setVisibility(trong ? View.GONE : View.VISIBLE);
        tvTrong.setText(tuKhoa.isEmpty() ? R.string.chua_co_du_lieu : R.string.khong_tim_thay);

        // Thống kê toàn CSDL (không phụ thuộc từ khóa tìm kiếm): lấy danh sách
        // chưa xóa rồi giao cho DiemUtil — lớp Java thuần đã có unit test.
        List<SinhVien> tatCa = dao.danhSach("", SinhVienDao.SX_HO_TEN);
        List<Double> dsDiem = new ArrayList<>();
        for (SinhVien sv : tatCa) dsDiem.add(sv.getDiem());

        double tbSo = DiemUtil.trungBinh(dsDiem);
        String tb = String.format(Locale.US, "%.2f", tbSo);
        String caoNhat = String.format(Locale.US, "%.1f", DiemUtil.diemCaoNhat(dsDiem));
        tvThongKe.setText(getString(R.string.thong_ke,
                dsDiem.size(), tb, DiemUtil.demDat(dsDiem), caoNhat, dao.demThungRac()));

        // Log.d: đủ dữ liệu để đối chiếu với màn hình khi cần gỡ lỗi.
        String loai = (tbSo >= 0 && tbSo <= 10) ? DiemUtil.xepLoai(tbSo) : "?";
        Log.d(TAG, "napLai: từ khóa=\"" + tuKhoa + "\", hiển thị " + danhSach.size()
                + " dòng; toàn CSDL: " + dsDiem.size() + " SV, tb=" + tb + " (" + loai
                + "), đạt=" + DiemUtil.demDat(dsDiem)
                + " (" + DiemUtil.tiLeDat(dsDiem) + "%), cao nhất=" + caoNhat);

        // Số đếm trên mục "Thùng rác" được cập nhật trong onPrepareOptionsMenu,
        // mỗi lần người dùng mở menu — không gọi invalidateOptionsMenu() ở đây,
        // vì làm vậy sẽ đóng ô tìm kiếm sau mỗi ký tự gõ.
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.dong();
    }
}
