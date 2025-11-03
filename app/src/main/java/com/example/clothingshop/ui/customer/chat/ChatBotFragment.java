package com.example.clothingshop.ui.customer.chat;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.clothingshop.databinding.FragmentChatBotBinding;

public class ChatBotFragment extends Fragment {

    private FragmentChatBotBinding binding;
    private ChatBotViewModel viewModel;
    private MessageAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChatBotBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ChatBotViewModel.class);
        adapter = new MessageAdapter();
        binding.recyclerViewMessages.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewMessages.setAdapter(adapter);

        viewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            adapter.setMessages(messages);
            binding.recyclerViewMessages.scrollToPosition(adapter.getItemCount() - 1);
        });

        binding.buttonSend.setOnClickListener(v -> {
            String msg = binding.editTextMessage.getText() != null ? binding.editTextMessage.getText().toString() : "";
            if (!TextUtils.isEmpty(msg)) {
                // Hiển thị ngay tin nhắn của người dùng
                com.example.clothingshop.domain.model.chat.ChatMessage temp =
                        new com.example.clothingshop.domain.model.chat.ChatMessage(
                                java.util.UUID.randomUUID().toString(),
                                "USER",
                                msg,
                                System.currentTimeMillis());
                adapter.addMessage(temp);
                binding.recyclerViewMessages.scrollToPosition(adapter.getItemCount() - 1);

                // Gửi đến ViewModel xử lý
                viewModel.sendMessage(msg);
                binding.editTextMessage.setText("");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
} 