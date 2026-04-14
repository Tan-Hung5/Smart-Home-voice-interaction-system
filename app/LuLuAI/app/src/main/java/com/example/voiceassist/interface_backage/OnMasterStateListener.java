package com.example.voiceassist.interface_backage;

import org.json.JSONObject;

public interface OnMasterStateListener {
    void onResult(boolean state, JSONObject devices);
}
