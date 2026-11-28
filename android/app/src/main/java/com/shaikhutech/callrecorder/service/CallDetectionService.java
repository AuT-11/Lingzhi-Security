package com.shaikhutech.callrecorder.service;

import android.annotation.TargetApi;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.IBinder;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import com.shaikhutech.callrecorder.CallState;
import com.shaikhutech.callrecorder.R;
import com.shaikhutech.callrecorder.Splash_Activity;
import com.shaikhutech.callrecorder.SqliteDatabase.DatabaseHelper;
import com.shaikhutech.callrecorder.contacts.ContactProvider;
import com.shaikhutech.callrecorder.pojo_classes.Contacts;
import com.shaikhutech.callrecorder.utils.StringUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CallDetectionService extends Service implements CallState {
    private static final String TAG = CallDetectionService.class.getSimpleName();
    public static final String ACTION_MANUAL_RECORDING_START = "com.shaikhutech.callrecorder.action.MANUAL_RECORDING_START";
    public static final String ACTION_MANUAL_RECORDING_STOP = "com.shaikhutech.callrecorder.action.MANUAL_RECORDING_STOP";
    public static final String ACTION_PROCESS_CALL_EVENT = "com.shaikhutech.callrecorder.action.PROCESS_CALL_EVENT";
    public static final String EXTRA_ORIGINAL_ACTION = "com.shaikhutech.callrecorder.extra.ORIGINAL_ACTION";
    private static final int NOTIFICATION_ID = -1;
    private BroadcastReceiver mReceiver;

    private static int lastState = TelephonyManager.CALL_STATE_IDLE;
    private static Date callStartTime;
    private static boolean isIncoming;
    private static String savedNumber;  //because the passed incoming is only valid in ringing
    static MediaRecorder mediaRecorder;
    static AudioManager audioManager;
    private static final int STARTUP_AMPLITUDE_CHECK_DELAY_MS = 1200;
    private static final int MIN_AUDIBLE_AMPLITUDE = 200;
    static File audiofile;
    //    Context context;
    public static boolean record = false;
    String formated_number;


    public CallDetectionService(){

    }

    public static void startServiceCompat(Context context) {
        startServiceCompat(context, new Intent(context, CallDetectionService.class));
    }

    public static void startServiceCompat(Context context, Intent serviceIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "CallDetectionService onCreate()");
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.NEW_OUTGOING_CALL");
        filter.addAction("android.intent.action.PHONE_STATE");
        filter.addAction(android.telephony.TelephonyManager.ACTION_PHONE_STATE_CHANGED);
        registerReceiver(receiver, filter);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.e(TAG, "CallDetectionService onStartCommand()");
        showForegroundNotification(getString(R.string.foreground_notification_running));
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_MANUAL_RECORDING_START.equals(action)) {
                handleManualRecordingStart();
            } else if (ACTION_MANUAL_RECORDING_STOP.equals(action)) {
                handleManualRecordingStop();
            } else if (ACTION_PROCESS_CALL_EVENT.equals(action)) {
                processCallEventIntent(intent);
            }
        }

        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.i(TAG, "CallDetectionService onDestroy()");
        try {
            unregisterReceiver(receiver);
        } catch (IllegalArgumentException e) {
            Log.w(TAG, "Receiver already unregistered", e);
        }
        releaseRecorder();
        Intent intent = new Intent("YouWillNeverKillMe");
        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        sendBroadcast(intent);
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        Log.d(TAG, "onTaskRemoved: ");
        //create a intent that you want to start again..
        Intent intent = new Intent(getApplicationContext(), CallDetectionService.class);
        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        PendingIntent pendingIntent = PendingIntent.getService(this, 1, intent,
                PendingIntent.FLAG_ONE_SHOT | getPendingIntentMutableFlag());
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.set(AlarmManager.RTC_WAKEUP, SystemClock.elapsedRealtime() + 5000, pendingIntent);
        super.onTaskRemoved(rootIntent);
    }

    final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            Log.d(TAG, "onReceive: Called");

//            this.context = context;
            audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            String action = intent.getAction();
            Bundle extras = intent.getExtras();
            if ("android.intent.action.NEW_OUTGOING_CALL".equals(action)) {
                if (extras != null) {
                    savedNumber = extras.getString("android.intent.extra.PHONE_NUMBER");
                }
                Log.d(TAG, "Received NEW_OUTGOING_CALL, savedNumber=" + savedNumber);

            } else {
                if (extras == null) {
                    Log.d(TAG, "PHONE_STATE ignored because extras are null");
                    return;
                }
                String stateStr = extras.getString(TelephonyManager.EXTRA_STATE);
                String number = extras.getString(TelephonyManager.EXTRA_INCOMING_NUMBER);
                if (stateStr == null) {
                    Log.d(TAG, "PHONE_STATE ignored because stateStr is null");
                    return;
                }
                int state = 0;
                if (stateStr.equals(TelephonyManager.EXTRA_STATE_IDLE)) {
                    state = TelephonyManager.CALL_STATE_IDLE;
                } else if (stateStr.equals(TelephonyManager.EXTRA_STATE_OFFHOOK)) {
                    state = TelephonyManager.CALL_STATE_OFFHOOK;
                } else if (stateStr.equals(TelephonyManager.EXTRA_STATE_RINGING)) {
                    state = TelephonyManager.CALL_STATE_RINGING;
                }
                Log.d(TAG, "PHONE_STATE action=" + action + ", stateStr=" + stateStr
                        + ", parsedState=" + state + ", incomingNumber=" + number
                        + ", savedNumber=" + savedNumber);

                onCallStateChanged(context, state, number);
            }

        }
    };

    private void processCallEventIntent(Intent intent) {
        String originalAction = intent.getStringExtra(EXTRA_ORIGINAL_ACTION);
        if (originalAction == null) {
            originalAction = intent.getAction();
        }
        if (originalAction == null) {
            return;
        }

        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        Bundle extras = intent.getExtras();
        if ("android.intent.action.NEW_OUTGOING_CALL".equals(originalAction)) {
            if (extras != null) {
                savedNumber = extras.getString("android.intent.extra.PHONE_NUMBER");
            }
            return;
        }

        if (extras == null) {
            return;
        }
        String stateStr = extras.getString(TelephonyManager.EXTRA_STATE);
        String number = extras.getString(TelephonyManager.EXTRA_INCOMING_NUMBER);
        if (stateStr == null) {
            return;
        }

        int state = 0;
        if (TelephonyManager.EXTRA_STATE_IDLE.equals(stateStr)) {
            state = TelephonyManager.CALL_STATE_IDLE;
        } else if (TelephonyManager.EXTRA_STATE_OFFHOOK.equals(stateStr)) {
            state = TelephonyManager.CALL_STATE_OFFHOOK;
        } else if (TelephonyManager.EXTRA_STATE_RINGING.equals(stateStr)) {
            state = TelephonyManager.CALL_STATE_RINGING;
        }

        onCallStateChanged(this, state, number);
    }

    public void onCallStateChanged(Context context, int state, String number) {
        Log.d(TAG, "onCallStateChanged: lastState=" + lastState + ", newState=" + state
                + ", number=" + number + ", savedNumber=" + savedNumber + ", isIncoming=" + isIncoming);
        if (lastState == state) {
            //No change
            Log.d(TAG, "onCallStateChanged: ignored duplicate state " + state);
            return;
        }
        switch (state) {
            case TelephonyManager.CALL_STATE_RINGING:
                isIncoming = true;
                callStartTime = new Date();
                savedNumber = number;
                onIncomingCallStarted(context, number, callStartTime);
                break;
            case TelephonyManager.CALL_STATE_OFFHOOK:
                if (lastState != TelephonyManager.CALL_STATE_RINGING) {
                    isIncoming = false;
                    callStartTime = new Date();
                    onOutgoingCallStarted(context, savedNumber, callStartTime);
                } else {
                    isIncoming = true;
                    callStartTime = new Date();
                    onIncomingCallAnswered(context, savedNumber, callStartTime);
                }
                break;
            case TelephonyManager.CALL_STATE_IDLE:
                //call ended
                if (lastState == TelephonyManager.CALL_STATE_RINGING) {
                    // a miss call
                    onMissedCall(context, savedNumber, callStartTime);
                } else if (isIncoming) {
                    onIncomingCallEnded(context, savedNumber, callStartTime, new Date());
                    isIncoming = false;
                } else {
                    onOutgoingCallEnded(context, savedNumber, callStartTime, new Date());
                }
                break;
        }
        lastState = state;
    }


    protected void onIncomingCallStarted(Context ctx, String number, Date start) {
        //incoming call ringing
    }

    protected void onOutgoingCallStarted(Context ctx, String number, Date start) {
        //out going call started

        if(number==null||number.equals("")||number.isEmpty()){
            formated_number = getString(R.string.unknown_contact_value);
        }else {

            formated_number = StringUtils.prepareContacts(ctx, number);
        }
//        SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(ctx);
//        boolean b=SP.getBoolean("STATE",true);
        SharedPreferences pref = ctx.getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
        boolean b = pref.getBoolean("STATE", true);
        boolean canRecordThisContact = ContactProvider.checkContactStateToRecord(ctx, number);
        Log.d(TAG, "onOutgoingCallStarted: rawNumber=" + number + ", formattedNumber=" + formated_number
                + ", toggleState=" + b + ", contactAllowsRecording=" + canRecordThisContact);
        if (b && canRecordThisContact) {
            startRecord(ctx, formated_number + "__" + ContactProvider.getCurrentTimeStamp() + "__" + "OUT__2");
            addtoDatabase(ctx, formated_number);
            if (getnotifysetting(ctx)) {
                ContactProvider.sendnotification(ctx);
            }
        } else {
            Log.d(TAG, "onOutgoingCallStarted: skipped startRecord because toggleState=" + b
                    + " and contactAllowsRecording=" + canRecordThisContact);
        }
    }

    protected void onIncomingCallAnswered(Context ctx, String number, Date start) {
        //incoming call answered
        if(number==null||number.equals("")||number.isEmpty()){
            formated_number = getString(R.string.unknown_contact_value);
        }else {

            formated_number = StringUtils.prepareContacts(ctx, number);
        }
//        SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(ctx);
//        boolean b=SP.getBoolean("STATE",true);


        SharedPreferences pref = ctx.getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
        boolean b = pref.getBoolean("STATE", true);
        boolean canRecordThisContact = ContactProvider.checkContactStateToRecord(ctx, number);
        Log.d(TAG, "onIncomingCallAnswered: rawNumber=" + number + ", formattedNumber=" + formated_number
                + ", toggleState=" + b + ", contactAllowsRecording=" + canRecordThisContact);
        if (b && canRecordThisContact) {
            startRecord(ctx, formated_number + "__" + ContactProvider.getCurrentTimeStamp() + "__" + "IN__2");
            addtoDatabase(ctx, formated_number);
            //
            if (getnotifysetting(ctx)) {
                ContactProvider.sendnotification(ctx);
            }
        } else {
            Log.d(TAG, "onIncomingCallAnswered: skipped startRecord because toggleState=" + b
                    + " and contactAllowsRecording=" + canRecordThisContact);
        }
    }

    protected void onIncomingCallEnded(Context ctx, String number, Date start, Date end) {
        //incoming call ended
//        SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(ctx);
//        boolean b=SP.getBoolean("STATE",true);
        SharedPreferences pref = ctx.getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
        boolean b = pref.getBoolean("STATE", true);
        boolean canRecordThisContact = ContactProvider.checkContactStateToRecord(ctx, number);
        Log.d(TAG, "onIncomingCallEnded: rawNumber=" + number + ", toggleState=" + b
                + ", contactAllowsRecording=" + canRecordThisContact + ", record=" + record);
        if (b && canRecordThisContact) {
            stopRecording();
        } else {
            Log.d(TAG, "onIncomingCallEnded: skipped stopRecording because toggleState=" + b
                    + " and contactAllowsRecording=" + canRecordThisContact);
        }
        NotificationManager notificationManager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancelAll();
    }

    protected void onOutgoingCallEnded(Context ctx, String number, Date start, Date end) {
        //outgoing call ended
//        SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(ctx);
//        boolean b=SP.getBoolean("STATE",true);
        SharedPreferences pref = ctx.getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
        boolean b = pref.getBoolean("STATE", true);
        boolean canRecordThisContact = ContactProvider.checkContactStateToRecord(ctx, number);
        Log.d(TAG, "onOutgoingCallEnded: rawNumber=" + number + ", toggleState=" + b
                + ", contactAllowsRecording=" + canRecordThisContact + ", record=" + record);
        if (b && canRecordThisContact) {
            stopRecording();
        } else {
            Log.d(TAG, "onOutgoingCallEnded: skipped stopRecording because toggleState=" + b
                    + " and contactAllowsRecording=" + canRecordThisContact);
        }
        NotificationManager notificationManager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancelAll();
    }

    protected void onMissedCall(Context ctx, String number, Date start) {
        //miss call
    }


    public void startRecord(Context context, String name) {
        SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(context);
        // default value is 0 for call recording so as to recording call by default
        int startRecording = Integer.parseInt(SP.getString(context.getString(R.string.shared_pref_saving_pref_key), "0"));
        if (startRecording == 1) {
            Log.d(TAG, "startRecord aborted because saving option disables recording, value=" + startRecording);
            record = false;
            return;
        }
        releaseRecorder();
        resetAudioRouting();
        File sampleDir;
        String dir = ContactProvider.getFolderPath(context);
        if (dir.isEmpty()) {
            sampleDir = new File(Environment.getExternalStorageDirectory().getAbsolutePath(), "/CallRecorder");
        } else {
            sampleDir = new File(dir);
        }
        if (!sampleDir.exists()) {
            sampleDir.mkdirs();
        }
        int source = Integer.parseInt(SP.getString("RECORDER", "1"));
        Log.d(TAG, " source value: " + source);

        // default value is 0 for call recording so as to recording high quality call by default
        int recordingQuality = Integer.parseInt(SP.getString(context.getString(R.string.shared_pref_recording_quality_pref_key), "0"));
        Log.d(TAG, " recording quality " + recordingQuality);
        String file_name = name;
        try {
            switch (recordingQuality) {
                case 0: {
                    Log.d(TAG, " recording quality code " + "high ");
                    audiofile = File.createTempFile(file_name, ".m4a", sampleDir);
                    break;
                }
                default:
                    Log.d(TAG, " recording quality code " + "default ");
                    audiofile = File.createTempFile(file_name, ".3gp", sampleDir);
                    break;
            }
            Log.d(TAG, audiofile.getName());
            //  audiofile = File.createTempFile(file_name, ".3gpp", sampleDir);
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (audiofile == null) {
            Log.d(TAG, "startRecord aborted because audiofile is null");
            record = false;
            return;
        }

        List<Integer> candidateSources = buildSourceCandidates(source);
        Log.d(TAG, "startRecord candidateSources=" + candidateSources + ", outputFile=" + audiofile.getAbsolutePath());
        for (int candidateSource : candidateSources) {
            if (tryStartRecorder(context, source, candidateSource, recordingQuality, audiofile)) {
                Log.d(TAG, "Recorder started with source: " + candidateSource);
                record = true;
                return;
            }
        }

        Log.d(TAG, "startRecord failed for all candidate sources");
        record = false;
    }

    public void stopRecording() {
        if (record) {
            try {
                if (mediaRecorder != null) {
                    mediaRecorder.stop();
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                releaseRecorder();
                record = false;
            }
        }
        if (audioManager != null) {
            resetAudioRouting();
        }
    }

    private void releaseRecorder() {
        if (mediaRecorder != null) {
            try {
                mediaRecorder.reset();
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                mediaRecorder.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            mediaRecorder = null;
        }
    }

    private boolean tryStartRecorder(Context context, int sourcePreference, int audioSource, int recordingQuality, File outputFile) {
        releaseRecorder();
        resetAudioRouting();
        mediaRecorder = new MediaRecorder();
        try {
            configureAudioRouting(context, sourcePreference, audioSource);
            if (sourcePreference == 1) {
                SystemClock.sleep(700);
            }
            mediaRecorder.setAudioSource(audioSource);
            if (recordingQuality == 0) {
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            } else {
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            }
            mediaRecorder.setOutputFile(outputFile.getAbsolutePath());
            mediaRecorder.prepare();
            mediaRecorder.start();
            if (!hasAudibleSignal(audioSource, outputFile)) {
                Log.w(TAG, "Recorder started but captured silence with source: " + audioSource);
                safelyStopCurrentAttempt();
                releaseRecorder();
                resetAudioRouting();
                if (outputFile.exists() && !outputFile.delete()) {
                    Log.w(TAG, "Failed to delete silent recording attempt: " + outputFile.getAbsolutePath());
                }
                return false;
            }
            return true;
        } catch (Exception e) {
            Log.w(TAG, "Failed to start recorder with source: " + audioSource, e);
            releaseRecorder();
            resetAudioRouting();
            return false;
        }
    }

    private boolean hasAudibleSignal(int audioSource, File outputFile) {
        if (mediaRecorder == null) {
            return false;
        }
        if (audioSource == MediaRecorder.AudioSource.VOICE_COMMUNICATION
                || audioSource == MediaRecorder.AudioSource.VOICE_CALL) {
            return true;
        }

        try {
            SystemClock.sleep(STARTUP_AMPLITUDE_CHECK_DELAY_MS);
            int amplitude = mediaRecorder.getMaxAmplitude();
            long fileSize = outputFile.exists() ? outputFile.length() : 0L;
            Log.d(TAG, "startup amplitude check: source=" + audioSource
                    + ", amplitude=" + amplitude
                    + ", fileSize=" + fileSize);
            return amplitude >= MIN_AUDIBLE_AMPLITUDE || fileSize > 2048L;
        } catch (Exception e) {
            Log.w(TAG, "Failed to inspect recorder amplitude for source: " + audioSource, e);
            return true;
        }
    }

    private void safelyStopCurrentAttempt() {
        if (mediaRecorder == null) {
            return;
        }
        try {
            mediaRecorder.stop();
        } catch (Exception e) {
            Log.w(TAG, "Failed to stop silent recording attempt cleanly", e);
        }
    }

    private List<Integer> buildSourceCandidates(int preferredSource) {
        Set<Integer> candidates = new LinkedHashSet<>();
        if (preferredSource == 1) {
            candidates.add(MediaRecorder.AudioSource.MIC);
            candidates.add(MediaRecorder.AudioSource.CAMCORDER);
            candidates.add(MediaRecorder.AudioSource.VOICE_RECOGNITION);
            candidates.add(MediaRecorder.AudioSource.VOICE_COMMUNICATION);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                candidates.add(MediaRecorder.AudioSource.VOICE_CALL);
            }
            return new ArrayList<>(candidates);
        }
        candidates.add(resolveAudioSource(preferredSource));
        candidates.add(MediaRecorder.AudioSource.VOICE_COMMUNICATION);
        candidates.add(MediaRecorder.AudioSource.VOICE_RECOGNITION);
        candidates.add(MediaRecorder.AudioSource.CAMCORDER);
        candidates.add(MediaRecorder.AudioSource.MIC);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            candidates.add(MediaRecorder.AudioSource.VOICE_CALL);
        }
        return new ArrayList<>(candidates);
    }

    private int resolveAudioSource(int sourcePreference) {
        switch (sourcePreference) {
            case 0:
                return MediaRecorder.AudioSource.MIC;
            case 1:
                return MediaRecorder.AudioSource.MIC;
            case 2:
                return MediaRecorder.AudioSource.VOICE_COMMUNICATION;
            case 3:
                return MediaRecorder.AudioSource.VOICE_RECOGNITION;
            case 4:
                return Build.MANUFACTURER != null && Build.MANUFACTURER.toLowerCase().contains("samsung")
                        ? MediaRecorder.AudioSource.VOICE_COMMUNICATION
                        : MediaRecorder.AudioSource.VOICE_CALL;
            case 5:
                return MediaRecorder.AudioSource.CAMCORDER;
            default:
                return MediaRecorder.AudioSource.VOICE_COMMUNICATION;
        }
    }

    private void configureAudioRouting(Context context, int sourcePreference, int audioSource) {
        audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        if (audioManager == null) {
            return;
        }

        if (sourcePreference == 1) {
            audioManager.setMode(AudioManager.MODE_NORMAL);
            audioManager.setSpeakerphoneOn(true);
            return;
        }

        if (audioSource == MediaRecorder.AudioSource.VOICE_COMMUNICATION) {
            audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
        } else if (audioSource == MediaRecorder.AudioSource.VOICE_CALL) {
            audioManager.setMode(AudioManager.MODE_IN_CALL);
        } else {
            audioManager.setMode(AudioManager.MODE_NORMAL);
        }
        audioManager.setSpeakerphoneOn(false);
    }

    private void resetAudioRouting() {
        if (audioManager == null) {
            return;
        }
        try {
            audioManager.setSpeakerphoneOn(false);
            audioManager.setMode(AudioManager.MODE_NORMAL);
        } catch (Exception e) {
            Log.w(TAG, "Failed to reset audio routing", e);
        }
    }

    private static int getPendingIntentMutableFlag() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0;
    }

    public void addtoDatabase(Context ctx, String number) {
        DatabaseHelper db = new DatabaseHelper(ctx);
        if (db.isContact(number).getNumber() != null) {

        } else {
            Contacts contacts = new Contacts();
            contacts.setFav(0);
            contacts.setState(0);
            contacts.setNumber(number);
            db.addContact(contacts);
        }
    }

    private boolean getnotifysetting(Context context) {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(context);
        return sharedPreferences.getBoolean("NOTIFY", true);
    }


    private void showForegroundNotification(String contentText) {
        String channel;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            channel = createChannel();
        } else {
            channel = "";
        }

        Intent showTaskIntent = new Intent(this, Splash_Activity.class);
        showTaskIntent.setAction(Intent.ACTION_MAIN);
        showTaskIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        showTaskIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent contentIntent = PendingIntent.getActivity(this, 0, showTaskIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | getPendingIntentMutableFlag());

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channel)
                .setContentIntent(contentIntent)
                .setContentTitle(getString(R.string.foreground_notification_title))
                .setTicker(getString(R.string.foreground_notification_title))
                .setContentText(contentText)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setWhen(System.currentTimeMillis())
                .setOngoing(true)
                .setPriority(Notification.PRIORITY_MAX);

        Bitmap largeIcon = BitmapFactory.decodeResource(getResources(), R.mipmap.ic_launcher);
        if (largeIcon != null) {
            builder.setLargeIcon(Bitmap.createScaledBitmap(largeIcon, 128, 128, false));
        }

        startForeground(NOTIFICATION_ID, builder.build());
    }


    @NonNull
    @TargetApi(26)
    private synchronized String createChannel() {
            NotificationManager mNotificationManager = (NotificationManager) this.getSystemService(Context.NOTIFICATION_SERVICE);

            String name = getString(R.string.foreground_notification_title);
            int importance = NotificationManager.IMPORTANCE_LOW;

            NotificationChannel mChannel = new NotificationChannel("snap map channel", name, importance);

            mChannel.enableLights(true);
            mChannel.setLightColor(Color.BLUE);
            if (mNotificationManager != null) {
                mNotificationManager.createNotificationChannel(mChannel);
            } else {
                stopSelf();
            }


        return "snap map channel";

    }

    @Override
    public void onCallStateChanged(boolean state,Context ctx) {
       // Toast.makeText(this, "State Changed "+state, Toast.LENGTH_SHORT).show();

        Log.e("state",String.valueOf(state));

        if(state){
            formated_number ="WhatsApp";
            SharedPreferences pref = ctx.getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
            boolean b = pref.getBoolean("STATE", true);
            if (b && ContactProvider.checkContactStateToRecord(ctx, formated_number)) {
                startRecord(ctx, formated_number + "__" + ContactProvider.getCurrentTimeStamp() + "__" + "OUT__2");
                addtoDatabase(ctx, formated_number);
                if (getnotifysetting(ctx)) {
                    ContactProvider.sendnotification(ctx);
                }
            }
            Toast.makeText(ctx, R.string.recording_started, Toast.LENGTH_SHORT).show();
        }else{
            SharedPreferences pref = ctx.getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
            boolean b = pref.getBoolean("STATE", true);
            if (b && ContactProvider.checkContactStateToRecord(ctx, formated_number)) {
                stopRecording();
            }
            NotificationManager notificationManager = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            notificationManager.cancelAll();
            Toast.makeText(ctx, R.string.recording_stopped, Toast.LENGTH_SHORT).show();
        }


    }

    private void handleManualRecordingStart() {
        if (record) {
            Toast.makeText(this, R.string.recording_started, Toast.LENGTH_SHORT).show();
            return;
        }

        String activeNumber = savedNumber;
        if (activeNumber == null || activeNumber.trim().isEmpty()) {
            activeNumber = formated_number;
        }
        if (activeNumber == null || activeNumber.trim().isEmpty() || "WhatsApp".equals(activeNumber)) {
            activeNumber = getString(R.string.unknown_contact_value);
        }
        formated_number = StringUtils.prepareContacts(this, activeNumber);
        SharedPreferences pref = getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
        boolean enabled = pref.getBoolean("STATE", true);
        if (enabled && ContactProvider.checkContactStateToRecord(this, formated_number)) {
            String callType = isIncoming ? "IN" : "OUT";
            startRecord(this, formated_number + "__" + ContactProvider.getCurrentTimeStamp() + "__" + callType + "__2");
            addtoDatabase(this, formated_number);
            if (record && getnotifysetting(this)) {
                ContactProvider.sendnotification(this);
            }
        }
        Toast.makeText(this, record ? R.string.recording_started : R.string.recording_issue_title, Toast.LENGTH_SHORT).show();
    }

    private void handleManualRecordingStop() {
        SharedPreferences pref = getSharedPreferences("TOGGLE", Context.MODE_PRIVATE);
        boolean enabled = pref.getBoolean("STATE", true);
        if (enabled && ContactProvider.checkContactStateToRecord(this, formated_number)) {
            stopRecording();
        }
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancelAll();
        }
        Toast.makeText(this, R.string.recording_stopped, Toast.LENGTH_SHORT).show();
    }
}
