package vn.edu.vhu.ltdd.a14test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import org.junit.Before;
import org.junit.Test;

/**
 * Đặt tại: app/src/test/java/vn/edu/vhu/ltdd/a14test/ValidateUtilTest.java
 *
 * Mỗi hàm test chỉ kiểm tra MỘT điều. Khi test đỏ, bạn biết ngay điều nào hỏng,
 * thay vì phải dò trong một hàm test dài 40 dòng.
 */
public class ValidateUtilTest {

    private String maHopLe;

    /** Chạy TRƯỚC mỗi hàm @Test — nơi chuẩn bị dữ liệu dùng chung. */
    @Before
    public void chuanBi() {
        maHopLe = "2201234567";
    }

    // --------------------------------------------------------- mã SV -----

    @Test
    public void maSv_dungMuoiChuSo_hopLe() {
        assertNull(ValidateUtil.kiemTraMaSv(maHopLe));
    }

    @Test
    public void maSv_coKhoangTrangHaiDau_vanHopLe() {
        assertNull(ValidateUtil.kiemTraMaSv("  " + maHopLe + "  "));
    }

    @Test
    public void maSv_thieuMotChuSo_baoLoiDoDai() {
        assertEquals("Mã sinh viên phải có đúng 10 chữ số",
                ValidateUtil.kiemTraMaSv("220123456"));
    }

    @Test
    public void maSv_thuaMotChuSo_baoLoiDoDai() {
        assertEquals("Mã sinh viên phải có đúng 10 chữ số",
                ValidateUtil.kiemTraMaSv("22012345678"));
    }

    @Test
    public void maSv_coChuCai_baoLoiKyTu() {
        assertEquals("Mã sinh viên chỉ gồm chữ số",
                ValidateUtil.kiemTraMaSv("22012345A7"));
    }

    @Test
    public void maSv_null_baoLoiTrong() {
        assertNotNull(ValidateUtil.kiemTraMaSv(null));
    }

    @Test
    public void maSv_rongHoacToanKhoangTrang_baoLoiTrong() {
        assertEquals("Chưa nhập mã sinh viên", ValidateUtil.kiemTraMaSv(""));
        assertEquals("Chưa nhập mã sinh viên", ValidateUtil.kiemTraMaSv("   "));
    }

    // -------------------------------------------------------- họ tên -----

    @Test
    public void hoTen_haiTu_hopLe() {
        assertNull(ValidateUtil.kiemTraHoTen("Nguyễn An"));
    }

    @Test
    public void hoTen_nhieuKhoangTrangGiua_vanHopLe() {
        assertNull(ValidateUtil.kiemTraHoTen("  Nguyễn    Văn   An  "));
    }

    @Test
    public void hoTen_motTu_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraHoTen("An"));
    }

    @Test
    public void hoTen_coChuSo_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraHoTen("Nguyễn Văn 2"));
    }

    @Test
    public void hoTen_nullHoacRong_baoLoi() {
        assertEquals("Chưa nhập họ tên", ValidateUtil.kiemTraHoTen(null));
        assertEquals("Chưa nhập họ tên", ValidateUtil.kiemTraHoTen("   "));
    }

    // --------------------------------------------------------- email -----

    @Test
    public void email_boTrong_chapNhan() {
        assertNull(ValidateUtil.kiemTraEmail(""));
        assertNull(ValidateUtil.kiemTraEmail(null));
        assertNull(ValidateUtil.kiemTraEmail("   "));
    }

    @Test
    public void email_dungDinhDang_hopLe() {
        assertNull(ValidateUtil.kiemTraEmail("an.nv@vhu.edu.vn"));
    }

    @Test
    public void email_coKhoangTrangHaiDau_vanHopLe() {
        assertNull(ValidateUtil.kiemTraEmail("  an.nv@vhu.edu.vn  "));
    }

    @Test
    public void email_thieuCham_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraEmail("an@vhu"));
    }

    @Test
    public void email_haiKyTuA_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraEmail("a@b@vhu.edu.vn"));
    }

    @Test
    public void email_khongCoKyTuTruocA_baoLoi() {
        assertEquals("Email phải có ký tự @", ValidateUtil.kiemTraEmail("@vhu.edu.vn"));
    }

    @Test
    public void email_mienBatDauHoacKetThucBangCham_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraEmail("an@.edu.vn"));
        assertNotNull(ValidateUtil.kiemTraEmail("an@vhu.edu."));
    }

    @Test
    public void email_coKhoangTrangBenTrong_baoLoi() {
        assertEquals("Email không được chứa khoảng trắng",
                ValidateUtil.kiemTraEmail("an nv@vhu.edu.vn"));
    }

    // ---------------------------------------------------------- điểm -----

    @Test
    public void diem_dauPhayThapPhan_chapNhan() {
        assertNull(ValidateUtil.kiemTraDiem("8,5"));
    }

    @Test
    public void diem_bien0Va10_hopLe() {
        assertNull(ValidateUtil.kiemTraDiem("0"));
        assertNull(ValidateUtil.kiemTraDiem("10"));
        assertNull(ValidateUtil.kiemTraDiem(" 8.5 "));
    }

    @Test
    public void diem_lonHonMuoi_baoLoi() {
        assertEquals("Điểm phải trong khoảng 0–10", ValidateUtil.kiemTraDiem("10.1"));
    }

    @Test
    public void diem_am_baoLoi() {
        assertEquals("Điểm phải trong khoảng 0–10", ValidateUtil.kiemTraDiem("-0.5"));
    }

    @Test
    public void diem_khongPhaiSo_baoLoi() {
        assertEquals("Điểm phải là số", ValidateUtil.kiemTraDiem("tám"));
    }

    @Test
    public void diem_nullHoacRong_baoLoi() {
        assertEquals("Chưa nhập điểm", ValidateUtil.kiemTraDiem(null));
        assertEquals("Chưa nhập điểm", ValidateUtil.kiemTraDiem("   "));
    }

    @Test
    public void diem_NaN_baoLoi() {
        // Double.parseDouble("NaN") KHÔNG ném ngoại lệ; nếu thiếu kiểm tra
        // isNaN thì "NaN" bị coi là hợp lệ vì NaN < 0 và NaN > 10 đều sai.
        assertEquals("Điểm phải là số", ValidateUtil.kiemTraDiem("NaN"));
    }

    @Test
    public void diem_voCuc_baoLoi() {
        assertNotNull(ValidateUtil.kiemTraDiem("Infinity"));
        assertNotNull(ValidateUtil.kiemTraDiem("-Infinity"));
    }

    // ------------------------------------------------------- docDiem -----

    @Test
    public void docDiem_dauPhay_traVeDungSo() {
        assertEquals(8.5, ValidateUtil.docDiem("8,5"), 0.0001);
        assertEquals(7.25, ValidateUtil.docDiem(" 7.25 "), 0.0001);
    }

    @Test
    public void docDiem_khongPhaiSo_nemNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> ValidateUtil.docDiem("tám"));
    }
}
