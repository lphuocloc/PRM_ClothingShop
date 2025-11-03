package com.example.clothingshop.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.data.dao.ChatHistoryDao;
import com.example.clothingshop.data.remote.GeminiClient;
import com.example.clothingshop.domain.model.chat.ChatMessage;
import com.example.clothingshop.domain.model.chat.FAQItem;
import com.example.clothingshop.domain.model.chat.SizeGuide;
import com.example.clothingshop.data.repository.OrderRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.dao.ProductDao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Repository trung tâm cho ChatBot.
 * 1) Tìm câu trả lời trong FAQ hoặc SizeGuide.
 * 2) Nếu không có, gọi GeminiClient.
 * 3) Lưu lịch sử vào Room.
 */
public class ChatBotRepository {

    private final ChatHistoryDao chatDao;
    private final GeminiClient geminiClient;
    private final List<FAQItem> faqCache = new ArrayList<>();
    private final List<SizeGuide> sizeGuides = new ArrayList<>();

    public ChatBotRepository(@NonNull Context context) {
        chatDao = DatabaseProvider.getInstance(context).chatHistoryDao();
        geminiClient = new GeminiClient(context);

        // Nạp FAQ & SizeGuide trên background để tránh truy cập DB ở UI thread
        java.util.concurrent.Executor executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            com.example.clothingshop.data.dao.FAQDao faqDao = DatabaseProvider.getInstance(context).faqDao();
            com.example.clothingshop.data.dao.SizeGuideDao sizeGuideDao = DatabaseProvider.getInstance(context).sizeGuideDao();

            // Seed FAQ nếu bảng rỗng
            if (faqDao.count() == 0) {
                List<FAQItem> assetsFaq = readFaqFromAssets(context);
                if (!assetsFaq.isEmpty()) {
                    faqDao.insertAll(assetsFaq);
                }
            }
            synchronized (faqCache) {
                faqCache.clear();
                faqCache.addAll(faqDao.getAll());
            }

            // Seed SizeGuide nếu bảng rỗng
            if (sizeGuideDao.count() == 0) {
                List<SizeGuide> assetsGuides = readSizeGuideFromAssets(context);
                if (!assetsGuides.isEmpty()) {
                    sizeGuideDao.insertAll(assetsGuides);
                }
            }
            synchronized (sizeGuides) {
                sizeGuides.clear();
                sizeGuides.addAll(sizeGuideDao.getAll());
            }
        });
    }

    /**
     * Xử lý câu hỏi người dùng và trả về phản hồi bot.
     */
    public ChatMessage ask(@NonNull String userMessage) throws IOException {
        ChatMessage user = new ChatMessage(UUID.randomUUID().toString(), "USER", userMessage, System.currentTimeMillis());
        chatDao.insert(user);

        // -------- Intent detection --------
        String lower = userMessage.toLowerCase();

        // 0) Kiểm tra FAQ trước (ưu tiên cao)
        for (FAQItem faq : faqCache) {
            if (matches(userMessage, faq.getQuestion())) {
                ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", faq.getAnswer(), System.currentTimeMillis());
                chatDao.insert(bot);
                return bot;
            }
        }

        // 0.5) Xử lý yêu cầu giới thiệu sản phẩm
        if (lower.contains("giới thiệu") || lower.contains("gioi thieu") || lower.equals("bán những gì")) {
            StringBuilder response = new StringBuilder();
            response.append("Shop chúng tôi chuyên bán các sản phẩm thời trang như:\n\n");
            response.append("**Áo sơ mi nam:** Nhiều kiểu dáng, chất liệu tốt cotton, thêm điểm lạ\n\n");
            response.append("**Quần jeans nữ:** Skinny, ôm dáng, ống loe với nhiều màu sắc và kích cỡ\n\n");
            response.append("**Áo khoác dạ:** Dáng dài, màu nổi nhất từ các thương hiệu nổi tiếng\n\n");
            response.append("Bạn muốn xem thêm chi tiết sản phẩm nào không?");
            
            ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", response.toString(), System.currentTimeMillis());
            chatDao.insert(bot);
            return bot;
        }

        // 0.6) Xử lý yêu cầu giới thiệu sản phẩm mới
        if (lower.contains("sản phẩm mới") || lower.contains("hàng mới") || 
            lower.contains("mới ra") || lower.contains("mới về")) {
            ProductDao pDao = DatabaseProvider.getInstance(com.example.clothingshop.MyApp.getContext()).productDao();
            List<com.example.clothingshop.domain.model.Product> allProducts = pDao.getAllProducts();
            
            if (allProducts != null && !allProducts.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                sb.append("Các sản phẩm mới nhất của shop:\n\n");
                
                // Giả định 3 sản phẩm đầu tiên là mới nhất
                int max = Math.min(3, allProducts.size());
                for (int i=0; i<max; i++) {
                    sb.append("**").append(allProducts.get(i).getName()).append("**: ");
                    sb.append(allProducts.get(i).getDescription()).append("\n\n");
                }
                
                sb.append("Bạn quan tâm sản phẩm nào?");
                ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", sb.toString(), System.currentTimeMillis());
                chatDao.insert(bot);
                return bot;
            }
        }

        // 1) Tư vấn size – nếu câu có từ "size" và có số đo cơ bản
        if (userMessage.toLowerCase().contains("size") && !sizeGuides.isEmpty()) {
            // Trả lời mẫu, thực tế cần logic RecommendSizeUseCase
            String answer = "Để chọn size, vui lòng cung cấp chiều cao, cân nặng hoặc xem bảng size chi tiết trên trang sản phẩm.";
            ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", answer, System.currentTimeMillis());
            chatDao.insert(bot);
            return bot;
        }

        // 2) Theo dõi đơn hàng (# mã đơn)
        java.util.regex.Matcher mOrder = java.util.regex.Pattern.compile("#?([A-Za-z0-9]{6,})").matcher(userMessage);
        if (lower.contains("đơn") && mOrder.find()) {
            String orderId = mOrder.group(1);
            OrderRepository orderRepo = new OrderRepository(com.example.clothingshop.MyApp.getContext());
            final StringBuilder ans = new StringBuilder();
            java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            orderRepo.getOrderById(orderId, new RepositoryCallback<com.example.clothingshop.domain.model.Order>() {
                @Override public void onSuccess(com.example.clothingshop.domain.model.Order order) {
                    if (order != null) {
                        ans.append("Đơn #").append(orderId).append(" hiện ở trạng thái \"").append(order.getStatus()).append("\".");
                    } else {
                        ans.append("Xin lỗi, không tìm thấy đơn hàng #").append(orderId);
                    }
                    latch.countDown();
                }
                @Override public void onError(String message) { ans.append("Lỗi: ").append(message); latch.countDown(); }
            });
            try { latch.await(); } catch (InterruptedException ignored) {}
            ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", ans.toString(), System.currentTimeMillis());
            chatDao.insert(bot);
            return bot;
        }

        // 3) Tra cứu sản phẩm
        if (lower.contains("bán") || lower.contains("sản phẩm") || lower.contains("có") || 
            lower.contains("áo thun") || lower.contains("quần jean") || 
            lower.contains("váy") || lower.contains("túi xách") ||
            lower.contains("áo sơ mi") || lower.contains("áo khoác")) {
            ProductDao pDao = DatabaseProvider.getInstance(com.example.clothingshop.MyApp.getContext()).productDao();
            
            // Nếu người dùng chỉ hỏi chung chung về sản phẩm, hiển thị tất cả sản phẩm có trong shop
            if (lower.equals("shop bán gì") || lower.equals("cửa hàng bán gì") || 
                lower.equals("có những sản phẩm nào") || lower.equals("bán những gì") ||
                lower.equals("có bán gì") || lower.equals("có những gì") ||
                lower.equals("sản phẩm") || lower.equals("sản phẩm của shop")) {
                
                List<com.example.clothingshop.domain.model.Product> allProducts = pDao.getAllProducts();
                if (allProducts != null && !allProducts.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Shop có các sản phẩm: ");
                    int max = Math.min(allProducts.size(), 5);
                    for (int i=0; i<max; i++) {
                        sb.append(allProducts.get(i).getName());
                        if (i<max-1) sb.append(", ");
                    }
                    if (allProducts.size() > max) {
                        sb.append(" và một số sản phẩm khác");
                    }
                    sb.append(". Bạn quan tâm sản phẩm nào?");
                    ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", sb.toString(), System.currentTimeMillis());
                    chatDao.insert(bot);
                    return bot;
                }
            }
            
            // Tìm kiếm sản phẩm theo từ khóa người dùng nhập
            List<com.example.clothingshop.domain.model.Product> list = pDao.searchProducts(userMessage);
            String responseText;
            if (list != null && !list.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                sb.append("Shop có ").append(list.size()).append(" kết quả phù hợp. Một số sản phẩm: ");
                int max = Math.min(3, list.size());
                for (int i=0;i<max;i++) {
                    sb.append(list.get(i).getName());
                    if (i<max-1) sb.append(", ");
                }
                sb.append(". Bạn cần xem chi tiết sản phẩm nào?");
                responseText = sb.toString();
            } else {
                responseText = "Hiện shop chưa có sản phẩm phù hợp với yêu cầu của bạn.";
            }
            ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", responseText, System.currentTimeMillis());
            chatDao.insert(bot);
            return bot;
        }

        // 4) Kiểm tra số lượng hàng tồn kho
        if (lower.contains("còn hàng") || lower.contains("tồn kho") || lower.contains("số lượng")) {
            ProductDao pDao = DatabaseProvider.getInstance(com.example.clothingshop.MyApp.getContext()).productDao();
            VariantRepository variantRepo = new VariantRepository(com.example.clothingshop.MyApp.getContext());
            List<com.example.clothingshop.domain.model.Product> list = pDao.searchProducts(userMessage);
            String responseText;
            if (list != null && !list.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                sb.append("Thông tin tồn kho của sản phẩm: ");
                int max = Math.min(3, list.size());
                for (int i=0;i<max;i++) {
                    com.example.clothingshop.domain.model.Product product = list.get(i);
                    final List<com.example.clothingshop.domain.model.ProductVariant> variants = new ArrayList<>();
                    java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
                    variantRepo.getVariantsByProductId(product.getId(), new RepositoryCallback<List<com.example.clothingshop.domain.model.ProductVariant>>() {
                        @Override
                        public void onSuccess(List<com.example.clothingshop.domain.model.ProductVariant> result) {
                            variants.addAll(result);
                            latch.countDown();
                        }
                        @Override
                        public void onError(String message) {
                            latch.countDown();
                        }
                    });
                    try { latch.await(); } catch (InterruptedException ignored) {}
                    int totalStock = 0;
                    for (com.example.clothingshop.domain.model.ProductVariant variant : variants) {
                        totalStock += variant.getQuantityInStock();
                    }
                    sb.append(product.getName()).append(" (Còn: ").append(totalStock).append(" sản phẩm)");
                    if (i<max-1) sb.append(", ");
                }
                responseText = sb.toString();
            } else {
                responseText = "Xin lỗi, không tìm thấy sản phẩm nào phù hợp để kiểm tra tồn kho.";
            }
            ChatMessage bot = new ChatMessage(UUID.randomUUID().toString(), "BOT", responseText, System.currentTimeMillis());
            chatDao.insert(bot);
            return bot;
        }

        // 5) Gọi Gemini (fallback)
        List<ChatMessage> history = chatDao.getLastMessages(20);

        // Thêm system prompt (mô tả shop) ở đầu nếu chưa có
        if (history.isEmpty() || !"SYSTEM".equals(history.get(0).getRole())) {
            String sysText = "Bạn là trợ lý AI cho ứng dụng ClothingShop – cửa hàng thời trang bán quần áo nam nữ, giày và phụ kiện. Trả lời ngắn gọn, thân thiện, bằng tiếng Việt.";
            history.add(0, new ChatMessage(UUID.randomUUID().toString(), "SYSTEM", sysText, System.currentTimeMillis()));
        }

        history.add(user); // đảm bảo user msg nằm cuối
        ChatMessage bot = geminiClient.sendMessage(history);
        chatDao.insert(bot);
        return bot;
    }

    public List<ChatMessage> getHistory() {
        return chatDao.getAll();
    }

    public void insertSystemMessage(String text) {
        ChatMessage sys = new ChatMessage(UUID.randomUUID().toString(), "SYSTEM", text, System.currentTimeMillis());
        chatDao.insert(sys);
    }

    private boolean matches(String userMsg, String pattern) {
        // So khớp đơn giản
        return userMsg.toLowerCase().contains(pattern.toLowerCase());
    }

    // ===== Helper to read assets JSON =====
    private List<FAQItem> readFaqFromAssets(Context context) {
        try {
            java.io.InputStream is = context.getAssets().open("faq.json");
            java.io.InputStreamReader reader = new java.io.InputStreamReader(is, java.nio.charset.StandardCharsets.UTF_8);
            com.google.gson.Gson gson = new com.google.gson.Gson();
            java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<FAQItem>>() {}.getType();
            List<FAQItem> list = gson.fromJson(reader, listType);
            reader.close();
            return list != null ? list : new java.util.ArrayList<>() ;
        } catch (Exception e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }

    private List<SizeGuide> readSizeGuideFromAssets(Context context) {
        try {
            java.io.InputStream is = context.getAssets().open("size_guide.json");
            java.io.InputStreamReader reader = new java.io.InputStreamReader(is, java.nio.charset.StandardCharsets.UTF_8);
            com.google.gson.Gson gson = new com.google.gson.Gson();
            java.lang.reflect.Type listType = new com.google.gson.reflect.TypeToken<List<SizeGuide>>() {}.getType();
            List<SizeGuide> list = gson.fromJson(reader, listType);
            reader.close();
            return list != null ? list : new java.util.ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }
} 