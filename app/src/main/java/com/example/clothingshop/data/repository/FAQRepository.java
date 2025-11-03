package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.FAQDao;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.chat.FAQItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class FAQRepository {
    private final FAQDao faqDao;
    private final Context context;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public FAQRepository(Context context) {
        this.context = context.getApplicationContext();
        faqDao = DatabaseProvider.getInstance(this.context).faqDao();
    }

    public void seedIfNeeded(RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (faqDao.count() == 0) {
                    List<FAQItem> list = loadFromAssets();
                    faqDao.insertAll(list);
                }
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    private List<FAQItem> loadFromAssets() throws Exception {
        InputStream is = context.getAssets().open("faq.json");
        Type listType = new TypeToken<List<FAQItem>>() {}.getType();
        return new Gson().fromJson(new InputStreamReader(is), listType);
    }

    public List<FAQItem> getAll() {
        return faqDao.getAll();
    }
} 