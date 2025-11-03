package com.example.clothingshop.data.remote;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.clothingshop.R;
import com.example.clothingshop.domain.model.chat.ChatMessage;
import com.google.gson.annotations.SerializedName;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Url;

/**
 * Đơn giản hoá việc gọi Gemini 2.0 REST API (Generative Language) sử dụng Retrofit.
 * Mọi lỗi mạng sẽ ném IOException cho tầng trên xử lý.
 */
public class GeminiClient {

    // Endpoint mặc định của Google Generative Language API
    private static final String BASE_URL = "https://generativelanguage.googleapis.com/";
    // Sử dụng model text-only chuẩn (tránh 404 do gemini-pro đã thay đổi)
    private static final String ENDPOINT_PATH = "v1beta/models/gemini-2.0-flash:generateContent";

    private final GeminiService service;

    /**
     * OkHttp Interceptor để tự động thêm api_key vào query.
     */
    private static class ApiKeyInterceptor implements Interceptor {
        private final String apiKey;
        ApiKeyInterceptor(String apiKey) { this.apiKey = apiKey; }
        @Override
        public Response intercept(@NonNull Chain chain) throws IOException {
            Request original = chain.request();
            HttpUrl url = original.url().newBuilder()
                    .addQueryParameter("key", apiKey)
                    .build();
            Request request = original.newBuilder().url(url).build();
            return chain.proceed(request);
        }
    }

    public GeminiClient(Context context) {
        String apiKey = context.getString(R.string.gemini_api_key);
        OkHttpClient okHttp = new OkHttpClient.Builder()
                .addInterceptor(new ApiKeyInterceptor(apiKey))
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttp)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        service = retrofit.create(GeminiService.class);
    }

    /**
     * Gửi danh sách ChatMessage (lịch sử cuộc hội thoại) và nhận phản hồi ChatMessage từ Gemini.
     */
    public ChatMessage sendMessage(@NonNull List<ChatMessage> history) throws IOException {
        GeminiRequest request = new GeminiRequest();
        request.contents = new ArrayList<>();
        for (ChatMessage msg : history) {
            Content content = new Content();
            switch (msg.getRole().toUpperCase()) {
                case "USER":
                    content.role = "user";
                    break;
                case "BOT":
                    content.role = "model";
                    break;
                case "SYSTEM":
                    // Dùng role=user để tránh lỗi "Content with system role is not supported"
                    content.role = "user";
                    break;
                default:
                    content.role = "user";
                    break;
            }
            Part part = new Part();
            part.text = msg.getText();
            content.parts = new ArrayList<>();
            content.parts.add(part);
            request.contents.add(content);
        }

        Call<GeminiResponse> call = service.generateContent(ENDPOINT_PATH, request);
        retrofit2.Response<GeminiResponse> response = call.execute();
        if (!response.isSuccessful() || response.body() == null ||
                response.body().candidates == null || response.body().candidates.isEmpty()) {
            throw new IOException("Gemini API error: " + response.code());
        }

        Content content = response.body().candidates.get(0).content;
        String answer = content != null ? content.getFirstText() : "";
        return new ChatMessage(UUID.randomUUID().toString(), "BOT", answer, System.currentTimeMillis());
    }

    /** Retrofit service */
    private interface GeminiService {
        @POST
        Call<GeminiResponse> generateContent(@Url String urlPath, @Body GeminiRequest body);
    }

    /* ====== Request / Response POJOs ====== */
    private static class GeminiRequest {
        List<Content> contents;
    }

    private static class Content {
        String role;
        List<Part> parts;

        /** Trả về text của part đầu tiên (nếu có) */
        String getFirstText() {
            if (parts != null && !parts.isEmpty()) {
                return parts.get(0).text;
            }
            return "";
        }
    }

    private static class Part {
        String text;
    }

    private static class GeminiResponse {
        List<Candidate> candidates;
    }

    private static class Candidate {
        Content content;
    }
} 