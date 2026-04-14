package com.example.voiceassist.handler;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.voiceassist.Device;
import com.example.voiceassist.Global;
import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.adapters.MasterDeviceAdapter;
import com.example.voiceassist.adapters.deviceAdapter;
import com.example.voiceassist.communication.Communication;
import com.example.voiceassist.database.SqliteDb;
import com.example.voiceassist.dialog.ChangeNameDialog;
import com.example.voiceassist.dialog.DeleteDialog;
import com.example.voiceassist.interface_backage.OnDeleteListener;

import java.util.ArrayList;
import java.util.List;

public class DeviceHandler implements deviceAdapter.OnDeviceItemActionListener {
    private deviceAdapter deviceAdapter;
    private Context context;
    private MasterDevice masterDevice;
    private List<Device> listDevice;
    public DeviceHandler(
            Context context,
            RecyclerView recyclerView
    ) {
        this.context = context;

        deviceAdapter = new deviceAdapter(
                new ArrayList<>(),
                this
        );


        recyclerView.setLayoutManager(
                new GridLayoutManager(context, 2)
        );
        recyclerView.setHasFixedSize(true);
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setAdapter(deviceAdapter);
    }

    public void updateList() {
        if (masterDevice == null) return;

        deviceAdapter.updateList(
                masterDevice.getListDevice()
        );

        listDevice = masterDevice.getListDevice();
    }




    @Override
    public void onChangeMNameBtnClick(Device device, int position) {
        new ChangeNameDialog(
                context,
                device.getName(),
                newName -> {

                    // backup tên cũ
                    String oldName = device.getName();

                    Global.getInstance().getBtManager().updateName(
                            device.getMaster().getAddress(),
                            device.getDeviceId(),
                            newName,
                            success -> {
                                new Handler(Looper.getMainLooper()).post(() -> {

                                    if (success) {
                                        device.setName(newName);
                                        deviceAdapter.notifyItemChanged(position);
                                        Toast.makeText(context,
                                                "Doi ten thanh cong",
                                                Toast.LENGTH_SHORT).show();

                                    } else {
                                        Toast.makeText(context,
                                                "Thất bại",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }
                    );

                    return true;
                }
        ).show();
    }

    public void setMasterDevice(MasterDevice masterDevice){
        this.masterDevice = masterDevice;
    }
    @Override
    public void onSwitchChanged(Device device, boolean isOn, int position) {
        device.setState(isOn);
        Global.getInstance().getBtManager().control(
                device,
                device.getMaster().getAddress(),
                success -> {
                    new Handler(Looper.getMainLooper()).post(() -> {

                        if (success) {

                        } else {
                            Toast.makeText(context,
                                    "Thất bại",
                                    Toast.LENGTH_SHORT).show();
                            device.setState(!isOn);

                        }
                        deviceAdapter.notifyItemChanged(position);
                    });
                }
        );


    }

    @Override
    public void onDeviceLongClick(Device device, int position) {
        Device dv = listDevice.get(position);
        DeleteDialog.show(
                context,
                new OnDeleteListener() {
                    @Override
                    public String getDisplayName() {
                        return device.getName();
                    }

                    @Override
                    public void onDelete() {

                        Global.getInstance().getBtManager().removeDevice(
                                dv.getMaster().getMasterId(),
                                dv.getDeviceId(),
                                success -> {
                                    new Handler(Looper.getMainLooper()).post(() -> {
                                        if (success) {
                                            listDevice.remove(position);
                                            updateList();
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
        );
    }


}
