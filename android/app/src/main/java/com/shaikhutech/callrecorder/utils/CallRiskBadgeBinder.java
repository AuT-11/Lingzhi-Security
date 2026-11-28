package com.shaikhutech.callrecorder.utils;

import android.content.Context;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.shaikhutech.callrecorder.R;
import com.shaikhutech.callrecorder.pojo_classes.Contacts;

public final class CallRiskBadgeBinder {
    private CallRiskBadgeBinder() {
    }

    public static void bind(Context context, TextView badge, Contacts contact) {
        if (contact.getRiskStatus() == Contacts.RISK_IDENTIFIED_SAFE) {
            badge.setText(R.string.call_risk_identified);
            badge.setTextColor(ContextCompat.getColor(context, R.color.risk_low));
            badge.setBackgroundResource(R.drawable.bg_call_risk_safe);
        } else if (contact.getRiskStatus() == Contacts.RISK_IDENTIFIED_DANGER) {
            badge.setText(R.string.call_risk_high);
            badge.setTextColor(ContextCompat.getColor(context, R.color.risk_high));
            badge.setBackgroundResource(R.drawable.bg_call_risk_danger);
        } else {
            badge.setText(R.string.call_risk_suspicious);
            badge.setTextColor(ContextCompat.getColor(context, R.color.risk_medium));
            badge.setBackgroundResource(R.drawable.bg_call_risk_suspicious);
        }
    }
}
