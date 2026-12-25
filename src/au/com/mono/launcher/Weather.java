package au.com.mono.launcher;

import android.content.SharedPreferences;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Current weather for a city the person types in, from Open-Meteo (free, no account or key).
 * Only the city name is sent; the phone's location is never read.
 */
final class Weather {
    static final long FRESH_MS = 30 * 60 * 1000L;

    static final class Now {
        String place;
        int temp;
        int high;
        int low;
        int code;
        double uv = -1;
        boolean day = true;
        long fetched;

        String icon() {
            return Weather.icon(code, day);
        }

        String summary() {
            return Weather.describe(code);
        }

        JSONObject toJson() throws JSONException {
            return new JSONObject().put("place", place).put("temp", temp).put("high", high).put("low", low)
                    .put("code", code).put("uv", uv).put("day", day).put("fetched", fetched);
        }

        static Now fromJson(JSONObject o) {
            Now n = new Now();
            n.place = o.optString("place", "");
            n.temp = o.optInt("temp");
            n.high = o.optInt("high");
            n.low = o.optInt("low");
            n.code = o.optInt("code");
            n.uv = o.optDouble("uv", -1);
            n.day = o.optBoolean("day", true);
            n.fetched = o.optLong("fetched");
            return n;
        }
    }

    static Now cached(SharedPreferences prefs) {
        String raw = prefs.getString("weatherNow", null);
        if (raw == null) return null;
        try {
            return Now.fromJson(new JSONObject(raw));
        } catch (JSONException e) {
            return null;
        }
    }

    static void store(SharedPreferences prefs, Now now) {
        try {
            prefs.edit().putString("weatherNow", now.toJson().toString()).apply();
        } catch (JSONException ignored) {
        }
    }

    /** Looks the city up and fetches its weather. Runs on a background thread. */
    static Now fetch(String city) throws IOException, JSONException {
        JSONObject geo = new JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?count=1&format=json&name="
                + URLEncoder.encode(city.trim(), "UTF-8")));
        JSONArray results = geo.optJSONArray("results");
        if (results == null || results.length() == 0) throw new IOException("Couldn't find " + city);
        JSONObject place = results.getJSONObject(0);
        double lat = place.getDouble("latitude");
        double lon = place.getDouble("longitude");
        JSONObject f = new JSONObject(get(String.format(Locale.ROOT,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f"
                        + "&current=temperature_2m,weather_code,is_day,uv_index&daily=temperature_2m_max,temperature_2m_min,uv_index_max"
                        + "&forecast_days=1&timezone=auto", lat, lon)));
        Now now = parse(f);
        now.place = place.optString("name", city);
        now.fetched = System.currentTimeMillis();
        return now;
    }

    static Now parse(JSONObject forecast) throws JSONException {
        JSONObject current = forecast.getJSONObject("current");
        JSONObject daily = forecast.getJSONObject("daily");
        Now now = new Now();
        now.temp = (int) Math.round(current.getDouble("temperature_2m"));
        now.code = current.optInt("weather_code");
        now.day = current.optInt("is_day", 1) == 1;
        now.uv = current.optDouble("uv_index", -1);
        now.high = (int) Math.round(daily.getJSONArray("temperature_2m_max").getDouble(0));
        now.low = (int) Math.round(daily.getJSONArray("temperature_2m_min").getDouble(0));
        return now;
    }

    static String get(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent", "MonoLauncher");
        try {
            if (c.getResponseCode() / 100 != 2) throw new IOException("Weather service said " + c.getResponseCode());
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toString("UTF-8");
        } finally {
            c.disconnect();
        }
    }

    static String uvWord(double uv) {
        if (uv < 0) return "—";
        if (uv < 3) return "Low";
        if (uv < 6) return "Moderate";
        if (uv < 8) return "High";
        if (uv < 11) return "Very high";
        return "Extreme";
    }

    /** WMO weather interpretation codes, as Open-Meteo reports them. */
    static String describe(int code) {
        if (code == 0) return "Clear";
        if (code <= 2) return "Partly cloudy";
        if (code == 3) return "Cloudy";
        if (code == 45 || code == 48) return "Fog";
        if (code >= 51 && code <= 57) return "Drizzle";
        if (code >= 61 && code <= 67) return "Rain";
        if (code >= 71 && code <= 77) return "Snow";
        if (code >= 80 && code <= 82) return "Showers";
        if (code == 85 || code == 86) return "Snow showers";
        if (code >= 95) return "Storm";
        return "—";
    }

    static String icon(int code, boolean day) {
        if (code == 0) return day ? "☀" : "☾";
        if (code <= 2) return day ? "⛅" : "☁";
        if (code == 3 || code == 45 || code == 48) return "☁";
        if (code >= 71 && code <= 77 || code == 85 || code == 86) return "❄";
        if (code >= 95) return "⚡";
        return "☂";
    }
}
