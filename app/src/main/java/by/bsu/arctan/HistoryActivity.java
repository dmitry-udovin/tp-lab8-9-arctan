package by.bsu.arctan;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.DateFormat;
import java.util.Date;

/** Вторая Activity: сохранённые результаты, повторный расчёт и справка. */
public final class HistoryActivity extends Activity {
    private LinearLayout list;
    private TextView empty;
    private Button clear;
    private SwipeTouchListener swipes;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(35, 97, 173));
        getWindow().setNavigationBarColor(Color.WHITE);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(244, 247, 251));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(18), dp(20), dp(24));
        applyInsets(scroll);
        scroll.addView(page);
        setContentView(scroll);
        page.addView(label("История и справка", 26, true));
        page.addView(label("Последние 50 вычислений. Нажмите запись, чтобы подставить её аргумент в калькулятор.", 15, false));
        Button back = new Button(this);
        back.setId(R.id.back_calculator);
        back.setText("Назад к вычислению");
        back.setAllCaps(false);
        page.addView(back, new LinearLayout.LayoutParams(-1, dp(52)));
        back.setOnClickListener(v -> finish());
        clear = new Button(this);
        clear.setId(R.id.clear_history);
        clear.setText("Очистить историю");
        clear.setAllCaps(false);
        page.addView(clear, new LinearLayout.LayoutParams(-1, dp(52)));
        clear.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Очистить историю?")
                .setMessage("Все сохранённые вычисления будут удалены из журнала на этом устройстве.")
                .setNegativeButton("Отмена", null)
                .setPositiveButton("Очистить", (dialog, which) -> {
                    HistoryStore.clear(this);
                    render();
                }).show());
        empty = label("История пока пуста. Выполните расчёт с включённым флажком сохранения.", 16, false);
        empty.setId(R.id.history_empty);
        page.addView(empty);
        list = new LinearLayout(this);
        list.setId(R.id.history_list);
        list.setOrientation(LinearLayout.VERTICAL);
        page.addView(list);
        TextView help = label("Как работает арктангенс", 20, true);
        help.setPadding(0, dp(22), 0, dp(8));
        page.addView(help);
        page.addView(label("arctan(x) возвращает угол, тангенс которого равен x. Аргумент может быть любым конечным действительным числом, в том числе нулём или отрицательным.", 16, false));
        page.addView(label("Примеры: arctan(0) = 0; arctan(1) = π/4 = 45°; arctan(−1) = −π/4 = −45°.", 16, false));
        page.addView(label("Для перевода радиан в градусы используется y · 180/π. Аргумент x безразмерный; переключатель меняет единицу результата, а не входного числа.", 16, false));
        page.addView(label("Точный диапазон: −π/2 < y < π/2 (−90° < y < 90°). Для очень больших |x| округление double может дать граничное значение. В формуле нет деления на вводимое число: x = 0 допустим.", 16, false));
        page.addView(label("Невозможно вычислять пустой ввод, текст, NaN, бесконечность и число вне диапазона double. Округление выбирается в калькуляторе; в истории показаны обе единицы с 6 знаками.", 16, false));
        page.addView(label("Жесты: влево в калькуляторе — история; вправо здесь — назад. Данные хранятся локально и не передаются в сеть.", 14, false));
        swipes = new SwipeTouchListener(this, null, this::finish);
        render();
    }

    private void render() {
        JSONArray data = HistoryStore.read(this);
        list.removeAllViews();
        empty.setVisibility(data.length() == 0 ? View.VISIBLE : View.GONE);
        clear.setEnabled(data.length() > 0);
        for (int i = 0; i < data.length(); i++) {
            JSONObject row = data.optJSONObject(i);
            if (row == null) continue;
            double x = row.optDouble("x", Double.NaN);
            double rad = row.optDouble("rad", Double.NaN);
            double deg = row.optDouble("deg", Double.NaN);
            if (Double.isNaN(x) || Double.isInfinite(x) || Double.isNaN(rad) || Double.isNaN(deg)) continue;
            long date = row.optLong("date", 0);
            String text = "arctan(" + Double.toString(x) + ")\n"
                    + Calculator.format(rad, 6) + " рад  /  " + Calculator.format(deg, 6) + "°\n"
                    + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(new Date(date));
            TextView item = label(text, 16, false);
            item.setPadding(dp(12), dp(14), dp(12), dp(14));
            item.setBackgroundColor(Color.WHITE);
            item.setClickable(true);
            item.setFocusable(true);
            item.setContentDescription(text + ". Нажмите для повторного расчёта");
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = dp(8);
            list.addView(item, params);
            item.setOnClickListener(v -> {
                setResult(RESULT_OK, new Intent().putExtra("x", Double.toString(x)));
                finish();
            });
        }
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (swipes != null && swipes.onTouch(getWindow().getDecorView(), event)) return true;
        return super.dispatchTouchEvent(event);
    }

    private TextView label(String text, int size, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(35, 51, 72));
        view.setPadding(0, dp(5), 0, dp(5));
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        return view;
    }
    private void applyInsets(ScrollView scroll) {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        scroll.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets bars = insets.getInsets(
                        android.view.WindowInsets.Type.systemBars() | android.view.WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}

/** JSON-журнал в SharedPreferences. Сохраняет только последние 50 результатов. */
final class HistoryStore {
    private static final String PREFERENCES = "arctan_history";
    private static final String KEY = "calculations";
    private HistoryStore() { }

    static JSONArray read(Context context) {
        try {
            return new JSONArray(context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, "[]"));
        } catch (JSONException ex) {
            return new JSONArray();
        }
    }

    static void add(Context context, double x) {
        JSONArray old = read(context);
        JSONArray next = new JSONArray();
        JSONObject row = new JSONObject();
        try {
            row.put("date", System.currentTimeMillis());
            row.put("x", x);
            row.put("rad", Calculator.calculate(x, false));
            row.put("deg", Calculator.calculate(x, true));
            next.put(row);
            for (int i = 0; i < old.length() && next.length() < 50; i++) {
                JSONObject item = old.optJSONObject(i);
                if (item != null) next.put(item);
            }
            context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, next.toString()).apply();
        } catch (JSONException ignored) {
            // Calculator принимает только конечные числа, JSON-ошибка здесь не ожидается.
        }
    }

    static void clear(Context context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit().putString(KEY, "[]").apply();
    }
}
