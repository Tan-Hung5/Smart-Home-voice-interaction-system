package com.example.voiceassist;

public class NewDevice {
    private String name;
    private String address;
    private Boolean state;
    private DeviceType type;
    private String deviceId;
    private String uuid;
    private MasterDevice master;

    public NewDevice(String address, String deviceId, String name, DeviceType type, Boolean state, String uuid, MasterDevice master) {
        this.address = address;
        this.deviceId = deviceId;
        this.name = name;
        this.type = type;
        this.state = state;
        this.uuid = uuid;
        this.master = master;
    }

    public MasterDevice getMaster() {
        return master;
    }

    public void setMaster(MasterDevice master) {
        this.master = master;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getState() {
        return state;
    }

    public void setState(Boolean state) {
        this.state = state;
    }

    public DeviceType getType() {
        return type;
    }

    public void setType(DeviceType type) {
        this.type = type;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
}
