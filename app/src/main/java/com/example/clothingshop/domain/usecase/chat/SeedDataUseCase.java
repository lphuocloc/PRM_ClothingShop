package com.example.clothingshop.domain.usecase.chat;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.clothingshop.data.repository.FAQRepository;
import com.example.clothingshop.data.repository.RepositoryCallback;
import com.example.clothingshop.data.repository.SizeGuideRepository;

public class SeedDataUseCase {

    private static final String PREF_NAME = "seed_data_pref";
    private static final String KEY_SEEDED = "is_seeded";

    private final Context context;
    private final FAQRepository faqRepository;
    private final SizeGuideRepository sizeGuideRepository;

    public SeedDataUseCase(Context context) {
        this.context = context.getApplicationContext();
        faqRepository = new FAQRepository(this.context);
        sizeGuideRepository = new SizeGuideRepository(this.context);
    }

    public void execute(UseCaseCallback<Void> callback) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(KEY_SEEDED, false)) {
            callback.onSuccess(null);
            return;
        }

        // Seed FAQ first
        faqRepository.seedIfNeeded(new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Seed size guide
                sizeGuideRepository.seedIfNeeded(new RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        prefs.edit().putBoolean(KEY_SEEDED, true).apply();
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    public interface UseCaseCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
} 