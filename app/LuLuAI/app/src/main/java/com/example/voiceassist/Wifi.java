package com.example.voiceassist;

public class Wifi {
    private String ssid;
    private boolean secured;

    public Wifi(String ssid, boolean secured) {
        this.ssid = ssid;
        this.secured = secured;
    }

    public String getSsid() {
        return ssid;
    }

    public boolean isSecured() {
        return secured;
    }
}

