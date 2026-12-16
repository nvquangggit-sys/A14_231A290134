package vn.edu.vhu.ltdd.a14test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Đặt tại: app/src/test/java/vn/edu/vhu/ltdd/a14test/DiemUtilTest.java
 *
 * Đây là UNIT TEST chạy trên máy tính (JVM), không cần máy ảo Android.
 * Chạy bằng cách bấm mũi tên xanh bên trái tên lớp, hoặc:
 *     ./gradlew testDebugUnitTest
 *
 * Quy ước đặt tên hàm test: <việc đang thử>_<đầu vào>_<kết quả mong đợi>.
 * Tên dài nhưng khi test đỏ, bạn đọc tên là biết ngay hỏng ở đâu.
 */
public class DiemUtilTest {

    private static final double SAI_SO = 0.001;

    // ------------------------------------------- trungBinhCoTrongSo -------

    @Test
    public void trungBinh_truongHopThuong_tinhDung() {
        double[] diem = {8.0, 6.0};
        double[] ts = {0.3, 0.7};
        // 8*0.3 + 6*0.7 = 2.4 + 4.2 = 6.6 ; tổng trọng số = 1.0
        assertEquals(6.6, DiemUtil.trungBinhCoTrongSo(diem, ts), SAI_SO);
    }

    @Test
    public void trungBinh_trongSoKhongCong1_vanChiaDung() {
        double[] diem = {10.0, 0.0};
        double[] ts = {3, 1};
        // (30 + 0) / 4 = 7.5
        assertEquals(7.5, DiemUtil.trungBinhCoTrongSo(diem, ts), SAI_SO);
    }

    @Test
    public void trungBinh_mangRong_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{}, new double[]{}));
    }

    @Test
    public void trungBinh_khacDoDai_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{5}, new double[]{1, 1}));
    }

    @Test
    public void trungBinh_tongTrongSoBang0_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{5, 5}, new double[]{0, 0}));
    }

    @Test
    public void trungBinh_mangNull_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(null, new double[]{1}));
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.trungBinhCoTrongSo(new double[]{1}, null));
    }

    @Test
    public void trungBinh_bonDiemTrongSoBangNhau_lamTronHaiChuSo() {
        // 8.5 + 7 + 9.25 + 4 = 28.75 ; 28.75 / 4 = 7.1875 → 7.19
        // Đây chính là dữ liệu dùng trong phiên gỡ lỗi TinhDiemActivity.
        double[] diem = {8.5, 7, 9.25, 4};
        double[] ts = {1, 1, 1, 1};
        assertEquals(7.19, DiemUtil.trungBinhCoTrongSo(diem, ts), SAI_SO);
    }

    // -------------------------------------------------------- xepLoai -----

    /**
     * Kiểm thử GIÁ TRỊ BIÊN. Lỗi hay nằm đúng ở chỗ >= hay >,
     * nên phải thử cả điểm ngay tại mốc lẫn điểm ngay dưới mốc.
     */
    @Test
    public void xepLoai_tungMoc_dungNhan() {
        assertEquals("Xuất sắc", DiemUtil.xepLoai(10));
        assertEquals("Xuất sắc", DiemUtil.xepLoai(9));
        assertEquals("Giỏi", DiemUtil.xepLoai(8.99));
        assertEquals("Giỏi", DiemUtil.xepLoai(8));
        assertEquals("Khá", DiemUtil.xepLoai(7.99));
        assertEquals("Khá", DiemUtil.xepLoai(7));
        assertEquals("Trung bình", DiemUtil.xepLoai(6.99));
        assertEquals("Trung bình", DiemUtil.xepLoai(5));
        assertEquals("Yếu", DiemUtil.xepLoai(4.99));
        assertEquals("Yếu", DiemUtil.xepLoai(0));
    }

    @Test
    public void xepLoai_ngoaiKhoang_nemNgoaiLe() {
        assertThrows(IllegalArgumentException.class, () -> DiemUtil.xepLoai(-0.1));
        assertThrows(IllegalArgumentException.class, () -> DiemUtil.xepLoai(10.1));
    }

    @Test
    public void xepLoai_NaN_nemNgoaiLe() {
        // NaN không so sánh được với bất kỳ số nào: thiếu kiểm tra isNaN
        // thì nó lọt xuống nhánh cuối và bị xếp "Yếu".
        assertThrows(IllegalArgumentException.class,
                () -> DiemUtil.xepLoai(Double.NaN));
    }

    // ----------------------------------------------- demDat / tiLeDat -----

    @Test
    public void demDat_coNullTrongDanhSach_boQuaNull() {
        List<Double> ds = new ArrayList<>(Arrays.asList(8.0, null, 4.0, 5.0));
        assertEquals(2, DiemUtil.demDat(ds));
    }

    @Test
    public void demDat_danhSachNull_traVe0() {
        assertEquals(0, DiemUtil.demDat(null));
    }

    @Test
    public void demDat_danhSachRong_traVe0() {
        assertEquals(0, DiemUtil.demDat(new ArrayList<>()));
    }

    @Test
    public void demDat_dungBien5_tinhLaDat() {
        assertEquals(1, DiemUtil.demDat(Arrays.asList(5.0, 4.99)));
        assertEquals(2, DiemUtil.demDat(Arrays.asList(5.0, 5.0)));
    }

    @Test
    public void tiLeDat_batHetChiaNguyen() {
        // 1 đạt / 3 phần tử = 33.333…% → làm tròn 33.3
        // Nếu trong hàm viết "* 100" thay vì "* 100.0" thì kết quả ra 33.0 và test đỏ.
        List<Double> ds = Arrays.asList(8.0, 4.0, 4.0);
        assertEquals(33.3, DiemUtil.tiLeDat(ds), SAI_SO);
    }

    @Test
    public void tiLeDat_danhSachRong_traVe0KhongChiaCho0() {
        assertEquals(0.0, DiemUtil.tiLeDat(new ArrayList<>()), SAI_SO);
        assertEquals(0.0, DiemUtil.tiLeDat(null), SAI_SO);
    }

    @Test
    public void tiLeDat_tatCaDeuDat_traVe100() {
        assertEquals(100.0, DiemUtil.tiLeDat(Arrays.asList(8.0, 9.5, 5.0)), SAI_SO);
    }

    @Test
    public void tiLeDat_coNull_vanChiaChoTongSoPhanTu() {
        // 2 đạt / 4 phần tử (kể cả null) = 50.0
        assertEquals(50.0, DiemUtil.tiLeDat(Arrays.asList(8.0, null, 4.0, 5.0)), SAI_SO);
    }

    @Test
    public void tiLeDat_bonDiemMau_traVe75() {
        // 8.5, 7, 9.25 đạt; 4 không đạt → 3/4 = 75.0
        assertEquals(75.0, DiemUtil.tiLeDat(Arrays.asList(8.5, 7.0, 9.25, 4.0)), SAI_SO);
    }

    // ------------------------------------------------ trungBinh(list) -----

    @Test
    public void trungBinh_dsThuong_tinhDung() {
        assertEquals(7.19, DiemUtil.trungBinh(Arrays.asList(8.5, 7.0, 9.25, 4.0)), SAI_SO);
        assertEquals(8.33, DiemUtil.trungBinh(Arrays.asList(9.0, 8.0, 8.0)), SAI_SO);
    }

    @Test
    public void trungBinh_coNull_boQuaNull() {
        assertEquals(7.0, DiemUtil.trungBinh(Arrays.asList(8.0, null, 6.0)), SAI_SO);
    }

    @Test
    public void trungBinh_dsRongHoacNull_traVe0() {
        assertEquals(0.0, DiemUtil.trungBinh(new ArrayList<>()), SAI_SO);
        assertEquals(0.0, DiemUtil.trungBinh(null), SAI_SO);
        assertEquals(0.0, DiemUtil.trungBinh(Arrays.asList((Double) null, null)), SAI_SO);
    }

    @Test
    public void trungBinh_danhSachThatTrongMainActivity_bonSinhVien() {
        // An 8.5, Bình 7.0, Cường 9.2, Bốn 9.5 → 34.2 / 4 = 8.55
        assertEquals(8.55, DiemUtil.trungBinh(Arrays.asList(8.5, 7.0, 9.2, 9.5)), SAI_SO);
    }

    // ------------------------------------------------ diemCaoNhat --------

    @Test
    public void diemCaoNhat_dsThuong_traVeMax() {
        assertEquals(9.5, DiemUtil.diemCaoNhat(Arrays.asList(8.5, 7.0, 9.2, 9.5)), SAI_SO);
        assertEquals(8.5, DiemUtil.diemCaoNhat(Arrays.asList(8.5)), SAI_SO);
    }

    @Test
    public void diemCaoNhat_coNull_boQuaNull() {
        assertEquals(9.2, DiemUtil.diemCaoNhat(Arrays.asList(null, 8.5, 9.2, null)), SAI_SO);
    }

    @Test
    public void diemCaoNhat_dsRongHoacNull_traVe0() {
        assertEquals(0.0, DiemUtil.diemCaoNhat(new ArrayList<>()), SAI_SO);
        assertEquals(0.0, DiemUtil.diemCaoNhat(null), SAI_SO);
        assertEquals(0.0, DiemUtil.diemCaoNhat(Arrays.asList((Double) null)), SAI_SO);
    }

    @Test
    public void diemCaoNhat_moiDiemDeu0_traVe0() {
        assertEquals(0.0, DiemUtil.diemCaoNhat(Arrays.asList(0.0, 0.0)), SAI_SO);
    }
}
