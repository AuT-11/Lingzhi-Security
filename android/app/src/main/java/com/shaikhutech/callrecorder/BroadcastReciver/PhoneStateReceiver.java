package com.shaikhutech.callrecorder.BroadcastReciver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.shaikhutech.callrecorder.service.CallDetectionService;

public class PhoneStateReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getAction() == null) {
            return;
        }

        Intent serviceIntent = new Intent(context, CallDetectionService.class);
        serviceIntent.setAction(CallDetectionService.ACTION_PROCESS_CALL_EVENT);
        serviceIntent.putExtra(CallDetectionService.EXTRA_ORIGINAL_ACTION, intent.getAction());
        if (intent.getExtras() != null) {
            serviceIntent.putExtras(intent.getExtras());
        }
        CallDetectionService.startServiceCompat(context.getApplicationContext(), serviceIntent);
    }
}
