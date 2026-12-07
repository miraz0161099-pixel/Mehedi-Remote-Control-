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
                    receiverListener = ReceiverDirectory.listen(text ->
                            runOnUiThread(() -> receiverList.setText(text)));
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
