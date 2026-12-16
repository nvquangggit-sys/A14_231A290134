package vn.edu.vhu.ltdd.a14test;

import android.database.sqlite.SQLiteFullException;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Thùng rác — phần giao diện của tính năng xóa mềm.
 *
 * Vì xóa thường chỉ đặt da_xoa = 1, dữ liệu vẫn còn trong bảng. Màn hình này
 * cho phép khôi phục (đặt cờ về 0) hoặc xóa vĩnh viễn (DELETE thật).
 * Nút "Dọn sạch" xóa mọi dòng trong thùng rác bằng một giao dịch.
 */
public class TrashActivity extends AppCompatActivity implements ThungRacAdapter.OnSuKien {

    private static final String TAG = "A14_231A290134";

    private SinhVienDao dao;
    private final List<SinhVien> danhSach = new ArrayList<>();
    private ThungRacAdapter adapter;

    private RecyclerView rv;
    private TextView tvTrong, tvThongKe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trash);

        MaterialToolbar toolbar = findViewById(R.id.toolbarTrash);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dao = new SinhVienDao(this);

        rv = findViewById(R.id.rvThungRac);
        tvTrong = findViewById(R.id.tvThungRacTrong);
        tvThongKe = findViewById(R.id.tvThongKeTrash);

        adapter = new ThungRacAdapter(danhSach, this);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        napLai();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_trash, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_don_thung_rac) {
            hoiDonThungRac();
            return true;
        } else if (id == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------- sự kiện của adapter --

    @Override
    public void onKhoiPhuc(SinhVien sv) {
        int soDong;
        try {
            soDong = dao.khoiPhuc(sv.getId());
        } catch (SQLiteFullException e) {
            Log.e(TAG, "khoiPhuc id=" + sv.getId() + ": CSDL đầy", e);
            Snackbar.make(findViewById(R.id.trash_root), R.string.loi_het_bo_nho,
                    Snackbar.LENGTH_LONG).show();
            return;
        }
        Log.d(TAG, "khoiPhuc id=" + sv.getId() + " → " + soDong + " dòng");
        napLai();
        Snackbar.make(findViewById(R.id.trash_root),
                getString(R.string.da_khoi_phuc, sv.getHoTen()), Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onXoaVinhVien(SinhVien sv) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_xoa_vinh_vien_tieu_de)
                .setMessage(getString(R.string.hoi_xoa_vinh_vien_noi_dung, sv.getHoTen()))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.xoa_vinh_vien, (d, w) -> {
                    int soDong;
                    try {
                        soDong = dao.xoaVinhVien(sv.getId());
                    } catch (SQLiteFullException e) {
                        Log.e(TAG, "xoaVinhVien id=" + sv.getId() + ": CSDL đầy", e);
                        Snackbar.make(findViewById(R.id.trash_root), R.string.loi_het_bo_nho,
                                Snackbar.LENGTH_LONG).show();
                        return;
                    }
                    Log.d(TAG, "xoaVinhVien id=" + sv.getId() + " → " + soDong + " dòng");
                    napLai();
                    Snackbar.make(findViewById(R.id.trash_root),
                            getString(R.string.da_xoa_vinh_vien, sv.getHoTen()),
                            Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    private void hoiDonThungRac() {
        final int soLuong = danhSach.size();
        if (soLuong == 0) {
            Snackbar.make(findViewById(R.id.trash_root),
                    R.string.thung_rac_trong, Snackbar.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.hoi_don_tieu_de)
                .setMessage(getString(R.string.hoi_don_noi_dung, soLuong))
                .setNegativeButton(R.string.huy, null)
                .setPositiveButton(R.string.don_sach, (d, w) -> {
                    int n;
                    try {
                        n = dao.donThungRac();       // xóa vĩnh viễn, một giao dịch
                    } catch (SQLiteFullException e) {
                        Log.e(TAG, "donThungRac: CSDL đầy", e);
                        Snackbar.make(findViewById(R.id.trash_root), R.string.loi_het_bo_nho,
                                Snackbar.LENGTH_LONG).show();
                        return;
                    }
                    Log.d(TAG, "donThungRac → " + n + " dòng");
                    napLai();
                    Snackbar.make(findViewById(R.id.trash_root),
                            getString(R.string.da_don, n), Snackbar.LENGTH_SHORT).show();
                })
                .show();
    }

    private void napLai() {
        List<SinhVien> moi = dao.danhSachThungRac();
        danhSach.clear();
        danhSach.addAll(moi);
        adapter.notifyDataSetChanged();

        boolean trong = danhSach.isEmpty();
        tvTrong.setVisibility(trong ? View.VISIBLE : View.GONE);
        rv.setVisibility(trong ? View.GONE : View.VISIBLE);
        tvThongKe.setText(getString(R.string.thung_rac_thong_ke, danhSach.size()));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        dao.dong();
    }
}
