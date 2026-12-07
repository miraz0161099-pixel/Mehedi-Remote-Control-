package com.mehedi.controller;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.HashMap;
import java.util.Map;

public final class ConnectionManager {

    public interface Callback {
        void onResult(boolean success, String requestId, String message);
    }

    private ConnectionManager() {}

    public static void sendRequest(String receiverUid, Callback callback) {
        String controllerUid = FirebaseAuth.getInstance().getUid();

        if (controllerUid == null) {
            callback.onResult(false, null, "Firebase login required");
            return;
        }

        DatabaseReference requests = FirebaseDatabase.getInstance()
                .getReference("requests")
                .child(receiverUid);

        String requestId = requests.push().getKey();

        if (requestId == null) {
            callback.onResult(false, null, "Request ID creation failed");
            return;
        }

        Map<String, Object> data = new HashMap<>();
        data.put("controllerUid", controllerUid);
        data.put("status", "pending");
        data.put("createdAt", ServerValue.TIMESTAMP);

        requests.child(requestId).setValue(data)
                .addOnSuccessListener(unused ->
                        callback.onResult(true, requestId, "Request sent"))
                .addOnFailureListener(error ->
                        callback.onResult(false, null, error.getMessage()));
    }

    public static ValueEventListener listenStatus(
            String receiverUid,
            String requestId,
            ValueEventListener listener
    ) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("requests")
                .child(receiverUid)
                .child(requestId);

        ref.addValueEventListener(listener);
        return listener;
    }
}
