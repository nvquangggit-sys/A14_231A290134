package vn.edu.vhu.ltdd.a14test;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

/**
 * Lớp quản lý tệp cơ sở dữ liệu — mang nguyên DbHelper của A13 sang A14.
 *
 * Lab A14 không đổi cấu trúc CSDL: vẫn bản 4 với cột da_xoa cho xóa mềm,
 * onUpgrade dùng ALTER TABLE để giữ dữ liệu. A14 chỉ đóng gói lại ứng dụng
 * dưới applicationId mới và thêm lớp kiểm thử / gỡ lỗi xung quanh nó.
 *
 * Tệp nằm ở /data/data/<applicationId>/databases/quanlysv.db
 *   - bản release: vn.edu.vhu.ltdd.a14test
 *   - bản debug  : vn.edu.vhu.ltdd.a14test.debug (nhờ applicationIdSuffix)
 *
 * Lịch sử phiên bản:
 *   v1 - bảng sinh_vien cơ bản.
 *   v2 - NC4 của A12: thêm cột email.
 *   v3 - NC3 của A12: thêm bảng lop và cột lop_id.
 *   v4 - A13: thêm cột da_xoa (xóa mềm) + chỉ mục.
 */
public class DbHelper extends SQLiteOpenHelper {

    private static final String TAG = "A14_231A290134";

    public static final String DB_NAME = "quanlysv.db";
    public static final int DB_VERSION = 4;   // A12 là 3 → A13 là 4

    public static final String TABLE = "sinh_vien";
    public static final String COL_ID = "id";
    public static final String COL_MA_SV = "ma_sv";
    public static final String COL_HO_TEN = "ho_ten";
    public static final String COL_LOP = "lop";
    public static final String COL_DIEM = "diem";
    public static final String COL_EMAIL = "email";       // thêm ở v2
    public static final String COL_LOP_ID = "lop_id";     // thêm ở v3
    public static final String COL_DA_XOA = "da_xoa";     // thêm ở v4

    public static final String TABLE_LOP = "lop";
    public static final String COL_LOP_PK = "id";
    public static final String COL_TEN_LOP = "ten_lop";

    public static final String IDX_DA_XOA = "idx_sinh_vien_da_xoa";

    /** Câu lệnh tạo bảng sinh_vien ở phiên bản mới nhất (v4). */
    private static final String SQL_CREATE_SINH_VIEN =
            "CREATE TABLE " + TABLE + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MA_SV + " TEXT NOT NULL UNIQUE, " +   // UNIQUE: không cho trùng MSSV
                    COL_HO_TEN + " TEXT NOT NULL, " +
                    COL_LOP + " TEXT, " +
                    COL_DIEM + " REAL DEFAULT 0, " +
                    COL_EMAIL + " TEXT, " +
                    COL_LOP_ID + " INTEGER, " +
                    COL_DA_XOA + " INTEGER NOT NULL DEFAULT 0)";

    /** Bảng lớp thứ hai (NC3 của A12) — vẫn giữ để lịch sử nâng cấp liền mạch. */
    private static final String SQL_CREATE_LOP =
            "CREATE TABLE " + TABLE_LOP + " (" +
                    COL_LOP_PK + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TEN_LOP + " TEXT NOT NULL UNIQUE)";

    /** Chỉ mục cho cột da_xoa: mọi truy vấn danh sách đều lọc theo cột này. */
    private static final String SQL_CREATE_INDEX =
            "CREATE INDEX IF NOT EXISTS " + IDX_DA_XOA +
                    " ON " + TABLE + " (" + COL_DA_XOA + ")";

    public DbHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /** Chỉ chạy khi máy CHƯA có tệp .db — tức là người cài app lần đầu. */
    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: tạo bảng " + TABLE_LOP + " và " + TABLE + " (bản " + DB_VERSION + ")");
        db.execSQL(SQL_CREATE_LOP);
        db.execSQL(SQL_CREATE_SINH_VIEN);
        db.execSQL(SQL_CREATE_INDEX);
        themDuLieuMau(db);
    }

    /**
     * Chạy khi máy ĐÃ có tệp .db bản cũ và DB_VERSION vừa tăng.
     *
     * Viết dạng nhiều bậc thang (if oldVersion < n) để một máy đang ở bản 1
     * sẽ chạy lần lượt tất cả các bước nâng cấp cho tới bản mới nhất.
     * Tuyệt đối không DROP TABLE ở đây: người dùng cập nhật app không được mất dữ liệu.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onUpgrade " + oldVersion + " → " + newVersion);

        if (oldVersion < 2) {
            // v1 → v2 (NC4 của A12): thêm cột email.
            // Cột thêm vào phải cho phép NULL hoặc có DEFAULT, vì các dòng cũ
            // chưa có giá trị cho nó.
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_EMAIL + " TEXT");
            Log.d(TAG, "  · đã thêm cột " + COL_EMAIL);
        }

        if (oldVersion < 3) {
            // v2 → v3 (NC3 của A12): bảng lop + cột lop_id, sau đó chuyển dữ liệu cũ sang.
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_LOP + " (" +
                    COL_LOP_PK + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TEN_LOP + " TEXT NOT NULL UNIQUE)");
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_LOP_ID + " INTEGER");

            db.execSQL("INSERT OR IGNORE INTO " + TABLE_LOP + " (" + COL_TEN_LOP + ") " +
                    "SELECT DISTINCT " + COL_LOP + " FROM " + TABLE +
                    " WHERE " + COL_LOP + " IS NOT NULL AND " + COL_LOP + " <> ''");

            db.execSQL("UPDATE " + TABLE + " SET " + COL_LOP_ID + " = " +
                    "(SELECT " + COL_LOP_PK + " FROM " + TABLE_LOP +
                    " WHERE " + COL_TEN_LOP + " = " + TABLE + "." + COL_LOP + ")");
            Log.d(TAG, "  · đã thêm bảng " + TABLE_LOP + " và cột " + COL_LOP_ID);
        }

        if (oldVersion < 4) {
            // v3 → v4 (A13): thêm cột da_xoa cho tính năng xóa mềm.
            // NOT NULL DEFAULT 0 là bắt buộc: các dòng cũ tự động nhận giá trị 0
            // (chưa xóa) mà không cần cập nhật thêm câu lệnh nào.
            db.execSQL("ALTER TABLE " + TABLE + " ADD COLUMN " + COL_DA_XOA +
                    " INTEGER NOT NULL DEFAULT 0");
            db.execSQL(SQL_CREATE_INDEX);
            Log.d(TAG, "  · đã thêm cột " + COL_DA_XOA + " (xóa mềm)");
        }
    }

    /**
     * Phòng khi người dùng CÀI BẢN CŨ đè lên bản mới (hiếm, nhưng Android vẫn gọi).
     * Không có hàm này, app sẽ ném SQLiteException và crash ngay khi mở.
     *
     * Hạ cấp không thể "bỏ" cột bằng ALTER TABLE, nên buộc phải tạo lại.
     * Đây là trường hợp duy nhất trong bài mà xóa dữ liệu là chấp nhận được.
     */
    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onDowngrade " + oldVersion + " → " + newVersion + ": tạo lại CSDL");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LOP);
        onCreate(db);
    }

    /** Dữ liệu mẫu để màn hình không trống trơn trong lần chạy đầu tiên. */
    private void themDuLieuMau(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE_LOP + " (" + COL_TEN_LOP + ") VALUES " +
                "('CNTT K22'), ('CNTT K23')");

        db.execSQL("INSERT INTO " + TABLE + " (" + COL_MA_SV + ", " + COL_HO_TEN + ", " +
                COL_LOP + ", " + COL_DIEM + ", " + COL_EMAIL + ", " + COL_LOP_ID + ", " + COL_DA_XOA + ") VALUES " +
                "('2312900001', 'Nguyễn Văn An', 'CNTT K22', 8.5, 'an.nguyen@vhu.edu.vn', 1, 0), " +
                "('2312900002', 'Trần Thị Bình', 'CNTT K22', 7.0, 'binh.tran@vhu.edu.vn', 1, 0), " +
                "('2312900003', 'Lê Văn Cường', 'CNTT K23', 9.2, 'cuong.le@vhu.edu.vn', 2, 0)");
    }
}
