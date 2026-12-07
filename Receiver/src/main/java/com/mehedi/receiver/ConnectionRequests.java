package com.mehedi.receiver;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.HashMap;
import java.util.Map;

public final class ConnectionRequests {

    // টাইট রুলস (pairings সহ) পাবলিশ না করলে false রাখুন
    private static final boolean USE_PAIRINGS = false;

    public interface Callback {
        void onPending(String requestId, String controllerUid);
        void onEmpty();
        void onError(String message);
    }

    public interface CallbackResult {
        void onResult(boolean success, String message);
    }

    private ConnectionRequests() {}

    public static ValueEventListener listen(Callback callback) {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            callback.onError("Firebase login required");
            return null;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("requests").child(uid);

        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot item : snapshot.getChildren()) {
                    String state = item.child("status").getValue(String.class);
                    if ("pending".equals(state)) {
                        String controller = item.child("controllerUid")
                                .getValue(String.class);
                        callback.onPending(item.getKey(), controller);
                        return;
                    }
                }
                callback.onEmpty();
            }

            @Override
            public void onCancelled(DatabaseError error) {
                callback.onError(error.getMessage());
            }
        };

        ref.addValueEventListener(listener);
        return listener;
    }

    public static void respond(String requestId, String controllerUid,
                               boolean approved, CallbackResult callback) {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            callback.onResult(false, "Firebase login required");
            return;
        }
        if (requestId == null) {
            callback.onResult(false, "Invalid request");
            return;
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("requests/" + uid + "/" + requestId + "/status",
                approved ? "approved" : "denied");
        if (approved && USE_PAIRINGS && controllerUid != null) {
            updates.put("pairings/" + uid + "/" + controllerUid, true);
        }

        FirebaseDatabase.getInstance().getReference()
                .updateChildren(updates)
                .addOnSuccessListener(unused ->
                        callback.onResult(true, "Updated"))
                .addOnFailureListener(error ->
                        callback.onResult(false, error.getMessage()));
    }

    public static void stop(ValueEventListener listener) {
        if (listener == null) return;
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            FirebaseDatabase.getInstance().getReference("requests")
                    .child(uid).removeEventListener(listener);
        }
    }
}
