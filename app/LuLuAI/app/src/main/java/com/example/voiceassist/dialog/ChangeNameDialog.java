package com.example.voiceassist.dialog;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.example.voiceassist.R;
import com.example.voiceassist.interface_backage.OnChangeNameListener;

public class ChangeNameDialog {

    private Context context;
    private String currentName;
    private OnChangeNameListener listener;

    public ChangeNameDialog(Context context,
                            String currentName,
                            OnChangeNameListener listener) {
        this.context = context;
        this.currentName = currentName;
        this.listener = listener;
    }

    public void show() {
        AlertDialog dialog = new AlertDialog.Builder(context).create();
        View view = LayoutInflater.from(context)
                .inflate(R.layout.change_name_dialog, null);

        EditText edtName = view.findViewById(R.id.edtName);
        TextView txtStatus = view.findViewById(R.id.txtStatus);
        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnCancel = view.findViewById(R.id.btnCancel);

        // Hiển thị tên hiện tại
        edtName.setText(currentName);
        edtName.setSelection(currentName.length());

        dialog.setView(view);
        dialog.setCancelable(false);
        dialog.show();

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String newName = edtName.getText().toString().trim();

            if (newName.isEmpty()) {
                showError(txtStatus, "Tên không được để trống");
                return;
            }

            if (newName.equals(currentName)) {
                showError(txtStatus, "Tên chưa thay đổi");
                return;
            }

            // GỌI CALLBACK xử lý data
            boolean success = listener.onNameChanged(newName);

            if (success) {

                dialog.dismiss();

            } else {
                showError(txtStatus, "Đổi tên thất bại");
            }
        });
    }

    private void showError(TextView tv, String msg) {
        tv.setText(msg);
        tv.setTextColor(Color.RED);
        tv.setVisibility(View.VISIBLE);
    }
}
