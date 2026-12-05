package com.example.qurankids.api;

import java.util.List;

public interface ApiCallback {
    void onSuccess(List<String> data);
    void onError(String error);
}
