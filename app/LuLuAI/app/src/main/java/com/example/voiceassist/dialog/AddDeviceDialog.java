package com.example.voiceassist.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;

import com.example.voiceassist.handler.AddDeviceHandler;



import android.app.AlertDialog;
import android.content.Context;
import android.widget.EditText;
import android.widget.LinearLayout;

public class AddDeviceDialog {

    public interface OnConfirmListener {
        void onConfirm(String code);
    }

    private final Context context;
    private final OnConfirmListener listener;

    public AddDeviceDialog(Context context,
                           OnConfirmListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void show() {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(context);
        builder.setTitle("Thêm thiết bị");

        // ===== Layout =====
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 0);

        EditText edtCode = new EditText(context);
        edtCode.setHint("Nhập mã thiết bị");

        layout.addView(edtCode);
        builder.setView(layout);

        // ===== Buttons =====
        builder.setPositiveButton("Xác nhận", null);
        builder.setNegativeButton(
                "Hủy",
                (d, w) -> d.dismiss()
        );

        AlertDialog dialog = builder.create();
        dialog.show();

        // ===== Xử lý xác nhận =====
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String code =
                            edtCode.getText()
                                    .toString()
                                    .trim();

                    if (code.isEmpty()) {
                        edtCode.setError("Không được để trống");
                        return;
                    }

                    listener.onConfirm(code);
                    dialog.dismiss();
                });
    }
}

