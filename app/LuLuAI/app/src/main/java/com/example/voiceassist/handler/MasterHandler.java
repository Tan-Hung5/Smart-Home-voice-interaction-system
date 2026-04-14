package com.example.voiceassist.handler;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.voiceassist.Device;
import com.example.voiceassist.Global;
import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.Wifi;
import com.example.voiceassist.WifiScanner;
import com.example.voiceassist.adapters.MasterDeviceAdapter;
import com.example.voiceassist.communication.Communication;
import com.example.voiceassist.database.SqliteDb;
import com.example.voiceassist.dialog.ChangeNameDialog;
import com.example.voiceassist.dialog.DeleteDialog;
import com.example.voiceassist.dialog.ShowWifiPassDialog;
import com.example.voiceassist.dialog.WifiListDialog;
import com.example.voiceassist.interface_backage.OnDeleteListener;

import java.util.List;

public class MasterHandler implements MasterDeviceAdapter.OnItemActionListener{

    private MasterDeviceAdapter masterAdapter;
    private Context context;
    private List<MasterDevice> listMaster;
    // Hàm khởi tạo
    public MasterHandler(Context context,
                         RecyclerView recyclerView,
                         List<MasterDevice> masterList) {

        this.listMaster = masterList;
        masterAdapter = new MasterDeviceAdapter(listMaster,this);
        this.context = context;
        // Setup RecyclerView
        recyclerView.setLayoutManager(
                new LinearLayoutManager(context)
        );
        recyclerView.setAdapter(masterAdapter);

    }


    // Nếu sau này muốn update data
    public void notifyDataChanged() {
        masterAdapter.notifyDataSetChanged();
    }



    @Override
    public void onWifiBtnClick(MasterDevice device, int position) {
        WifiScanner scanner = new WifiScanner(context);
        List<Wifi> wifiList = scanner.scan();

        // 2. Không có WiFi → báo lỗi
        if (wifiList == null || wifiList.isEmpty()) {
            Toast.makeText(
                    context,
                    "Không tìm thấy WiFi.\nHãy bật Location và thử lại.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // 3. Chuẩn bị Communication (tạo 1 lần)
        Communication communication = new Communication(this.context);

        // 4. Hiện dialog danh sách WiFi
        new WifiListDialog(
                context,
                wifiList,
                (ssid, needPassword) -> {

                    if (needPassword) {
                        new ShowWifiPassDialog(
                                this.context,
                                ssid,
                                (wifiSsid, password) -> {
                                    Global.getInstance().getBtManager().sendWifi(
                                            device.getAddress(),
                                            wifiSsid, password,
                                            success -> {

                                                new Handler(Looper.getMainLooper()).post(() -> {

                                                    if (success) {
                                                        Toast.makeText(context,
                                                                "Gửi WiFi thành công",
                                                                Toast.LENGTH_SHORT).show();
                                                    } else {
                                                        Toast.makeText(context,
                                                                "Gửi WiFi thất bại",
                                                                Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                            }
                                    );
                                }
                        ).show();
                    } else {
                        Global.getInstance().getBtManager().sendWifi(
                                device.getAddress(),
                                ssid,
                                "",
                                success -> {

                                    new Handler(Looper.getMainLooper()).post(() -> {

                                        if (success) {
                                            Toast.makeText(context,
                                                    "Gửi WiFi thành công",
                                                    Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(context,
                                                    "Gửi WiFi thất bại",
                                                    Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                }
                        );

                    }
                }
        ).show();
    }

    @Override
    public void onChangeMNameBtnClick(MasterDevice device, int position) {
        new ChangeNameDialog(
                context,
                device.getName(),
                newName -> {
                    device.setName(newName);
                    SqliteDb sqlite = new SqliteDb(context);
                    if(sqlite.updateMaster(device)){

                    masterAdapter.notifyItemChanged(position);
                    return true;
                    }else{return false;}

                }
        ).show();
    }

    @Override
    public void onMasterLongClick(MasterDevice master, int position) {
        MasterDevice masterDevice = listMaster.get(position);
        DeleteDialog.show(
                context,
                new OnDeleteListener() {
                    @Override
                    public String getDisplayName() {
                        return masterDevice.getName();
                    }

                    @Override
                    public void onDelete() {
                        SqliteDb sqlite = new SqliteDb(context);
                        if(sqlite.deleteMaster(masterDevice.getMasterId())){
                            listMaster.remove(position);
                            notifyDataChanged();
                        }
                    }
                }
        );
    }


}
