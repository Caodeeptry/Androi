package com.example.btl;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AIAssistantFragment extends Fragment {

    private RecyclerView rvChat;
    private EditText etMessage;
    private ImageView btnSend;
    private View btnSuggestion1, btnSuggestion2, btnSuggestion3;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList;
    private DatabaseHelper dbHelper;
    private int userId;
    private String currentDate;

    // AI Knowledge Base
    private static final String[] HEALTH_TIPS = {
            "Bạn nên uống ít nhất 2 lít nước mỗi ngày để duy trì sức khỏe tốt.",
            "Tập thể dục 30 phút mỗi ngày giúp đốt cháy 200-300 calo.",
            "Bữa sáng là bữa quan trọng nhất, đừng bỏ qua nhé!",
            "Ăn nhiều rau xanh giúp bổ sung vitamin và chất xơ.",
            "Hạn chế đồ ăn nhanh, chúng chứa nhiều calo rỗng.",
            "Ngủ đủ 7-8 tiếng mỗi đêm giúp cơ thể phục hồi tốt.",
            "Protein giúp xây dựng cơ bắp, hãy bổ sung thịt, cá, trứng.",
            "Carbohydrate là nguồn năng lượng chính, chọn ngũ cốc nguyên hạt.",
            "Trái cây tươi tốt hơn nước ép đóng hộp vì giữ được chất xơ.",
            "Hạn chế đồ chiên rán, thay vào đó hãy hấp hoặc luộc."
    };

    private static final String[][] MEAL_SUGGESTIONS = {
            {"Bữa sáng", "Phở bò (450 kcal)", "Bánh mì trứng (350 kcal)", "Sữa chua + hoa quả (200 kcal)"},
            {"Bữa trưa", "Cơm gà xào (550 kcal)", "Bún chả (500 kcal)", "Salad ức gà (350 kcal)"},
            {"Bữa tối", "Cá hồi nướng (400 kcal)", "Canh rau + đậu phụ (250 kcal)", "Cháo yến mạch (300 kcal)"},
    };

    public static AIAssistantFragment newInstance(int userId) {
        AIAssistantFragment fragment = new AIAssistantFragment();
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
        View view = inflater.inflate(R.layout.fragment_ai_assistant, container, false);

        dbHelper = new DatabaseHelper(getContext());
        currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        rvChat = view.findViewById(R.id.rvChat);
        etMessage = view.findViewById(R.id.etMessage);
        btnSend = view.findViewById(R.id.btnSend);
        btnSuggestion1 = view.findViewById(R.id.btnSuggestion1);
        btnSuggestion2 = view.findViewById(R.id.btnSuggestion2);
        btnSuggestion3 = view.findViewById(R.id.btnSuggestion3);

        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(messageList);
        rvChat.setLayoutManager(new LinearLayoutManager(getContext()));
        rvChat.setAdapter(chatAdapter);

        // Load lịch sử chat
        loadChatHistory();

        // Tin nhắn chào mừng
        if (messageList.isEmpty()) {
            String welcomeMsg = "👋 Xin chào! Tôi là **Trợ lý AI Dinh dưỡng HaUI**!\n\n" +
                    "Tôi có thể giúp bạn:\n" +
                    "🍽️ **Gợi ý thực đơn** theo bữa\n" +
                    "📊 **Phân tích calo** hôm nay\n" +
                    "💡 **Lời khuyên dinh dưỡng**\n" +
                    "📋 **Thực đơn giảm cân/tăng cơ**\n\n" +
                    "Hãy thử hỏi tôi: 'Gợi ý bữa sáng' nhé! 😊";
            addAIMessage(welcomeMsg);
        }

        setupQuickSuggestions();
        setupSendButton();

        return view;
    }

    private void loadChatHistory() {
        List<ChatMessage> history = dbHelper.getChatHistory(userId);
        messageList.addAll(history);
        chatAdapter.notifyDataSetChanged();
        if (!messageList.isEmpty()) {
            rvChat.scrollToPosition(messageList.size() - 1);
        }
    }

    private void setupQuickSuggestions() {
        btnSuggestion1.setOnClickListener(v -> {
            processUserMessage("Gợi ý bữa sáng");
        });

        btnSuggestion2.setOnClickListener(v -> {
            processUserMessage("Tôi cần lời khuyên dinh dưỡng");
        });

        btnSuggestion3.setOnClickListener(v -> {
            processUserMessage("Phân tích calo hôm nay của tôi");
        });
    }

    private void setupSendButton() {
        btnSend.setOnClickListener(v -> {
            String message = etMessage.getText().toString().trim();
            if (!TextUtils.isEmpty(message)) {
                processUserMessage(message);
                etMessage.setText("");
            }
        });
    }

    private void processUserMessage(String message) {
        // Thêm tin nhắn người dùng
        addUserMessage(message);

        // AI xử lý và trả lời (giả lập delay nhẹ cho tự nhiên)
        String aiResponse = generateAIResponse(message.toLowerCase());
        addAIMessage(aiResponse);
    }

    private String generateAIResponse(String userMessage) {
        StringBuilder response = new StringBuilder();

        // 1. Gợi ý bữa sáng
        if (userMessage.contains("gợi ý") && (userMessage.contains("sáng") || userMessage.contains("bữa sáng"))) {
            response.append("🌅 **Gợi ý bữa sáng lành mạnh:**\n\n");
            for (int i = 1; i < MEAL_SUGGESTIONS[0].length; i++) {
                response.append("• ").append(MEAL_SUGGESTIONS[0][i]).append("\n");
            }
            response.append("\n💡 Bữa sáng nên ăn trong vòng 1 giờ sau khi thức dậy.");
        }
        // 2. Gợi ý bữa trưa
        else if (userMessage.contains("gợi ý") && (userMessage.contains("trưa") || userMessage.contains("bữa trưa"))) {
            response.append("☀️ **Gợi ý bữa trưa đầy đủ dinh dưỡng:**\n\n");
            for (int i = 1; i < MEAL_SUGGESTIONS[1].length; i++) {
                response.append("• ").append(MEAL_SUGGESTIONS[1][i]).append("\n");
            }
            response.append("\n💡 Bữa trưa nên chiếm 40% tổng calo trong ngày.");
        }
        // 3. Gợi ý bữa tối
        else if (userMessage.contains("gợi ý") && (userMessage.contains("tối") || userMessage.contains("bữa tối"))) {
            response.append("🌙 **Gợi ý bữa tối nhẹ nhàng:**\n\n");
            for (int i = 1; i < MEAL_SUGGESTIONS[2].length; i++) {
                response.append("• ").append(MEAL_SUGGESTIONS[2][i]).append("\n");
            }
            response.append("\n💡 Nên ăn tối trước 19h và ăn nhẹ thôi nhé.");
        }
        // 4. Gợi ý thực đơn cả ngày
        else if (userMessage.contains("gợi ý") || userMessage.contains("thực đơn")) {
            response.append("📋 **Thực đơn mẫu hôm nay:**\n\n");
            response.append("🌅 **Sáng:** ").append(MEAL_SUGGESTIONS[0][1]).append("\n");
            response.append("☀️ **Trưa:** ").append(MEAL_SUGGESTIONS[1][1]).append("\n");
            response.append("🌙 **Tối:** ").append(MEAL_SUGGESTIONS[2][1]).append("\n\n");
            response.append("📊 Tổng: ~1200-1400 kcal\n");
            response.append("💡 Uống đủ 2 lít nước trong ngày.");
        }
        // 5. Phân tích calo hôm nay
        else if (userMessage.contains("calo") || userMessage.contains("phân tích") ||
                userMessage.contains("hôm nay")) {
            response.append("📊 **Phân tích dinh dưỡng hôm nay:**\n\n");
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            List<Dish> todayDishes = dbHelper.getDishesByDateAndUser(today, userId);

            if (todayDishes.isEmpty()) {
                response.append("⚠️ Bạn chưa ghi chép món ăn nào hôm nay.\n");
                response.append("Hãy thêm món ăn để tôi phân tích nhé!\n");
                response.append("Thử hỏi: 'Gợi ý bữa sáng' để bắt đầu.");
            } else {
                int totalCal = 0, totalProtein = 0, totalCarbs = 0, totalFat = 0;
                for (Dish d : todayDishes) {
                    totalCal += d.getCalories();
                    totalProtein += d.getProtein();
                    totalCarbs += d.getCarbs();
                    totalFat += d.getFat();
                }
                response.append("🔥 Tổng calo: **").append(totalCal).append(" kcal**\n");
                response.append("🥩 Protein: **").append(totalProtein).append("g**\n");
                response.append("🍚 Carbs: **").append(totalCarbs).append("g**\n");
                response.append("🧈 Fat: **").append(totalFat).append("g**\n\n");

                if (totalCal < 1500) {
                    response.append("⚠️ Bạn đang ăn hơi ít, cần bổ sung thêm dinh dưỡng.\n");
                    response.append("💡 Gợi ý: Thêm 1 ly sữa tươi hoặc trái cây.");
                } else if (totalCal > 2500) {
                    response.append("⚠️ Bạn đang ăn hơi nhiều, nên kiểm soát khẩu phần.\n");
                    response.append("💡 Gợi ý: Đi bộ 30 phút để đốt bớt calo.");
                } else {
                    response.append("✅ Lượng calo nạp vào khá cân đối! Tiếp tục phát huy nhé.");
                }
            }
        }
        // 6. Lời khuyên dinh dưỡng
        else if (userMessage.contains("lời khuyên") || userMessage.contains("dinh dưỡng") ||
                userMessage.contains("tips") || userMessage.contains("khỏe")) {
            int randomIndex = (int) (Math.random() * HEALTH_TIPS.length);
            response.append("💡 **Lời khuyên sức khỏe:**\n\n");
            response.append(HEALTH_TIPS[randomIndex]);
        }
        // 7. Giảm cân
        else if (userMessage.contains("giảm cân") || userMessage.contains("giảm béo")) {
            response.append("⚖️ **Kế hoạch giảm cân:**\n\n");
            response.append("• Calo mục tiêu: 1200-1500 kcal/ngày\n");
            response.append("• Tăng cường rau xanh, protein nạc\n");
            response.append("• Hạn chế tinh bột, đồ ngọt\n");
            response.append("• Tập thể dục ít nhất 30 phút/ngày\n");
            response.append("• Uống nước trước bữa ăn\n\n");
            response.append("💡 Thực đơn gợi ý: Salad ức gà (350 kcal) cho bữa trưa.");
        }
        // 8. Tăng cân / tăng cơ
        else if (userMessage.contains("tăng cân") || userMessage.contains("tăng cơ")) {
            response.append("💪 **Kế hoạch tăng cơ:**\n\n");
            response.append("• Calo mục tiêu: 2500-3000 kcal/ngày\n");
            response.append("• Tăng cường protein: thịt bò, cá hồi, trứng\n");
            response.append("• Ăn nhiều bữa nhỏ trong ngày (5-6 bữa)\n");
            response.append("• Bổ sung carbs tốt: khoai lang, yến mạch\n");
            response.append("• Tập gym 3-4 buổi/tuần\n\n");
            response.append("💡 Món gợi ý: Ức gà nướng + khoai lang (500 kcal).");
        }
        // 9. Chào hỏi
        else if (userMessage.contains("xin chào") || userMessage.contains("hello") ||
                userMessage.contains("hi") || userMessage.contains("hey")) {
            response.append("👋 Chào bạn! Tôi là trợ lý AI dinh dưỡng HaUI.\n");
            response.append("Tôi có thể giúp gì cho sức khỏe của bạn hôm nay?\n\n");
            response.append("Thử hỏi:\n");
            response.append("• 'Gợi ý bữa sáng'\n");
            response.append("• 'Phân tích calo hôm nay'\n");
            response.append("• 'Lời khuyên dinh dưỡng'\n");
            response.append("• 'Thực đơn giảm cân'");
        }
        // 10. Cảm ơn
        else if (userMessage.contains("cảm ơn") || userMessage.contains("thanks") ||
                userMessage.contains("tuyệt vời")) {
            response.append("😊 Không có gì! Chúc bạn luôn khỏe mạnh.\n");
            response.append("Nhớ ghi chép bữa ăn đều đặn để tôi theo dõi cho bạn nhé!");
        }
        // 11. Mặc định
        else {
            response.append("🤔 Tôi chưa hiểu rõ yêu cầu của bạn.\n\n");
            response.append("Bạn có thể thử hỏi:\n");
            response.append("🍳 **'Gợi ý bữa sáng/trưa/tối'**\n");
            response.append("📊 **'Phân tích calo hôm nay'**\n");
            response.append("💡 **'Lời khuyên dinh dưỡng'**\n");
            response.append("⚖️ **'Thực đơn giảm cân'**\n");
            response.append("💪 **'Thực đơn tăng cơ'**\n\n");
            response.append("Hoặc chỉ cần chào tôi: 'Xin chào' 👋");
        }

        return response.toString();
    }

    private void addUserMessage(String message) {
        ChatMessage msg = new ChatMessage(message, false, currentDate);
        messageList.add(msg);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);
        dbHelper.saveChatMessage(userId, message, false, currentDate);
    }

    private void addAIMessage(String message) {
        ChatMessage msg = new ChatMessage(message, true, currentDate);
        messageList.add(msg);
        chatAdapter.notifyItemInserted(messageList.size() - 1);
        rvChat.scrollToPosition(messageList.size() - 1);
        dbHelper.saveChatMessage(userId, message, true, currentDate);
    }
}