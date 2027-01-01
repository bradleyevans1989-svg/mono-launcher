package au.com.mono.launcher;

import static org.junit.Assert.*;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** 0.16: glance header, weather parsing, accent colours and the calculator in app search. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class RefreshTest {
    static boolean hasText(View v, String s) {
        if (v instanceof TextView && ((TextView) v).getText().toString().contains(s)) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) if (hasText(g.getChildAt(i), s)) return true;
        }
        return false;
    }

    static void swipe(MainActivity a, int dir) {
        float y = a.root.getHeight() / 2f, x0 = a.root.getWidth() / 2f, x1 = x0 + dir * a.dp(160);
        long t = android.os.SystemClock.uptimeMillis();
        a.root.dispatchTouchEvent(android.view.MotionEvent.obtain(t, t, 0, x0, y, 0));
        a.root.dispatchTouchEvent(android.view.MotionEvent.obtain(t, t + 40, 2, (x0 + x1) / 2, y, 0));
        a.root.dispatchTouchEvent(android.view.MotionEvent.obtain(t, t + 80, 2, x1, y, 0));
        a.root.dispatchTouchEvent(android.view.MotionEvent.obtain(t, t + 100, 1, x1, y, 0));
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void quickCalcAnswersSumsOnly() {
        assertEquals("87", QuickCalc.answer("12*7+3"));
        assertEquals("16", QuickCalc.answer("15% of 80 + 4"));
        assertEquals("25", QuickCalc.answer("(2+3)^2"));
        assertEquals("2.5", QuickCalc.answer("5 ÷ 2"));
        assertEquals("12", QuickCalc.answer("3 x 4"));
        assertEquals("1200", QuickCalc.answer("1,000 + 200 ="));
        assertNull(QuickCalc.answer("spotify"));
        assertNull(QuickCalc.answer("42"));
        assertNull(QuickCalc.answer("1/0"));
        assertNull(QuickCalc.answer("2+"));
        assertNull(QuickCalc.answer("Xbox"));
    }

    @Test
    public void weatherParsesOpenMeteo() throws Exception {
        JSONObject f = new JSONObject("{\"current\":{\"temperature_2m\":23.6,\"weather_code\":3,\"is_day\":0},"
                + "\"daily\":{\"temperature_2m_max\":[27.2],\"temperature_2m_min\":[17.5]}}");
        Weather.Now now = Weather.parse(f);
        assertEquals(24, now.temp);
        assertEquals(27, now.high);
        assertEquals(18, now.low);
        assertFalse(now.day);
        assertEquals("Cloudy", now.summary());
        assertEquals("☀", Weather.icon(0, true));
        assertEquals("Storm", Weather.describe(95));
        assertEquals(-1.0, now.uv, 0.001);
        JSONObject withUv = new JSONObject("{\"current\":{\"temperature_2m\":20,\"weather_code\":0,\"uv_index\":6.5},"
                + "\"daily\":{\"temperature_2m_max\":[22],\"temperature_2m_min\":[12]}}");
        assertEquals("High", Weather.uvWord(Weather.parse(withUv).uv));
        assertEquals("Low", Weather.uvWord(1));
        assertEquals("—", Weather.uvWord(-1));
    }

    @Test
    public void glanceHeaderAccentAndClassicToggle() {
        MainActivity a = Robolectric.buildActivity(MainActivity.class).setup().get();
        ShadowLooper.idleMainLooper();
        assertEquals("opens on the apps page", 0, a.sidePage);
        assertFalse(a.clockHome());
        swipe(a, 1);
        assertEquals("swipe right from apps opens the clock", -1, a.sidePage);
        assertNotNull("dial clock on the clock page", a.dial);
        assertTrue(hasText(a.drawer, "Swipe left for apps"));
        swipe(a, -1);
        assertEquals("swipe left from the clock returns to apps", 0, a.sidePage);
        a.extraSetting(35);
        assertTrue(a.clockHome());
        a.showSidePage(-1);
        assertTrue(hasText(a.drawer, "Swipe right for apps"));
        assertNotNull("dial clock on the clock home", a.dial);
        a.batteryPercent = 73;
        android.graphics.Bitmap bmp = android.graphics.Bitmap.createBitmap(400, 400, android.graphics.Bitmap.Config.ARGB_8888);
        a.dial.layout(0, 0, 400, 400);
        a.dial.draw(new android.graphics.Canvas(bmp));
        assertTrue(a.dial.getContentDescription().toString().contains("Battery 73 percent"));
        swipe(a, 1);
        assertEquals("swipe right from the clock opens apps", 0, a.sidePage);
        swipe(a, -1);
        assertEquals("swipe left from apps returns to the clock", -1, a.sidePage);
        a.onBackPressed();
        assertEquals(0, a.sidePage);
        a.onBackPressed();
        assertEquals("back from apps returns to the clock", -1, a.sidePage);
        a.extraSetting(35);
        assertFalse(a.clockHome());
        a.onBackPressed();
        a.onBackPressed();
        assertEquals(0, a.sidePage);
        assertNotNull("glance by default", a.glanceTime);
        assertNull(a.clock);
        assertTrue(hasText(a.root, "Tap to add weather"));
        a.prefs.edit().putString("weatherCity", "Sydney")
                .putString("weatherNow", "{\"place\":\"Sydney\",\"temp\":24,\"high\":27,\"low\":18,\"code\":0,\"day\":true,\"fetched\":"
                        + System.currentTimeMillis() + "}").commit();
        a.showWeather();
        assertTrue(hasText(a.root, "24°"));
        a.extraSetting(30);
        assertNotNull("classic tiles", a.clock);
        assertNull(a.glanceTime);
        a.extraSetting(30);
        assertNotNull(a.glanceTime);
        a.prefs.edit().putString("accent", "Sunset").commit();
        assertEquals(Themes.ACCENTS[2], Themes.accent("Sunset"));
        assertEquals(Themes.ACCENTS[0], Themes.accent("nope"));
        a.extraSetting(32);
        assertFalse(a.torchOnDoubleTap());
        a.doubleTapHome();
        TextView row = new TextView(a);
        a.updateSmartRow(row, "12*7", false);
        assertEquals(View.VISIBLE, row.getVisibility());
        assertEquals("copy:84", row.getTag());
        a.updateSmartRow(row, "weather radar", true);
        assertEquals("web:weather radar", row.getTag());
        a.updateSmartRow(row, "sp", false);
        assertEquals(View.GONE, row.getVisibility());
        a.settings();
    }
}
