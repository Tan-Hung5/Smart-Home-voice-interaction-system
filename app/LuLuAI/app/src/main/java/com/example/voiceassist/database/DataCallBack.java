package com.example.voiceassist.database;

public interface DataCallBack<T> {
    void onSuccess(T data);
    void onNotFound();
    void onError(Exception e);
}
