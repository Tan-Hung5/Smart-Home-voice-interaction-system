package com.example.voiceassist.dialog;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.voiceassist.R;
import com.example.voiceassist.Wifi;
import com.example.voiceassist.adapters.WifiAdapter;
import com.example.voiceassist.interface_backage.OnWifiSelectedListener;

import java.util.List;

public class WifiListDialog {

    private Context activity;
    private List<Wifi> wifiList;
    private OnWifiSelectedListener listener;

    public WifiListDialog(Context context,
                          List<Wifi> wifiList,
                          OnWifiSelectedListener listener) {
        this.activity = context;
        this.wifiList = wifiList;
        this.listener = listener;
    }

    public void show() {
        AlertDialog dialog = new AlertDialog.Builder(activity).create();
        View view = LayoutInflater.from(activity)
                .inflate(R.layout.dialog_wifi_list, null);

        RecyclerView rvWifi = view.findViewById(R.id.rvWifiList);
        rvWifi.setLayoutManager(new LinearLayoutManager(activity));
        rvWifi.setAdapter(new WifiAdapter(wifiList, (ssid, needPass) -> {
            dialog.dismiss();
            listener.onWifiSelected(ssid, needPass);
        }));

        dialog.setView(view);

        TextView cancelBtn = view.findViewById(R.id.btnCancel);
        cancelBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}