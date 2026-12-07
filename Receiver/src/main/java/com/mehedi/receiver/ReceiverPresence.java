package com.mehedi.receiver;

import android.os.Build;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;

import java.util.HashMap;
import java.util.Map;

public final class ReceiverPresence {

    private static ValueEventListener connectionListener;

    private ReceiverPresence() {}

    public static void start() {
        String uid = FirebaseAuth.getInstance().getUid();

        if (uid == null) return;

        DatabaseReference root =
            FirebaseDatabase.getInstance().getReference();

        DatabaseReference connected =
            root.child(".info").child("connected");

        DatabaseReference receiver =
            root.child("receivers").child(uid);

        connectionListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                if (Boolean.TRUE.equals(snapshot.getValue(Boolean.class))) {

                    receiver.onDisconnect().removeValue();

                    Map<String, Object> data = new HashMap<>();
                    data.put("online", true);
                    data.put("deviceName", Build.MODEL);
                    data.put("updatedAt", ServerValue.TIMESTAMP);

                    receiver.setValue(data);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        };

        connected.addValueEventListener(connectionListener);
    }
}
