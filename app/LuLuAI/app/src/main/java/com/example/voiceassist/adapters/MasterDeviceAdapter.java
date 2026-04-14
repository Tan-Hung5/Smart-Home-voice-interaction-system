package com.example.voiceassist.adapters;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.ImageDecoder;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.voiceassist.Device;
import com.example.voiceassist.MasterDevice;
import com.example.voiceassist.R;
import com.example.voiceassist.handler.DeviceHandler;

import android.graphics.Color;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MasterDeviceAdapter extends RecyclerView.Adapter<MasterDeviceAdapter.MasterDeviceViewHolder>{

    private List<MasterDevice> masterList;
    private OnItemActionListener listener;

    public MasterDeviceAdapter(List<MasterDevice> masterList, OnItemActionListener listener) {
        this.masterList = masterList;
        this.listener = listener;
    }


    public interface OnItemActionListener {
        void onWifiBtnClick(MasterDevice device, int position);
        void onChangeMNameBtnClick(MasterDevice device, int position);
        void onMasterLongClick(MasterDevice master, int position);

    }

    public class MasterDeviceViewHolder extends RecyclerView.ViewHolder {

        View deviceState;
        TextView name;
        LinearLayout wifiBtn;
        RecyclerView recyclerView;
        ImageView changeMNameBtn;
        DeviceHandler deviceHandler;


        public MasterDeviceViewHolder(@NonNull View itemView) {
            super(itemView);
            deviceState = itemView.findViewById(R.id.master_state_icon);
            name = itemView.findViewById(R.id.master_name_Tv);
            wifiBtn = itemView.findViewById(R.id.Btn_show_wifi);
            recyclerView = itemView.findViewById(R.id.list_device_Rcv);
            changeMNameBtn = itemView.findViewById(R.id.changeMNameBtn);

            deviceHandler = new DeviceHandler(
                    itemView.getContext(),
                    recyclerView
            );

            itemView.setOnLongClickListener(v->{
                int pos = getBindingAdapterPosition();
                if(pos != recyclerView.NO_POSITION){
                    listener.onMasterLongClick(masterList.get(pos), pos);
                }
                return  true;
            });
        }

        void bind(MasterDevice masterDevice) {

            deviceHandler.setMasterDevice(masterDevice);
            deviceHandler.updateList();
        }


    }

    @NonNull
    @Override
    public MasterDeviceAdapter.MasterDeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.master_item, parent, false);
        return new MasterDeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MasterDeviceAdapter.MasterDeviceViewHolder holder, int position) {
        MasterDevice masterDevice = masterList.get(position);
        ColorStateList onColor = ContextCompat.getColorStateList(
                holder.itemView.getContext(),
                R.color.on
        );
        ColorStateList offColor = ContextCompat.getColorStateList(
                holder.itemView.getContext(),
                R.color.off
        );
        ViewCompat.setBackgroundTintList(
                holder.deviceState,
                masterDevice.isState() ? onColor : offColor
        );

        holder.name.setText(masterDevice.getName());


        holder.wifiBtn.setOnClickListener(v ->
            listener.onWifiBtnClick(masterDevice, position)
        );
        holder.changeMNameBtn.setOnClickListener(v ->
            listener.onChangeMNameBtnClick(masterDevice,position)
        );
        holder.bind(masterDevice);


    }



    @Override
    public int getItemCount() {
        return masterList == null ? 0 : masterList.size();
    }


}
