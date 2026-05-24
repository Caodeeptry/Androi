package com.example.btl;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private int userId;
    private TextView tvBMI, tvStatus, tvEvaluation;
    private EditText etWeight, etHeight, etAge;
    private RadioGroup rgGender;
    private RadioButton rbMale, rbFemale;
    private Spinner spGoal;
    private MaterialButton btnUpdate, btnLogout;

    public static ProfileFragment newInstance(int userId) {
        ProfileFragment fragment = new ProfileFragment();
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
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        dbHelper = new DatabaseHelper(getContext());

        tvBMI = view.findViewById(R.id.tvProfileBMI);
        tvStatus = view.findViewById(R.id.tvProfileStatus);
        tvEvaluation = view.findViewById(R.id.tvHealthEvaluation);
        etWeight = view.findViewById(R.id.etProfileWeight);
        etHeight = view.findViewById(R.id.etProfileHeight);
        etAge = view.findViewById(R.id.etProfileAge);
        rgGender = view.findViewById(R.id.rgProfileGender);
        rbMale = view.findViewById(R.id.rbProfileMale);
        rbFemale = view.findViewById(R.id.rbProfileFemale);
        spGoal = view.findViewById(R.id.spGoal);
        btnUpdate = view.findViewById(R.id.btnUpdateProfile);
        btnLogout = view.findViewById(R.id.btnLogout);

        setupGoalSpinner();
        loadUserData();

        if (btnUpdate != null) {
            btnUpdate.setOnClickListener(v -> updateHealthData());
        }

        // NÚT ĐĂNG XUẤT
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                new AlertDialog.Builder(getContext())
                        .setTitle("Đăng xuất")
                        .setMessage("Bạn có chắc muốn đăng xuất?")
                        .setPositiveButton("Đăng xuất", (dialog, which) -> {
                            requireActivity().getSharedPreferences("UserPrefs", 0).edit().clear().apply();
                            Toast.makeText(getContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(getActivity(), LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            requireActivity().finish();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });
        }

        return view;
    }

    private void setupGoalSpinner() {
        if (getContext() == null || spGoal == null) return;
        String[] goals = {"Giảm cân", "Duy trì", "Tăng cân"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, goals);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spGoal.setAdapter(adapter);
    }

    private void loadUserData() {
        if (dbHelper == null) return;
        Cursor cursor = dbHelper.getUserData(userId);
        if (cursor != null && cursor.moveToFirst()) {
            String gender = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_GENDER));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_AGE));
            int height = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_HEIGHT));
            int weight = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_WEIGHT));
            String goal = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_USER_GOAL));
            cursor.close();

            if (etWeight != null) etWeight.setText(String.valueOf(weight));
            if (etHeight != null) etHeight.setText(String.valueOf(height));
            if (etAge != null) etAge.setText(String.valueOf(age));

            if ("Nam".equals(gender)) {
                if (rbMale != null) rbMale.setChecked(true);
            } else {
                if (rbFemale != null) rbFemale.setChecked(true);
            }

            if (goal != null && spGoal != null) {
                for (int i = 0; i < spGoal.getCount(); i++) {
                    if (goal.equals(spGoal.getItemAtPosition(i).toString())) {
                        spGoal.setSelection(i);
                        break;
                    }
                }
            }

            calculateAndDisplayBMI(height, weight);
        }
    }

    private void calculateAndDisplayBMI(int height, int weight) {
        if (height <= 0 || tvBMI == null) return;
        double heightM = height / 100.0;
        double bmi = weight / (heightM * heightM);
        tvBMI.setText(String.format(Locale.getDefault(), "%.1f", bmi));

        String status, evaluation;
        int color;

        if (bmi < 18.5) {
            status = "Gầy";
            color = Color.parseColor("#2196F3");
            evaluation = "Bạn đang thiếu cân. Cần bổ sung thêm dinh dưỡng.";
        } else if (bmi < 25) {
            status = "Cân đối";
            color = Color.parseColor("#4CAF50");
            evaluation = "Tuyệt vời! Chỉ số BMI của bạn rất lý tưởng.";
        } else if (bmi < 30) {
            status = "Thừa cân";
            color = Color.parseColor("#FF9800");
            evaluation = "Bạn đang thừa cân. Nên tăng cường vận động.";
        } else {
            status = "Béo phì";
            color = Color.parseColor("#F44336");
            evaluation = "Cảnh báo béo phì! Hãy kiểm soát calo nạp vào.";
        }

        if (tvStatus != null) {
            tvStatus.setText(status);
            tvStatus.setTextColor(color);
        }
        if (tvEvaluation != null) tvEvaluation.setText(evaluation);
    }

    private void updateHealthData() {
        if (etWeight == null || etHeight == null || etAge == null || spGoal == null) return;

        String wStr = etWeight.getText().toString().trim();
        String hStr = etHeight.getText().toString().trim();
        String aStr = etAge.getText().toString().trim();
        String goal = spGoal.getSelectedItem().toString();

        if (TextUtils.isEmpty(wStr) || TextUtils.isEmpty(hStr) || TextUtils.isEmpty(aStr)) {
            Toast.makeText(getContext(), "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int weight = (int) Double.parseDouble(wStr);
            int height = Integer.parseInt(hStr);
            int age = Integer.parseInt(aStr);
            String gender = (rbMale != null && rbMale.isChecked()) ? "Nam" : "Nữ";

            if (dbHelper.updateUser(userId, gender, age, height, weight, goal)) {
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                dbHelper.logWeight(userId, weight, today);
                calculateAndDisplayBMI(height, weight);
                Toast.makeText(getContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).onDataChanged();
                }
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Lỗi nhập liệu", Toast.LENGTH_SHORT).show();
        }
    }
}