package com.mehedi.controller;

import com.google.firebase.auth.FirebaseAuth;

public class FirebaseLogin {

    public interface Callback {
        void onResult(boolean success, String message);
    }

    public static void signIn(Callback callback) {
        FirebaseAuth.getInstance()
            .signInAnonymously()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    callback.onResult(true,
                        FirebaseAuth.getInstance().getUid());
                } else {
                    callback.onResult(false,
                        task.getException() == null
                            ? "Login failed"
                            : task.getException().getMessage());
                }
            });
    }
}
