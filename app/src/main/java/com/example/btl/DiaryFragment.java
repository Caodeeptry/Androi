package com.example.btl;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DiaryFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private DishAdapter adapter;
    private List<Dish> dishList;
    private TextView tvDate;
    private String selectedDate;
    private int userId;

    private String selectedImagePath = "";
    private ImageView currentDialogImageView;
    private boolean isEditMode = false;
    private int editingDishId = -1;

    private static final Map<String, int[]> NUTRITION_MAP = new HashMap<>();
    static {
        NUTRITION_MAP.put("cơm trắng", new int[]{130, 3, 28, 1});
        NUTRITION_MAP.put("cơm", new int[]{130, 3, 28, 1});
        NUTRITION_MAP.put("phở bò", new int[]{150, 5, 25, 3});
        NUTRITION_MAP.put("phở", new int[]{150, 5, 25, 3});
        NUTRITION_MAP.put("bún", new int[]{110, 2, 24, 0});
        NUTRITION_MAP.put("thịt bò", new int[]{250, 26, 0, 15});
        NUTRITION_MAP.put("thịt gà", new int[]{239, 27, 0, 14});
        NUTRITION_MAP.put("thịt lợn", new int[]{242, 27, 0, 14});
        NUTRITION_MAP.put("cá hồi", new int[]{208, 20, 0, 13});
        NUTRITION_MAP.put("cá", new int[]{120, 18, 0, 5});
        NUTRITION_MAP.put("trứng gà", new int[]{155, 13, 1, 11});
        NUTRITION_MAP.put("trứng", new int[]{155, 13, 1, 11});
        NUTRITION_MAP.put("rau xanh", new int[]{25, 2, 5, 0});
        NUTRITION_MAP.put("rau", new int[]{25, 2, 5, 0});
        NUTRITION_MAP.put("trái cây", new int[]{50, 1, 12, 0});
        NUTRITION_MAP.put("bánh mì", new int[]{265, 9, 49, 3});
        NUTRITION_MAP.put("sữa tươi", new int[]{42, 3, 5, 1});
        NUTRITION_MAP.put("sữa", new int[]{42, 3, 5, 1});
        NUTRITION_MAP.put("sữa chua", new int[]{61, 3, 5, 3});
        NUTRITION_MAP.put("khoai lang", new int[]{86, 2, 20, 0});
        NUTRITION_MAP.put("bơ", new int[]{160, 2, 9, 15});
        NUTRITION_MAP.put("đậu phụ", new int[]{76, 8, 2, 4});
        NUTRITION_MAP.put("tôm", new int[]{99, 24, 0, 0});
        NUTRITION_MAP.put("mì tôm", new int[]{470, 10, 60, 21});
    }

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == getActivity().RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    try {
                        Bitmap bitmap;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                            bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(
                                    requireContext().getContentResolver(), imageUri));
                        } else {
                            bitmap = MediaStore.Images.Media.getBitmap(
                                    requireContext().getContentResolver(), imageUri);
                        }
                        if (currentDialogImageView != null) {
                            currentDialogImageView.setImageBitmap(bitmap);
                            selectedImagePath = saveToInternalStorage(bitmap);
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) openGallery();
            });

    public static DiaryFragment newInstance(int userId) {
        DiaryFragment fragment = new DiaryFragment();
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
        View view = inflater.inflate(R.layout.fragment_diary, container, false);
        dbHelper = new DatabaseHelper(getContext());

        tvDate = view.findViewById(R.id.tvDiaryDate);
        recyclerView = view.findViewById(R.id.rvDiary);

        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        tvDate.setText("Ngày: " + new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date()));

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        dishList = new ArrayList<>();
        adapter = new DishAdapter(dishList, dish -> showEditDishDialog(dish));
        recyclerView.setAdapter(adapter);

        view.findViewById(R.id.btnDiaryPickDate).setOnClickListener(v -> showDatePicker());

        setupSwipeToDelete();
        loadData();
        return view;
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(getContext(), (view, year, month, dayOfMonth) -> {
            cal.set(year, month, dayOfMonth);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
            tvDate.setText("Ngày: " + new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.getTime()));
            loadData();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadData() {
        dishList = dbHelper.getDishesByDateAndUser(selectedDate, userId);
        adapter.updateData(dishList);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).onDataChanged();
        }
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView r, @NonNull RecyclerView.ViewHolder v,
                                  @NonNull RecyclerView.ViewHolder t) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder v, int d) {
                int pos = v.getAdapterPosition();
                Dish deleted = dishList.get(pos);
                dbHelper.deleteDish(deleted.getId());
                dishList.remove(pos);
                adapter.notifyItemRemoved(pos);
                loadData();
                Snackbar.make(recyclerView, "Đã xóa " + deleted.getName(), Snackbar.LENGTH_LONG)
                        .setAction("Hoàn tác", view -> {
                            dbHelper.addDish(deleted);
                            loadData();
                        }).show();
            }
        }).attachToRecyclerView(recyclerView);
    }

    // ===== PHƯƠNG THỨC PUBLIC ĐỂ MAINACTIVITY GỌI =====
    public void openAddDishDialog() {
        isEditMode = false;
        editingDishId = -1;
        showAddDishDialog();
    }

    // ===== MỞ DIALOG SỬA MÓN =====
    private void showEditDishDialog(Dish dish) {
        isEditMode = true;
        editingDishId = dish.getId();
        selectedImagePath = dish.getImagePath() != null ? dish.getImagePath() : "";
        showAddDishDialogWithData(dish);
    }

    public void showAddDishDialog() {
        selectedImagePath = "";
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_dish, null);
        AlertDialog dialog = new AlertDialog.Builder(getContext()).setView(dialogView).create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        // Đổi tiêu đề nếu là chế độ sửa
        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        if (tvTitle != null) {
            tvTitle.setText(isEditMode ? "✏️ Sửa món ăn" : "➕ Thêm món ăn mới");
        }

        currentDialogImageView = dialogView.findViewById(R.id.ivDishImage);

        // Load ảnh cũ nếu có
        if (!selectedImagePath.isEmpty()) {
            File imgFile = new File(selectedImagePath);
            if (imgFile.exists()) {
                currentDialogImageView.setImageURI(Uri.fromFile(imgFile));
            }
        }

        dialogView.findViewById(R.id.btnSelectImage).setOnClickListener(v -> checkPermissionAndOpenGallery());

        EditText etName = dialogView.findViewById(R.id.etDishName);
        EditText etWeight = dialogView.findViewById(R.id.etWeight);
        EditText etCalories = dialogView.findViewById(R.id.etCalories);
        EditText etProtein = dialogView.findViewById(R.id.etProtein);
        EditText etCarbs = dialogView.findViewById(R.id.etCarbs);
        EditText etFat = dialogView.findViewById(R.id.etFat);
        GridLayout gridIngredients = dialogView.findViewById(R.id.gridIngredients);

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        TextWatcher nutritionWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {
                autoCalculateNutrition(etName, etWeight, etCalories, etProtein, etCarbs, etFat);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };

        etName.addTextChangedListener(nutritionWatcher);
        etWeight.addTextChangedListener(nutritionWatcher);

        // Đổi text nút Lưu
        MaterialButton btnSave = dialogView.findViewById(R.id.btnSave);
        btnSave.setText(isEditMode ? "💾 Cập nhật" : "💾 Thêm vào");

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String calStr = etCalories.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(calStr)) {
                Toast.makeText(getContext(), "Vui lòng nhập tên món và calo", Toast.LENGTH_SHORT).show();
                return;
            }

            int calories = Integer.parseInt(calStr);
            double weight = weightStr.isEmpty() ? 100 : Double.parseDouble(weightStr);
            int protein = etProtein.getText().toString().isEmpty() ? 0 : Integer.parseInt(etProtein.getText().toString());
            int carbs = etCarbs.getText().toString().isEmpty() ? 0 : Integer.parseInt(etCarbs.getText().toString());
            int fat = etFat.getText().toString().isEmpty() ? 0 : Integer.parseInt(etFat.getText().toString());

            StringBuilder ingredients = new StringBuilder();
            for (int i = 0; i < gridIngredients.getChildCount(); i++) {
                View child = gridIngredients.getChildAt(i);
                if (child instanceof CheckBox && ((CheckBox) child).isChecked()) {
                    if (ingredients.length() > 0) ingredients.append(", ");
                    ingredients.append(((CheckBox) child).getText());
                }
            }

            if (isEditMode) {
                // CẬP NHẬT món ăn
                dbHelper.updateDish(editingDishId, name, calories, protein, carbs, fat,
                        ingredients.toString(), selectedImagePath, weight, (int)(calories * 100 / weight));
                Toast.makeText(getContext(), "Đã cập nhật món ăn!", Toast.LENGTH_SHORT).show();
            } else {
                // THÊM MỚI món ăn
                Dish newDish = new Dish(name, calories, protein, carbs, fat, ingredients.toString(),
                        selectedDate, selectedImagePath, "Khác", userId);
                newDish.setWeightGrams(weight);
                newDish.setCaloriesPer100g((int)(calories * 100 / weight));
                dbHelper.addDish(newDish);
                Toast.makeText(getContext(), "Đã thêm món ăn thành công!", Toast.LENGTH_SHORT).show();
            }
            loadData();
            dialog.dismiss();
        });

        dialog.show();
    }

    // ===== DIALOG SỬA VỚI DỮ LIỆU CÓ SẴN =====
    private void showAddDishDialogWithData(Dish dish) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_dish, null);
        AlertDialog dialog = new AlertDialog.Builder(getContext()).setView(dialogView).create();
        if (dialog.getWindow() != null)
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        if (tvTitle != null) {
            tvTitle.setText("✏️ Sửa món ăn");
        }

        currentDialogImageView = dialogView.findViewById(R.id.ivDishImage);

        // Load ảnh
        if (dish.getImagePath() != null && !dish.getImagePath().isEmpty()) {
            File imgFile = new File(dish.getImagePath());
            if (imgFile.exists()) {
                currentDialogImageView.setImageURI(Uri.fromFile(imgFile));
            }
        }

        dialogView.findViewById(R.id.btnSelectImage).setOnClickListener(v -> checkPermissionAndOpenGallery());

        EditText etName = dialogView.findViewById(R.id.etDishName);
        EditText etWeight = dialogView.findViewById(R.id.etWeight);
        EditText etCalories = dialogView.findViewById(R.id.etCalories);
        EditText etProtein = dialogView.findViewById(R.id.etProtein);
        EditText etCarbs = dialogView.findViewById(R.id.etCarbs);
        EditText etFat = dialogView.findViewById(R.id.etFat);
        GridLayout gridIngredients = dialogView.findViewById(R.id.gridIngredients);

        // ĐIỀN DỮ LIỆU CŨ
        etName.setText(dish.getName());
        etCalories.setText(String.valueOf(dish.getCalories()));
        etWeight.setText(String.valueOf((int)dish.getWeightGrams()));
        etProtein.setText(String.valueOf(dish.getProtein()));
        etCarbs.setText(String.valueOf(dish.getCarbs()));
        etFat.setText(String.valueOf(dish.getFat()));

        // Check các checkbox theo ingredients cũ
        String[] oldIngs = dish.getIngredients().split(", ");
        for (int i = 0; i < gridIngredients.getChildCount(); i++) {
            View child = gridIngredients.getChildAt(i);
            if (child instanceof CheckBox) {
                String text = ((CheckBox) child).getText().toString();
                for (String ing : oldIngs) {
                    if (text.equals(ing)) {
                        ((CheckBox) child).setChecked(true);
                        break;
                    }
                }
            }
        }

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());

        TextWatcher nutritionWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int count, int after) {
                autoCalculateNutrition(etName, etWeight, etCalories, etProtein, etCarbs, etFat);
            }
            @Override
            public void afterTextChanged(Editable s) {}
        };

        etName.addTextChangedListener(nutritionWatcher);
        etWeight.addTextChangedListener(nutritionWatcher);

        MaterialButton btnSave = dialogView.findViewById(R.id.btnSave);
        btnSave.setText("💾 Cập nhật");

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String calStr = etCalories.getText().toString().trim();
            String weightStr = etWeight.getText().toString().trim();

            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(calStr)) {
                Toast.makeText(getContext(), "Vui lòng nhập tên món và calo", Toast.LENGTH_SHORT).show();
                return;
            }

            int calories = Integer.parseInt(calStr);
            double weight = weightStr.isEmpty() ? 100 : Double.parseDouble(weightStr);
            int protein = etProtein.getText().toString().isEmpty() ? 0 : Integer.parseInt(etProtein.getText().toString());
            int carbs = etCarbs.getText().toString().isEmpty() ? 0 : Integer.parseInt(etCarbs.getText().toString());
            int fat = etFat.getText().toString().isEmpty() ? 0 : Integer.parseInt(etFat.getText().toString());

            StringBuilder ingredients = new StringBuilder();
            for (int i = 0; i < gridIngredients.getChildCount(); i++) {
                View child = gridIngredients.getChildAt(i);
                if (child instanceof CheckBox && ((CheckBox) child).isChecked()) {
                    if (ingredients.length() > 0) ingredients.append(", ");
                    ingredients.append(((CheckBox) child).getText());
                }
            }

            dbHelper.updateDish(editingDishId, name, calories, protein, carbs, fat,
                    ingredients.toString(), selectedImagePath.isEmpty() ? dish.getImagePath() : selectedImagePath,
                    weight, (int)(calories * 100 / weight));
            loadData();
            dialog.dismiss();
            Toast.makeText(getContext(), "Đã cập nhật món ăn!", Toast.LENGTH_SHORT).show();
        });

        dialog.show();
    }

    // ===== THÊM IMPORT =====
    private void checkPermissionAndOpenGallery() {
        String permission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                ? Manifest.permission.READ_MEDIA_IMAGES
                : Manifest.permission.READ_EXTERNAL_STORAGE;

        if (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED) {
            openGallery();
        } else {
            requestPermissionLauncher.launch(permission);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickImageLauncher.launch(intent);
    }

    private String saveToInternalStorage(Bitmap bitmap) {
        File dir = requireContext().getExternalFilesDir("dish_images");
        if (dir != null && !dir.exists()) dir.mkdirs();
        File file = new File(dir, "dish_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file.getAbsolutePath();
    }

    // ===== PHẦN TỰ ĐỘNG TÍNH DINH DƯỠNG =====
    private void autoCalculateNutrition(EditText etName, EditText etWeight,
                                        EditText etCalories, EditText etProtein,
                                        EditText etCarbs, EditText etFat) {
        String name = etName.getText().toString().toLowerCase().trim();
        String weightStr = etWeight.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(weightStr)) return;

        try {
            double weight = Double.parseDouble(weightStr);

            for (Map.Entry<String, int[]> entry : NUTRITION_MAP.entrySet()) {
                if (name.contains(entry.getKey())) {
                    int[] nutrition = entry.getValue();
                    int calPer100 = nutrition[0];
                    int proteinPer100 = nutrition[1];
                    int carbsPer100 = nutrition[2];
                    int fatPer100 = nutrition[3];

                    int totalCal = (int) (calPer100 * weight / 100);
                    int totalProtein = (int) (proteinPer100 * weight / 100);
                    int totalCarbs = (int) (carbsPer100 * weight / 100);
                    int totalFat = (int) (fatPer100 * weight / 100);

                    etCalories.setText(String.valueOf(totalCal));
                    etProtein.setText(String.valueOf(totalProtein));
                    etCarbs.setText(String.valueOf(totalCarbs));
                    etFat.setText(String.valueOf(totalFat));
                    return;
                }
            }
        } catch (NumberFormatException e) {
            // Không làm gì nếu weight không hợp lệ
        }
    }
}