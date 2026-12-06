package com.mehedi.receiver;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class RemoteControlService extends AccessibilityService {

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Receiver-এর অনুমতি ছাড়া কোনো নিয়ন্ত্রণ হবে না।
    }

    @Override
    public void onInterrupt() {
    }
}
