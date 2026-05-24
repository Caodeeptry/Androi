package com.example.btl;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<ChatMessage> messageList;

    public ChatAdapter(List<ChatMessage> messageList) {
        this.messageList = messageList;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = messageList.get(position);
        holder.tvMessage.setText(message.getMessage());

        if (message.isAI()) {
            // AI: nền tím đậm, chữ trắng
            holder.tvMessage.setBackgroundResource(R.drawable.bg_chat_ai);
            holder.tvMessage.setTextColor(Color.parseColor("#FFFFFF"));
            // Căn trái
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.tvMessage.getLayoutParams();
            params.gravity = android.view.Gravity.START;
            holder.tvMessage.setLayoutParams(params);
        } else {
            // User: nền tím sáng, chữ trắng
            holder.tvMessage.setBackgroundResource(R.drawable.bg_chat_user);
            holder.tvMessage.setTextColor(Color.parseColor("#FFFFFF"));
            // Căn phải
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.tvMessage.getLayoutParams();
            params.gravity = android.view.Gravity.END;
            holder.tvMessage.setLayoutParams(params);
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvChatMessage);
        }
    }
}