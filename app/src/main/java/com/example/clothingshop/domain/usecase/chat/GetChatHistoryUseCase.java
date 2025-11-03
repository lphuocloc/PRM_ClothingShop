package com.example.clothingshop.domain.usecase.chat;

import com.example.clothingshop.data.repository.ChatBotRepository;
import com.example.clothingshop.domain.model.chat.ChatMessage;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class GetChatHistoryUseCase {
    private final ChatBotRepository repository;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public GetChatHistoryUseCase(ChatBotRepository repository) {
        this.repository = repository;
    }

    public void execute(UseCaseCallback<List<ChatMessage>> callback) {
        executor.execute(() -> {
            List<ChatMessage> history = repository.getHistory();
            callback.onSuccess(history);
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
    }
} 