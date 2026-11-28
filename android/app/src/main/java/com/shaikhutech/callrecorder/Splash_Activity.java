package com.shaikhutech.callrecorder;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class Splash_Activity extends Activity {

    private static final String PRIVACY_PREF = "PRIVACY_NOTICE";
    private static final String KEY_PRIVACY_ACCEPTED = "privacy_notice_accepted";
    private Animation mFadeIn;
    private Animation mFadeInScale;
    private Animation mFadeOut;
    RelativeLayout mImageView;
    private boolean privacyFlowStarted;

    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 2001;
    private static final int PERMISSIONS_REQUEST_READ_CONTACTS = 100;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_screen);

        mImageView = (RelativeLayout) findViewById(R.id.helloo);

        initAnim();
        setListener();

    }

    private void initAnim() {
        mFadeIn = AnimationUtils.loadAnimation(this, R.anim.welcome_fade_in);
        mFadeIn.setDuration(500);
        mFadeInScale = AnimationUtils.loadAnimation(this,
                R.anim.welcome_fade_in_scale);
        mFadeInScale.setDuration(1200);
        mFadeOut = AnimationUtils.loadAnimation(this, R.anim.welcome_fade_out);
        mFadeOut.setDuration(500);
        mImageView.startAnimation(mFadeIn);

    }



    public void setListener() {

        mFadeIn.setAnimationListener(new Animation.AnimationListener() {

            public void onAnimationStart(Animation animation) {

            }

            public void onAnimationRepeat(Animation animation) {

            }

            public void onAnimationEnd(Animation animation) {
                mImageView.startAnimation(mFadeInScale);
            }
        });
        mFadeInScale.setAnimationListener(new Animation.AnimationListener() {

            public void onAnimationStart(Animation animation) {

            }

            public void onAnimationRepeat(Animation animation) {

            }

            public void onAnimationEnd(Animation animation) {
                continueAfterSplashAnimation();
            }

        });
        mFadeOut.setAnimationListener(new Animation.AnimationListener() {

            public void onAnimationStart(Animation animation) {

            }

            public void onAnimationRepeat(Animation animation) {

            }

            public void onAnimationEnd(Animation animation) {
            }
        });
    }

    private void continueAfterSplashAnimation() {
        if (privacyFlowStarted) {
            return;
        }
        privacyFlowStarted = true;
        if (hasAcceptedPrivacyNotice()) {
            proceedToAuthFlow();
        } else {
            showPrivacyNoticeDialog();
        }
    }

    private boolean hasAcceptedPrivacyNotice() {
        return getSharedPreferences(PRIVACY_PREF, MODE_PRIVATE)
                .getBoolean(KEY_PRIVACY_ACCEPTED, false);
    }

    private void markPrivacyNoticeAccepted() {
        SharedPreferences.Editor editor = getSharedPreferences(PRIVACY_PREF, MODE_PRIVATE).edit();
        editor.putBoolean(KEY_PRIVACY_ACCEPTED, true);
        editor.apply();
    }

    private void proceedToAuthFlow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            checkAndRequestPermissions();
        }
        Intent intent = new Intent(getApplicationContext(), AuthActivity.class);
        startActivity(intent);
        finish();
    }

    private void showPrivacyNoticeDialog() {
        final Dialog dialog = new Dialog(this, R.style.MaterialDialogSheet);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_privacy_notice, null);
        TextView declineView = dialogView.findViewById(R.id.privacy_notice_decline);
        TextView agreeView = dialogView.findViewById(R.id.privacy_notice_agree);
        TextView userAgreementView = dialogView.findViewById(R.id.privacy_notice_user_agreement);
        TextView privacyPolicyView = dialogView.findViewById(R.id.privacy_notice_privacy_policy);

        View.OnClickListener linkClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Splash_Activity.this, R.string.privacy_notice_link_pending, Toast.LENGTH_SHORT).show();
            }
        };
        userAgreementView.setOnClickListener(linkClickListener);
        privacyPolicyView.setOnClickListener(linkClickListener);

        declineView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                finish();
            }
        });
        agreeView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                markPrivacyNoticeAccepted();
                dialog.dismiss();
                proceedToAuthFlow();
            }
        });

        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(dialogView);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT);
        }
    }


    private  boolean checkAndRequestPermissions() {

        List<String> listPermissionsNeeded = new ArrayList<>();
        listPermissionsNeeded.clear();
        int recordaudio= ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO);//
        int read_phonestate= ContextCompat.checkSelfPermission(this, Manifest.permission.READ_PHONE_STATE);//
        int modify_audio_setting= ContextCompat.checkSelfPermission(this, Manifest.permission.MODIFY_AUDIO_SETTINGS);//
        int read_contacts= ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS);//

        if (read_contacts != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.READ_CONTACTS);
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(android.Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (modify_audio_setting != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.MODIFY_AUDIO_SETTINGS);
        }

        if (read_phonestate != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.READ_PHONE_STATE);
        }

        if (recordaudio != PackageManager.PERMISSION_GRANTED) {
            listPermissionsNeeded.add(Manifest.permission.RECORD_AUDIO);
        }
        if (!listPermissionsNeeded.isEmpty())
        {
            ActivityCompat.requestPermissions(this,listPermissionsNeeded.toArray
                    (new String[listPermissionsNeeded.size()]),REQUEST_ID_MULTIPLE_PERMISSIONS);
            return false;
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String permissions[], @NonNull int[] grantResults) {
        switch (requestCode) {
            case REQUEST_ID_MULTIPLE_PERMISSIONS: {
                if (!checkAndRequestPermissions()) {
                    Toast.makeText(this, getString(R.string.allow_all_permissions), Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
            break;
            case PERMISSIONS_REQUEST_READ_CONTACTS:
                //  phoneContacts=ContactProvider.getContacts(getApplicationContext());
                //  storeToDatabase(phoneContacts);
        }
    }


}
