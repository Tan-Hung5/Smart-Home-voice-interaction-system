package com.example.voiceassist;

import android.app.Application;

import com.example.voiceassist.communication.BluetoothConnectionManager;

public class Global extends Application {
    private static Global instance;
    private BluetoothConnectionManager btManager;

    @Override
    public void onCreate() {
        super.onCreate();

        instance = this;
        btManager = new BluetoothConnectionManager();
    }

    public static Global getInstance() {
        return instance;
    }

    public BluetoothConnectionManager getBtManager() {
        return btManager;
    }
}
