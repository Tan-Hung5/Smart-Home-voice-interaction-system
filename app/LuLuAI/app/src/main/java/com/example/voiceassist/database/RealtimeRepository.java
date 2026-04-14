package com.example.voiceassist.database;

import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RealtimeRepository {
    private final DatabaseReference rootRef;

    public RealtimeRepository() {
        rootRef = FirebaseDatabase.getInstance().getReference();
    }



    public void findDeviceById(
            String masterId,
            DataCallBack<DataSnapshot> callback
    ) {
        rootRef.child("device")
                .child(masterId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.exists()) {
                        callback.onNotFound();
                        return;
                    }

                    callback.onSuccess(snapshot);

                })
                .addOnFailureListener(callback::onError);
    }



    public void findMasterById(
            String masterId,
            DataCallBack<DataSnapshot> callback
    ) {
        rootRef.child("master")
                .child(masterId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!snapshot.exists()) {
                        callback.onNotFound();
                        return;
                    }

                    callback.onSuccess(snapshot);

                })
                .addOnFailureListener(callback::onError);
    }

}
