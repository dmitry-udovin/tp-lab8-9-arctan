package by.bsu.arctan;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

/** Основная Activity: ввод аргумента, настройки и вычисление арктангенса. */
public final class MainActivity extends Activity {
    private static final int HISTORY_REQUEST = 7;
    private static final int BLUE = Color.rgb(35, 97, 173);
    private ScrollView contentScroll;
    private EditText input;
    private RadioGroup units;
    private Spinner precision;
    private CheckBox saveHistory;
    private TextView result;
    private TextView error;
    private GraphView graph;
    private SwipeTouchListener swipes;
    private boolean calculated;
    private boolean restoring;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BLUE);
        getWindow().setNavigationBarColor(Color.WHITE);
        ScrollView scroll = new ScrollView(this);
        contentScroll = scroll;
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(244, 247, 251));
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(18), dp(20), dp(22));
        applyInsets(scroll);
        scroll.addView(page);
        setContentView(scroll);

        TextView title = label("Арктангенс", 28, true);
        page.addView(title);
        page.addView(label("Калькулятор y = arctan(x)", 17, false));
        TextView hint = label("Подгруппа 8а · вариант 3", 13, false);
        hint.setTextColor(Color.rgb(85, 102, 122));
        page.addView(hint);
        space(page, 18);
        TextView fieldLabel = label("Аргумент x", 16, true);
        page.addView(fieldLabel);
        input = new EditText(this);
        input.setId(R.id.input_x);
        fieldLabel.setLabelFor(input.getId());
        input.setSingleLine(true);
        input.setTextSize(20);
        input.setHint("Например: −1; 0; 1,5; 1e3");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setContentDescription("Аргумент x, действительное число");
        page.addView(input, new LinearLayout.LayoutParams(-1, dp(58)));
        TextView domain = label("Ноль и отрицательные числа допустимы. Можно использовать точку, запятую и запись 1e3.", 14, false);
        domain.setTextColor(Color.rgb(80, 95, 115));
        page.addView(domain);
        space(page, 14);
        page.addView(label("Единица результата", 16, true));
        units = new RadioGroup(this);
        units.setId(R.id.unit_group);
        units.setOrientation(RadioGroup.HORIZONTAL);
        RadioButton radians = new RadioButton(this);
        radians.setId(R.id.unit_radians);
        radians.setText("Радианы");
        radians.setTextSize(16);
        RadioButton degrees = new RadioButton(this);
        degrees.setId(R.id.unit_degrees);
        degrees.setText("Градусы");
        degrees.setTextSize(16);
        units.addView(radians);
        units.addView(degrees);
        units.check(R.id.unit_radians);
        page.addView(units);
        space(page, 8);
        TextView precisionLabel = label("Знаков после запятой", 16, true);
        page.addView(precisionLabel);
        precision = new Spinner(this);
        precision.setId(R.id.precision_spinner);
        precisionLabel.setLabelFor(precision.getId());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"4 знака", "6 знаков", "10 знаков"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        precision.setAdapter(adapter);
        precision.setSelection(1);
        page.addView(precision, new LinearLayout.LayoutParams(-1, dp(48)));
        saveHistory = new CheckBox(this);
        saveHistory.setId(R.id.save_history);
        saveHistory.setText("Добавлять вычисления в историю");
        saveHistory.setTextSize(15);
        saveHistory.setChecked(true);
        page.addView(saveHistory);
        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        Button calculate = button("Вычислить", R.id.calculate);
        Button clear = button("Очистить", R.id.clear_input);
        buttons.addView(calculate, new LinearLayout.LayoutParams(0, dp(52), 1));
        buttons.addView(clear, new LinearLayout.LayoutParams(0, dp(52), 1));
        page.addView(buttons);
        error = label("", 15, false);
        error.setId(R.id.error);
        error.setTextColor(Color.rgb(161, 41, 41));
        error.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        page.addView(error);
        result = label("Результат появится здесь", 23, true);
        result.setId(R.id.result);
        result.setTextColor(BLUE);
        result.setPadding(0, dp(10), 0, dp(12));
        result.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        page.addView(result);
        graph = new GraphView(this);
        graph.setId(R.id.graph);
        page.addView(graph, new LinearLayout.LayoutParams(-1, dp(230)));
        Button history = button("История и справка", R.id.open_history);
        page.addView(history, new LinearLayout.LayoutParams(-1, dp(52)));
        page.addView(label("Жесты: влево — история, вправо на экране истории — назад. Нажмите запись, чтобы повторить расчёт.", 13, false));

        calculate.setOnClickListener(v -> calculate(true, true));
        clear.setOnClickListener(v -> clear());
        history.setOnClickListener(v -> openHistory());
        input.setOnEditorActionListener((v, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) { calculate(true, true); return true; }
            return false;
        });
        units.setOnCheckedChangeListener((group, checked) -> refreshResult());
        precision.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) { refreshResult(); }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        swipes = new SwipeTouchListener(this, this::openHistory, null);
        if (state != null) {
            restoring = true;
            input.setText(state.getString("input", ""));
            units.check(state.getBoolean("degrees") ? R.id.unit_degrees : R.id.unit_radians);
            precision.setSelection(state.getInt("precision", 1));
            saveHistory.setChecked(state.getBoolean("saveHistory", true));
            calculated = state.getBoolean("calculated");
            restoring = false;
            if (calculated) calculate(false, false);
        }
    }

    private void refreshResult() {
        if (!restoring && calculated) calculate(false, false);
        else if (graph != null) graph.setResult(null, isDegrees());
    }

    private boolean isDegrees() { return units.getCheckedRadioButtonId() == R.id.unit_degrees; }
    private int decimals() { return new int[]{4, 6, 10}[precision.getSelectedItemPosition()]; }

    private void calculate(boolean addHistory, boolean animate) {
        try {
            double x = Calculator.parse(input.getText().toString());
            double value = Calculator.calculate(x, isDegrees());
            String suffix = isDegrees() ? "°" : " рад";
            result.setText("arctan(" + input.getText().toString().trim() + ") =\n"
                    + Calculator.format(value, decimals()) + suffix);
            error.setText("");
            input.setError(null);
            calculated = true;
            graph.setResult(x, isDegrees());
            if (animate) {
                result.animate().cancel();
                result.setAlpha(0f);
                result.setTranslationY(dp(8));
                result.animate().alpha(1f).translationY(0).setDuration(250).start();
            }
            if (addHistory && saveHistory.isChecked()) HistoryStore.add(this, x);
            if (animate) {
                android.view.inputmethod.InputMethodManager keyboard =
                        (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (keyboard != null) keyboard.hideSoftInputFromWindow(input.getWindowToken(), 0);
                result.post(() -> contentScroll.smoothScrollTo(0, Math.max(0, result.getTop() - dp(20))));
            }
        } catch (IllegalArgumentException ex) {
            calculated = false;
            result.setText("Результат не вычислен");
            graph.setResult(null, isDegrees());
            String message = ex.getMessage() == null ? "Введите корректное действительное число" : ex.getMessage();
            error.setText(message);
            input.setError(message);
        }
    }

    private void clear() {
        input.setText("");
        input.setError(null);
        error.setText("");
        result.setText("Результат появится здесь");
        result.setAlpha(1f);
        result.setTranslationY(0);
        calculated = false;
        graph.setResult(null, isDegrees());
        input.requestFocus();
        contentScroll.smoothScrollTo(0, 0);
    }

    private void openHistory() {
        startActivityForResult(new Intent(this, HistoryActivity.class), HISTORY_REQUEST);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == HISTORY_REQUEST && resultCode == RESULT_OK && data != null) {
            input.setText(data.getStringExtra("x"));
            calculate(false, true);
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("input", input.getText().toString());
        out.putBoolean("degrees", isDegrees());
        out.putInt("precision", precision.getSelectedItemPosition());
        out.putBoolean("saveHistory", saveHistory.isChecked());
        out.putBoolean("calculated", calculated);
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
        if (bold) view.setTypeface(null, android.graphics.Typeface.BOLD);
        view.setPadding(0, dp(3), 0, dp(3));
        return view;
    }
    private Button button(String text, int id) {
        Button button = new Button(this);
        button.setText(text);
        button.setId(id);
        button.setAllCaps(false);
        button.setTextSize(16);
        return button;
    }
    private void space(LinearLayout page, int height) { page.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height))); }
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
