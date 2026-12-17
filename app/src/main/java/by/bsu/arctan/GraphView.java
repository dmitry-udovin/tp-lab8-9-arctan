package by.bsu.arctan;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import java.util.Locale;

/** График y = atan(x), построенный средствами Android Canvas. */
public final class GraphView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean degrees;
    private Double selectedX;
    private final float density;

    public GraphView(Context context) { this(context, null); }
    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setMinimumHeight((int) (230 * density));
        setContentDescription("График функции y = arctan(x)");
    }

    public void setResult(Double x, boolean useDegrees) {
        selectedX = x;
        degrees = useDegrees;
        setContentDescription("График арктангенса, результат в "
                + (degrees ? "градусах" : "радианах")
                + (x == null ? "" : ", аргумент " + x));
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float left = 46 * density;
        float right = getWidth() - 18 * density;
        float top = 26 * density;
        float bottom = getHeight() - 34 * density;
        if (right <= left || bottom <= top) return;
        float midX = (left + right) / 2;
        float midY = (top + bottom) / 2;
        double range = 4;
        if (selectedX != null) range = Math.max(4, Math.min(1000, Math.abs(selectedX) * 1.2));
        double yMax = degrees ? 100 : 1.75;
        paint.setStrokeWidth(density);
        paint.setColor(Color.rgb(222, 229, 238));
        for (int i = 0; i <= 4; i++) {
            float y = top + (bottom - top) * i / 4;
            canvas.drawLine(left, y, right, y, paint);
        }
        paint.setColor(Color.rgb(91, 106, 125));
        canvas.drawLine(left, midY, right, midY, paint);
        canvas.drawLine(midX, top, midX, bottom, paint);
        paint.setTextSize(11 * density);
        canvas.drawText("x", right - 5 * density, midY - 5 * density, paint);
        canvas.drawText("0", midX + 4 * density, midY + 13 * density, paint);
        canvas.drawText(String.format(Locale.US, "−%.0f", range), left, bottom + 18 * density, paint);
        canvas.drawText(String.format(Locale.US, "%.0f", range), right - 18 * density, bottom + 18 * density, paint);
        double asymptote = degrees ? 90 : Math.PI / 2;
        float upper = (float) (midY - asymptote / yMax * (bottom - top) / 2);
        float lower = (float) (midY + asymptote / yMax * (bottom - top) / 2);
        paint.setColor(Color.rgb(173, 184, 197));
        paint.setPathEffect(new android.graphics.DashPathEffect(new float[]{5 * density, 4 * density}, 0));
        canvas.drawLine(left, upper, right, upper, paint);
        canvas.drawLine(left, lower, right, lower, paint);
        paint.setPathEffect(null);
        paint.setColor(Color.rgb(91, 106, 125));
        canvas.drawText(degrees ? "+90°" : "+π/2", 0, upper + 4 * density, paint);
        canvas.drawText(degrees ? "−90°" : "−π/2", 0, lower + 4 * density, paint);
        Path curve = new Path();
        for (int i = 0; i <= 240; i++) {
            double x = -range + 2 * range * i / 240;
            double y = Math.atan(x);
            if (degrees) y = Math.toDegrees(y);
            float px = left + (right - left) * i / 240;
            float py = (float) (midY - y / yMax * (bottom - top) / 2);
            if (i == 0) curve.moveTo(px, py); else curve.lineTo(px, py);
        }
        paint.setColor(Color.rgb(35, 97, 173));
        paint.setStrokeWidth(2.5f * density);
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawPath(curve, paint);
        paint.setStyle(Paint.Style.FILL);
        if (selectedX != null && Math.abs(selectedX) <= range) {
            double y = Math.atan(selectedX);
            if (degrees) y = Math.toDegrees(y);
            float px = (float) (midX + selectedX / range * (right - left) / 2);
            float py = (float) (midY - y / yMax * (bottom - top) / 2);
            paint.setColor(Color.rgb(190, 92, 23));
            canvas.drawCircle(px, py, 5 * density, paint);
        }
        paint.setTextSize(11 * density);
        paint.setColor(Color.rgb(80, 95, 115));
        String note = "y = arctan(x), " + (degrees ? "градусы" : "радианы");
        if (selectedX != null && Math.abs(selectedX) > range) note = "Точка за пределами графика";
        canvas.drawText(note, left, 14 * density, paint);
    }
}
