package com.example.voiceassist.database;

public interface ExistCallback {
    void onResult(boolean exists);
    void onError(Exception e);
}