package com.example.voiceassist;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.voiceassist.adapters.MasterDeviceAdapter;
import com.example.voiceassist.communication.BluetoothConnectionManager;
import com.example.voiceassist.communication.Communication;
import com.example.voiceassist.database.SqliteDb;
import com.example.voiceassist.dialog.AddDeviceDialog;
import com.example.voiceassist.handler.AddDeviceHandler;
import com.example.voiceassist.handler.MasterHandler;
import com.google.android.material.button.MaterialButton;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import kotlin.CharCodeJVMKt;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    List<MasterDevice> masterList;
    List<Wifi> wifiList;
    List<Device> deviceList;
    MasterHandler masterHandler;
    SqliteDb sqliteDb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.rvMasterDevice);
        sqliteDb = new SqliteDb(this);


        wifiList = new ArrayList<>();
        wifiList.add(new Wifi("a",true));
        wifiList.add(new Wifi("b", false));


        masterList = new ArrayList<>();
        masterList = sqliteDb.getAllMaster();
        BluetoothConnectionManager btManager =
                Global.getInstance().getBtManager();


        deviceList = new ArrayList<>();

//        if(!masterList.isEmpty()){
//            deviceList.add(new Device("DL001",DeviceType.LIGHT,"d1","1", false, masterList.get(0)));
//            deviceList.add(new Device("DF001",DeviceType.FAN,"f1","1", true, masterList.get(0)));
//            deviceList.add(new Device("DL002",DeviceType.LIGHT,"d2","1", true, masterList.get(0)));
//            deviceList.add(new Device("DF002",DeviceType.FAN,"f2","1", false, masterList.get(0)));
//            masterList.get(0).setListDevice(deviceList);
//        }

        masterHandler = new MasterHandler(this,recyclerView, masterList);

        AddDeviceHandler addDeviceHandler =
                new AddDeviceHandler(this, masterList, deviceList, masterHandler);
        MaterialButton btnAddDevice = findViewById(R.id.addDeviceBtn);
        btnAddDevice.setOnClickListener(v -> {
            addDeviceHandler.showAddDeviceDialog();
        });

        if(!masterList.isEmpty()){
            syncAllMaster(masterList);
        }

    }

    public void syncAllMaster(List<MasterDevice> listMaster) {

        if (listMaster == null || listMaster.isEmpty()) return;

        Handler mainHandler = new Handler(Looper.getMainLooper());

        final int total = listMaster.size();
        final int[] completed = {0};

        for (MasterDevice master : listMaster) {

            Global.getInstance()
                    .getBtManager()
                    .checkState(master, (state, devices) -> {

                        mainHandler.post(() -> {

                            if (!state) {
                                master.setState(false);
                            } else {

                                master.setState(true);

                                List<Device> newDeviceList = new ArrayList<>();

                                if (devices != null) {

                                    Iterator<String> keys = devices.keys();

                                    while (keys.hasNext()) {

                                        String key = keys.next();
                                        JSONObject deviceObj =
                                                devices.optJSONObject(key);

                                        if (deviceObj == null) continue;

                                        Device device = new Device(
                                                deviceObj.optString("deviceId"),
                                                DeviceType.fromDb(
                                                        deviceObj.optString("type")),
                                                deviceObj.optString("name"),
                                                deviceObj.optString("address"),
                                                deviceObj.optBoolean("state"),
                                                master
                                        );

                                        newDeviceList.add(device);
                                    }
                                }

                                master.setListDevice(newDeviceList);
                            }

                            // Đếm số master đã xử lý xong
                            completed[0]++;

                            // Khi tất cả hoàn thành
                            if (completed[0] == total) {

                                Log.d("SYNC", "Đồng bộ hoàn tất");

                                masterHandler.notifyDataChanged();
                            }
                        });
                    });
        }
    }

    public void syncAllMaster1(List<MasterDevice> listMaster) {

        if (listMaster == null || listMaster.isEmpty()) return;

        Handler mainHandler = new Handler(Looper.getMainLooper());

        final int total = listMaster.size();

        new Thread(() -> {

            int completed = 0;

            for (MasterDevice master : listMaster) {

                final Object lock = new Object();

                Global.getInstance()
                        .getBtManager()
                        .checkState(master, (state, devices) -> {

                            mainHandler.post(() -> {

                                if (!state) {
                                    master.setState(false);
                                } else {

                                    master.setState(true);

                                    List<Device> newDeviceList = new ArrayList<>();

                                    if (devices != null) {

                                        Iterator<String> keys = devices.keys();

                                        while (keys.hasNext()) {

                                            String key = keys.next();
                                            JSONObject deviceObj =
                                                    devices.optJSONObject(key);

                                            if (deviceObj == null) continue;

                                            Device device = new Device(
                                                    deviceObj.optString("deviceId"),
                                                    DeviceType.fromDb(
                                                            deviceObj.optString("type")),
                                                    deviceObj.optString("name"),
                                                    deviceObj.optString("address"),
                                                    deviceObj.optBoolean("state"),
                                                    master
                                            );

                                            newDeviceList.add(device);
                                        }
                                    }

                                    master.setListDevice(newDeviceList);
                                }

                                synchronized (lock) {
                                    lock.notify(); // báo xong
                                }
                            });
                        });

                // 🔥 CHỜ request này xong mới chạy tiếp
                synchronized (lock) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }

                completed++;
            }

            mainHandler.post(() -> {
                Log.d("SYNC", "Đồng bộ hoàn tất");
                masterHandler.notifyDataChanged();
            });

        }).start();
    }

}