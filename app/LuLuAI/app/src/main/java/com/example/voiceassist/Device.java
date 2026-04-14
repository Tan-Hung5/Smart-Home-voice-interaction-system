package com.example.voiceassist;

import com.example.voiceassist.adapters.MasterDeviceAdapter;

public class Device {
    private String name;
    private String address;
    private Boolean state;
    private DeviceType type;
    private MasterDevice master;
    private String deviceId;


    public Device(String deviceId,DeviceType type,String name, String address, Boolean state, MasterDevice master) {
        this.type = type;
        this.name = name;
        this.address = address;
        this.state = state;
        this.master = master;
        this.deviceId = deviceId;

    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public DeviceType getType() {
        return type;
    }

    public void setType(DeviceType type) {
        this.type = type;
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

    public MasterDevice getMaster() {
        return master;
    }

    public void setMaster(MasterDevice master) {
        this.master = master;
    }
}
