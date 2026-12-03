package com.mehedi.controller;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private final int blue = Color.rgb(20, 92, 190);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 36, 28, 28);
        root.setBackgroundColor(Color.rgb(239, 246, 255));

        TextView title = new TextView(this);
        title.setText("Mehedi Controller");
        title.setTextSize(27);
        title.setTextColor(blue);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 12, 0, 24);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("Receiver-এর দেওয়া সেশন কোড লিখুন");
        info.setTextSize(17);
        info.setTextColor(Color.DKGRAY);
        root.addView(info);

        EditText code = new EditText(this);
        code.setSingleLine(true);
        code.setHint("Session code");
        code.setTextSize(18);
        root.addView(code);

        Button connect = new Button(this);
        connect.setText("Connect");
        connect.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));
        connect.setTextColor(Color.WHITE);
        root.addView(connect);

        TextView status = new TextView(this);
        status.setText("Status: Not connected");
        status.setTextSize(16);
        status.setPadding(0, 24, 0, 8);
        status.setTextColor(blue);
        root.addView(status);

        TextView note = new TextView(this);
        note.setText("প্রাথমিক UI prototype। নিরাপদ সংযোগ ও লাইভ স্ক্রিন দেখার ফিচার এখনো যুক্ত হয়নি।");
        note.setTextSize(14);
        note.setTextColor(Color.DKGRAY);
        note.setPadding(0, 18, 0, 0);
        root.addView(note);

        connect.setOnClickListener(v -> status.setText(
            code.getText().toString().trim().isEmpty()
                ? "Status: আগে session code লিখুন"
                : "Status: Demo only — network streaming not configured"
        ));
        setContentView(root);
    }
}
