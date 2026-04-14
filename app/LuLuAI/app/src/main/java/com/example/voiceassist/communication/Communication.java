package com.example.voiceassist.communication;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.example.voiceassist.Device;
import com.example.voiceassist.MasterDevice;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class Communication {

    private BluetoothSocket socket;
    private OutputStream outputStream;
    private Thread listenThread;
    private boolean isConnected = false;
    private final Context context;
    private static final UUID SPP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");


    public interface OnSendResultListener {
        void onSuccess();
        void onFail(String error);
    }
    public Communication(Context context) {
        this.context = context.getApplicationContext();
    }

    public boolean connect(MasterDevice device) {

        try {
            BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
            if (adapter == null || !adapter.isEnabled()) return false;

            BluetoothDevice bluetoothDevice =
                    adapter.getRemoteDevice(device.getAddress());

            socket = bluetoothDevice.createRfcommSocketToServiceRecord(SPP_UUID);

            adapter.cancelDiscovery();
            socket.connect();

            outputStream = socket.getOutputStream();
            isConnected = true;

            startListening();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateDevice(
            MasterDevice masterDevice,
            Device newDevice,
            int position,
            OnSendResultListener listener
    ) {

        try {

            if (listener != null) {
                listener.onSuccess();
            }

        } catch (Exception e) {
            if (listener != null) {
                listener.onFail(e.getMessage());
            }
        }
    }


    public void SendWifiToRas(
            MasterDevice device,
            String ssid,
            String password
    ) {


        if (ssid == null || ssid.isEmpty()) {
            showToast("SSID rỗng");
            return;
        }

        String payload = buildWifiPayload(ssid, password);


        boolean success = sendToRas(device, payload);

        if (success) {
            showToast("Gửi WiFi thành công");
        } else {
            showToast("Gửi WiFi thất bại");
        }
    }

    public void controlDevice(
            MasterDevice masterDevice,
            int position,
            boolean isOn,
            OnSendResultListener listener
    ) {

        try {


            if (listener != null) {
                listener.onSuccess();
            }

        } catch (Exception e) {
            if (listener != null) {
                listener.onFail(e.getMessage());
            }
        }
    }

    // ================== PRIVATE ==================

    private void showToast(String msg) {
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
    }

    private String buildWifiPayload(String ssid, String password) {
        return "WIFI|SSID=" + ssid + "|PASS=" + password;
    }

    private void startListening() {

        listenThread = new Thread(() -> {

            try {
                byte[] buffer = new byte[1024];

                while (isConnected && socket != null) {

                    int bytes = socket.getInputStream().read(buffer);

                    if (bytes > 0) {

                        String response = new String(buffer, 0, bytes, StandardCharsets.UTF_8);
                        Log.d("BT", "Received: " + response);

                        // xử lý JSON tại đây
                    }
                }

            } catch (Exception e) {
                Log.e("BT", "Listen stopped", e);
            }

        });

        listenThread.start();
    }

    private boolean sendToRas(MasterDevice device, String payload) {

        if (!isConnected || outputStream == null) return false;

        try {
            String finalPayload = payload + "\n";
            outputStream.write(finalPayload.getBytes(StandardCharsets.UTF_8));
            outputStream.flush();

            Log.d("BT", "Sent: " + finalPayload);
            return true;

        } catch (Exception e) {
            Log.e("BT", "Send fail", e);
            return false;
        }
    }
    public void checkState() {

        try {
            JSONObject json = new JSONObject();
            json.put("cmd", "checkState");

            sendToRas(null, json.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }


}


