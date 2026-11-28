package com.shaikhutech.callrecorder;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SeekBar;
import android.widget.TextView;

import com.google.android.gms.ads.AdView;

import java.io.IOException;

import static com.shaikhutech.callrecorder.contacts.ContactProvider.getFolderPath;

public class Main2Activity extends AppCompatActivity {
    public static final String TAG = "Main2Activity";

    FloatingActionButton buttonPlayPause;
    SeekBar seekBarProgress;
    MediaPlayer mediaPlayer;
    Handler seekHandler = new Handler();
    private int mediaFileLengthInMilliseconds;
    private boolean isDemoPlayback;
    private boolean isDemoPlaying;
    private int demoCurrentPositionInMilliseconds;
    TextView title;
    String path;
    public static boolean mIsDestroying = false;
    private AdView mAdView;
    private final Runnable demoSeekRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isDemoPlayback || !isDemoPlaying) {
                return;
            }
            demoCurrentPositionInMilliseconds += 250;
            if (demoCurrentPositionInMilliseconds >= mediaFileLengthInMilliseconds) {
                demoCurrentPositionInMilliseconds = mediaFileLengthInMilliseconds;
                isDemoPlaying = false;
                updateDemoSeekBar();
                buttonPlayPause.setImageResource(R.drawable.ic_play_circle_filled_black_24dp);
                return;
            }
            updateDemoSeekBar();
            seekHandler.postDelayed(this, 250);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.musicplayer);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        path = getIntent().getStringExtra("PATH");
        title = findViewById(R.id.name);
        title.setText(path);
        getInit();
    }

    public void getInit() {
        buttonPlayPause = (FloatingActionButton) findViewById(R.id.button1);
        seekBarProgress = (SeekBar) findViewById(R.id.seekBar2);
        seekBarProgress.setMax(99);
        isDemoPlayback = isDemoPlaybackPath(path);
        if (isDemoPlayback) {
            mediaFileLengthInMilliseconds = parseDemoDurationMs(path);
            demoCurrentPositionInMilliseconds = 0;
            isDemoPlaying = true;
            updateDemoSeekBar();
            seekHandler.postDelayed(demoSeekRunnable, 250);
        } else {
            mediaPlayer = new MediaPlayer();
            try {
                mediaPlayer.reset();
                mediaPlayer.setDataSource(getFolderPath(this) + "/" + path);
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                mediaPlayer.prepare();
                mediaPlayer.start();
                mediaFileLengthInMilliseconds = mediaPlayer.getDuration();
                seekUpdation();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (!isPlaybackRunning()) {
            buttonPlayPause.setImageResource(R.drawable.ic_play_circle_filled_black_24dp);
        } else {
            buttonPlayPause.setImageResource(R.drawable.ic_pause_circle_filled_black_24dp);
        }
        buttonPlayPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isDemoPlayback) {
                    if (!isDemoPlaying) {
                        if (demoCurrentPositionInMilliseconds >= mediaFileLengthInMilliseconds) {
                            demoCurrentPositionInMilliseconds = 0;
                            updateDemoSeekBar();
                        }
                        isDemoPlaying = true;
                        seekHandler.removeCallbacks(demoSeekRunnable);
                        seekHandler.postDelayed(demoSeekRunnable, 250);
                        buttonPlayPause.setImageResource(R.drawable.ic_pause_circle_filled_black_24dp);
                    } else {
                        isDemoPlaying = false;
                        seekHandler.removeCallbacks(demoSeekRunnable);
                        buttonPlayPause.setImageResource(R.drawable.ic_play_circle_filled_black_24dp);
                    }
                } else {
                    if (!mediaPlayer.isPlaying()) {
                        mediaPlayer.start();
                        buttonPlayPause.setImageResource(R.drawable.ic_pause_circle_filled_black_24dp);
                    } else {
                        mediaPlayer.pause();
                        buttonPlayPause.setImageResource(R.drawable.ic_play_circle_filled_black_24dp);
                    }
                    seekUpdation();
                }
            }
        });
        seekBarProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                if (isDemoPlayback) {
                    if (b) {
                        demoCurrentPositionInMilliseconds = (mediaFileLengthInMilliseconds * seekBarProgress.getProgress()) / 100;
                    }
                } else if (!mediaPlayer.isPlaying()) {
                    int playPositionInMillisecconds = (mediaFileLengthInMilliseconds / 100) * seekBarProgress.getProgress();
                    mediaPlayer.seekTo(playPositionInMillisecconds);
                }

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                if (isDemoPlayback) {
                    isDemoPlaying = false;
                    seekHandler.removeCallbacks(demoSeekRunnable);
                } else {
                    mediaPlayer.pause();
                }
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (isDemoPlayback) {
                    demoCurrentPositionInMilliseconds = (mediaFileLengthInMilliseconds * seekBarProgress.getProgress()) / 100;
                    if (demoCurrentPositionInMilliseconds < mediaFileLengthInMilliseconds) {
                        isDemoPlaying = true;
                        seekHandler.removeCallbacks(demoSeekRunnable);
                        seekHandler.postDelayed(demoSeekRunnable, 250);
                    }
                } else {
                    mediaPlayer.start();
                }
                if (!isPlaybackRunning()) {
                    buttonPlayPause.setImageResource(R.drawable.ic_play_circle_filled_black_24dp);
                } else {
                    buttonPlayPause.setImageResource(R.drawable.ic_pause_circle_filled_black_24dp);
                }
                if (!isDemoPlayback) {
                    seekUpdation();
                }
            }
        });
    }

    private void seekUpdation() {
        if (mediaPlayer == null || mediaFileLengthInMilliseconds <= 0) {
            buttonPlayPause.setImageResource(R.drawable.ic_play_circle_filled_black_24dp);
            return;
        }
        seekBarProgress.setProgress((int) (((float) mediaPlayer.getCurrentPosition() / mediaFileLengthInMilliseconds) * 100)); // This math construction give a percentage of "was playing"/"song length"
        if (mediaPlayer.isPlaying()) {
            Runnable notification = new Runnable() {
                public void run() {
                    seekUpdation();
                }
            };
            seekHandler.postDelayed(notification, 1000);
        } else {
            buttonPlayPause.setImageResource(R.drawable.ic_play_circle_filled_black_24dp);
        }
    }

    private void updateDemoSeekBar() {
        if (mediaFileLengthInMilliseconds <= 0) {
            seekBarProgress.setProgress(0);
            return;
        }
        seekBarProgress.setProgress((demoCurrentPositionInMilliseconds * 100) / mediaFileLengthInMilliseconds);
    }

    private boolean isPlaybackRunning() {
        return isDemoPlayback ? isDemoPlaying : mediaPlayer != null && mediaPlayer.isPlaying();
    }

    private boolean isDemoPlaybackPath(String recordKey) {
        return !TextUtils.isEmpty(recordKey)
                && (recordKey.startsWith("mock_seed__") || recordKey.startsWith("demo_incoming__"));
    }

    private int parseDemoDurationMs(String recordKey) {
        if (TextUtils.isEmpty(recordKey)) {
            return 151000;
        }
        String[] parts = recordKey.split("__");
        for (int i = 0; i < parts.length - 1; i++) {
            if ("MOCK".equals(parts[i])) {
                try {
                    return Integer.parseInt(parts[i + 1]) * 1000;
                } catch (NumberFormatException ignored) {
                    return 151000;
                }
            }
        }
        return 151000;
    }

    @Override
    protected void onStop() {
        super.onStop();
        seekHandler.removeCallbacksAndMessages(null);
        if (!isDemoPlayback && mediaPlayer != null) {
            mediaPlayer.stop();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        mIsDestroying = true;
        SharedPreferenceUtility.setBackgroundStatus(getApplicationContext(), true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Constant.sFROM_LISTEN_TO_MAIN) {
            if (SharedPreferenceUtility.getLockActivatedStatus(getApplicationContext())) {
                if ((SharedPreferenceUtility.getBackgroundStatus(getApplicationContext()))
                        && (!(Constant.sIS_FROM_ANOTHER_ACTIVITY))) {
                    Constant.sIS_FROM_BACKGROUND = true;

                    boolean Auth=getIntent().getBooleanExtra("AUTH",false);
                    AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
                    SharedPreferences SP1= PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                    boolean b1=SP1.getBoolean("LOCK",false);
                    if(b1&&!Auth){
                        if (ManageLockType.getLockType().equals("pin")){
                            Intent i = new Intent(getApplicationContext(),EnterNormalPIN.class);
                            i.putExtra("main","true");
                            finish();
                            startActivity(i);
                        }
                        if (ManageLockType.getLockType().equals("pattern")){
                            Intent i = new Intent(getApplicationContext(),EnterPatternLock.class);
                            i.putExtra("main","true");
                            finish();
                            startActivity(i);
                        }
                    }


                }
            }
        }
        Constant.sFROM_LISTEN_TO_MAIN = false;
        Constant.sIS_FROM_ANOTHER_ACTIVITY = false;
        mIsDestroying = false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        seekHandler.removeCallbacksAndMessages(null);
        if (!isDemoPlayback && mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        Constant.sIS_FROM_ANOTHER_ACTIVITY = true;
        // mIsDestroying=false;
        SharedPreferenceUtility.setBackgroundStatus(getApplicationContext(), false);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Constant.sIS_FROM_ANOTHER_ACTIVITY = true;
        SharedPreferenceUtility.setBackgroundStatus(getApplicationContext(), false);
    }
}
