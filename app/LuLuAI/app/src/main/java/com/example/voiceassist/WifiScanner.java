package com.example.voiceassist;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class WifiScanner {

    private final Context context;
    private final WifiManager wifiManager;
    private final LocationManager locationManager;

    public WifiScanner(Context context) {
        this.context = context;
        this.wifiManager = (WifiManager)
                context.getApplicationContext()
                        .getSystemService(Context.WIFI_SERVICE);
        this.locationManager = (LocationManager)
                context.getSystemService(Context.LOCATION_SERVICE);
    }

    // ================= PUBLIC =================

    public List<Wifi> scan() {

        List<Wifi> list = new ArrayList<>();

        if (!hasLocationPermission() || !isLocationEnabled()) {
            return list;
        }

        wifiManager.startScan();

        ActivityCompat.checkSelfPermission(this.context, Manifest.permission.ACCESS_FINE_LOCATION);// TODO: Consider calling
//    ActivityCompat#requestPermissions
// here to request the missing permissions, and then overriding
//   public void onRequestPermissionsResult(int requestCode, String[] permissions,
//                                          int[] grantResults)
// to handle the case where the user grants the permission. See the documentation
// for ActivityCompat#requestPermissions for more details.
        for (ScanResult r : wifiManager.getScanResults()) {
            if (r.SSID == null || r.SSID.isEmpty()) continue;
            list.add(new Wifi(r.SSID, isSecured(r)));
        }

        return list;
    }


    // ================= PRIVATE =================

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean isLocationEnabled() {
        if (locationManager == null) return false;

        boolean gps =
                locationManager.isProviderEnabled(
                        LocationManager.GPS_PROVIDER
                );
        boolean network =
                locationManager.isProviderEnabled(
                        LocationManager.NETWORK_PROVIDER
                );

        return gps || network;
    }

    private boolean isSecured(ScanResult r) {
        String cap = r.capabilities;
        return cap.contains("WEP")
                || cap.contains("WPA")
                || cap.contains("WPA2")
                || cap.contains("WPA3");
    }
}
