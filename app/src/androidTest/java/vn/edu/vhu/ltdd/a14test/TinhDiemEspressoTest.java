package vn.edu.vhu.ltdd.a14test;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSubstring;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertTrue;

import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test (Espresso) — chạy trên máy ảo / điện thoại thật:
 *     ./gradlew connectedDebugAndroidTest
 *
 * Khác với unit test ở src/test: test này mở THẬT TinhDiemActivity, gõ chữ
 * vào ô nhập, bấm nút và đọc TextView kết quả. Nó kiểm tra phần "dây nối"
 * giữa giao diện và DiemUtil — thứ mà unit test thuần không nhìn thấy.
 */
@RunWith(AndroidJUnit4.class)
public class TinhDiemEspressoTest {

    @Test
    public void nhapHaiDiem_bamTinh_hienTrungBinh8_50() {
        try (ActivityScenario<TinhDiemActivity> scenario =
                     ActivityScenario.launch(TinhDiemActivity.class)) {
            onView(withId(R.id.edtDiem)).perform(replaceText("8 9"), closeSoftKeyboard());
            onView(withId(R.id.btnTinh)).perform(click());

            // tb = (8 + 9) / 2 = 8.5 → Giỏi; 2/2 đạt → 100.0%
            onView(withId(R.id.tvKetQua)).check(matches(allOfSubstrings(
                    "8.50", "Giỏi", "100.0%", "2/2")));
        }
    }

    @Test
    public void nhapBonDiemMau_bamTinh_hienDayDuKetQua() {
        try (ActivityScenario<TinhDiemActivity> scenario =
                     ActivityScenario.launch(TinhDiemActivity.class)) {
            onView(withId(R.id.edtDiem))
                    .perform(replaceText("8.5 7 9.25 4"), closeSoftKeyboard());
            onView(withId(R.id.btnTinh)).perform(click());

            onView(withId(R.id.tvKetQua)).check(matches(withText(
                    "Trung bình: 7.19\nXếp loại: Khá\nTỉ lệ đạt: 75.0% (3/4)")));
        }
    }

    @Test
    public void boTrong_bamTinh_baoChuaNhap() {
        try (ActivityScenario<TinhDiemActivity> scenario =
                     ActivityScenario.launch(TinhDiemActivity.class)) {
            onView(withId(R.id.btnTinh)).perform(click());
            onView(withId(R.id.tvKetQua))
                    .check(matches(withText(R.string.chua_nhap)));
        }
    }

    @Test
    public void nhapChu_bamTinh_baoKhongCoSoHopLe() {
        try (ActivityScenario<TinhDiemActivity> scenario =
                     ActivityScenario.launch(TinhDiemActivity.class)) {
            onView(withId(R.id.edtDiem)).perform(replaceText("tám"), closeSoftKeyboard());
            onView(withId(R.id.btnTinh)).perform(click());
            onView(withId(R.id.tvKetQua))
                    .check(matches(withText(R.string.khong_co_so_hop_le)));
        }
    }

    @Test
    public void manHinhTinhDiem_hienDungTenPhienBanDebug() {
        // Bản debug có versionNameSuffix "-debug" (ví dụ "1.0-debug", "1.1-debug").
        try (ActivityScenario<TinhDiemActivity> scenario =
                     ActivityScenario.launch(TinhDiemActivity.class)) {
            scenario.onActivity(activity -> {
                TextView tv = activity.findViewById(R.id.tvPhienBan);
                assertTrue(tv.getText().toString().contains("-debug"));
            });
        }
    }

    /** allOf nhiều withSubstring mà không cần import Hamcrest allOf. */
    private static org.hamcrest.Matcher<android.view.View> allOfSubstrings(
            String... parts) {
        org.hamcrest.Matcher<android.view.View> m = withSubstring(parts[0]);
        for (int i = 1; i < parts.length; i++) {
            m = org.hamcrest.Matchers.allOf(m, withSubstring(parts[i]));
        }
        return m;
    }
}
