package com.example.voiceassist.dialog;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.R;

public class ShowWifiPassDialog {

    public interface OnPasswordSubmitListener {
        void onSubmit(String ssid, String password);
    }

    private final Context activity;
    private final String ssid;
    private final OnPasswordSubmitListener listener;

    public ShowWifiPassDialog(
            Context context,
            String ssid,
            OnPasswordSubmitListener listener
    ) {
        this.activity = context;
        this.ssid = ssid;
        this.listener = listener;
    }

    public void show() {

        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Nhập mật khẩu WiFi");

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 0);

        TextView txtSsid = new TextView(activity);
        txtSsid.setText("WiFi: " + ssid);
        txtSsid.setPadding(0, 0, 0, 16);

        EditText edtPassword = new EditText(activity);
        edtPassword.setHint("Mật khẩu");
        edtPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        layout.addView(txtSsid);
        layout.addView(edtPassword);

        builder.setView(layout);
        builder.setPositiveButton("Lưu", null);
        builder.setNegativeButton("Hủy", (d, w) -> d.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String password = edtPassword.getText().toString().trim();

                    if (password.isEmpty()) {
                        edtPassword.setError("Không được để trống");
                        return;
                    }

                    if (listener != null) {
                        listener.onSubmit(ssid, password);
                    }

                    dialog.dismiss();
                });
    }
}


