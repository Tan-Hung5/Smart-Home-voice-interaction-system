package com.example.voiceassist.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.Toast;

import com.example.voiceassist.interface_backage.OnDeleteListener;

public class DeleteDialog {
    public static void show(
            Context context,
            OnDeleteListener listener
    ) {
        new AlertDialog.Builder(context)
                .setTitle("Xoá thiết bị")
                .setMessage("Bạn có chắc muốn xoá \""
                        + listener.getDisplayName()
                        + "\" không?")
                .setNegativeButton("Không", (d, w) -> d.dismiss())
                .setPositiveButton("Có", (d, w) -> {
                    listener.onDelete();
                    Toast.makeText(
                            context,
                            "Xoá thành công",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }
}
