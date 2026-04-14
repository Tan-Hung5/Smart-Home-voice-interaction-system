package com.example.voiceassist;

public enum DeviceType {
    LIGHT(
            "light",
            R.drawable.light_on,
            R.drawable.light_off
    ),
    FAN(
            "fan",
            R.drawable.fan_on,
            R.drawable.fan_off
    );


    private final int iconOn;
    private final int iconOff;
    private final String dbValue;
    DeviceType(String dbValue, int iconOn, int iconOff) {
        this.dbValue = dbValue;
        this.iconOn = iconOn;
        this.iconOff = iconOff;


    }

    public int getIcon(boolean isOn) {
        return isOn ? iconOn : iconOff;
    }

    public String getDbValue() {
        return dbValue;
    }
    public static DeviceType fromDb(String value) {

        if (value == null) return null;

        for (DeviceType type : values()) {
            if (type.dbValue.equalsIgnoreCase(value)) {
                return type;
            }
        }

        return null; // hoặc DEFAULT
    }

}
