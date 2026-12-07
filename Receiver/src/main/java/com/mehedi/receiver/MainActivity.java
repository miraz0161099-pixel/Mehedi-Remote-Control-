package com.mehedi.receiver;

import android.app.Activity;
import android.content.Intent;
import android.content.Context;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    private TextView status;
    private MediaProjectionManager manager;
    private static final int REQUEST_CAPTURE = 1001;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        manager = (MediaProjectionManager)
            getSystemService(Context.MEDIA_PROJECTION_SERVICE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 36, 28, 28);
        layout.setBackgroundColor(Color.rgb(239, 246, 255));

        TextView title = new TextView(this);
        title.setText("Mehedi Receiver");
        title.setTextSize(27);
        title.setTextColor(Color.rgb(20, 92, 190));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView info = new TextView(this);
        info.setText("স্ক্রিন শেয়ার করতে আপনার অনুমতি প্রয়োজন।");
        info.setTextSize(16);
        layout.addView(info);

        Button start = new Button(this);
        start.setText("Start Screen Capture");
        layout.addView(start);

        Button stop = new Button(this);
        stop.setText("Stop Sharing");
        layout.addView(stop);

        status = new TextView(this);
        status.setText("Status: Sharing off");
        status.setTextSize(16);
        layout.addView(status);

        start.setOnClickListener(v -> {
            startActivityForResult(
                manager.createScreenCaptureIntent(),
                REQUEST_CAPTURE
            );
        });

        stop.setOnClickListener(v -> {
            stopService(new Intent(this, ScreenCaptureService.class));
            status.setText("Status: Sharing stopped");
        });

        setContentView(layout);

        FirebaseLogin.signIn((success, message) -> {
            runOnUiThread(() -> {
                if (success) {
                    status.setText("Firebase Connected - Online");
                    ReceiverPresence.start();
                } else {
                    status.setText("Firebase Login Failed: " + message);
                }
            });
        });

    }

    @Override
    protected void onActivityResult(int requestCode,
            int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CAPTURE) {
            if (resultCode == RESULT_OK && data != null) {
                Intent service = new Intent(
                    this, ScreenCaptureService.class
                );
                service.putExtra(
                    ScreenCaptureService.EXTRA_RESULT_CODE,
                    resultCode
                );
                service.putExtra(
                    ScreenCaptureService.EXTRA_RESULT_DATA,
                    data
                );

                startForegroundService(service);
                status.setText("Status: Screen capture active");
            } else {
                status.setText("Permission denied. Sharing off.");
            }
        }
    }
}
