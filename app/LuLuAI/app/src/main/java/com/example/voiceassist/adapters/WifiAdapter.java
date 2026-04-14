package com.example.voiceassist.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.voiceassist.R;
import com.example.voiceassist.Wifi;

import java.util.List;

public class WifiAdapter
        extends RecyclerView.Adapter<WifiAdapter.ViewHolder> {

    private List<Wifi> list;
    private OnWifiClick listener;

    public WifiAdapter(List<Wifi> list, OnWifiClick listener) {
        this.list = list;
        this.listener = listener;
    }

    // ================= ViewHolder =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtSsid;
        ImageView imgLock;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtSsid = itemView.findViewById(R.id.txtWifiName);
            imgLock = itemView.findViewById(R.id.imgLock);
        }
    }

    // ================= Adapter =================
    @NonNull
    @Override
    public WifiAdapter.ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_wifi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull WifiAdapter.ViewHolder holder,
            int position
    ) {
        Wifi wifi = list.get(position);

        holder.txtSsid.setText(wifi.getSsid());

        // Hiện icon khóa nếu cần password
        holder.imgLock.setVisibility(
                wifi.isSecured() ? View.VISIBLE : View.GONE
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onWifiClick(
                        wifi.getSsid(),
                        wifi.isSecured()
                );
            }
        });
    }

    @Override
    public int getItemCount() {
        return list == null ? 0 : list.size();
    }

    // ================= Listener =================
    public interface OnWifiClick {
        void onWifiClick(String ssid, boolean needPassword);
    }
}

