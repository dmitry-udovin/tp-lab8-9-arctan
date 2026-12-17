package by.bsu.arctan;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

/** Горизонтальные жесты не мешают вертикальной прокрутке экрана. */
public final class SwipeTouchListener implements View.OnTouchListener {
    private float downX;
    private float downY;
    private final float threshold;
    private final Runnable onLeft;
    private final Runnable onRight;

    public SwipeTouchListener(Context context, Runnable onLeft, Runnable onRight) {
        this.threshold = 80 * context.getResources().getDisplayMetrics().density;
        this.onLeft = onLeft;
        this.onRight = onRight;
    }

    @Override public boolean onTouch(View view, MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
        } else if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            float dx = event.getX() - downX;
            float dy = event.getY() - downY;
            if (Math.abs(dx) >= threshold && Math.abs(dx) > Math.abs(dy) * 1.7f) {
                Runnable action = dx < 0 ? onLeft : onRight;
                if (action != null) {
                    action.run();
                    return true;
                }
            }
        }
        return false;
    }
}
