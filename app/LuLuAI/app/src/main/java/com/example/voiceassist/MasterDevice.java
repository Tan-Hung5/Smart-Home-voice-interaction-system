package com.example.voiceassist;

import java.util.ArrayList;
import java.util.List;

public class MasterDevice {
    private String name;
    private String address;
    private boolean state;
    private Wifi wifi;
    private String masterId;

    private List<Device> listDevice;

    public MasterDevice(String masterId, String name, String address, boolean state, Wifi wifi, List<Device> listDevice) {
        this.name = name;
        this.address = address;
        this.state = state;
        this.wifi = wifi;
        this.listDevice = listDevice;
        this.masterId = masterId;

    }

    public String getMasterId() {
        return masterId;
    }

    public void setMasterId(String masterId) {
        this.masterId = masterId;
    }

    public List<Device> getListDevice() {
        return listDevice;
    }

    public void setListDevice(List<Device> listDevice) {
        this.listDevice = listDevice;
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

    public boolean isState() {
        return state;
    }

    public void setState(boolean state) {
        this.state = state;
    }

    public Wifi getWifi() {
        return wifi;
    }

    public void setWifi(Wifi wifi) {
        this.wifi = wifi;
    }

    @Override
    public String toString() {
        return name;
    }

    public void addDevice(Device device) {
        listDevice.add(device);
    }

}
