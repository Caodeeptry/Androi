package com.example.btl;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.List;

public class DishAdapter extends RecyclerView.Adapter<DishAdapter.DishViewHolder> {

    private List<Dish> dishList;
    private OnDishClickListener onDishClickListener;

    // Interface cho sự kiện click
    public interface OnDishClickListener {
        void onDishClick(Dish dish);
    }

    public DishAdapter(List<Dish> dishList, OnDishClickListener listener) {
        this.dishList = dishList;
        this.onDishClickListener = listener;
    }

    @NonNull
    @Override
    public DishViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dish, parent, false);
        return new DishViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DishViewHolder holder, int position) {
        Dish dish = dishList.get(position);
        holder.tvDishName.setText(dish.getName());

        if (dish.getWeightGrams() > 0) {
            holder.tvIngredients.setText("Khối lượng: " + (int)dish.getWeightGrams() + "g | " + dish.getIngredients());
        } else {
            holder.tvIngredients.setText("Thành phần: " + dish.getIngredients());
        }

        holder.tvDishCalories.setText(dish.getCalories() + " kcal");
        holder.tvMacros.setText("P:" + dish.getProtein() + "g | C:" + dish.getCarbs() + "g | F:" + dish.getFat() + "g");

        if (dish.getImagePath() != null && !dish.getImagePath().isEmpty()) {
            File imgFile = new File(dish.getImagePath());
            if (imgFile.exists()) {
                Bitmap myBitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                holder.ivDishThumb.setImageBitmap(myBitmap);
                holder.ivDishThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
            } else {
                holder.ivDishThumb.setImageResource(R.drawable.ic_food_placeholder);
            }
        } else {
            holder.ivDishThumb.setImageResource(R.drawable.ic_food_placeholder);
        }

        // Sự kiện click để sửa món ăn
        holder.itemView.setOnClickListener(v -> {
            if (onDishClickListener != null) {
                onDishClickListener.onDishClick(dish);
            }
        });
    }

    @Override
    public int getItemCount() {
        return dishList.size();
    }

    public void updateData(List<Dish> newList) {
        this.dishList = newList;
        notifyDataSetChanged();
    }

    static class DishViewHolder extends RecyclerView.ViewHolder {
        TextView tvDishName, tvIngredients, tvDishCalories, tvMacros;
        ImageView ivDishThumb;

        public DishViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDishName = itemView.findViewById(R.id.tvDishName);
            tvIngredients = itemView.findViewById(R.id.tvIngredients);
            tvDishCalories = itemView.findViewById(R.id.tvDishCalories);
            tvMacros = itemView.findViewById(R.id.tvMacros);
            ivDishThumb = itemView.findViewById(R.id.ivDishThumb);
        }
    }
}