package com.carlocation.utils;

import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import java.util.ArrayList;
import java.util.List;

public class SearchFilterHelper {

    public interface FilterCallback<T> {
        boolean matches(T item, String query);
        void onResult(List<T> filtered);
    }

    public static <T> void attachSearch(EditText editText, List<T> fullList, FilterCallback<T> callback) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim().toLowerCase();
                List<T> filtered = new ArrayList<>();
                for (T item : fullList) {
                    if (query.isEmpty() || callback.matches(item, query)) filtered.add(item);
                }
                callback.onResult(filtered);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }
}
