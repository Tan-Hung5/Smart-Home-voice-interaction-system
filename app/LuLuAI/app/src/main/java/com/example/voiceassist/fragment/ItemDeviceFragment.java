package com.example.voiceassist.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.voiceassist.Device;
import com.example.voiceassist.adapters.deviceAdapter;

import java.util.List;

public class ItemDeviceFragment extends Fragment {
    private ListView listView;
    private deviceAdapter adapter;
    private List<Device> listDevice;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {



        return super.onCreateView(inflater, container, savedInstanceState);
    }
}
