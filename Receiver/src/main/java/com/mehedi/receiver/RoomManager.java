package com.mehedi.receiver;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

public class RoomManager {

    public static void joinRoom(String roomId,
                                Callback callback) {

        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            callback.onResult(false, "Firebase login required");
            return;
        }

        String uid = FirebaseAuth.getInstance().getUid();

        FirebaseDatabase.getInstance()
            .getReference("rooms")
            .child(roomId)
            .child("receiverUid")
            .setValue(uid)
            .addOnSuccessListener(unused ->
                callback.onResult(true, "Room joined"))
            .addOnFailureListener(error ->
                callback.onResult(false, error.getMessage()));
    }

    public interface Callback {
        void onResult(boolean success, String message);
    }
}
