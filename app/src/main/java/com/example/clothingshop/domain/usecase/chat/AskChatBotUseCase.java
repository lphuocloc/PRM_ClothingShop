package com.example.clothingshop.domain.usecase.chat;

import com.example.clothingshop.data.repository.ChatBotRepository;
import com.example.clothingshop.domain.model.chat.ChatMessage;

import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * UseCase gửi câu hỏi người dùng tới ChatBotRepository và trả về phản hồi.
 */
public class AskChatBotUseCase {

    private final ChatBotRepository repository;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public AskChatBotUseCase(ChatBotRepository repository) {
        this.repository = repository;
    }

    public void execute(String question, UseCaseCallback<ChatMessage> callback) {
        executor.execute(() -> {
            try {
                ChatMessage answer = repository.ask(question);
                callback.onSuccess(answer);
            } catch (IOException e) {
                callback.onError(e.getMessage());
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
} 