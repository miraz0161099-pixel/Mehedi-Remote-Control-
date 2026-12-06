package com.mehedi.controller;

import android.content.Context;
import org.webrtc.EglBase;
import org.webrtc.SurfaceViewRenderer;

public class VideoViewer {

    private final EglBase eglBase;
    private final SurfaceViewRenderer renderer;

    public VideoViewer(Context context) {
        eglBase = EglBase.create();

        renderer = new SurfaceViewRenderer(context);
        renderer.init(eglBase.getEglBaseContext(), null);
        renderer.setEnableHardwareScaler(true);
        renderer.setMirror(false);
    }

    public SurfaceViewRenderer getView() {
        return renderer;
    }

    public void release() {
        renderer.release();
        eglBase.release();
    }
}
