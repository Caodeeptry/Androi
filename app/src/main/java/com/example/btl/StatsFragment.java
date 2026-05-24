package com.example.btl;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StatsFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private int userId;
    private TextView tvSummary, tvNutritionAnalysis, tvSleepHours;
    private TextView tvProtein, tvCarbs, tvFat;
    private TextView tvExerciseSummary;
    private MaterialButton btnLogSleep, btnLogExercise;

    public static StatsFragment newInstance(int userId) {
        StatsFragment fragment = new StatsFragment();
        Bundle args = new Bundle();
        args.putInt("userId", userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) userId = getArguments().getInt("userId");
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stats, container, false);
        dbHelper = new DatabaseHelper(getContext());

        tvSummary = view.findViewById(R.id.tvStatsSummary);
        tvNutritionAnalysis = view.findViewById(R.id.tvNutritionAnalysis);
        tvSleepHours = view.findViewById(R.id.tvSleepHours);
        tvProtein = view.findViewById(R.id.tvStatProtein);
        tvCarbs = view.findViewById(R.id.tvStatCarbs);
        tvFat = view.findViewById(R.id.tvStatFat);
        tvExerciseSummary = view.findViewById(R.id.tvExerciseSummary);
        btnLogSleep = view.findViewById(R.id.btnLogSleep);
        btnLogExercise = view.findViewById(R.id.btnLogExercise);

        if (btnLogSleep != null) {
            btnLogSleep.setOnClickListener(v -> showSleepDialog());
        }

        if (btnLogExercise != null) {
            btnLogExercise.setOnClickListener(v -> showExerciseDialog());
        }

        loadStats();
        return view;
    }

    private void showSleepDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("🌙 Ghi chép giấc ngủ");

        final EditText input = new EditText(getContext());
        input.setHint("Số giờ ngủ (ví dụ: 7.5)");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        builder.setView(input);

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String val = input.getText().toString();
            if (!TextUtils.isEmpty(val)) {
                try {
                    double hours = Double.parseDouble(val);
                    String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                    dbHelper.logSleep(userId, hours, today);
                    loadStats();
                    Toast.makeText(getContext(), "Đã lưu giấc ngủ", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Vui lòng nhập số hợp lệ", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showExerciseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("🏃 Ghi lại vận động");

        // Tạo layout cho dialog
        android.widget.LinearLayout layout = new android.widget.LinearLayout(getContext());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(60, 30, 60, 20);

        final EditText etActivity = new EditText(getContext());
        etActivity.setHint("Hoạt động (Chạy bộ, Đạp xe, Bơi...)");
        layout.addView(etActivity);

        final EditText etMinutes = new EditText(getContext());
        etMinutes.setHint("Thời gian (phút)");
        etMinutes.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etMinutes);

        final EditText etDistance = new EditText(getContext());
        etDistance.setHint("Khoảng cách (km) - nếu có");
        etDistance.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etDistance);

        // Label hiển thị calo ước tính
        final TextView tvEstimatedCal = new TextView(getContext());
        tvEstimatedCal.setText("Calo ước tính: 0 kcal");
        tvEstimatedCal.setTextColor(0xFFA06AF9);
        tvEstimatedCal.setPadding(0, 16, 0, 8);
        layout.addView(tvEstimatedCal);

        // Tự động tính calo khi nhập
        android.text.TextWatcher watcher = new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                String act = etActivity.getText().toString().toLowerCase();
                String minStr = etMinutes.getText().toString();
                if (!minStr.isEmpty()) {
                    int min = Integer.parseInt(minStr);
                    int calPerMin = 5; // mặc định
                    if (act.contains("chạy")) calPerMin = 10;
                    else if (act.contains("đạp")) calPerMin = 7;
                    else if (act.contains("bơi")) calPerMin = 8;
                    else if (act.contains("đi bộ")) calPerMin = 4;
                    else if (act.contains("gym")) calPerMin = 6;
                    tvEstimatedCal.setText("Calo ước tính: " + (calPerMin * min) + " kcal");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        };
        etActivity.addTextChangedListener(watcher);
        etMinutes.addTextChangedListener(watcher);

        builder.setView(layout);

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String act = etActivity.getText().toString().trim();
            String minStr = etMinutes.getText().toString().trim();
            String distStr = etDistance.getText().toString().trim();

            if (!act.isEmpty() && !minStr.isEmpty()) {
                int minutes = Integer.parseInt(minStr);
                double distance = distStr.isEmpty() ? 0 : Double.parseDouble(distStr);

                int calPerMin = 5;
                String actLower = act.toLowerCase();
                if (actLower.contains("chạy")) calPerMin = 10;
                else if (actLower.contains("đạp")) calPerMin = 7;
                else if (actLower.contains("bơi")) calPerMin = 8;
                else if (actLower.contains("đi bộ")) calPerMin = 4;
                else if (actLower.contains("gym")) calPerMin = 6;

                int totalCal = calPerMin * minutes;
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                String desc = act + " (" + minutes + " phút";
                if (distance > 0) desc += ", " + distance + " km";
                desc += ")";

                dbHelper.addExercise(userId, desc, totalCal, today);
                loadStats();
                Toast.makeText(getContext(), "Đã đốt " + totalCal + " kcal! 🔥", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void loadStats() {
        if (dbHelper == null) return;

        int totalWeekCalories = 0;
        int totalProtein = 0, totalCarbs = 0, totalFat = 0;
        int totalBurned = 0;
        int daysLogged = 0;

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        // Load Sleep
        double sleepHours = dbHelper.getSleepByDate(userId, today);
        if (tvSleepHours != null) tvSleepHours.setText(sleepHours + " giờ");

        for (int i = 0; i < 7; i++) {
            String date = sdf.format(cal.getTime());
            List<Dish> dishes = dbHelper.getDishesByDateAndUser(date, userId);
            if (!dishes.isEmpty()) {
                daysLogged++;
                for (Dish d : dishes) {
                    totalWeekCalories += d.getCalories();
                    totalProtein += d.getProtein();
                    totalCarbs += d.getCarbs();
                    totalFat += d.getFat();
                }
            }
            totalBurned += dbHelper.getBurnedCaloriesByDate(userId, date);
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }

        if (daysLogged > 0) {
            int avg = totalWeekCalories / daysLogged;
            if (tvSummary != null)
                tvSummary.setText("📊 Trung bình: " + avg + " kcal/ngày | Đã ghi: " + daysLogged + "/7 ngày");

            if (tvProtein != null) tvProtein.setText("Đạm: " + (totalProtein / daysLogged) + "g");
            if (tvCarbs != null) tvCarbs.setText("Tinh bột: " + (totalCarbs / daysLogged) + "g");
            if (tvFat != null) tvFat.setText("Béo: " + (totalFat / daysLogged) + "g");

            analyzeNutrition(totalProtein / daysLogged, totalCarbs / daysLogged, totalFat / daysLogged);
        } else {
            if (tvSummary != null)
                tvSummary.setText("Chưa có dữ liệu. Hãy thêm bữa ăn đầu tiên!");
        }

        // Hiển thị tổng calo đã đốt
        if (tvExerciseSummary != null) {
            tvExerciseSummary.setText("🔥 Tổng calo đã đốt 7 ngày: " + totalBurned + " kcal");
        }
    }

    private void analyzeNutrition(int p, int c, int f) {
        if (tvNutritionAnalysis == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("💡 Phân tích: ");
        if (p < 50) sb.append("Đạm thấp, bổ sung thịt/cá. ");
        else sb.append("Đạm tốt. ");

        if (c > 300) sb.append("Tinh bột hơi cao. ");

        sb.append("Ngủ đủ 7-8h để khỏe mạnh!");
        tvNutritionAnalysis.setText(sb.toString());
    }
}