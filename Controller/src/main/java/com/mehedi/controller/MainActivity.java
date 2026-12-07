package com.mehedi.controller;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends Activity {

    private TextView status;
    private TextView roomText;
    private TextView receiverList;
    private LinearLayout receiverButtons;
    private ValueEventListener receiverListener;
    private Button createButton;
    private VideoViewer videoViewer;

    private int blue = Color.rgb(20, 92, 190);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(24, 24, 24, 24);

        TextView title = new TextView(this);
        title.setText("Mehedi Controller");
        title.setTextSize(26);
        title.setTextColor(blue);

        status = new TextView(this);
        status.setText("Firebase connecting...");
        status.setTextSize(17);

        roomText = new TextView(this);
        roomText.setText("Room ID: Not created");
        roomText.setTextSize(20);
        roomText.setPadding(0, 20, 0, 20);
        receiverList = new TextView(this);
        receiverList.setText("Online Receivers: Loading...");
        receiverList.setTextSize(16);

        receiverButtons = new LinearLayout(this);
        receiverButtons.setOrientation(LinearLayout.VERTICAL);

        createButton = new Button(this);
        createButton.setText("Create Room");
        createButton.setEnabled(false);

        createButton.setOnClickListener(v -> {
            createButton.setEnabled(false);
            status.setText("Creating room...");

            RoomManager.createRoom((success, roomId, message) -> {
                runOnUiThread(() -> {
                    createButton.setEnabled(true);

                    if (success) {
                        roomText.setText("Room ID: " + roomId);
                        status.setText("Room created successfully");
                    } else {
                        status.setText("Error: " + message);
                    }
                });
            });
        });

        videoViewer = new VideoViewer(this);

        layout.addView(title);
        layout.addView(status);
        layout.addView(roomText);
        layout.addView(receiverList);
        layout.addView(receiverButtons);
        layout.addView(createButton);

        layout.addView(videoViewer.getView(),
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0, 1
                ));

        setContentView(layout);

        FirebaseLogin.signIn((success, message) -> {
            runOnUiThread(() -> {
                if (success) {
                    status.setText("Firebase Connected");
                    createButton.setEnabled(true);
                    receiverListener = ReceiverDirectory.listenDevices(
                        new ReceiverDirectory.DeviceCallback() {
                            @Override
                            public void onStart() {
                                runOnUiThread(() -> receiverButtons.removeAllViews());
                            }

                            @Override
                            public void onDevice(String uid, String name) {
                                runOnUiThread(() -> {
                                    Button connect = new Button(MainActivity.this);
                                    connect.setText(name + " - Connect");
                                    receiverButtons.addView(connect);

                                    connect.setOnClickListener(v -> {
                                        connect.setEnabled(false);
                                        status.setText("Sending connection request...");

                                        ConnectionManager.sendRequest(uid,
                                            (ok, requestId, message) -> runOnUiThread(() -> {
                                                if (ok) {
                                                    status.setText(
                                                        "Request sent. Waiting for Receiver approval."
                                                    );
                                                } else {
                                                    connect.setEnabled(true);
                                                    status.setText("Request failed: " + message);
                                                }
                                            })
                                        );
                                    });
                                });
                            }

                            @Override
                            public void onEmpty() {
                                runOnUiThread(() ->
                                    receiverList.setText("Online Receivers: None")
                                );
                            }

                            @Override
                            public void onError(String error) {
                                runOnUiThread(() ->
                                    status.setText("Receiver list error: " + error)
                                );
                            }
                        }
                    );
                } else {
                    status.setText("Login failed: " + message);
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        ReceiverDirectory.stop(receiverListener);
        if (videoViewer != null) {
            videoViewer.release();
        }
        super.onDestroy();
    }
}
