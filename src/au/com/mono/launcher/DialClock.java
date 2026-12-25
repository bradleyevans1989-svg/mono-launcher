package au.com.mono.launcher;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * The clock home screen: chunky two-tone time (hours white, minutes in the accent colour, overlapping)
 * inside four arc gauges for battery, UV, how far through the day it is, and today's temperature.
 */
final class DialClock extends View {
    final MainActivity a;
    final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint digits = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint cut = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF ring = new RectF();
    final RectF labelRing = new RectF();
    final Path path = new Path();
    Weather.Now weather;
    long weatherReadAt;

    DialClock(MainActivity activity) {
        super(activity);
        this.a = activity;
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeCap(Paint.Cap.ROUND);
        track.setColor(0x33ffffff);
        fill.setStyle(Paint.Style.STROKE);
        fill.setStrokeCap(Paint.Cap.ROUND);
        label.setTextAlign(Paint.Align.CENTER);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        Typeface heavy = Typeface.create("sans-serif-black", Typeface.BOLD);
        digits.setTypeface(heavy);
        digits.setLetterSpacing(-0.04f);
        cut.setTypeface(heavy);
        cut.setLetterSpacing(-0.04f);
        cut.setStyle(Paint.Style.STROKE);
        cut.setStrokeJoin(Paint.Join.ROUND);
        cut.setColor(0xff0c1426);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    static float dayFraction(Calendar c) {
        return (c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)) / 1440f;
    }

    @Override
    protected void onMeasure(int w, int h) {
        int width = MeasureSpec.getSize(w);
        int height = MeasureSpec.getMode(h) == MeasureSpec.UNSPECIFIED ? width : MeasureSpec.getSize(h);
        setMeasuredDimension(width, Math.min(width, height));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float side = Math.min(getWidth(), getHeight());
        if (side <= 0) return;
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        int accent = MainActivity.ACCENT;
        long now = SystemClock.elapsedRealtime();
        if (weather == null || now > weatherReadAt) {
            weather = a.prefs.getString("weatherCity", "").isEmpty() ? null : Weather.cached(a.prefs);
            weatherReadAt = now + 30000;
        }
        Calendar cal = Calendar.getInstance();

        float stroke = side * 0.032f;
        float r = side * 0.45f;
        ring.set(cx - r, cy - r, cx + r, cy + r);
        track.setStrokeWidth(stroke);
        fill.setStrokeWidth(stroke);
        float labelSize = side * 0.048f;
        label.setTextSize(labelSize);
        float lr = r - stroke * 0.5f - labelSize * 1.1f;
        labelRing.set(cx - lr, cy - lr, cx + lr, cy + lr);

        int battery = a.batteryPercent;
        double uv = weather == null ? -1 : weather.uv;
        float tempFraction = 0;
        String tempLabel = "Add weather";
        if (weather != null) {
            float span = Math.max(1, weather.high - weather.low);
            tempFraction = Math.max(0.04f, Math.min(1f, (weather.temp - weather.low) / span));
            tempLabel = weather.icon() + " " + weather.temp + "°";
        }
        // Top left and top right gauges are white, the bottom two carry the accent, echoing the two-tone time.
        gauge(canvas, 190, 70, battery < 0 ? 0 : battery / 100f, -1, battery < 0 ? "—%" : battery + "%", true);
        gauge(canvas, 280, 70, uv < 0 ? 0 : (float) Math.min(1, uv / 11.0), -1, "UV " + Weather.uvWord(uv), true);
        gauge(canvas, 10, 70, tempFraction, accent, tempLabel, false);
        gauge(canvas, 100, 70, dayFraction(cal), accent,
                new SimpleDateFormat("EEE d", Locale.getDefault()).format(cal.getTime()).toUpperCase(Locale.getDefault()), false);

        boolean h24 = DateFormat.is24HourFormat(getContext());
        String hours = new SimpleDateFormat(h24 ? "HH" : "h", Locale.getDefault()).format(cal.getTime());
        String minutes = new SimpleDateFormat("mm", Locale.getDefault()).format(cal.getTime());
        float size = side * 0.3f;
        digits.setTextSize(size);
        cut.setTextSize(size);
        cut.setStrokeWidth(side * 0.028f);
        Paint.FontMetrics fm = digits.getFontMetrics();
        float capHeight = -fm.ascent * 0.72f;
        float hoursWidth = digits.measureText(hours);
        float minutesWidth = digits.measureText(minutes);
        // Hours sit up and to the left, minutes down and to the right, overlapping slightly with a cut-out edge.
        float hx = cx - side * 0.04f - hoursWidth / 2f;
        float hy = cy - side * 0.01f;
        float mx = cx + side * 0.06f - minutesWidth / 2f;
        float my = hy + capHeight * 1.06f;
        digits.setColor(-1);
        canvas.drawText(hours, hx, hy, digits);
        canvas.drawText(minutes, mx, my, cut);
        digits.setColor(accent);
        canvas.drawText(minutes, mx, my, digits);
        if (!h24) {
            label.setColor(0x99ffffff);
            label.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(new SimpleDateFormat("a", Locale.getDefault()).format(cal.getTime()).toLowerCase(Locale.getDefault()),
                    hx + hoursWidth + side * 0.02f, hy - capHeight + labelSize, label);
            label.setTextAlign(Paint.Align.CENTER);
        }
        setContentDescription("Time " + hours + ":" + minutes + ". Battery " + (battery < 0 ? "unknown" : battery + " percent")
                + (weather == null ? "" : ". " + weather.temp + " degrees, " + weather.summary() + ", UV " + Weather.uvWord(uv))
                + ". Tap for alarms, long press to set the weather city");
    }

    void gauge(Canvas canvas, float start, float sweep, float fraction, int color, String text, boolean top) {
        canvas.drawArc(ring, start, sweep, false, track);
        if (fraction > 0) {
            fill.setColor(color);
            // Top gauges fill clockwise from their left end, bottom gauges from their left end too (counter-clockwise).
            if (top) {
                canvas.drawArc(ring, start, sweep * fraction, false, fill);
            } else {
                canvas.drawArc(ring, start + sweep, -sweep * fraction, false, fill);
            }
        }
        label.setColor(color == -1 ? 0xddffffff : color);
        path.reset();
        if (top) {
            path.addArc(labelRing, start, sweep);
        } else {
            path.addArc(labelRing, start + sweep, -sweep);
        }
        canvas.drawTextOnPath(text, path, 0, label.getTextSize() * 0.35f, label);
    }
}
