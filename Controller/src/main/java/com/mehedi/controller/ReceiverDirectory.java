package com.mehedi.controller;

import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public final class ReceiverDirectory {
    public interface Callback {
        void onUpdate(String text);
    }

    private ReceiverDirectory() {}

    public interface DeviceCallback {
        void onStart();
        void onDevice(String uid, String name);
        void onEmpty();
        void onError(String message);
    }

    public static ValueEventListener listenDevices(DeviceCallback callback) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("receivers");

        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                callback.onStart();
                boolean found = false;

                for (DataSnapshot item : snapshot.getChildren()) {
                    Boolean online = item.child("online").getValue(Boolean.class);
                    if (!Boolean.TRUE.equals(online)) continue;

                    String uid = item.getKey();
                    String name = item.child("deviceName").getValue(String.class);

                    if (uid == null) continue;
                    if (name == null) name = "Android Device";

                    found = true;
                    callback.onDevice(uid, name);
                }

                if (!found) callback.onEmpty();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        };

        ref.addValueEventListener(listener);
        return listener;
    }

    public static ValueEventListener listen(Callback callback) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("receivers");

        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<String> devices = new ArrayList<>();

                for (DataSnapshot item : snapshot.getChildren()) {
                    Boolean online = item.child("online").getValue(Boolean.class);
                    if (!Boolean.TRUE.equals(online)) continue;

                    String name = item.child("deviceName").getValue(String.class);
                    String uid = item.getKey();

                    if (name == null) name = "Android Device";
                    String shortUid = uid == null ? "" :
                            uid.substring(Math.max(0, uid.length() - 6));

                    devices.add(name + " (" + shortUid + ")");
                }

                if (devices.isEmpty()) {
                    callback.onUpdate("Online Receivers: None");
                } else {
                    callback.onUpdate("Online Receivers:\n" +
                            String.join("\n", devices));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onUpdate("Receiver list error: " +
                        error.getMessage());
            }
        };

        ref.addValueEventListener(listener);
        return listener;
    }

    public static void stop(ValueEventListener listener) {
        if (listener != null) {
            FirebaseDatabase.getInstance().getReference("receivers")
                    .removeEventListener(listener);
        }
    }
}
