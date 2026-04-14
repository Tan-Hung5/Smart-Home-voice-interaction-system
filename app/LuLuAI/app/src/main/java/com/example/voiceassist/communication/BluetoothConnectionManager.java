package com.example.voiceassist.communication;
import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.example.voiceassist.Device;
import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.NewDevice;
import com.example.voiceassist.interface_backage.OnMasterStateListener;
import com.example.voiceassist.interface_backage.ResultCallback;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;


public class BluetoothConnectionManager {
    private static final UUID SPP_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    public BluetoothSocket connect(String address) {

        try {

            BluetoothAdapter adapter =
                    BluetoothAdapter.getDefaultAdapter();

            if (adapter == null || !adapter.isEnabled())
                return null;

            BluetoothDevice device =
                    adapter.getRemoteDevice(address);

            BluetoothSocket socket =
                    device.createInsecureRfcommSocketToServiceRecord(SPP_UUID);




                adapter.cancelDiscovery();
            socket.connect();

            return socket;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ==============================
    // 2️⃣ HÀM GỬI & NHẬN
    // ==============================
    public JSONObject sendToRas(
            BluetoothSocket socket,
            JSONObject request,
            int timeoutMs
    ) {

        if (socket == null) return null;

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        Future<JSONObject> future =
                executor.submit(() -> {

                    try {

                        // ===== GỬI =====
                        OutputStream os =
                                socket.getOutputStream();

                        os.write((request.toString() + "\n")
                                .getBytes(StandardCharsets.UTF_8));
                        os.flush();

                        // ===== NHẬN =====
                        BufferedReader reader =
                                new BufferedReader(
                                        new InputStreamReader(
                                                socket.getInputStream()
                                        )
                                );

                        String responseLine =
                                reader.readLine();

                        if (responseLine != null) {
                            return new JSONObject(responseLine);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    return null;
                });

        try {
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {

            future.cancel(true); // hủy nếu quá thời gian
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            executor.shutdown();
        }
    }

    public void sendWifi(
            String address,
            String ssid,
            String password,
            ResultCallback callback
    ) {

        new Thread(() -> {

            BluetoothSocket socket = connect(address);

            if (socket == null) {

                if (callback != null)
                    callback.onResult(false);

                return;
            }

            try {

                JSONObject request = new JSONObject();
                request.put("cmd", "sendWifi");
                request.put("ssid", ssid);
                request.put("password", password);

                JSONObject response =
                        sendToRas(socket, request, 5000);

                if (response == null) {

                    if (callback != null)
                        callback.onResult(false);

                } else {

                    String status =
                            response.optString("status");

                    boolean success =
                            "ok".equalsIgnoreCase(status);

                    if (callback != null)
                        callback.onResult(success);
                }

            } catch (Exception e) {

                e.printStackTrace();

                if (callback != null)
                    callback.onResult(false);

            } finally {

                disconnect(socket);
            }

        }).start();
    }

    public void updateName(
            String address,
            String deviceId,
            String newName,
            ResultCallback callback
    ) {
        new Thread(() -> {

            BluetoothSocket socket = connect(address);

            if (socket == null) {
                if (callback != null)
                    callback.onResult(false);
                return;
            }

            try {
                JSONObject request = new JSONObject();
                request.put("cmd", "updateName");
                request.put("id", deviceId);
                request.put("newName", newName);

                JSONObject response = sendToRas(socket, request, 5000);

                if (response == null) {
                    if (callback != null)
                        callback.onResult(false);
                } else {
                    String status = response.optString("status");
                    boolean success = "ok".equalsIgnoreCase(status);

                    if (callback != null)
                        callback.onResult(success);
                }

            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null)
                    callback.onResult(false);
            } finally {
                disconnect(socket);
            }

        }).start();
    }


    public void removeDevice(
            String address,
            String deviceId,
            ResultCallback callback
    ) {
        new Thread(() -> {

            BluetoothSocket socket = connect(address);

            if (socket == null) {
                if (callback != null)
                    callback.onResult(false);
                return;
            }

            try {
                JSONObject request = new JSONObject();
                request.put("cmd", "removeDevice");
                request.put("id", deviceId);

                JSONObject response = sendToRas(socket, request, 5000);

                if (response == null) {
                    if (callback != null)
                        callback.onResult(false);
                } else {
                    String status = response.optString("status");
                    boolean success = "ok".equalsIgnoreCase(status);

                    if (callback != null)
                        callback.onResult(success);
                }

            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null)
                    callback.onResult(false);
            } finally {
                disconnect(socket);
            }

        }).start();
    }

    public void control(
            Device device,
            String masterAdd,
            ResultCallback callback
    ){
        new Thread(() -> {

            BluetoothSocket socket = connect(masterAdd);

            if (socket == null) {

                if (callback != null)
                    callback.onResult(false);

                return;
            }

            try {

                JSONObject request = new JSONObject();
                request.put("cmd", "control");
                request.put("deviceId", device.getDeviceId());
                request.put("state", device.getState());

                JSONObject response =
                        sendToRas(socket, request, 5000);

                if (response == null) {

                    if (callback != null)
                        callback.onResult(false);

                } else {

                    String status =
                            response.optString("status");

                    boolean success =
                            "ok".equalsIgnoreCase(status);

                    if (callback != null)
                        callback.onResult(success);
                }

            } catch (Exception e) {

                e.printStackTrace();

                if (callback != null)
                    callback.onResult(false);

            } finally {

                disconnect(socket);
            }

        }).start();
    }

    public void addDevice(
            String masterAdd,
            Device device,
            String uuid,
            ResultCallback callback
    ){
        new Thread(() -> {

            BluetoothSocket socket = connect(masterAdd);

            if (socket == null) {

                if (callback != null)
                    callback.onResult(false);

                return;
            }

            try {
                JSONObject request = new JSONObject();

                JSONObject deviceJson = new JSONObject();
                deviceJson.put("deviceId", device.getDeviceId());
                deviceJson.put("name", device.getName());
                deviceJson.put("state", device.getState());
                deviceJson.put("address", device.getAddress());
                deviceJson.put("type", device.getType());
                deviceJson.put("uuid",uuid);

                request.put("cmd", "addDevice");
                request.put("device", deviceJson);


                JSONObject response =
                        sendToRas(socket, request, 5000);

                if (response == null) {

                    if (callback != null)
                        callback.onResult(false);

                } else {

                    String status =
                            response.optString("status");

                    boolean success =
                            "ok".equalsIgnoreCase(status);

                    if (callback != null)
                        callback.onResult(success);
                }

            } catch (Exception e) {

                e.printStackTrace();

                if (callback != null)
                    callback.onResult(false);

            } finally {

                disconnect(socket);
            }

        }).start();
    }

    public void checkState(
            MasterDevice master,
            OnMasterStateListener callback
    ) {

        new Thread(() -> {

            BluetoothSocket socket =
                    connect(master.getAddress());

           
            if (socket == null) {

                if (callback != null)
                    callback.onResult(false, null);

                return;
            }

            try {

                JSONObject request = new JSONObject();
                request.put("cmd", "checkState");

                JSONObject response =
                        sendToRas(socket, request, 3000);

                if (response == null) {

                    if (callback != null)
                        callback.onResult(false, null);

                } else {

                    boolean state =
                            response.optBoolean("state", false);

                    JSONObject devices =
                            response.optJSONObject("devices");

                    if (callback != null)
                        callback.onResult(state, devices);
                }

            } catch (Exception e) {
                e.printStackTrace();
                if (callback != null)
                    callback.onResult(false, null);
            } finally {
                disconnect(socket);
            }

        }).start();
    }


    // ==============================
    // 3️⃣ ĐÓNG KẾT NỐI
    // ==============================
    public void disconnect(BluetoothSocket socket) {

        try {
            if (socket != null)
                socket.close();
        } catch (Exception ignored) {}
    }
}
