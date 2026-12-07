package com.mehedi.receiver;

import android.app.Activity;
import android.content.Intent;
import android.content.Context;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends Activity {

    private TextView status;
    private TextView requestInfo;
    private Button approveButton;
    private Button rejectButton;
    private ValueEventListener requestListener;
    private String pendingRequestId;
    private String pendingControllerUid;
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

        requestInfo = new TextView(this);
        requestInfo.setText("কোনো সংযোগ অনুরোধ নেই।");
        requestInfo.setTextSize(16);
        requestInfo.setVisibility(android.view.View.GONE);
        layout.addView(requestInfo);

        approveButton = new Button(this);
        approveButton.setText("অনুমতি দিন");
        approveButton.setVisibility(android.view.View.GONE);
        layout.addView(approveButton);

        rejectButton = new Button(this);
        rejectButton.setText("প্রত্যাখ্যান করুন");
        rejectButton.setVisibility(android.view.View.GONE);
        layout.addView(rejectButton);

        approveButton.setOnClickListener(v ->
            answerRequest(true)
        );

        rejectButton.setOnClickListener(v ->
            answerRequest(false)
        );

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

                    requestListener = ConnectionRequests.listen(
                        new ConnectionRequests.Callback() {
                            @Override
                            public void onPending(String requestId, String controllerUid) {
                                runOnUiThread(() -> {
                                    pendingRequestId = requestId;
                                    pendingControllerUid = controllerUid;
                                    requestInfo.setText(
                                        "নতুন সংযোগ অনুরোধ এসেছে।\nController: " +
                                        (controllerUid == null ? "Unknown" : controllerUid)
                                    );
                                    requestInfo.setVisibility(android.view.View.VISIBLE);
                                    approveButton.setVisibility(android.view.View.VISIBLE);
                                    rejectButton.setVisibility(android.view.View.VISIBLE);
                                });
                            }

                            @Override
                            public void onEmpty() {
                                runOnUiThread(() -> {
                                    pendingRequestId = null;
                                    pendingControllerUid = null;
                                    requestInfo.setVisibility(android.view.View.GONE);
                                    approveButton.setVisibility(android.view.View.GONE);
                                    rejectButton.setVisibility(android.view.View.GONE);
                                });
                            }

                            @Override
                            public void onError(String error) {
                                runOnUiThread(() ->
                                    status.setText("Request Error: " + error)
                                );
                            }
                        }
                    );
                } else {
                    status.setText("Firebase Login Failed: " + message);
                }
            });
        });

    }

    private void answerRequest(boolean approved) {
        if (pendingRequestId == null) {
            status.setText("কোনো pending request নেই");
            return;
        }

        approveButton.setEnabled(false);
        rejectButton.setEnabled(false);

        ConnectionRequests.respond(
            pendingRequestId,
            pendingControllerUid,
            approved,
            (success, message) -> runOnUiThread(() -> {
                approveButton.setEnabled(true);
                rejectButton.setEnabled(true);

                if (success) {
                    status.setText(
                        approved ? "অনুরোধ অনুমোদিত হয়েছে" : "অনুরোধ প্রত্যাখ্যান করা হয়েছে"
                    );
                    pendingRequestId = null;
                    pendingControllerUid = null;
                    requestInfo.setVisibility(android.view.View.GONE);
                    approveButton.setVisibility(android.view.View.GONE);
                    rejectButton.setVisibility(android.view.View.GONE);
                } else {
                    status.setText("Request failed: " + message);
                }
            })
        );
    }

    @Override
    protected void onDestroy() {
        ConnectionRequests.stop(requestListener);
        super.onDestroy();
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
