package vn.edu.vhu.ltdd.a14test;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) — nơi DUY NHẤT trong ứng dụng biết tới SQL.
 *
 * Đủ bốn tác vụ CRUD + tìm kiếm + sắp xếp + xóa mềm.
 *
 * Lab A14: các câu SQL thống kê (AVG, COUNT điểm đạt, MAX) đã được gỡ khỏi
 * lớp này. MainActivity lấy danh sách rồi gọi DiemUtil — lớp Java thuần có
 * unit test — nên phép tính không còn trốn trong câu SQL khó kiểm thử.
 * Chỉ còn demThungRac() đếm số dòng đang xóa mềm để hiện nhãn menu.
 *
 * Quy tắc xuyên suốt lớp này:
 *   - Không bao giờ nối giá trị do người dùng gõ vào câu SQL bằng dấu +.
 *     Giá trị luôn đi qua ContentValues hoặc qua dấu ? (selectionArgs).
 *   - Tên cột dùng để ORDER BY thì KHÔNG thể đặt vào dấu ?, nên phải
 *     lọc qua danh sách trắng (xem hàm cotSapXep).
 */
public class SinhVienDao {

    private static final String TAG = "A14_231A290134";

    /** Các kiểu sắp xếp mà màn hình cho phép chọn. */
    public static final int SX_HO_TEN = 0;
    public static final int SX_DIEM_GIAM = 1;
    public static final int SX_MA_SV = 2;

    /** Điều kiện "chỉ lấy dòng chưa xóa" — dùng lại ở mọi truy vấn đọc. */
    private static final String DK_CON = DbHelper.COL_DA_XOA + " = 0";
    private static final String DK_DA_XOA = DbHelper.COL_DA_XOA + " = 1";

    private final DbHelper helper;

    public SinhVienDao(Context context) {
        this.helper = new DbHelper(context.getApplicationContext());
    }

    // ---------------------------------------------------------------- CREATE

    /**
     * Thêm một sinh viên.
     *
     * Dùng insertOrThrow chứ KHÔNG dùng insert: bản insert của Android bắt
     * mọi SQLException (kể cả SQLiteFullException khi đĩa đầy) rồi trả về -1.
     * Khi đó FormActivity tưởng là trùng mã và báo sai thông báo. Với
     * insertOrThrow, lỗi đầy bộ nhớ được ném thẳng lên cho FormActivity bắt
     * và báo "Bộ nhớ đầy…"; còn trùng ma_sv (SQLiteConstraintException) vẫn
     * trả về -1 như cũ.
     *
     * @return id SQLite vừa cấp, hoặc -1 nếu vi phạm ràng buộc (trùng ma_sv).
     */
    public long themMoi(SinhVien sv) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            long id = db.insertOrThrow(DbHelper.TABLE, null, toContentValues(db, sv));
            if (id != -1) sv.setId(id);
            return id;
        } catch (SQLiteConstraintException e) {
            Log.w(TAG, "themMoi: vi phạm ràng buộc (trùng mã?)", e);
            return -1;
        }
    }

    // ------------------------------------------------------------------ READ

    /**
     * Danh sách đang dùng (chưa xóa), có lọc theo từ khóa và sắp xếp.
     *
     * @param tuKhoa     null hoặc rỗng = lấy hết; nếu có thì tìm trong họ tên, mã SV và lớp
     * @param kieuSapXep một trong các hằng SX_*
     */
    public List<SinhVien> danhSach(String tuKhoa, int kieuSapXep) {
        SQLiteDatabase db = helper.getReadableDatabase();

        String dieuKien = DK_CON;
        String[] thamSo = null;

        if (!TextUtils.isEmpty(tuKhoa)) {
            // LIKE '%abc%' — dấu % là ký tự đại diện của SQL.
            // Chuỗi '%' + tuKhoa + '%' nằm trong THAM SỐ, không nằm trong câu lệnh,
            // nên người dùng gõ dấu nháy đơn cũng không phá được câu SQL.
            dieuKien = "(" + DbHelper.COL_HO_TEN + " LIKE ? OR "
                    + DbHelper.COL_MA_SV + " LIKE ? OR "
                    + DbHelper.COL_LOP + " LIKE ?) AND " + DK_CON;
            String mau = "%" + tuKhoa.trim() + "%";
            thamSo = new String[]{mau, mau, mau};
        }

        Cursor c = db.query(DbHelper.TABLE, null, dieuKien, thamSo,
                null, null, cotSapXep(kieuSapXep));
        try {
            return docTatCa(c);
        } finally {
            c.close();
        }
    }

    /** Danh sách đang nằm trong thùng rác, mới xóa trước hiện trước. */
    public List<SinhVien> danhSachThungRac() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, null, DK_DA_XOA, null,
                null, null, DbHelper.COL_ID + " DESC");
        try {
            return docTatCa(c);
        } finally {
            c.close();
        }
    }

    /** Lấy đúng một sinh viên (chưa xóa) theo id; trả về null nếu không có. */
    public SinhVien layTheoId(long id) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, null,
                DbHelper.COL_ID + " = ? AND " + DK_CON,
                new String[]{String.valueOf(id)},
                null, null, null);
        try {
            List<SinhVien> ds = docTatCa(c);
            return ds.isEmpty() ? null : ds.get(0);
        } finally {
            c.close();
        }
    }

    /**
     * true nếu mã sinh viên đã tồn tại ở một dòng KHÁC dòng đang sửa.
     *
     * Cố ý KHÔNG lọc da_xoa: ràng buộc UNIQUE của bảng vẫn tính cả dòng
     * trong thùng rác, nên phải kiểm tra giống hệt CSDL.
     * Khi thêm mới, truyền idDangSua = -1 (không có dòng nào mang id đó).
     */
    public boolean trungMaSv(String maSv, long idDangSua) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, new String[]{DbHelper.COL_ID},
                DbHelper.COL_MA_SV + " = ? AND " + DbHelper.COL_ID + " <> ?",
                new String[]{maSv, String.valueOf(idDangSua)},
                null, null, null);
        try {
            return c.getCount() > 0;
        } finally {
            c.close();
        }
    }

    /** true nếu mã sinh viên đó đang nằm trong thùng rác (để báo lỗi rõ hơn). */
    public boolean maSvNamTrongThungRac(String maSv) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.query(DbHelper.TABLE, new String[]{DbHelper.COL_ID},
                DbHelper.COL_MA_SV + " = ? AND " + DK_DA_XOA,
                new String[]{maSv}, null, null, null);
        try {
            return c.getCount() > 0;
        } finally {
            c.close();
        }
    }

    /**
     * Số dòng đang nằm trong thùng rác (da_xoa = 1) — dùng cho nhãn menu
     * "Thùng rác (n)". Các phép thống kê điểm đã chuyển sang DiemUtil.
     */
    public int demThungRac() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + DbHelper.TABLE +
                " WHERE " + DK_DA_XOA, null);
        try {
            return c.moveToFirst() ? c.getInt(0) : 0;
        } finally {
            c.close();
        }
    }

    // ---------------------------------------------------------------- UPDATE

    /**
     * Cập nhật theo id.
     * @return số dòng bị ảnh hưởng. 0 nghĩa là KHÔNG có dòng nào khớp id —
     *         thường là dấu hiệu bạn quên gán id cho đối tượng.
     */
    public int capNhat(SinhVien sv) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(DbHelper.TABLE, toContentValues(db, sv),
                DbHelper.COL_ID + " = ?", new String[]{String.valueOf(sv.getId())});
    }

    // ---------------------------------------------------------------- DELETE

    /**
     * Xóa MỀM: không xóa dòng khỏi bảng, chỉ đặt da_xoa = 1.
     *
     * Nhờ vậy thao tác Hoàn tác chỉ là đặt cờ về 0 — dòng giữ nguyên id,
     * khác hẳn cách chèn lại (SQLite sẽ cấp id mới).
     *
     * @return số dòng đã đổi (0 hoặc 1).
     */
    public int xoa(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_DA_XOA, 1);
        return db.update(DbHelper.TABLE, v,
                DbHelper.COL_ID + " = ? AND " + DK_CON,
                new String[]{String.valueOf(id)});
    }

    /** Khôi phục một dòng từ thùng rác. @return số dòng đã đổi (0 hoặc 1). */
    public int khoiPhuc(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_DA_XOA, 0);
        return db.update(DbHelper.TABLE, v,
                DbHelper.COL_ID + " = ? AND " + DK_DA_XOA,
                new String[]{String.valueOf(id)});
    }

    /** Xóa VĨNH VIỄN một dòng — chỉ cho phép khi dòng đã nằm trong thùng rác. */
    public int xoaVinhVien(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(DbHelper.TABLE,
                DbHelper.COL_ID + " = ? AND " + DK_DA_XOA,
                new String[]{String.valueOf(id)});
    }

    /**
     * Xóa mềm nhiều dòng trong MỘT giao dịch.
     *
     * Không có giao dịch, 50 lần update là 50 lần ghi xuống ổ đĩa — chậm thấy rõ.
     * Có giao dịch, SQLite ghi một lần duy nhất ở setTransactionSuccessful + endTransaction.
     * Nếu giữa chừng có lỗi, toàn bộ bị hủy — không có chuyện xóa được nửa chừng.
     */
    public int xoaNhieu(List<Long> dsId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int tong = 0;
        db.beginTransaction();
        try {
            for (Long id : dsId) {
                ContentValues v = new ContentValues();
                v.put(DbHelper.COL_DA_XOA, 1);
                tong += db.update(DbHelper.TABLE, v,
                        DbHelper.COL_ID + " = ? AND " + DK_CON,
                        new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();   // KHÔNG gọi dòng này = hủy toàn bộ
        } finally {
            db.endTransaction();
        }
        return tong;
    }

    /** Khôi phục nhiều dòng trong một giao dịch (nút Hoàn tác của "Xóa tất cả"). */
    public int khoiPhucNhieu(List<Long> dsId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int tong = 0;
        db.beginTransaction();
        try {
            for (Long id : dsId) {
                ContentValues v = new ContentValues();
                v.put(DbHelper.COL_DA_XOA, 0);
                tong += db.update(DbHelper.TABLE, v,
                        DbHelper.COL_ID + " = ? AND " + DK_DA_XOA,
                        new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return tong;
    }

    /**
     * Dọn sạch thùng rác: xóa vĩnh viễn mọi dòng da_xoa = 1 trong một giao dịch.
     * @return số dòng đã xóa thật khỏi bảng.
     */
    public int donThungRac() {
        SQLiteDatabase db = helper.getWritableDatabase();
        int tong = 0;
        db.beginTransaction();
        try {
            tong = db.delete(DbHelper.TABLE, DK_DA_XOA, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return tong;
    }

    /** Đóng kết nối khi Activity không dùng nữa. */
    public void dong() {
        helper.close();
    }

    // ------------------------------------------------------------- nội bộ ---

    /**
     * Chuyển đối tượng thành ContentValues.
     * Có tham số db vì cần tra bảng lop để lấy lop_id (NC3 của A12).
     */
    private ContentValues toContentValues(SQLiteDatabase db, SinhVien sv) {
        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_MA_SV, sv.getMaSv());
        v.put(DbHelper.COL_HO_TEN, sv.getHoTen());
        v.put(DbHelper.COL_DIEM, sv.getDiem());
        v.put(DbHelper.COL_EMAIL, sv.getEmail());   // null cũng hợp lệ

        String lop = sv.getLop() == null ? null : sv.getLop().trim();
        if (lop == null || lop.isEmpty()) {
            v.putNull(DbHelper.COL_LOP);
            v.putNull(DbHelper.COL_LOP_ID);
        } else {
            v.put(DbHelper.COL_LOP, lop);
            long lopId = layHoacTaoLop(db, lop);
            if (lopId != -1) v.put(DbHelper.COL_LOP_ID, lopId);
        }
        return v;
    }

    /** Tìm lớp theo tên, chưa có thì tạo mới — trả về khóa ngoại lop_id. */
    private long layHoacTaoLop(SQLiteDatabase db, String tenLop) {
        Cursor c = db.query(DbHelper.TABLE_LOP, new String[]{DbHelper.COL_LOP_PK},
                DbHelper.COL_TEN_LOP + " = ?", new String[]{tenLop},
                null, null, null);
        try {
            if (c.moveToFirst()) return c.getLong(0);
        } finally {
            c.close();
        }

        ContentValues v = new ContentValues();
        v.put(DbHelper.COL_TEN_LOP, tenLop);
        long id = db.insert(DbHelper.TABLE_LOP, null, v);
        if (id != -1) return id;

        // Hiếm: một tiến trình khác vừa chèn cùng tên lớp → đọc lại.
        Cursor lai = db.query(DbHelper.TABLE_LOP, new String[]{DbHelper.COL_LOP_PK},
                DbHelper.COL_TEN_LOP + " = ?", new String[]{tenLop}, null, null, null);
        try {
            return lai.moveToFirst() ? lai.getLong(0) : -1;
        } finally {
            lai.close();
        }
    }

    /**
     * Danh sách trắng cho ORDER BY.
     *
     * Dấu ? của SQLite chỉ thay được GIÁ TRỊ, không thay được TÊN CỘT.
     * Vì vậy tên cột phải do chính ta quyết định, không bao giờ lấy
     * thẳng chuỗi người dùng gõ vào — nếu không là mở cửa cho SQL injection.
     */
    private String cotSapXep(int kieu) {
        switch (kieu) {
            case SX_DIEM_GIAM: return DbHelper.COL_DIEM + " DESC";
            case SX_MA_SV:     return DbHelper.COL_MA_SV + " ASC";
            case SX_HO_TEN:
            default:           return DbHelper.COL_HO_TEN + " COLLATE NOCASE ASC";
        }
    }

    private List<SinhVien> docTatCa(Cursor c) {
        List<SinhVien> ds = new ArrayList<>();
        int iId = c.getColumnIndexOrThrow(DbHelper.COL_ID);
        int iMa = c.getColumnIndexOrThrow(DbHelper.COL_MA_SV);
        int iTen = c.getColumnIndexOrThrow(DbHelper.COL_HO_TEN);
        int iLop = c.getColumnIndexOrThrow(DbHelper.COL_LOP);
        int iDiem = c.getColumnIndexOrThrow(DbHelper.COL_DIEM);
        int iMail = c.getColumnIndexOrThrow(DbHelper.COL_EMAIL);
        int iLopId = c.getColumnIndexOrThrow(DbHelper.COL_LOP_ID);
        int iXoa = c.getColumnIndexOrThrow(DbHelper.COL_DA_XOA);

        while (c.moveToNext()) {
            ds.add(new SinhVien(
                    c.getLong(iId),
                    c.getString(iMa),
                    c.getString(iTen),
                    c.isNull(iLop) ? null : c.getString(iLop),
                    c.getDouble(iDiem),
                    c.isNull(iMail) ? null : c.getString(iMail),
                    c.isNull(iLopId) ? -1 : c.getLong(iLopId),
                    c.getInt(iXoa) != 0));
        }
        return ds;
    }
}
