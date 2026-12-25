package au.com.mono.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Line icons drawn in code, used where an app's own icon can't be found (dock, shortcuts, chips). */
final class Glyph extends View {
    final String name;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path = new Path();
    final RectF r = new RectF();
    float scale = 0.5f;

    Glyph(Context context, String name, int color) {
        super(context);
        this.name = name;
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    static boolean known(String name) {
        switch (name) {
            case "Phone": case "Gallery": case "Messages": case "Browser": case "Camera": case "Wallet":
            case "plus": case "bolt": case "alarm": case "bell": case "torch":
                return true;
            default:
                return false;
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        float s = Math.min(getWidth(), getHeight()) * scale;
        if (s <= 0) return;
        c.save();
        c.translate(getWidth() / 2f - s / 2f, getHeight() / 2f - s / 2f);
        p.setStrokeWidth(Math.max(2f, s * 0.085f));
        p.setStyle(Paint.Style.STROKE);
        path.reset();
        switch (name) {
            case "Phone":
                path.moveTo(s * .22f, s * .08f);
                path.lineTo(s * .38f, s * .08f);
                path.lineTo(s * .46f, s * .3f);
                path.lineTo(s * .34f, s * .4f);
                path.cubicTo(s * .42f, s * .56f, s * .5f, s * .62f, s * .62f, s * .68f);
                path.lineTo(s * .72f, s * .56f);
                path.lineTo(s * .92f, s * .64f);
                path.lineTo(s * .92f, s * .8f);
                path.cubicTo(s * .92f, s * .9f, s * .84f, s * .94f, s * .74f, s * .92f);
                path.cubicTo(s * .4f, s * .86f, s * .12f, s * .58f, s * .08f, s * .26f);
                path.cubicTo(s * .07f, s * .16f, s * .12f, s * .08f, s * .22f, s * .08f);
                c.drawPath(path, p);
                break;
            case "Gallery":
                r.set(s * .08f, s * .16f, s * .92f, s * .84f);
                c.drawRoundRect(r, s * .12f, s * .12f, p);
                path.moveTo(s * .12f, s * .74f);
                path.lineTo(s * .38f, s * .48f);
                path.lineTo(s * .58f, s * .66f);
                path.lineTo(s * .7f, s * .56f);
                path.lineTo(s * .88f, s * .74f);
                c.drawPath(path, p);
                c.drawCircle(s * .68f, s * .34f, s * .06f, p);
                break;
            case "Messages":
                r.set(s * .08f, s * .14f, s * .92f, s * .7f);
                c.drawRoundRect(r, s * .16f, s * .16f, p);
                path.moveTo(s * .28f, s * .7f);
                path.lineTo(s * .22f, s * .9f);
                path.lineTo(s * .46f, s * .7f);
                c.drawPath(path, p);
                p.setStyle(Paint.Style.FILL);
                for (int i = 0; i < 3; i++) c.drawCircle(s * (.32f + i * .18f), s * .42f, s * .045f, p);
                break;
            case "Browser":
                c.drawCircle(s * .5f, s * .5f, s * .42f, p);
                r.set(s * .3f, s * .08f, s * .7f, s * .92f);
                c.drawOval(r, p);
                c.drawLine(s * .08f, s * .5f, s * .92f, s * .5f, p);
                c.drawLine(s * .16f, s * .28f, s * .84f, s * .28f, p);
                c.drawLine(s * .16f, s * .72f, s * .84f, s * .72f, p);
                break;
            case "Camera":
                r.set(s * .06f, s * .26f, s * .94f, s * .86f);
                c.drawRoundRect(r, s * .12f, s * .12f, p);
                path.moveTo(s * .32f, s * .26f);
                path.lineTo(s * .4f, s * .14f);
                path.lineTo(s * .6f, s * .14f);
                path.lineTo(s * .68f, s * .26f);
                c.drawPath(path, p);
                c.drawCircle(s * .5f, s * .56f, s * .17f, p);
                break;
            case "Wallet":
                r.set(s * .06f, s * .2f, s * .94f, s * .84f);
                c.drawRoundRect(r, s * .12f, s * .12f, p);
                r.set(s * .6f, s * .42f, s * .94f, s * .62f);
                c.drawRoundRect(r, s * .06f, s * .06f, p);
                c.drawLine(s * .16f, s * .2f, s * .7f, s * .08f, p);
                break;
            case "bolt":
                path.moveTo(s * .58f, s * .06f);
                path.lineTo(s * .22f, s * .56f);
                path.lineTo(s * .48f, s * .56f);
                path.lineTo(s * .4f, s * .94f);
                path.lineTo(s * .78f, s * .42f);
                path.lineTo(s * .52f, s * .42f);
                path.close();
                c.drawPath(path, p);
                break;
            case "alarm":
                c.drawCircle(s * .5f, s * .56f, s * .36f, p);
                c.drawLine(s * .5f, s * .56f, s * .5f, s * .36f, p);
                c.drawLine(s * .5f, s * .56f, s * .64f, s * .64f, p);
                c.drawLine(s * .1f, s * .2f, s * .26f, s * .06f, p);
                c.drawLine(s * .9f, s * .2f, s * .74f, s * .06f, p);
                break;
            case "bell":
                path.moveTo(s * .2f, s * .74f);
                path.lineTo(s * .8f, s * .74f);
                path.lineTo(s * .72f, s * .62f);
                path.lineTo(s * .72f, s * .4f);
                path.cubicTo(s * .72f, s * .1f, s * .28f, s * .1f, s * .28f, s * .4f);
                path.lineTo(s * .28f, s * .62f);
                path.close();
                c.drawPath(path, p);
                c.drawLine(s * .42f, s * .88f, s * .58f, s * .88f, p);
                break;
            case "torch":
                path.moveTo(s * .3f, s * .1f);
                path.lineTo(s * .7f, s * .1f);
                path.lineTo(s * .7f, s * .3f);
                path.lineTo(s * .6f, s * .46f);
                path.lineTo(s * .6f, s * .92f);
                path.lineTo(s * .4f, s * .92f);
                path.lineTo(s * .4f, s * .46f);
                path.lineTo(s * .3f, s * .3f);
                path.close();
                c.drawPath(path, p);
                c.drawLine(s * .5f, s * .56f, s * .5f, s * .66f, p);
                break;
            default: // plus
                c.drawLine(s * .5f, s * .2f, s * .5f, s * .8f, p);
                c.drawLine(s * .2f, s * .5f, s * .8f, s * .5f, p);
                break;
        }
        c.restore();
    }
}
