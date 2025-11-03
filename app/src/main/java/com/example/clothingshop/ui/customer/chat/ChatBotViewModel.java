package com.example.clothingshop.ui.customer.chat;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.clothingshop.data.repository.ChatBotRepository;
import com.example.clothingshop.domain.model.chat.ChatMessage;
import com.example.clothingshop.domain.usecase.chat.AskChatBotUseCase;
import com.example.clothingshop.domain.usecase.chat.GetChatHistoryUseCase;

import java.util.List;

public class ChatBotViewModel extends AndroidViewModel {

    private final ChatBotRepository repository;
    private final AskChatBotUseCase askUseCase;
    private final GetChatHistoryUseCase historyUseCase;

    private final MutableLiveData<List<ChatMessage>> messagesLiveData = new MutableLiveData<>();

    public ChatBotViewModel(@NonNull Application application) {
        super(application);
        repository = new ChatBotRepository(application);
        askUseCase = new AskChatBotUseCase(repository);
        historyUseCase = new GetChatHistoryUseCase(repository);
        loadHistory();

        // Đăng ký lắng nghe broadcast thay đổi trạng thái đơn
        android.content.IntentFilter filter = new android.content.IntentFilter("com.example.clothingshop.ORDER_STATUS_CHANGED");
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            application.registerReceiver(orderReceiver, filter, android.content.Context.RECEIVER_NOT_EXPORTED);
        } else {
            application.registerReceiver(orderReceiver, filter);
        }
    }

    private void loadHistory() {
        historyUseCase.execute(messagesLiveData::postValue);
    }

    public LiveData<List<ChatMessage>> getMessages() {
        return messagesLiveData;
    }

    public void sendMessage(String text) {
        askUseCase.execute(text, new AskChatBotUseCase.UseCaseCallback<ChatMessage>() {
            @Override
            public void onSuccess(ChatMessage result) {
                loadHistory();
            }

            @Override
            public void onError(String message) {
                repository.insertSystemMessage("Xin lỗi, đã xảy ra lỗi: " + message);
                loadHistory();
            }
        });
    }

    private final android.content.BroadcastReceiver orderReceiver = new android.content.BroadcastReceiver() {
        @Override
        public void onReceive(android.content.Context context, android.content.Intent intent) {
            String orderId = intent.getStringExtra("orderId");
            String status = intent.getStringExtra("status");
            if (orderId != null && status != null) {
                String text = "Đơn " + orderId + " đã chuyển sang trạng thái " + status;
                repository.insertSystemMessage(text);
                loadHistory();
            }
        }
    };
} 