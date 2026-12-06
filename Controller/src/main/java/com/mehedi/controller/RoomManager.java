package com.mehedi.controller;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.auth.FirebaseAuth;

import java.util.UUID;

public class RoomManager {

    public interface Callback {
        void onResult(boolean success, String roomId, String message);
    }

    public static void createRoom(Callback callback) {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            callback.onResult(false, null, "Firebase login required");
            return;
        }

        String roomId = UUID.randomUUID().toString()
                .replace("-", "").substring(0, 8);

        DatabaseReference room = FirebaseDatabase.getInstance()
                .getReference("rooms")
                .child(roomId);

        room.child("controllerUid")
                .setValue(FirebaseAuth.getInstance().getUid())
                .addOnSuccessListener(unused ->
                    callback.onResult(true, roomId, "Room created"))
                .addOnFailureListener(error ->
                    callback.onResult(false, null, error.getMessage()));
    }
}
