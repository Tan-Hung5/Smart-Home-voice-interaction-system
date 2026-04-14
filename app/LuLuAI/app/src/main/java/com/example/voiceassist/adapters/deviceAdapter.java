package com.example.voiceassist.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.text.util.LocalePreferences;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.voiceassist.Device;
import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.R;
import com.example.voiceassist.listener.OnItemDeviceClickListener;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.ArrayList;
import java.util.List;

public class deviceAdapter extends RecyclerView.Adapter<deviceAdapter.deviceViewHolder> {

    private List<Device> listDevice;
    private deviceAdapter.OnDeviceItemActionListener listener;
    public deviceAdapter(List<Device> listDevice, OnDeviceItemActionListener listener) {
        this.listDevice = listDevice;
        this.listener = listener;
    }

    public interface OnDeviceItemActionListener {

        void onChangeMNameBtnClick(Device device, int position);
        void onSwitchChanged(Device device, boolean isOn, int position);
        void onDeviceLongClick(Device device, int porsition);
    }
    public class deviceViewHolder extends RecyclerView.ViewHolder{
        private TextView nameDevice;
        private ImageView changeNameDeviceBtn;
        private SwitchMaterial switchDevice;
        private ImageView deviceState;
        private RecyclerView recyclerView;
        public deviceViewHolder(@NonNull View itemView){
            super(itemView);
            nameDevice = itemView.findViewById(R.id.deviceNameTv);
            changeNameDeviceBtn = itemView.findViewById(R.id.changeDvNameBtn);
            switchDevice = itemView.findViewById(R.id.device_switch);
            deviceState = itemView.findViewById(R.id.device_state_icon);
            recyclerView = itemView.findViewById(R.id.list_device_Rcv);
            itemView.setOnLongClickListener(v->{
                int pos = getBindingAdapterPosition();
                if(pos != recyclerView.NO_POSITION){
                    listener.onDeviceLongClick(listDevice.get(pos), pos);

                }
                return true;
            });
        }
    }

    @NonNull
    @Override
    public deviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.device_item,parent,false);
        return new deviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull deviceAdapter.deviceViewHolder holder, int position) {
        Device device = listDevice.get(position);
        holder.deviceState.setImageResource(
                device.getType().getIcon(device.getState())
        );
        holder.nameDevice.setText(device.getName());
        holder.switchDevice.setChecked(device.getState());

        holder.changeNameDeviceBtn.setOnClickListener(v->{
            listener.onChangeMNameBtnClick(device, position);
        });

        holder.switchDevice.setOnCheckedChangeListener(null);
        holder.switchDevice.setChecked(device.getState());

        // gắn listener mới
        holder.switchDevice.setOnClickListener(v -> {
            boolean isChecked = holder.switchDevice.isChecked();
            device.setState(isChecked);
            holder.deviceState.setImageResource(device.getType().getIcon(isChecked));
            if (listener != null) {
                listener.onSwitchChanged(device, isChecked, position);
            }
        });

    }

    @Override
    public int getItemCount() {
        return listDevice == null ? 0 : listDevice.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updateList(List<Device> newList) {
        if (listDevice == null) {
            listDevice = new ArrayList<>();
        }

        listDevice.clear();

        if (newList != null) {
            listDevice.addAll(newList);
        }

        notifyDataSetChanged();
    }
}
