package com.example.voiceassist.handler;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.AsyncListUtil;

import com.example.voiceassist.Device;
import com.example.voiceassist.DeviceType;
import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.adapters.MasterDeviceAdapter;
import com.example.voiceassist.adapters.deviceAdapter;
import com.example.voiceassist.database.DataCallBack;
import com.example.voiceassist.database.RealtimeRepository;
import com.example.voiceassist.database.SqliteDb;
import com.example.voiceassist.dialog.AddDeviceDialog;
import com.example.voiceassist.dialog.SelectMasterDialog;
import com.google.firebase.database.DataSnapshot;
import com.example.voiceassist.Global;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class AddDeviceHandler {

    private Context context;
    private List<MasterDevice> listMaster;
    private List<Device> listDevice;
    private MasterHandler masterHandler;
    private SqliteDb sqliteDb;

    public AddDeviceHandler(Context context, List<MasterDevice> listMaster,
                            List<Device> listDevice, MasterHandler masterHandler) {
        this.context = context;
        this.listMaster = listMaster;
        this.listDevice = listDevice;
        this.masterHandler = masterHandler;
        this.sqliteDb = new SqliteDb(context);


    }

    public void showAddDeviceDialog() {
        new AddDeviceDialog(
                context,
                this::handleCode
        ).show();
    }

    private void handleCode(String code) {
        if (code == null || code.isEmpty()) return;

        if (code.startsWith("M")) {
            findMaster(code);
        } else if (code.startsWith("D")) {
            findDevice(code);
        }
    }

    private void findMaster(String masterCode) {
        RealtimeRepository repo = new RealtimeRepository();

        repo.findMasterById(masterCode, new DataCallBack<DataSnapshot>() {

            public void onSuccess(DataSnapshot snapshot) {

                String id = snapshot.child("id").getValue(String.class);
                String add = snapshot.child("add").getValue(String.class);
                String name = snapshot.child("name").getValue(String.class);
                if(isMasterExists(listMaster, id)){
                    Toast.makeText(context, "Master đã tồn tại", Toast.LENGTH_SHORT).show();
                }else{
                    MasterDevice newMaster = new MasterDevice(id,name,String.valueOf(add),false,null,null);

                    Global.getInstance()
                            .getBtManager()
                            .checkState(newMaster, (state, devices) -> {
                                new Handler(Looper.getMainLooper()).post(() -> {
                                    if (!state) {

                                        Toast.makeText(context,
                                                "Master không phản hồi",
                                                Toast.LENGTH_SHORT).show();

                                        newMaster.setState(false);
                                        return;
                                    }

                                    newMaster.setState(true);

                                    if (devices != null) {
                                        Log.d("device res","data: "+devices);


                                        Iterator<String> keys = devices.keys();

                                        while (keys.hasNext()) {

                                            String key = keys.next();

                                            JSONObject deviceObj =
                                                    devices.optJSONObject(key);

                                            if (deviceObj == null) continue;

                                            String deviceId =
                                                    deviceObj.optString("deviceId");

                                            String namedv =
                                                    deviceObj.optString("name");

                                            String address =
                                                    deviceObj.optString("address");

                                            boolean deviceState =
                                                    deviceObj.optBoolean("state");

                                            String typeStr =
                                                    deviceObj.optString("type");

                                            DeviceType type =
                                                    DeviceType.fromDb(typeStr);

                                            Device device = new Device(
                                                    deviceId,
                                                    type,
                                                    namedv,
                                                    address,
                                                    deviceState,
                                                    newMaster
                                            );

                                            listDevice.add(device);
                                            //newMaster.addDevice(device);
                                        }
                                        Log.d("list", "onSuccess: "+ listDevice);
                                        newMaster.setListDevice(listDevice);

                                    }
                                    if(sqliteDb.insertMaster(newMaster)){
                                        Toast.makeText(context, "Thêm thành công", Toast.LENGTH_SHORT).show();
                                        listMaster.add(newMaster);
                                        masterHandler.notifyDataChanged();
                                    }
                                });
                            });
                }
            }

            public void onNotFound() {
                Log.d("HANDLER", "Master không tồn tại");
            }

            public void onError(Exception e) {
                Log.e("HANDLER", "Lỗi DB", e);
            }
        });

    }

    private void findDevice(String deviceCode) {
        if(!listMaster.isEmpty())
        {
            RealtimeRepository repo = new RealtimeRepository();

            repo.findDeviceById(deviceCode, new DataCallBack<DataSnapshot>() {
                public void onSuccess(DataSnapshot snapshot) {

                    Log.d("HANDLER", "Tìm thấy master");

                    new SelectMasterDialog(
                            context,
                            listMaster,
                            masterHandler,
                            position -> {

                                MasterDevice master = listMaster.get(position);

                                String typeStr = snapshot.child("type").getValue(String.class);
                                String name = snapshot.child("name").getValue(String.class);
                                String add = snapshot.child("add").getValue(String.class);
                                String id = snapshot.child("id").getValue(String.class);
                                DeviceType type = DeviceType.fromDb(typeStr);
                                String uuid = snapshot.child("uuid").getValue(String.class);
                                if(isDeviceExists(listDevice,id))
                                {
                                    Toast.makeText(context, "Thiet bi da ton tai", Toast.LENGTH_SHORT).show();
                                }else{
                                    Device newDevice = new Device(id,type,name, add, false, listMaster.get(position));
                                    newDevice.setMaster(master);
                                    Log.d("addDevice","listdevice moi"+ listDevice);
                                    Global.getInstance().getBtManager().addDevice(
                                            master.getAddress(),
                                            newDevice,
                                            uuid,
                                            success -> {
                                                new Handler(Looper.getMainLooper()).post(() -> {

                                                    if (success) {
                                                        master.addDevice(newDevice);
                                                        masterHandler.notifyDataChanged();
                                                        Log.d("DEVICE",
                                                                "Đã tạo device mới với master "
                                                                        + newDevice);

                                                    } else {
                                                        Toast.makeText(context,
                                                                "Thất bại",
                                                                Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                            }
                                    );
                                }
                            }
                    ).show();

                }

                public void onNotFound() {
                    Log.d("HANDLER", "device không tồn tại");
                }

                public void onError(Exception e) {
                    Log.e("HANDLER", "Lỗi DB", e);
                }
            });
        }else{
            Toast.makeText(context, "Hay them master truoc", Toast.LENGTH_SHORT).show();
        }



    }

    public boolean isDeviceExists(List<Device> listDevice, String deviceId) {

        if (listDevice == null || deviceId == null) return false;

        for (Device device : listDevice) {
            if (deviceId.equals(device.getDeviceId())) {
                return true;
            }
        }
        return false;
    }

    public boolean isMasterExists(List<MasterDevice> listMaster, String masterId) {

        if (listMaster == null || masterId == null) return false;

        for (MasterDevice master : listMaster) {
            if (masterId.equals((master.getMasterId()))) {
                return true;
            }
        }
        return false;
    }


}
