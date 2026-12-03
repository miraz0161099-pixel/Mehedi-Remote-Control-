package com.mehedi.receiver;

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
        title.setText("Mehedi Receiver");
        title.setTextSize(27);
        title.setTextColor(blue);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 12, 0, 24);
        root.addView(title);

        TextView desc = new TextView(this);
        desc.setText("আপনার স্ক্রিন শেয়ার করার আগে সেশনটি যাচাই করুন। আপনি চাইলে যেকোনো সময় বন্ধ করতে পারবেন।");
        desc.setTextSize(16);
        desc.setTextColor(Color.DKGRAY);
        root.addView(desc);

        TextView session = new TextView(this);
        session.setText("Demo session code: MHD-4821");
        session.setTextSize(20);
        session.setTextColor(blue);
        session.setPadding(0, 24, 0, 24);
        root.addView(session);

        Button start = new Button(this);
        start.setText("Start sharing (demo)");
        start.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));
        start.setTextColor(Color.WHITE);
        root.addView(start);

        TextView status = new TextView(this);
        status.setText("Status: Sharing is off");
        status.setTextSize(16);
        status.setTextColor(blue);
        status.setPadding(0, 24, 0, 0);
        root.addView(status);

        start.setOnClickListener(v -> status.setText(
            "Demo only: no screen capture or network sharing is active."
        ));
        setContentView(root);
    }
}
