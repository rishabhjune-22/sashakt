package com.sparkleserv.sargujapolice;

import android.app.Activity;
import android.app.Application;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.annotation.NonNull;

// App.java
public class SashaktApp extends Application implements Application.ActivityLifecycleCallbacks {

    private int started = 0;          // count of started activities
    private Activity currentActivity; // last resumed activity
    private final String OVERLAY_TAG = "sensitive_overlay_tag";

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(this);
    }

    // Helper: add overlay view to provided activity
    private void addOverlay(Activity activity) {
        if (activity == null) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        // avoid duplicated overlay
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return;

        // create a simple placeholder view (you could inflate a layout instead)
        FrameLayout overlay = new FrameLayout(activity);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlay.setBackgroundColor(Color.parseColor("#F2F2F2")); // neutral background
        overlay.setTag(OVERLAY_TAG);

        // optional: centered logo/image
        ImageView logo = new ImageView(activity);
        // use your app logo resource or simple color circle
        logo.setImageResource(R.drawable.logo_icon); // replace if needed
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER;
        logo.setLayoutParams(lp);
        overlay.addView(logo);

        // add overlay to decor view BEFORE app disappears
        decor.addView(overlay);
    }

    // Helper: remove overlay
    private void removeOverlay(Activity activity) {
        if (activity == null) return;
        ViewGroup decor = (ViewGroup) activity.getWindow().getDecorView();
        View old = decor.findViewWithTag(OVERLAY_TAG);
        if (old != null) decor.removeView(old);
    }

    // ActivityLifecycleCallbacks
    @Override
    public void onActivityCreated(@NonNull Activity activity, Bundle savedInstanceState) {
        // Set FLAG_SECURE for all activities by default
        activity.getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );
    }

    @Override public void onActivityStarted(@NonNull Activity activity) {
        started++;
    }

    @Override public void onActivityResumed(@NonNull Activity activity) {
        currentActivity = activity;
        // remove overlay when app comes to foreground
        removeOverlay(activity);
    }

    @Override public void onActivityPaused(@NonNull Activity activity) {
        // no-op
    }

    @Override public void onActivityStopped(@NonNull Activity activity) {
        started = Math.max(0, started - 1);
        if (started == 0) {
            // app moved to background -> add overlay to the last activity so OS snaps placeholder
            // we add overlay to the activity that is going to background (activity param)
            addOverlay(activity);
        }
    }

    @Override public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}
    @Override public void onActivityDestroyed(@NonNull Activity activity) {}
}
