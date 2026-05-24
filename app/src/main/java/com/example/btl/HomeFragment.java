package com.example.btl;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class HomeFragment extends Fragment implements SensorEventListener {

    private DatabaseHelper dbHelper;
    private int userId;

    private TextView tvHomeDateHeader, tvRemainingCalories, tvTargetVal, tvIntakeVal, tvExerciseVal;
    private TextView tvProteinStat, tvCarbsStat, tvFatStat;
    private TextView tvHomeAIAnalysis;
    private TextView tvSteps, tvWaterCount;
    private TextView tvGreeting, tvUserName;
    private ImageView ivUserAvatar;
    private CircularProgressIndicator calorieProgress;
    private LinearProgressIndicator barProtein, barCarbs, barFat, stepsProgress, waterProgress;
    private MaterialButton btnAddWater;

    // Minigame
    private TextView tvGameQuestion, tvGameScore, tvGameResult;
    private MaterialButton btnAnswer1, btnAnswer2, btnAnswer3, btnNewGame;
    private int gameScore = 0;
    private int correctCalories = 0;
    private String currentFoodName = "";

    private static final String[][] FOOD_QUIZ = {
            {"Phở bò (1 tô)", "450", "350", "250", "550"},
            {"Cơm trắng (1 bát)", "130", "200", "100", "180"},
            {"Trứng gà luộc (1 quả)", "155", "100", "200", "80"},
            {"Bánh mì thịt", "350", "250", "450", "300"},
            {"Sữa tươi (1 ly 250ml)", "120", "80", "200", "150"},
            {"Gà rán (1 miếng)", "350", "250", "450", "200"},
            {"Salad rau trộn", "50", "100", "25", "80"},
            {"Khoai lang luộc", "86", "120", "60", "150"},
            {"Chuối (1 quả)", "105", "80", "150", "60"},
            {"Bơ (nửa quả)", "160", "120", "200", "100"},
    };

    private SensorManager sensorManager;
    private Sensor stepSensor;
    private int stepCount = 0;
    private String currentDate;
    private int currentWaterMl = 0;
    private static final int WATER_TARGET = 2000;
    private static final int STEP_TARGET = 3000;

    public static HomeFragment newInstance(int userId) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putInt("userId", userId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) userId = getArguments().getInt("userId");
        sensorManager = (SensorManager) requireContext().getSystemService(Context.SENSOR_SERVICE);
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        dbHelper = new DatabaseHelper(getContext());
        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Header
        ivUserAvatar = view.findViewById(R.id.ivUserAvatar);
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvUserName = view.findViewById(R.id.tvUserName);
        tvHomeDateHeader = view.findViewById(R.id.tvHomeDateHeader);

        // Calorie
        calorieProgress = view.findViewById(R.id.homeCaloriesProgress);
        tvRemainingCalories = view.findViewById(R.id.tvHomeRemainingCalories);
        tvTargetVal = view.findViewById(R.id.tvTargetVal);
        tvIntakeVal = view.findViewById(R.id.tvIntakeVal);
        tvExerciseVal = view.findViewById(R.id.tvExerciseVal);

        // Macros
        barProtein = view.findViewById(R.id.barProtein);
        barCarbs = view.findViewById(R.id.barCarbs);
        barFat = view.findViewById(R.id.barFat);
        tvProteinStat = view.findViewById(R.id.tvProteinStat);
        tvCarbsStat = view.findViewById(R.id.tvCarbsStat);
        tvFatStat = view.findViewById(R.id.tvFatStat);

        // AI
        tvHomeAIAnalysis = view.findViewById(R.id.tvHomeAIAnalysis);

        // Steps + Water
        tvSteps = view.findViewById(R.id.tvSteps);
        stepsProgress = view.findViewById(R.id.stepsProgress);
        tvWaterCount = view.findViewById(R.id.tvWaterCount);
        waterProgress = view.findViewById(R.id.waterProgress);
        btnAddWater = view.findViewById(R.id.btnAddWater);

        // Minigame
        tvGameQuestion = view.findViewById(R.id.tvGameQuestion);
        tvGameScore = view.findViewById(R.id.tvGameScore);
        tvGameResult = view.findViewById(R.id.tvGameResult);
        btnAnswer1 = view.findViewById(R.id.btnAnswer1);
        btnAnswer2 = view.findViewById(R.id.btnAnswer2);
        btnAnswer3 = view.findViewById(R.id.btnAnswer3);
        btnNewGame = view.findViewById(R.id.btnNewGame);

        // Hiển thị ngày
        String dateDisplay = new SimpleDateFormat("EEEE, dd 'THG' MM", new Locale("vi", "VN"))
                .format(new Date()).toUpperCase();
        if (tvHomeDateHeader != null) tvHomeDateHeader.setText(dateDisplay);

        // Load dữ liệu nước + bước
        SharedPreferences prefs = requireContext().getSharedPreferences("HealthPrefs_" + userId, Context.MODE_PRIVATE);
        currentWaterMl = prefs.getInt("water_" + currentDate, 0);
        stepCount = prefs.getInt("steps_" + currentDate, 0);
        gameScore = prefs.getInt("gameScore", 0);
        updateWaterUI();
        updateStepsUI();
        updateGameScoreUI();

        if (btnAddWater != null) {
            btnAddWater.setOnClickListener(v -> {
                currentWaterMl += 250;
                prefs.edit().putInt("water_" + currentDate, currentWaterMl).apply();
                updateWaterUI();
                loadData();
            });
        }

        // Setup minigame
        setupMinigame(prefs);

        loadData();
        return view;
    }

    // ==================== MINIGAME ====================
    private void setupMinigame(SharedPreferences prefs) {
        generateNewQuestion();

        View.OnClickListener answerListener = v -> {
            MaterialButton btn = (MaterialButton) v;
            int answer = Integer.parseInt(btn.getText().toString());
            checkAnswer(answer, prefs);
        };

        btnAnswer1.setOnClickListener(answerListener);
        btnAnswer2.setOnClickListener(answerListener);
        btnAnswer3.setOnClickListener(answerListener);

        btnNewGame.setOnClickListener(v -> {
            generateNewQuestion();
            btnNewGame.setVisibility(View.GONE);
            tvGameResult.setText("");
            enableAnswerButtons(true);
        });
    }

    private void generateNewQuestion() {
        Random rand = new Random();
        int index = rand.nextInt(FOOD_QUIZ.length);
        String[] question = FOOD_QUIZ[index];

        currentFoodName = question[0];
        correctCalories = Integer.parseInt(question[1]);

        tvGameQuestion.setText("🤔 " + currentFoodName + "\nbao nhiêu calo?");

        // Lấy 3 đáp án sai + đáp án đúng, xáo trộn
        List<String> answers = new ArrayList<>();
        answers.add(question[1]); // Đáp án đúng
        answers.add(question[2]);
        answers.add(question[3]);
        Collections.shuffle(answers);

        btnAnswer1.setText(answers.get(0));
        btnAnswer2.setText(answers.get(1));
        btnAnswer3.setText(answers.get(2));

        tvGameResult.setText("");
        enableAnswerButtons(true);
    }

    private void checkAnswer(int answer, SharedPreferences prefs) {
        if (answer == correctCalories) {
            gameScore += 10;
            tvGameResult.setText("✅ Chính xác! +10 điểm 🎉\n" + currentFoodName + " có " + correctCalories + " calo");
            tvGameResult.setTextColor(Color.parseColor("#81C784"));
        } else {
            tvGameResult.setText("❌ Sai rồi! " + currentFoodName + "\ncó " + correctCalories + " calo nhé!");
            tvGameResult.setTextColor(Color.parseColor("#EF5350"));
        }

        updateGameScoreUI();
        prefs.edit().putInt("gameScore", gameScore).apply();
        enableAnswerButtons(false);
        btnNewGame.setVisibility(View.VISIBLE);
    }

    private void enableAnswerButtons(boolean enable) {
        btnAnswer1.setEnabled(enable);
        btnAnswer2.setEnabled(enable);
        btnAnswer3.setEnabled(enable);
        if (!enable) {
            btnAnswer1.setAlpha(0.5f);
            btnAnswer2.setAlpha(0.5f);
            btnAnswer3.setAlpha(0.5f);
        } else {
            btnAnswer1.setAlpha(1f);
            btnAnswer2.setAlpha(1f);
            btnAnswer3.setAlpha(1f);
        }
    }

    private void updateGameScoreUI() {
        if (tvGameScore != null) tvGameScore.setText("🏆 " + gameScore);
    }

    // ==================== WATER / STEPS ====================
    private void updateWaterUI() {
        if (tvWaterCount != null) tvWaterCount.setText(currentWaterMl + " / " + WATER_TARGET + " ml");
        if (waterProgress != null) waterProgress.setProgress(Math.min((currentWaterMl * 100) / WATER_TARGET, 100));
    }

    private void updateStepsUI() {
        if (tvSteps != null) tvSteps.setText(stepCount + " / " + STEP_TARGET);
        if (stepsProgress != null) stepsProgress.setProgress(Math.min((stepCount * 100) / STEP_TARGET, 100));
    }

    // ==================== LOAD DATA ====================
    public void loadData() {
        if (dbHelper == null || getContext() == null) return;
        Cursor cursor = dbHelper.getUserData(userId);
        if (cursor != null && cursor.moveToFirst()) {
            String username = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_NAME));
            String gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_GENDER));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_AGE));
            int height = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_HEIGHT));
            int weight = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_WEIGHT));
            String goal = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_GOAL));
            cursor.close();

            if (tvGreeting != null) tvGreeting.setText("Xin chào,");
            if (tvUserName != null) tvUserName.setText(username);

            double bmr = "Nam".equals(gender) ? (10 * weight + 6.25 * height - 5 * age + 5)
                    : (10 * weight + 6.25 * height - 5 * age - 161);
            int target = (int) (bmr * 1.375);
            if ("Giảm cân".equals(goal)) target -= 500;
            else if ("Tăng cân".equals(goal)) target += 500;

            if (tvTargetVal != null) tvTargetVal.setText(String.format(Locale.getDefault(), "%,d", target));

            List<Dish> dishes = dbHelper.getDishesByDateAndUser(currentDate, userId);
            int totalIntake = 0, p = 0, c = 0, f = 0;
            for (Dish d : dishes) {
                totalIntake += d.getCalories();
                p += d.getProtein();
                c += d.getCarbs();
                f += d.getFat();
            }

            int burned = dbHelper.getBurnedCaloriesByDate(userId, currentDate);
            int remaining = target - totalIntake + burned;

            if (tvRemainingCalories != null) tvRemainingCalories.setText(String.valueOf(Math.max(remaining, 0)));
            if (tvIntakeVal != null) tvIntakeVal.setText(String.valueOf(totalIntake));
            if (tvExerciseVal != null) tvExerciseVal.setText(String.valueOf(burned));
            if (calorieProgress != null) calorieProgress.setProgress(Math.min((totalIntake * 100) / Math.max(target, 1), 100));

            int pTarget = Math.max((int) (target * 0.2 / 4), 1);
            int cTarget = Math.max((int) (target * 0.5 / 4), 1);
            int fTarget = Math.max((int) (target * 0.3 / 9), 1);

            if (tvProteinStat != null) tvProteinStat.setText(p + "/" + pTarget + "g");
            if (tvCarbsStat != null) tvCarbsStat.setText(c + "/" + cTarget + "g");
            if (tvFatStat != null) tvFatStat.setText(f + "/" + fTarget + "g");
            if (barProtein != null) barProtein.setProgress(Math.min((p * 100) / pTarget, 100));
            if (barCarbs != null) barCarbs.setProgress(Math.min((c * 100) / cTarget, 100));
            if (barFat != null) barFat.setProgress(Math.min((f * 100) / fTarget, 100));

            if (tvHomeAIAnalysis != null) {
                if (dishes.isEmpty()) {
                    tvHomeAIAnalysis.setText("Chào " + username + "! Hãy thêm bữa ăn đầu tiên để AI phân tích.");
                } else if (totalIntake < target * 0.8) {
                    tvHomeAIAnalysis.setText(username + " ơi, bạn đang nạp thiếu năng lượng. Bổ sung thêm đạm và rau xanh nhé!");
                } else if (totalIntake > target * 1.1) {
                    tvHomeAIAnalysis.setText("Năng lượng hơi dư rồi " + username + ". Vận động 15 phút nha!");
                } else {
                    tvHomeAIAnalysis.setText("Tuyệt vời " + username + "! Mức năng lượng rất lý tưởng!");
                }
            }
        }
    }

    // ==================== SENSOR ====================
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            stepCount = (int) event.values[0];
            updateStepsUI();
            if (getContext() != null) {
                requireContext().getSharedPreferences("HealthPrefs_" + userId, Context.MODE_PRIVATE)
                        .edit().putInt("steps_" + currentDate, stepCount).apply();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    public void onResume() {
        super.onResume();
        if (stepSensor != null) sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}