package com.shaikhutech.callrecorder;


import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.ImageView;

import com.shaikhutech.callrecorder.service.CallDetectionService;
import com.skyfishjy.library.RippleBackground;

public class ButtonService extends Service {
    public static final String ACTION_HIDE_FLOATING_BUTTON =
            "com.shaikhutech.callrecorder.action.HIDE_FLOATING_BUTTON";
    public static final String ACTION_SHOW_FLOATING_BUTTON =
            "com.shaikhutech.callrecorder.action.SHOW_FLOATING_BUTTON";
    private WindowManager mWindowManager;
    private View mFloatingView;
    private int touchSlop;

    boolean state = false;

    public ButtonService() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && mFloatingView != null) {
            if (ACTION_HIDE_FLOATING_BUTTON.equals(intent.getAction())) {
                mFloatingView.setVisibility(View.GONE);
            } else if (ACTION_SHOW_FLOATING_BUTTON.equals(intent.getAction())) {
                mFloatingView.setVisibility(View.VISIBLE);
            }
        }
        return START_STICKY;
    }

    @Override
    public void onCreate() {

        try {
            Log.e("service", "started");

            super.onCreate();
            //Inflate the floating view layout we created

            LayoutInflater layoutInflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
            touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();

            mFloatingView = layoutInflater.inflate(R.layout.button_layout, null);
            int LAYOUT_FLAG;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
            } else {
                LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PHONE;
            }
            //Add the view to the window.
            final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    WindowManager.LayoutParams.WRAP_CONTENT,
                    LAYOUT_FLAG,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                    PixelFormat.TRANSLUCENT);

            //Specify the view position
            params.gravity = Gravity.TOP | Gravity.START;
            DisplayMetrics initialMetrics = getResources().getDisplayMetrics();
            params.x = initialMetrics.widthPixels - (int) (48 * initialMetrics.density);
            params.y = 240;
            Log.e("run", "done");
            //Add the view to the window
            mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
            mWindowManager.addView(mFloatingView, params);
            if ("child".equals(getSharedPreferences("APP_MODE", MODE_PRIVATE)
                    .getString("selected_mode", "youth"))) {
                mFloatingView.setVisibility(View.GONE);
            }


            //record button and ripple animation
            final RippleBackground rippleBackground=(RippleBackground)mFloatingView.findViewById(R.id.content);
            final ImageView imageView=(ImageView)mFloatingView.findViewById(R.id.centerImage);
            mFloatingView.setOnTouchListener(new View.OnTouchListener() {
                private int initialX;
                private int initialY;
                private float initialTouchX;
                private float initialTouchY;
                private boolean isDragging;

                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    switch (event.getAction()) {
                        case MotionEvent.ACTION_DOWN:
                            initialX = params.x;
                            initialY = params.y;
                            initialTouchX = event.getRawX();
                            initialTouchY = event.getRawY();
                            isDragging = false;
                            return true;
                        case MotionEvent.ACTION_MOVE:
                            int nextX = initialX + (int) (event.getRawX() - initialTouchX);
                            int nextY = initialY + (int) (event.getRawY() - initialTouchY);
                            if (Math.abs(event.getRawX() - initialTouchX) > touchSlop
                                    || Math.abs(event.getRawY() - initialTouchY) > touchSlop) {
                                isDragging = true;
                            }
                            DisplayMetrics metrics = getResources().getDisplayMetrics();
                            int floatingWidth = Math.max(mFloatingView.getWidth(), 1);
                            int floatingHeight = Math.max(mFloatingView.getHeight(), 1);
                            int maxX = Math.max(0, metrics.widthPixels - floatingWidth);
                            int maxY = Math.max(0, metrics.heightPixels - floatingHeight);
                            params.x = Math.max(0, Math.min(nextX, maxX));
                            params.y = Math.max(0, Math.min(nextY, maxY));
                            if (mWindowManager != null && mFloatingView != null) {
                                mWindowManager.updateViewLayout(mFloatingView, params);
                            }
                            return true;
                        case MotionEvent.ACTION_UP:
                            if (!isDragging) {
                                imageView.performClick();
                            }
                            return true;
                        case MotionEvent.ACTION_CANCEL:
                            return true;
                        default:
                            return false;
                    }
                }
            });
            imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    state = !state;
                    Intent serviceIntent = new Intent(ButtonService.this, CallDetectionService.class);
                    serviceIntent.setAction(state
                            ? CallDetectionService.ACTION_MANUAL_RECORDING_START
                            : CallDetectionService.ACTION_MANUAL_RECORDING_STOP);
                    CallDetectionService.startServiceCompat(getApplicationContext(), serviceIntent);
                    if(state) {
                        rippleBackground.startRippleAnimation();
                        imageView.setImageResource(R.drawable.ic_record_status_active);
                    }
                    else {
                        rippleBackground.stopRippleAnimation();
                        imageView.setImageResource(R.drawable.ic_record_status_idle);
                    }
                }
            });

        }catch (Exception e){
            e.printStackTrace();

        }



    }

    /**
     * Detect if the floating view is collapsed or expanded.
     *
     * @return true if the floating view is collapsed.
     */


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mFloatingView != null && mWindowManager != null) {
            mWindowManager.removeView(mFloatingView);
        }
    }
}





