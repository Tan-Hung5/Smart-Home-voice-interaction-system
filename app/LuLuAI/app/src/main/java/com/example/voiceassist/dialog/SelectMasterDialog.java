package com.example.voiceassist.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;

import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.handler.MasterHandler;
import com.example.voiceassist.interface_backage.OnMasterSelectedListener;

import java.util.List;

public class SelectMasterDialog {
    private final Context context;
    private final List<MasterDevice> listMaster;
    private final OnMasterSelectedListener listener;
    private final MasterHandler masterHandler;

    public SelectMasterDialog(Context context,
                              List<MasterDevice> listMaster,
                              MasterHandler masterHandler,
                              OnMasterSelectedListener listener) {
        this.context = context;
        this.listMaster = listMaster;
        this.listener = listener;
        this.masterHandler = masterHandler;

    }

    public void show() {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Chọn Master cho Device");

        // ===== Spinner =====
        Spinner spinner = new Spinner(context);

        ArrayAdapter<MasterDevice> adapter =
                new ArrayAdapter<>(
                        context,
                        android.R.layout.simple_spinner_item,
                        listMaster
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);

        // ===== Layout =====
        LinearLayout layout = new LinearLayout(context);
        layout.setPadding(40, 20, 40, 10);
        layout.addView(spinner);

        builder.setView(layout);

        // ===== Buttons =====
        builder.setNegativeButton("Huỷ", (dialog, which) -> dialog.dismiss());

        builder.setPositiveButton("Xác nhận",
                (dialog, which) -> {

                    int position = spinner.getSelectedItemPosition();

                    if (listener != null && position >= 0) {
                        listener.onMasterSelected(position);
                    }
                });

        builder.show();
    }
}
