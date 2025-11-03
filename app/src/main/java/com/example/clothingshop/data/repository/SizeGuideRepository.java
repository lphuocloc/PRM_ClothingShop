package com.example.clothingshop.data.repository;

import android.content.Context;

import com.example.clothingshop.data.dao.SizeGuideDao;
import com.example.clothingshop.data.database.DatabaseProvider;
import com.example.clothingshop.domain.model.chat.SizeGuide;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class SizeGuideRepository {
    private final SizeGuideDao sizeGuideDao;
    private final Context context;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public SizeGuideRepository(Context context) {
        this.context = context.getApplicationContext();
        sizeGuideDao = DatabaseProvider.getInstance(this.context).sizeGuideDao();
    }

    public void seedIfNeeded(RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                if (sizeGuideDao.count() == 0) {
                    List<SizeGuide> list = loadFromAssets();
                    sizeGuideDao.insertAll(list);
                }
                callback.onSuccess(null);
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        });
    }

    private List<SizeGuide> loadFromAssets() throws Exception {
        InputStream is = context.getAssets().open("size_guide.json");
        Type listType = new TypeToken<List<SizeGuide>>() {}.getType();
        return new Gson().fromJson(new InputStreamReader(is), listType);
    }

    public List<SizeGuide> getAll() {
        return sizeGuideDao.getAll();
    }
} 