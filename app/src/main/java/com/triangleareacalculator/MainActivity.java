package com.triangleareacalculator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText side1EditText, side2EditText, angleEditText;
    private TextInputLayout side1Layout, side2Layout, angleLayout;
    private TextView resultTextView;
    private MaterialButton calculateButton;
    private Animation fadeIn, slideUp, bounce;

    // Ключи для сохранения состояния
    private static final String KEY_SIDE1 = "side1";
    private static final String KEY_SIDE2 = "side2";
    private static final String KEY_ANGLE = "angle";
    private static final String KEY_RESULT = "result";
    private static final String KEY_CALCULATED = "calculated";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация анимаций
        fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);

        // Инициализация элементов интерфейса
        side1EditText = findViewById(R.id.side1EditText);
        side2EditText = findViewById(R.id.side2EditText);
        angleEditText = findViewById(R.id.angleEditText);
        side1Layout = findViewById(R.id.side1InputLayout);
        side2Layout = findViewById(R.id.side2InputLayout);
        angleLayout = findViewById(R.id.angleInputLayout);
        resultTextView = findViewById(R.id.resultTextView);
        calculateButton = findViewById(R.id.calculateButton);

        // Восстановление состояния после изменения ориентации
        if (savedInstanceState != null) {
            restoreState(savedInstanceState);
        }

        // Очистка ошибок при вводе
        setupInputListeners();

        // Анимации при запуске
        findViewById(R.id.headerCard).startAnimation(fadeIn);
        findViewById(R.id.inputCard).startAnimation(slideUp);
        calculateButton.startAnimation(bounce);

        // Обработчик нажатия кнопки
        calculateButton.setOnClickListener(v -> calculateArea());
    }

    // Сохранение состояния перед поворотом
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        // Сохранение значения полей ввода
        outState.putString(KEY_SIDE1, side1EditText.getText().toString());
        outState.putString(KEY_SIDE2, side2EditText.getText().toString());
        outState.putString(KEY_ANGLE, angleEditText.getText().toString());

        // Сохранение результата
        String result = resultTextView.getText().toString();
        if (!result.equals(getString(R.string.result_hint)) && !result.isEmpty()) {
            outState.putString(KEY_RESULT, result);
            outState.putBoolean(KEY_CALCULATED, true);
        }
    }

    // Восстановление состояния после изменения ориентации
    private void restoreState(Bundle savedInstanceState) {
        // Восстанавление поля ввода
        if (savedInstanceState.containsKey(KEY_SIDE1)) {
            side1EditText.setText(savedInstanceState.getString(KEY_SIDE1));
        }
        if (savedInstanceState.containsKey(KEY_SIDE2)) {
            side2EditText.setText(savedInstanceState.getString(KEY_SIDE2));
        }
        if (savedInstanceState.containsKey(KEY_ANGLE)) {
            angleEditText.setText(savedInstanceState.getString(KEY_ANGLE));
        }

        // Восстанавление результата
        if (savedInstanceState.containsKey(KEY_RESULT)) {
            String savedResult = savedInstanceState.getString(KEY_RESULT);
            resultTextView.setText(savedResult);

            // Анимация к восстановленному результату
            if (savedInstanceState.getBoolean(KEY_CALCULATED, false)) {
                findViewById(R.id.resultCard).startAnimation(fadeIn);
            }
        }
    }

    private void setupInputListeners() {
        side1EditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateSide1();
            }
        });

        side2EditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateSide2();
            }
        });

        angleEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                validateAngle();
            }
        });
    }

    private boolean validateSide1() {
        String side1Str = side1EditText.getText().toString();
        if (TextUtils.isEmpty(side1Str)) {
            side1Layout.setError(getString(R.string.error_empty_field_side1));
            return false;
        }

        try {
            double side1 = Double.parseDouble(side1Str);
            if (side1 <= 0) {
                side1Layout.setError(getString(R.string.error_negative_side));
                return false;
            }
        } catch (NumberFormatException e) {
            side1Layout.setError(getString(R.string.error_negative_side));
            return false;
        }

        side1Layout.setError(null);
        return true;
    }

    private boolean validateSide2() {
        String side2Str = side2EditText.getText().toString();
        if (TextUtils.isEmpty(side2Str)) {
            side2Layout.setError(getString(R.string.error_empty_field_side2));
            return false;
        }

        try {
            double side2 = Double.parseDouble(side2Str);
            if (side2 <= 0) {
                side2Layout.setError(getString(R.string.error_negative_side));
                return false;
            }
        } catch (NumberFormatException e) {
            side2Layout.setError(getString(R.string.error_negative_side));
            return false;
        }

        side2Layout.setError(null);
        return true;
    }

    private boolean validateAngle() {
        String angleStr = angleEditText.getText().toString();
        if (TextUtils.isEmpty(angleStr)) {
            angleLayout.setError(getString(R.string.error_empty_field_angle));
            return false;
        }

        try {
            double angle = Double.parseDouble(angleStr);
            if (angle <= 0 || angle >= 180) {
                angleLayout.setError(getString(R.string.error_invalid_angle));
                return false;
            }
        } catch (NumberFormatException e) {
            angleLayout.setError(getString(R.string.error_invalid_angle));
            return false;
        }

        angleLayout.setError(null);
        return true;
    }

    private void calculateArea() {
        // Анимация при нажатии кнопки
        calculateButton.startAnimation(bounce);

        // Валидация всех полей
        boolean isSide1Valid = validateSide1();
        boolean isSide2Valid = validateSide2();
        boolean isAngleValid = validateAngle();

        if (!isSide1Valid || !isSide2Valid || !isAngleValid) {
            return;
        }

        try {
            // Парсим введенные значения
            double side1 = Double.parseDouble(side1EditText.getText().toString());
            double side2 = Double.parseDouble(side2EditText.getText().toString());
            double angle = Double.parseDouble(angleEditText.getText().toString());

            // Вычисление площади треугольника
            double area = calculateTriangleArea(side1, side2, angle);

            // Форматирование результата
            DecimalFormat df = new DecimalFormat("#.##");
            String result = df.format(area) + " " + getString(R.string.units);

            // Отображение результата с анимацией
            resultTextView.setText(result);
            findViewById(R.id.resultCard).startAnimation(slideUp);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Ошибка при расчете", Toast.LENGTH_SHORT).show();
        }
    }

    private double calculateTriangleArea(double side1, double side2, double angleDegrees) {
        // Преобразуем угол в радианы
        double angleRadians = Math.toRadians(angleDegrees);
        // Формула площади треугольника: (1/2) * a * b * sin(θ)
        return 0.5 * side1 * side2 * Math.sin(angleRadians);
    }
}