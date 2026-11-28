package com.shaikhutech.callrecorder;

import android.Manifest;
import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.ClipData;
import android.content.ActivityNotFoundException;
import android.app.SearchManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.preference.PreferenceManager;
import android.provider.OpenableColumns;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.text.format.Formatter;
import android.text.style.ForegroundColorSpan;
import android.graphics.drawable.Drawable;
import android.view.animation.DecelerateInterpolator;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.tabs.TabLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.core.view.GravityCompat;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.ActionMode;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

import com.shaikhutech.callrecorder.service.CallDetectionService;
import com.shaikhutech.callrecorder.utils.AppUtils;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;
import com.shaikhutech.callrecorder.SqliteDatabase.ContactsDatabase;
import com.shaikhutech.callrecorder.Transformer.HeroCarouselPageTransformer;
import com.shaikhutech.callrecorder.Transformer.ZoomOutPageTransformer;
import com.shaikhutech.callrecorder.adapter.HeroCarouselAdapter;
import com.shaikhutech.callrecorder.adapter.ScreenSlidePagerAdapter;
import com.shaikhutech.callrecorder.contacts.ContactProvider;
import com.shaikhutech.callrecorder.fragments.Incomming;
import com.shaikhutech.callrecorder.fragments.Outgoing;
import com.shaikhutech.callrecorder.pojo_classes.Contacts;
import com.shaikhutech.callrecorder.widget.CurvedBottomBarBackgroundView;
import com.shaikhutech.callrecorder.widget.LearningCourseCardView;
import com.shaikhutech.callrecorder.widget.UploadTypeCardView;
import com.squareup.picasso.Picasso;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener{
    private static final int SYSTEM_ALERT_WINDOW_PERMISSION = 1;
    private static final int REQUEST_PICK_UPLOAD_FILE = 2002;
    private static final int SECTION_SAFETY = 0;
    private static final int SECTION_UPLOAD = 1;
    private static final int SECTION_RECORDS = 2;
    private static final int SECTION_LEARNING = 3;
    private static final int SECTION_PROFILE = 4;
    private BroadcastReceiver mRegistrationBroadcastReceiver;
    private  ViewPager viewPager;
    private ViewPager heroPager;
    private HeroCarouselAdapter heroCarouselAdapter;
    private CurvedBottomBarBackgroundView bottomNavigationView;
    private View bottomNavigationShell;
    private View navFab;
    private ImageView navFabIcon;
    private LinearLayout navSafety;
    private LinearLayout navUpload;
    private LinearLayout navRecords;
    private LinearLayout navLearning;
    private LinearLayout navProfile;
    private ImageView navSafetyIcon;
    private ImageView navUploadIcon;
    private ImageView navRecordsIcon;
    private ImageView navLearningIcon;
    private ImageView navProfileIcon;
    private TextView navSafetyLabel;
    private TextView navUploadLabel;
    private TextView navRecordsLabel;
    private TextView navLearningLabel;
    private TextView navProfileLabel;
    private TextView headerBadge;
    private TextView headerTitle;
    private TextView headerSubtitle;
    private View tabsShell;
    private View sectionSafety;
    private View sectionUpload;
    private View sectionLearning;
    private View sectionProfile;
    private View sectionElderHome;
    private View sectionElderHelp;
    private View sectionElderNews;
    private View elderNewsOverview;
    private View elderNewsArticle;
    private TextView elderNewsPlayerToggle;
    private TextView elderNewsCurrentTime;
    private TextView elderNewsTotalTime;
    private TextView elderNewsPageIndicator;
    private TextView elderNewsPreviousPage;
    private TextView elderNewsNextPage;
    private SeekBar elderNewsProgress;
    private ViewPager elderNewsPager;
    private boolean isElderNewsArticleVisible;
    private boolean isElderNewsPlaying;
    private int elderNewsPlaybackSeconds;
    private int elderNewsCurrentPage;
    private static final int[] ELDER_NEWS_PAGE_IMAGES = {
            R.drawable.elder_news_identity_fraud,
            R.drawable.elder_news_investment_rebate,
            R.drawable.elder_news_transaction_refund
    };
    private static final int[] ELDER_NEWS_PAGE_DURATIONS_SECONDS = {157, 144, 171};
    private static final String[] ELDER_NEWS_PAGE_DESCRIPTIONS = {
            "警惕冒充身份骗局防诈读报",
            "警惕投资理财骗局防诈读报",
            "警惕交易消费骗局防诈读报"
    };
    private View sectionContainer;
    private View mainSectionsHost;
    private View sectionChildMode;
    private View childPageHome;
    private View childPageLearn;
    private View childPageChallenge;
    private View childPageHelp;
    private View childPageProfile;
    private LinearLayout learningCategoryList;
    private LinearLayout learningCourseList;
    private TextView learningCourseCount;
    private View uploadDropzoneCard;
    private LinearLayout uploadTypeList;
    private View uploadSelectionPreviewCard;
    private TextView uploadSelectionPreviewName;
    private TextView uploadSelectionPreviewMeta;
    private TextView uploadSelectionPreviewToggle;
    private TextView uploadSelectionPreviewHint;
    private View uploadSelectionPreviewList;
    private TextView uploadSelectionItemOne;
    private TextView uploadSelectionItemTwo;
    private TextView uploadSelectionItemThree;
    private View heroDetailOverlay;
    private View heroDetailScrim;
    private View heroDetailCard;
    private TextView heroDetailBadge;
    private TextView heroDetailTitle;
    private TextView heroDetailSubtitle;
    private TextView heroDetailChipPrimary;
    private TextView heroDetailChipSecondary;
    private TextView heroDetailMetricLabel;
    private TextView heroDetailMetricValue;
    private TextView heroDetailClose;
    private View demoCallBanner;
    private TextView demoCallBannerState;
    private TextView demoCallBannerTitle;
    private TextView demoCallBannerAvatar;
    private View demoCallTrigger;
    private View demoCallAnswer;
    private View demoCallDecline;
    private boolean demoCallAnswered;
    private Dialog demoCallRiskResultDialog;
    private final Runnable showDemoCallRiskRunnable = new Runnable() {
        @Override
        public void run() {
            if (demoCallAnswered) {
                showDemoCallRiskResultDialog();
            }
        }
    };
    private AdView adView;
    private int currentSection = SECTION_SAFETY;
    private boolean isChildMode;
    private boolean isElderMode;
    private View currentHeroAnchor;
    private boolean isHeroDetailVisible;
    private int uploadRiskRotationIndex = 0;
    private Dialog uploadProcessingDialog;
    private Dialog uploadRiskResultDialog;
    private final Handler uiHandler = new Handler();
    private final Runnable elderNewsProgressRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isElderNewsPlaying) {
                return;
            }
            elderNewsPlaybackSeconds++;
            int durationSeconds = getCurrentElderNewsDurationSeconds();
            if (elderNewsPlaybackSeconds >= durationSeconds) {
                elderNewsPlaybackSeconds = durationSeconds;
                isElderNewsPlaying = false;
            }
            refreshElderNewsPlayer();
            if (isElderNewsPlaying) {
                uiHandler.postDelayed(this, 1000L);
            }
        }
    };
    private String pendingUploadFileName;
    private String pendingUploadType;
    private String pendingUploadFileMeta;
    private String pendingUploadSourceSummary;
    private int pendingUploadFileCount;
    private final ArrayList<String> pendingUploadDisplayNames = new ArrayList<>();
    private boolean isUploadSelectionExpanded;
    private long pendingUploadAnalysisDurationMs = 3600L;
    private String pendingUploadAnalysisDurationText = "3.60";
    private final Random uploadTimingRandom = new Random();
    private final ArrayList<LearningCourse> learningCourses = new ArrayList<>();
    private final Runnable hideDemoCallBannerRunnable = new Runnable() {
        @Override
        public void run() {
            hideDemoCallBanner();
        }
    };


    //timer task

    private Timer mTimer1;
    private TimerTask mTt1;
    private Handler mTimerHandler = new Handler();


    private Switch whatsToggle;

    SharedPreferences prefofsync;
    private Toolbar toolbar;
    private TabLayout tabLayout;
    private RelativeLayout bg;
    private View appBar;
    private ScreenSlidePagerAdapter adapter;
    private static final ArrayList<Contacts> demoIncomingMockRecords = new ArrayList<>();
    private static final ArrayList<Contacts> demoOutgoingMockRecords = new ArrayList<>();
    static refreshstener refreshlistenerobj;
    static querySearch queylistener;
    static querySearch2 queylistener2;
    ProgressDialog bar;
    static querySearch3 queylistener3;
    private SearchView mSearchView;
    public ActionMode mActionMode;
    private static String mTextToBeSearched = "";
    ArrayList<Contacts> phoneContacts=new ArrayList<>();
    ArrayList<String> recordinglist=new ArrayList<>();
    public static final int REQUEST_ID_MULTIPLE_PERMISSIONS = 2001;
    private static final int PERMISSIONS_REQUEST_READ_CONTACTS = 100;
    private static final int PERMISSIONS_REQUEST_PHONE = 101;
    private Switch toggleRecord;
    private Switch contactPermissionToggle;
    private Switch phonePermissionToggle;
    private boolean updatingPermissionToggles;

    Activity mActivity;
    private boolean startService = true;
    private boolean shouldLoad = true;

    private void askPermission() {

        try {

            ImageView gifImageView = new ImageView(getApplicationContext());

            AlertDialog.Builder share_dialog = new AlertDialog.Builder(MainActivity.this);
            share_dialog.setMessage(R.string.enable_overlay_permission);
            share_dialog.setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, SYSTEM_ALERT_WINDOW_PERMISSION);
                    dialogInterface.dismiss();
                }
            });
            share_dialog.setCancelable(false);
            share_dialog.setView(gifImageView);
            Picasso.with(getApplicationContext()).load("https://media.giphy.com/media/QW3wOhFfW45Cn4TEgv/giphy.gif").into(gifImageView);
            share_dialog.show();

            startTimer();

        }catch (Exception e){
            e.printStackTrace();
        }


    }

    public static MainActivity mMainActivityInstance;
    Incomming fr;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        toolbar=findViewById(R.id.action_bar);
        setSupportActionBar(toolbar);
        mActivity = this;
        mMainActivityInstance = this;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ){
            checkAndRequestPermissions();
        }






//        if(isMyServiceRunning(ButtonService.class)){
//            Toast.makeText(mActivity, "starting", Toast.LENGTH_SHORT).show();
            //startService(new Intent(MainActivity.this,ButtonService.class));
//        }else{
//            Toast.makeText(mActivity, "Already running", Toast.LENGTH_SHORT).show();
//        }




        prefofsync = getSharedPreferences("SYNC", MODE_PRIVATE);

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


        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        viewPager=findViewById(R.id.viewpager);
        viewPager.setPageTransformer(true,new ZoomOutPageTransformer());
        adapter=new ScreenSlidePagerAdapter(getSupportFragmentManager());
        viewPager.setAdapter(adapter);
        heroPager = findViewById(R.id.hero_pager);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationShell = findViewById(R.id.bottom_navigation_shell);
        navFab = findViewById(R.id.nav_fab);
        navFabIcon = findViewById(R.id.nav_fab_icon);
        navSafety = findViewById(R.id.nav_safety);
        navUpload = findViewById(R.id.nav_upload);
        navRecords = findViewById(R.id.nav_records);
        navLearning = findViewById(R.id.nav_learning);
        navProfile = findViewById(R.id.nav_profile);
        navSafetyIcon = findViewById(R.id.nav_safety_icon);
        navUploadIcon = findViewById(R.id.nav_upload_icon);
        navRecordsIcon = findViewById(R.id.nav_records_icon);
        navLearningIcon = findViewById(R.id.nav_learning_icon);
        navProfileIcon = findViewById(R.id.nav_profile_icon);
        navSafetyLabel = findViewById(R.id.nav_safety_label);
        navUploadLabel = findViewById(R.id.nav_upload_label);
        navRecordsLabel = findViewById(R.id.nav_records_label);
        navLearningLabel = findViewById(R.id.nav_learning_label);
        navProfileLabel = findViewById(R.id.nav_profile_label);
        headerBadge = findViewById(R.id.header_badge);
        headerTitle = findViewById(R.id.header_title);
        headerSubtitle = findViewById(R.id.header_subtitle);
        tabsShell = findViewById(R.id.tabs_shell);
        sectionSafety = findViewById(R.id.section_safety);
        sectionUpload = findViewById(R.id.section_upload);
        sectionLearning = findViewById(R.id.section_learning);
        sectionProfile = findViewById(R.id.section_profile);
        sectionElderHome = findViewById(R.id.section_elder_home);
        sectionElderHelp = findViewById(R.id.section_elder_help);
        sectionElderNews = findViewById(R.id.section_elder_news);
        sectionContainer = findViewById(R.id.section_container);
        mainSectionsHost = findViewById(R.id.main_sections_host);
        sectionChildMode = findViewById(R.id.section_child_mode);
        childPageHome = findViewById(R.id.child_page_home);
        childPageLearn = findViewById(R.id.child_page_learn);
        childPageChallenge = findViewById(R.id.child_page_challenge);
        childPageHelp = findViewById(R.id.child_page_help);
        childPageProfile = findViewById(R.id.child_page_profile);
        learningCategoryList = findViewById(R.id.learning_category_list);
        learningCourseList = findViewById(R.id.learning_course_list);
        learningCourseCount = findViewById(R.id.learning_course_count);
        uploadDropzoneCard = findViewById(R.id.upload_dropzone_card);
        uploadTypeList = findViewById(R.id.upload_type_list);
        uploadSelectionPreviewCard = findViewById(R.id.upload_selection_preview_card);
        uploadSelectionPreviewName = findViewById(R.id.upload_selection_preview_name);
        uploadSelectionPreviewMeta = findViewById(R.id.upload_selection_preview_meta);
        uploadSelectionPreviewToggle = findViewById(R.id.upload_selection_preview_toggle);
        uploadSelectionPreviewHint = findViewById(R.id.upload_selection_preview_hint);
        uploadSelectionPreviewList = findViewById(R.id.upload_selection_preview_list);
        uploadSelectionItemOne = findViewById(R.id.upload_selection_item_1);
        uploadSelectionItemTwo = findViewById(R.id.upload_selection_item_2);
        uploadSelectionItemThree = findViewById(R.id.upload_selection_item_3);
        heroDetailOverlay = findViewById(R.id.hero_detail_overlay);
        heroDetailScrim = findViewById(R.id.hero_detail_scrim);
        heroDetailCard = findViewById(R.id.hero_detail_card);
        heroDetailBadge = findViewById(R.id.hero_detail_badge);
        heroDetailTitle = findViewById(R.id.hero_detail_title);
        heroDetailSubtitle = findViewById(R.id.hero_detail_subtitle);
        heroDetailChipPrimary = findViewById(R.id.hero_detail_chip_primary);
        heroDetailChipSecondary = findViewById(R.id.hero_detail_chip_secondary);
        heroDetailMetricLabel = findViewById(R.id.hero_detail_metric_label);
        heroDetailMetricValue = findViewById(R.id.hero_detail_metric_value);
        heroDetailClose = findViewById(R.id.hero_detail_close);
        demoCallBanner = findViewById(R.id.demo_call_banner);
        demoCallBannerState = findViewById(R.id.demo_call_banner_state);
        demoCallBannerTitle = findViewById(R.id.demo_call_banner_title);
        demoCallBannerAvatar = findViewById(R.id.demo_call_banner_avatar);
        demoCallTrigger = findViewById(R.id.demo_call_trigger);
        demoCallAnswer = findViewById(R.id.demo_call_answer);
        demoCallDecline = findViewById(R.id.demo_call_decline);
        adView = findViewById(R.id.admob_adview);

        tabLayout=findViewById(R.id.tabs);
        bg=findViewById(R.id.bg);
        appBar = findViewById(R.id.appbar);
        tabLayout.setupWithViewPager(viewPager);
        setupHeroCarousel();
        setupHeroDetailOverlay();
        setupUploadSimulation();
        setupLearningCenter();
        setupProfileSection();
        setupChildHomePage();
        setupChildLearnPage();
        setupChildChallengePage();
        setupChildHelpPage();
        setupElderModePages();
        setupUploadSelectionPreview();
        seedDemoCallHistory();
        setupDemoCallTrigger();
        refreshUploadSelectionPreview();
        setupBottomNavigation();
        View youthStartAnalysis = findViewById(R.id.youth_start_analysis);
        if (youthStartAnalysis != null) {
            youthStartAnalysis.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_UPLOAD, true);
                }
            });
        }
        View youthLearningMore = findViewById(R.id.youth_learning_more);
        if (youthLearningMore != null) {
            youthLearningMore.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_LEARNING, true);
                }
            });
        }
        View youthRecentMore = findViewById(R.id.youth_recent_more);
        if (youthRecentMore != null) {
            youthRecentMore.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_RECORDS, true);
                }
            });
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.setDrawerListener(toggle);
        toggle.syncState();
        tintToolbarIcons();
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
                @Override
                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

                }

                @Override
                public void onPageSelected(int position) {
                    if (currentSection == SECTION_RECORDS) {
                        changeColorOfStatusAndActionBar(position);
                    }
                }

                @Override
                public void onPageScrollStateChanged(int state) {

                }
            });
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab != null && currentSection == SECTION_RECORDS) {
                    changeColorOfStatusAndActionBar(tab.getPosition());
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                if (tab != null && currentSection == SECTION_RECORDS) {
                    changeColorOfStatusAndActionBar(tab.getPosition());
                }
            }
        });
        final SharedPreferences pref = getSharedPreferences("TOGGLE", MODE_PRIVATE);
        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        View myLayout = navigationView.getHeaderView(0);
        applyNavigationDrawerInsets(navigationView);
        toggleRecord = myLayout.findViewById(R.id.switch1);

        whatsToggle = myLayout.findViewById(R.id.switch2);
        contactPermissionToggle = myLayout.findViewById(R.id.switch_contact_permission);
        phonePermissionToggle = myLayout.findViewById(R.id.switch_phone_permission);

        boolean whats = pref.getBoolean("whats",true);

        if(whats){
            whatsToggle.setChecked(true);
            whatsToggle.setText(R.string.whatsapp_recording_on);

            if(!isMyServiceRunning(ButtonService.class)){
                startService = true;
            }else{
                startService = false;
            }

        }else{
            whatsToggle.setChecked(false);
            whatsToggle.setText(R.string.whatsapp_recording_off);
            if(isMyServiceRunning(ButtonService.class)){
                stopService(new Intent(MainActivity.this,ButtonService.class));
            }
        }


        boolean sie = pref.getBoolean("STATE", true);
        if (sie) {
            toggleRecord.setChecked(true);
            toggleRecord.setText(R.string.call_recording_on);
        } else {
            toggleRecord.setChecked(false);
            toggleRecord.setText(R.string.call_recording_off);
        }

        whatsToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
//                Toast.makeText(MainActivity.this, "status"+b, Toast.LENGTH_SHORT).show();
                SharedPreferences.Editor editor = pref.edit();

                SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                SharedPreferences.Editor ed = SP.edit();

                if (b) {
                    editor.putBoolean("whats", b);
                    editor.apply();
                    whatsToggle.setText(R.string.whatsapp_recording_on);
                    whatsToggle.setChecked(true);
                    startService = true;
                    startServices();
                } else {
                    editor.putBoolean("whats", b);
                    editor.apply();
                    startService = false;
                    stopService(new Intent(MainActivity.this,ButtonService.class));
                    whatsToggle.setText(R.string.whatsapp_recording_off);
                    whatsToggle.setChecked(false);
                }
            }
        });


        toggleRecord.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
//                Toast.makeText(MainActivity.this, "status"+b, Toast.LENGTH_SHORT).show();
                SharedPreferences.Editor editor = pref.edit();

                SharedPreferences SP = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
                SharedPreferences.Editor ed = SP.edit();

                if (b) {
                    editor.putBoolean("STATE", b);
                    editor.apply();
                    toggleRecord.setText(R.string.call_recording_on);
                    ed.putString(getString(R.string.shared_pref_saving_pref_key), "0");
                    ed.apply();
                } else {
                    editor.putBoolean("STATE", b);
                    editor.apply();
                    toggleRecord.setText(R.string.call_recording_off);
                    ed.putString(getString(R.string.shared_pref_saving_pref_key), "1");
                    ed.apply();
                }
            }
        });

        updatePermissionToggles();

        contactPermissionToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
                if (updatingPermissionToggles) {
                    return;
                }
                if (checked) {
                    requestContactPermissionFromDrawer();
                } else {
                    Toast.makeText(MainActivity.this, R.string.permission_switch_revoke_hint, Toast.LENGTH_SHORT).show();
                    openAppPermissionSettings();
                    updatePermissionToggles();
                }
            }
        });

        phonePermissionToggle.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean checked) {
                if (updatingPermissionToggles) {
                    return;
                }
                if (checked) {
                    requestPhonePermissionFromDrawer();
                } else {
                    Toast.makeText(MainActivity.this, R.string.permission_switch_revoke_hint, Toast.LENGTH_SHORT).show();
                    openAppPermissionSettings();
                    updatePermissionToggles();
                }
            }
        });

        navigationView.setNavigationItemSelectedListener(this);
        tintNavigationSectionHeaders(navigationView);
        showlistfile();
        CallDetectionService.startServiceCompat(this);
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.JELLY_BEAN) {

            tabLayout.getTabAt(0).setIcon(getResources().getDrawable(R.drawable.ic_002_incoming_phone_call_symbol));
            tabLayout.getTabAt(1).setIcon(getResources().getDrawable(R.drawable.ic_001_outgoing_call));

        } else {

            tabLayout.getTabAt(0).setIcon(getResources().getDrawable(R.drawable.ic_recvied));
            tabLayout.getTabAt(1).setIcon(getResources().getDrawable(R.drawable.ic_outgoing));
        }

        String selectedMode = getSharedPreferences("APP_MODE", MODE_PRIVATE)
                .getString("selected_mode", "youth");
        applyAppMode(selectedMode, false);

        admobbanner();


    }

    private boolean isUnlimitedRecordings() {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(MainActivity.this);
        return sharedPreferences.getBoolean("UNLIMITED", true);
    }


    private boolean storeToDatabase(ArrayList<Contacts> phoneContacts) {
        ContactsDatabase datbaseObj = new ContactsDatabase(this);
        for (Contacts con : phoneContacts) {
            //photo uri got here
            if (datbaseObj.isContact(con.getNumber()).getNumber() != null) {
                datbaseObj.updateContact(con);
            } else {
                datbaseObj.addContact(con);
            }
        }
        return true;
    }

    public void setRecorderState(boolean pStatus) {
        if (toggleRecord != null) {
            toggleRecord.setChecked(pStatus);
        }
    }

    private void updatePermissionToggles() {
        if (contactPermissionToggle == null || phonePermissionToggle == null) {
            return;
        }
        updatingPermissionToggles = true;
        boolean contactGranted = hasContactPermission();
        boolean phoneGranted = hasPhonePermission();
        contactPermissionToggle.setChecked(contactGranted);
        contactPermissionToggle.setText(contactGranted
                ? R.string.contact_permission_on
                : R.string.contact_permission_off);
        phonePermissionToggle.setChecked(phoneGranted);
        phonePermissionToggle.setText(phoneGranted
                ? R.string.phone_permission_on
                : R.string.phone_permission_off);
        updatingPermissionToggles = false;
    }

    private boolean hasContactPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M
                || ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean hasPhonePermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true;
        }
        boolean readPhoneStateGranted = ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED;
        boolean answerPhoneGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.O
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ANSWER_PHONE_CALLS)
                == PackageManager.PERMISSION_GRANTED;
        return readPhoneStateGranted && answerPhoneGranted;
    }

    private void requestContactPermissionFromDrawer() {
        if (hasContactPermission()) {
            updatePermissionToggles();
            return;
        }
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.READ_CONTACTS},
                PERMISSIONS_REQUEST_READ_CONTACTS);
    }

    private void requestPhonePermissionFromDrawer() {
        if (hasPhonePermission()) {
            updatePermissionToggles();
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE, Manifest.permission.ANSWER_PHONE_CALLS},
                    PERMISSIONS_REQUEST_PHONE);
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_PHONE_STATE},
                    PERMISSIONS_REQUEST_PHONE);
        }
    }

    private void openAppPermissionSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }



    private boolean isMyServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }


    private void showlistfile() {
        Bundle bundles=new Bundle();
        String path=ContactProvider.getFolderPath(this);
        File file=new File(path);
        if(!file.exists()){

            file.mkdirs();
        }
        File listfiles[]=file.listFiles();
        if(listfiles!=null){
            for(File list:listfiles){
                recordinglist.add(list.getName());
            }
        }
        bundles.putStringArrayList("RECORDING",recordinglist);

        fr=new Incomming();
        fr.setArguments(bundles);
        Outgoing outgoing=new Outgoing();
        outgoing.setArguments(bundles);

        adapter.addFrag(fr,getString(R.string.incoming));
        adapter.addFrag(outgoing,getString(R.string.outgoing));
        adapter.notifyDataSetChanged();
    }

    private void setupHeroCarousel() {
        if (heroPager == null) {
            return;
        }

        HeroCarouselAdapter.HeroItem[] items = new HeroCarouselAdapter.HeroItem[] {
                new HeroCarouselAdapter.HeroItem(
                        R.string.hero_badge_incoming,
                        R.string.hero_title_incoming,
                        R.string.hero_subtitle_incoming,
                        R.string.hero_incoming_chip_1,
                        R.string.hero_incoming_chip_2,
                        R.string.hero_metric_label_incoming,
                        R.string.hero_metric_value_incoming
                ),
                new HeroCarouselAdapter.HeroItem(
                        R.string.hero_badge_outgoing,
                        R.string.hero_title_outgoing,
                        R.string.hero_subtitle_outgoing,
                        R.string.hero_outgoing_chip_1,
                        R.string.hero_outgoing_chip_2,
                        R.string.hero_metric_label_outgoing,
                        R.string.hero_metric_value_outgoing
                ),
                new HeroCarouselAdapter.HeroItem(
                        R.string.hero_badge_favourite,
                        R.string.hero_title_favourite,
                        R.string.hero_subtitle_favourite,
                        R.string.hero_favourite_chip_1,
                        R.string.hero_favourite_chip_2,
                        R.string.hero_metric_label_favourite,
                        R.string.hero_metric_value_favourite
                )
        };

        heroCarouselAdapter = new HeroCarouselAdapter(this, items);
        heroCarouselAdapter.setOnHeroClickListener(new HeroCarouselAdapter.OnHeroClickListener() {
            @Override
            public void onHeroClick(View sourceView, HeroCarouselAdapter.HeroItem item) {
                showHeroDetail(sourceView, item);
            }
        });
        heroPager.setAdapter(heroCarouselAdapter);
        heroPager.setPageMargin(10);
        heroPager.setOffscreenPageLimit(items.length);
        heroPager.setPageTransformer(false, new HeroCarouselPageTransformer());
        heroPager.setCurrentItem(heroCarouselAdapter.getStartPosition(), false);
    }

    private void setupHeroDetailOverlay() {
        if (heroDetailOverlay == null) {
            return;
        }
        heroDetailOverlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideHeroDetail();
            }
        });
        if (heroDetailCard != null) {
            heroDetailCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // Keep taps on the card from dismissing the overlay.
                }
            });
        }
        if (heroDetailClose != null) {
            heroDetailClose.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    hideHeroDetail();
                }
            });
        }
    }

    private void setupUploadSimulation() {
        if (uploadTypeList == null) {
            return;
        }
        uploadTypeList.removeAllViews();
        addUploadTypeCard("call_record", R.drawable.ic_upload_type_microphone,
                R.string.upload_type_call_title, R.string.upload_type_call_description);
        addUploadTypeCard("chat_screenshot", R.drawable.ic_upload_type_chat,
                R.string.upload_type_chat_title, R.string.upload_type_chat_description);
        addUploadTypeCard("sms", R.drawable.ic_upload_type_sms,
                R.string.upload_type_sms_title, R.string.upload_type_sms_description);
        addUploadTypeCard("document_contract", R.drawable.ic_upload_type_document,
                R.string.upload_type_document_title, R.string.upload_type_document_description);
        addUploadTypeCard("video_content", R.drawable.ic_upload_type_video,
                R.string.upload_type_video_title, R.string.upload_type_video_description);
        addUploadTypeCard("comprehensive_analysis", R.drawable.ic_upload_type_network,
                R.string.upload_type_comprehensive_title, R.string.upload_type_comprehensive_description);
    }

    private void addUploadTypeCard(final String type, int iconRes, int titleRes, int descriptionRes) {
        final UploadTypeCardView cardView = new UploadTypeCardView(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        if (uploadTypeList.getChildCount() > 0) {
            layoutParams.topMargin = dpToPx(14);
        }
        cardView.setLayoutParams(layoutParams);
        cardView.bind(type, iconRes, titleRes, descriptionRes, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pendingUploadType = type;
                Log.d("UploadType", "Selected upload type: " + pendingUploadType);
                openUploadFilePicker();
            }
        });
        cardView.setElderTheme(isElderMode);
        uploadTypeList.addView(cardView);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void setupLearningCenter() {
        if (learningCategoryList == null || learningCourseList == null) {
            return;
        }
        learningCourses.clear();
        seedLearningCourses();

        final String[][] categories = {
                {"all", getString(R.string.learning_category_all)},
                {"identity", getString(R.string.learning_category_identity)},
                {"cashback", getString(R.string.learning_category_cashback)},
                {"tech", getString(R.string.learning_category_tech)},
                {"social", getString(R.string.learning_category_social)},
                {"loan", getString(R.string.learning_category_loan)},
                {"investment", getString(R.string.learning_category_investment)},
                {"trade", getString(R.string.learning_category_trade)}
        };
        learningCategoryList.removeAllViews();
        for (int i = 0; i < categories.length; i++) {
            final String key = categories[i][0];
            final TextView chip = createLearningCategoryChip(categories[i][1], i == 0);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectLearningCategory(key, chip);
                }
            });
            learningCategoryList.addView(chip);
        }
        renderLearningCourses("all");
    }

    private TextView createLearningCategoryChip(String label, boolean selected) {
        TextView chip = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, dpToPx(38));
        params.rightMargin = dpToPx(9);
        chip.setLayoutParams(params);
        chip.setGravity(android.view.Gravity.CENTER);
        chip.setPadding(dpToPx(15), 0, dpToPx(15), 0);
        chip.setText(label);
        chip.setTextSize(12);
        chip.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        styleLearningCategoryChip(chip, selected);
        return chip;
    }

    private void selectLearningCategory(String category, TextView selectedChip) {
        for (int i = 0; i < learningCategoryList.getChildCount(); i++) {
            View child = learningCategoryList.getChildAt(i);
            if (child instanceof TextView) {
                styleLearningCategoryChip((TextView) child, child == selectedChip);
            }
        }
        renderLearningCourses(category);
    }

    private void styleLearningCategoryChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_learning_chip_active : R.drawable.bg_learning_chip);
        chip.setTextColor(ContextCompat.getColor(this,
                selected ? android.R.color.white : R.color.text_secondary));
    }

    private void renderLearningCourses(String category) {
        learningCourseList.removeAllViews();
        int count = 0;
        for (LearningCourse course : learningCourses) {
            if (!"all".equals(category) && !category.equals(course.categoryKey)) {
                continue;
            }
            LearningCourseCardView cardView = new LearningCourseCardView(this);
            cardView.bind(course.coverRes, course.categoryLabel, course.title, course.description, course.meta);
            learningCourseList.addView(cardView);
            count++;
        }
        if (learningCourseCount != null) {
            learningCourseCount.setText(count + " 门课程");
        }
    }

    private void seedLearningCourses() {
        addLearningCourse("identity", "冒充身份", R.drawable.learning_identity_01, "公检法安全账户转账", "识破冒充公检法制造紧张情绪并要求转账的高压话术。");
        addLearningCourse("identity", "冒充身份", R.drawable.learning_identity_02, "领导微信要求垫资", "核验临时加好友、冒充领导要求垫资转账的常见骗局。");
        addLearningCourse("identity", "冒充身份", R.drawable.learning_identity_03, "老友借钱猜猜我是谁", "识别冒充熟人借钱时常用的情绪拉近和身份试探套路。");
        addLearningCourse("identity", "冒充身份", R.drawable.learning_identity_04, "老师发奖学金先验证", "防范冒充老师或校方套取验证码与银行卡信息。");
        addLearningCourse("identity", "冒充身份", R.drawable.learning_identity_05, "医托忽悠养老项目", "警惕假专家、假养老项目诱导交费或处置资产。");

        addLearningCourse("cashback", "刷单返利", R.drawable.learning_cashback_01, "淘宝刷单日入五百", "揭露以轻松日入数百为诱饵的兼职垫资骗局。");
        addLearningCourse("cashback", "刷单返利", R.drawable.learning_cashback_02, "短视频点赞垫付佣金", "识别点赞返佣背后的垫付任务和小额返利诱导。");
        addLearningCourse("cashback", "刷单返利", R.drawable.learning_cashback_03, "刷单任务升级连环套", "看清刷单任务从小额单升级到连环单的资金陷阱。");
        addLearningCourse("cashback", "刷单返利", R.drawable.learning_cashback_04, "账户冻结交解冻费", "拆解以账户冻结为由继续索要解冻费的二次诈骗。");
        addLearningCourse("cashback", "刷单返利", R.drawable.learning_cashback_05, "居家兼职刷单骗局", "识别面向宝妈和学生群体的居家兼职虚假广告。");

        addLearningCourse("tech", "科技诈骗", R.drawable.learning_tech_01, "邮件附件暗藏病毒", "了解伪造公文和通知附件传播木马病毒的手法。");
        addLearningCourse("tech", "科技诈骗", R.drawable.learning_tech_02, "仿冒官网钓鱼", "学会核实域名真伪，避免账号密码被仿冒网站窃取。");
        addLearningCourse("tech", "科技诈骗", R.drawable.learning_tech_03, "改号冒充官方客服", "了解电话改号如何伪装成银行或运营商官方号码。");
        addLearningCourse("tech", "科技诈骗", R.drawable.learning_tech_04, "恶意 App 窃取隐私", "识别伪装成正版应用并窃取通讯录和验证码的软件。");
        addLearningCourse("tech", "科技诈骗", R.drawable.learning_tech_05, "手机卡复制监听骗局", "防范利用 SIM 卡复制和验证码截取实施账号劫持。");

        addLearningCourse("social", "情感社交", R.drawable.learning_social_01, "网恋带你投资博彩", "识别利用感情铺垫后诱导博彩或虚假投资的套路。");
        addLearningCourse("social", "情感社交", R.drawable.learning_social_02, "陌生好友长期养号", "看清陌生好友长期建立信任后突然谈钱的风险。");
        addLearningCourse("social", "情感社交", R.drawable.learning_social_03, "游戏好友交易账号", "防范游戏社交中以皮肤、账号和礼物为诱饵的骗局。");
        addLearningCourse("social", "情感社交", R.drawable.learning_social_04, "打错电话加好友谈钱", "识别从打错电话开始建立关系的情感诈骗流程。");
        addLearningCourse("social", "情感社交", R.drawable.learning_social_05, "婚恋平台未见面谈彩礼", "警惕未见面便以彩礼、路费等名义索要钱财。");

        addLearningCourse("loan", "贷款征信", R.drawable.learning_loan_01, "无抵押贷款先交手续费", "警惕放款前要求缴纳手续费和保证金的虚假贷款。");
        addLearningCourse("loan", "贷款征信", R.drawable.learning_loan_02, "账户冻结解冻费骗局", "识别以账户异常被冻结为由索要解冻费的骗局。");
        addLearningCourse("loan", "贷款征信", R.drawable.learning_loan_03, "征信修复内部渠道", "了解所谓内部渠道修复征信背后的收费陷阱。");
        addLearningCourse("loan", "贷款征信", R.drawable.learning_loan_04, "注销校园贷客服来电", "识破假客服以注销校园贷影响征信为由实施诈骗。");
        addLearningCourse("loan", "贷款征信", R.drawable.learning_loan_05, "预付利息低息贷款", "拆解先预缴利息才能放款的所谓低息贷款。");

        addLearningCourse("investment", "投资理财", R.drawable.learning_investment_01, "博彩漏洞稳赚骗局", "揭露以掌握系统漏洞为幌子诱导下注充值的骗局。");
        addLearningCourse("investment", "投资理财", R.drawable.learning_investment_02, "荐股老师带单投资", "识别群聊老师、助理和托儿共同营造盈利假象。");
        addLearningCourse("investment", "投资理财", R.drawable.learning_investment_03, "虚拟币高收益项目", "警惕承诺保本高收益的虚拟币和空气币项目。");
        addLearningCourse("investment", "投资理财", R.drawable.learning_investment_04, "收藏品升值回购", "拆解收藏品回购前先收评估费、服务费的套路。");
        addLearningCourse("investment", "投资理财", R.drawable.learning_investment_05, "内部消息原始股", "防范以内部消息和上市前原始股为诱饵的投资诈骗。");

        addLearningCourse("trade", "交易消费", R.drawable.learning_trade_01, "二手平台脱离交易", "警惕卖家诱导脱离平台付款导致钱货两空。");
        addLearningCourse("trade", "交易消费", R.drawable.learning_trade_02, "虚假退款客服来电", "识别冒充平台客服以退款理赔为由索取验证码。");
        addLearningCourse("trade", "交易消费", R.drawable.learning_trade_03, "低价机票补差价", "警惕低价机票和改签退款中的补差价骗局。");
        addLearningCourse("trade", "交易消费", R.drawable.learning_trade_04, "一房二租收全年租金", "了解一房二租和一次性收取全年租金的风险。");
        addLearningCourse("trade", "交易消费", R.drawable.learning_trade_05, "积分兑换钓鱼链接", "识别冒充官方积分兑换通知发送的盗刷链接。");
    }

    private void addLearningCourse(String categoryKey, String categoryLabel, int coverRes,
                                   String title, String description) {
        String[] durations = {"约 5 分钟", "约 7 分钟", "约 8 分钟", "约 6 分钟", "约 10 分钟",
                "约 9 分钟", "约 12 分钟"};
        String[] formats = {"入门必学", "话术拆解", "情景案例", "风险识别", "防骗清单",
                "案例复盘", "实用指南", "重点提醒", "进阶识别"};
        int courseIndex = learningCourses.size();
        String meta = durations[courseIndex % durations.length]
                + " · "
                + formats[(courseIndex * 2 + courseIndex / 5) % formats.length];
        learningCourses.add(new LearningCourse(categoryKey, categoryLabel, coverRes, title,
                description, meta));
    }

    private static final class LearningCourse {
        final String categoryKey;
        final String categoryLabel;
        final int coverRes;
        final String title;
        final String description;
        final String meta;

        LearningCourse(String categoryKey, String categoryLabel, int coverRes,
                       String title, String description, String meta) {
            this.categoryKey = categoryKey;
            this.categoryLabel = categoryLabel;
            this.coverRes = coverRes;
            this.title = title;
            this.description = description;
            this.meta = meta;
        }
    }

    private void setupUploadSelectionPreview() {
        if (uploadSelectionPreviewToggle == null) {
            return;
        }
        uploadSelectionPreviewToggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isUploadSelectionExpanded = !isUploadSelectionExpanded;
                refreshUploadSelectionPreview();
            }
        });
    }

    private void openUploadFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        String[] mimeTypes = resolveUploadMimeTypes(pendingUploadType);
        boolean showAllFilesForCallRecording = "call_record".equals(pendingUploadType);
        intent.setType(showAllFilesForCallRecording ? "*/*" : (mimeTypes.length == 1 ? mimeTypes[0] : "*/*"));
        if (!showAllFilesForCallRecording && mimeTypes.length > 1) {
            intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        }
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try {
            startActivityForResult(Intent.createChooser(intent, getString(R.string.upload_picker_title)), REQUEST_PICK_UPLOAD_FILE);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.upload_picker_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private String[] resolveUploadMimeTypes(String type) {
        if ("call_record".equals(type)) {
            // Some document providers report .m4a/.3gp recordings with an incorrect or empty MIME type.
            // The picker intentionally shows all files here; selected files are classified by extension later.
            return new String[]{"*/*"};
        }
        if ("chat_screenshot".equals(type)) {
            return new String[]{"image/*"};
        }
        if ("sms".equals(type)) {
            return new String[]{"text/plain"};
        }
        if ("document_contract".equals(type)) {
            return new String[]{
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "text/plain"
            };
        }
        if ("video_content".equals(type)) {
            return new String[]{"video/*"};
        }
        return new String[]{"audio/*", "video/*", "image/*", "application/pdf", "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "text/plain"};
    }

    private void startFakeUploadFlow() {
        dismissUploadDialogs();
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_upload_processing, null);
        final TextView processingSubtitle = dialogView.findViewById(R.id.upload_processing_subtitle);
        final TextView processingElapsed = dialogView.findViewById(R.id.upload_processing_elapsed);
        TextView processingFileName = dialogView.findViewById(R.id.upload_processing_file_name);
        TextView processingFileMeta = dialogView.findViewById(R.id.upload_processing_file_meta);
        long stepTwoDelay = Math.max(900L, Math.round(pendingUploadAnalysisDurationMs * 0.35d));
        long stepThreeDelay = Math.max(stepTwoDelay + 700L, Math.round(pendingUploadAnalysisDurationMs * 0.72d));
        long finishDelay = Math.max(stepThreeDelay + 700L, pendingUploadAnalysisDurationMs);
        final long analysisStartTime = System.currentTimeMillis();

        if (processingFileName != null) {
            processingFileName.setText(getDisplayUploadFileName());
        }
        if (processingFileMeta != null) {
            processingFileMeta.setText(getDisplayUploadFileMeta());
        }
        if (processingElapsed != null) {
            processingElapsed.setText(getString(R.string.upload_processing_elapsed, formatSeconds(0d)));
        }

        uploadProcessingDialog = new Dialog(this, R.style.MaterialDialogSheet);
        uploadProcessingDialog.setCancelable(false);
        uploadProcessingDialog.setContentView(dialogView);
        uploadProcessingDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                uploadProcessingDialog = null;
            }
        });
        if (uploadProcessingDialog.getWindow() != null) {
            uploadProcessingDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            uploadProcessingDialog.getWindow().setGravity(android.view.Gravity.CENTER);
        }
        uploadProcessingDialog.show();

        if (processingElapsed != null) {
            final Runnable elapsedUpdater = new Runnable() {
                @Override
                public void run() {
                    if (uploadProcessingDialog != null && uploadProcessingDialog.isShowing()) {
                        double elapsedSeconds = Math.min((System.currentTimeMillis() - analysisStartTime) / 1000d,
                                pendingUploadAnalysisDurationMs / 1000d);
                        processingElapsed.setText(getString(R.string.upload_processing_elapsed, formatSeconds(elapsedSeconds)));
                        uiHandler.postDelayed(this, 100L);
                    }
                }
            };
            uiHandler.post(elapsedUpdater);
        }

        uiHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (processingSubtitle != null && uploadProcessingDialog != null && uploadProcessingDialog.isShowing()) {
                    processingSubtitle.setText(R.string.upload_processing_step_two);
                }
            }
        }, stepTwoDelay);

        uiHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (processingSubtitle != null && uploadProcessingDialog != null && uploadProcessingDialog.isShowing()) {
                    processingSubtitle.setText(R.string.upload_processing_step_three);
                }
            }
        }, stepThreeDelay);

        uiHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (uploadProcessingDialog != null && uploadProcessingDialog.isShowing()) {
                    if (processingElapsed != null) {
                        processingElapsed.setText(getString(R.string.upload_processing_elapsed, pendingUploadAnalysisDurationText));
                    }
                    uploadProcessingDialog.dismiss();
                }
                showUploadRiskResultDialog();
            }
        }, finishDelay);
    }

    private void showUploadRiskResultDialog() {
        final int riskIndex = uploadRiskRotationIndex % 3;
        uploadRiskRotationIndex++;

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_upload_risk_result, null);
        TextView iconView = dialogView.findViewById(R.id.risk_result_icon);
        TextView badgeView = dialogView.findViewById(R.id.risk_result_badge);
        TextView titleView = dialogView.findViewById(R.id.risk_result_title);
        TextView messageView = dialogView.findViewById(R.id.risk_result_message);
        TextView sourceView = dialogView.findViewById(R.id.risk_result_source);
        TextView analysisTimeView = dialogView.findViewById(R.id.risk_result_analysis_time);
        TextView guardianNoticeView = dialogView.findViewById(R.id.risk_result_guardian_notice);
        final TextView guardianActionView = dialogView.findViewById(R.id.risk_result_action);
        final TextView closeView = dialogView.findViewById(R.id.risk_result_close);

        if (sourceView != null) {
            sourceView.setText(getString(R.string.risk_result_source, getDisplayUploadSourceSummary()));
        }
        if (analysisTimeView != null) {
            analysisTimeView.setText(getString(R.string.risk_result_analysis_time, pendingUploadAnalysisDurationText));
        }

        if (riskIndex == 0) {
            iconView.setText(R.string.risk_low_icon);
            iconView.setBackgroundResource(R.drawable.bg_risk_low_icon);
            iconView.setTextColor(ContextCompat.getColor(this, R.color.risk_low));
            badgeView.setBackgroundResource(R.drawable.bg_risk_low_badge);
            badgeView.setTextColor(ContextCompat.getColor(this, R.color.risk_low));
            badgeView.setText(R.string.risk_level_low);
            titleView.setText(R.string.risk_low_title);
            titleView.setTextColor(ContextCompat.getColor(this, R.color.risk_low));
            messageView.setText(R.string.risk_low_message);
            guardianActionView.setVisibility(View.GONE);
        } else if (riskIndex == 1) {
            iconView.setText(R.string.risk_medium_icon);
            iconView.setBackgroundResource(R.drawable.bg_risk_medium_icon);
            iconView.setTextColor(ContextCompat.getColor(this, R.color.risk_medium));
            badgeView.setBackgroundResource(R.drawable.bg_risk_medium_badge);
            badgeView.setTextColor(ContextCompat.getColor(this, R.color.risk_medium));
            badgeView.setText(R.string.risk_level_medium);
            titleView.setText(R.string.risk_medium_title);
            titleView.setTextColor(ContextCompat.getColor(this, R.color.risk_medium));
            messageView.setText(R.string.risk_medium_message);
            guardianActionView.setVisibility(View.GONE);
        } else {
            iconView.setText(R.string.risk_high_icon);
            iconView.setBackgroundResource(R.drawable.bg_risk_high_icon);
            iconView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            badgeView.setBackgroundResource(R.drawable.bg_risk_high_badge);
            badgeView.setTextColor(ContextCompat.getColor(this, R.color.risk_high));
            badgeView.setText(R.string.risk_level_high);
            titleView.setText(R.string.risk_high_title);
            titleView.setTextColor(ContextCompat.getColor(this, R.color.risk_high));
            messageView.setText(R.string.risk_high_message);
            guardianActionView.setVisibility(View.VISIBLE);
            guardianActionView.setText(getString(R.string.risk_guardian_sent_named, getString(R.string.guardian_name)));
            guardianActionView.setEnabled(true);
            guardianActionView.setAlpha(1f);
        }

        uploadRiskResultDialog = new Dialog(this, R.style.MaterialDialogSheet);
        uploadRiskResultDialog.setCancelable(true);
        uploadRiskResultDialog.setContentView(dialogView);
        uploadRiskResultDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                uploadRiskResultDialog = null;
            }
        });
        if (uploadRiskResultDialog.getWindow() != null) {
            uploadRiskResultDialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
            uploadRiskResultDialog.getWindow().setGravity(android.view.Gravity.CENTER);
        }

        guardianActionView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (riskIndex != 2) {
                    return;
                }
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(R.string.risk_guardian_sms_preview_title)
                        .setMessage(getString(R.string.risk_guardian_sms_preview_message))
                        .setPositiveButton(R.string.action_close, null)
                        .show();
            }
        });
        closeView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (uploadRiskResultDialog != null) {
                    uploadRiskResultDialog.dismiss();
                }
            }
        });
        uploadRiskResultDialog.show();
    }

    private void dismissUploadDialogs() {
        uiHandler.removeCallbacksAndMessages(null);
        if (uploadProcessingDialog != null && uploadProcessingDialog.isShowing()) {
            uploadProcessingDialog.dismiss();
        }
        uploadProcessingDialog = null;
        if (uploadRiskResultDialog != null && uploadRiskResultDialog.isShowing()) {
            uploadRiskResultDialog.dismiss();
        }
        uploadRiskResultDialog = null;
    }

    private void refreshUploadSelectionPreview() {
        if (uploadSelectionPreviewCard == null || uploadSelectionPreviewName == null ||
                uploadSelectionPreviewMeta == null || uploadSelectionPreviewHint == null ||
                uploadSelectionPreviewToggle == null || uploadSelectionPreviewList == null ||
                uploadSelectionItemOne == null || uploadSelectionItemTwo == null || uploadSelectionItemThree == null) {
            return;
        }

        if (TextUtils.isEmpty(pendingUploadFileName)) {
            uploadSelectionPreviewCard.setVisibility(View.GONE);
            return;
        }

        uploadSelectionPreviewCard.setVisibility(View.VISIBLE);
        uploadSelectionPreviewName.setText(getDisplayUploadFileName());
        uploadSelectionPreviewMeta.setText(getDisplayUploadFileMeta());
        if (pendingUploadFileCount > 1) {
            uploadSelectionPreviewHint.setText(getString(R.string.upload_selected_panel_hint_multi, pendingUploadFileCount));
        } else {
            uploadSelectionPreviewHint.setText(R.string.upload_selected_panel_hint);
        }

        if (pendingUploadFileCount > 1 && !pendingUploadDisplayNames.isEmpty()) {
            uploadSelectionPreviewToggle.setVisibility(View.VISIBLE);
            uploadSelectionPreviewToggle.setText(isUploadSelectionExpanded
                    ? R.string.upload_selected_list_collapse
                    : R.string.upload_selected_list_expand);
            uploadSelectionPreviewList.setVisibility(isUploadSelectionExpanded ? View.VISIBLE : View.GONE);
            bindUploadSelectionItem(uploadSelectionItemOne, 0);
            bindUploadSelectionItem(uploadSelectionItemTwo, 1);
            bindUploadSelectionItem(uploadSelectionItemThree, 2);
        } else {
            uploadSelectionPreviewToggle.setVisibility(View.GONE);
            uploadSelectionPreviewList.setVisibility(View.GONE);
        }
    }

    private void bindUploadSelectionItem(TextView targetView, int index) {
        if (targetView == null) {
            return;
        }
        if (index < pendingUploadDisplayNames.size() && index < 3) {
            targetView.setVisibility(View.VISIBLE);
            targetView.setText(getString(R.string.upload_selected_list_item, index + 1, pendingUploadDisplayNames.get(index)));
        } else if (index == 2 && pendingUploadDisplayNames.size() > 3) {
            targetView.setVisibility(View.VISIBLE);
            targetView.setText(getString(R.string.upload_selected_list_more, pendingUploadFileCount - 2));
        } else {
            targetView.setVisibility(View.GONE);
        }
    }

    private void cacheSelectedUploadFiles(@Nullable Intent data) {
        if (data == null) {
            return;
        }

        ArrayList<Uri> selectedUris = new ArrayList<>();
        ClipData clipData = data.getClipData();
        if (clipData != null) {
            for (int i = 0; i < clipData.getItemCount(); i++) {
                Uri itemUri = clipData.getItemAt(i).getUri();
                if (itemUri != null) {
                    selectedUris.add(itemUri);
                }
            }
        } else if (data.getData() != null) {
            selectedUris.add(data.getData());
        }

        if (selectedUris.isEmpty()) {
            return;
        }

        ArrayList<String> names = new ArrayList<>();
        pendingUploadDisplayNames.clear();
        long totalSize = 0L;
        boolean hasKnownSize = false;
        boolean hasUnknownSize = false;
        String primaryMimeType = null;
        long analysisBaseDurationMs = 3000L;

        for (Uri uri : selectedUris) {
            SelectedUploadFileInfo fileInfo = resolveUploadFileInfo(uri);
            if (!TextUtils.isEmpty(fileInfo.fileName)) {
                names.add(fileInfo.fileName);
                if (pendingUploadDisplayNames.size() < 3) {
                    pendingUploadDisplayNames.add(fileInfo.fileName);
                }
            }
            if (!TextUtils.isEmpty(fileInfo.mimeType)) {
                if (primaryMimeType == null) {
                    primaryMimeType = fileInfo.mimeType;
                } else if (!primaryMimeType.equals(fileInfo.mimeType)) {
                    primaryMimeType = getString(R.string.upload_file_meta_multiple_types);
                }
            }
            analysisBaseDurationMs = Math.max(analysisBaseDurationMs, resolveAnalysisBaseDuration(fileInfo.mimeType, fileInfo.fileName));
            if (fileInfo.fileSize > 0) {
                totalSize += fileInfo.fileSize;
                hasKnownSize = true;
            } else {
                hasUnknownSize = true;
            }
        }

        pendingUploadFileCount = selectedUris.size();
        isUploadSelectionExpanded = false;
        if (pendingUploadFileCount == 1) {
            pendingUploadFileName = names.isEmpty() ? getString(R.string.upload_selected_file_fallback) : names.get(0);
        } else {
            pendingUploadFileName = getString(R.string.upload_selected_file_count, pendingUploadFileCount);
        }

        String summaryNames;
        if (names.isEmpty()) {
            summaryNames = getString(R.string.upload_selected_file_fallback);
        } else if (names.size() == 1) {
            summaryNames = names.get(0);
        } else if (names.size() == 2) {
            summaryNames = getString(R.string.upload_selected_file_two_names, names.get(0), names.get(1));
        } else {
            summaryNames = getString(R.string.upload_selected_file_multiple_names, names.get(0), names.get(1), pendingUploadFileCount);
        }

        String sizeText;
        if (hasKnownSize && !hasUnknownSize) {
            sizeText = Formatter.formatShortFileSize(this, totalSize);
        } else if (hasKnownSize) {
            sizeText = getString(R.string.upload_file_meta_partial_size, Formatter.formatShortFileSize(this, totalSize));
        } else {
            sizeText = getString(R.string.upload_file_meta_unknown);
        }

        if (pendingUploadFileCount == 1) {
            pendingUploadSourceSummary = pendingUploadFileName;
            if (!TextUtils.isEmpty(primaryMimeType) && hasKnownSize && !hasUnknownSize) {
                pendingUploadFileMeta = getString(R.string.upload_file_meta_both, primaryMimeType, sizeText);
            } else if (!TextUtils.isEmpty(primaryMimeType) && !primaryMimeType.equals(getString(R.string.upload_file_meta_multiple_types))) {
                pendingUploadFileMeta = primaryMimeType;
            } else {
                pendingUploadFileMeta = sizeText;
            }
        } else {
            pendingUploadSourceSummary = summaryNames;
            String typeLabel = TextUtils.isEmpty(primaryMimeType) ? getString(R.string.upload_file_meta_multiple_types) : primaryMimeType;
            pendingUploadFileMeta = getString(R.string.upload_multi_file_meta, summaryNames, typeLabel, sizeText);
        }

        applyRandomizedAnalysisDuration(analysisBaseDurationMs);

        refreshUploadSelectionPreview();
    }

    private SelectedUploadFileInfo resolveUploadFileInfo(@NonNull Uri fileUri) {
        String fileName = null;
        String mimeType = getContentResolver().getType(fileUri);
        long fileSize = -1L;
        Cursor cursor = null;

        try {
            cursor = getContentResolver().query(fileUri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (nameIndex >= 0) {
                    fileName = cursor.getString(nameIndex);
                }
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                    fileSize = cursor.getLong(sizeIndex);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        if (TextUtils.isEmpty(fileName)) {
            fileName = fileUri.getLastPathSegment();
        }
        if (TextUtils.isEmpty(fileName)) {
            fileName = getString(R.string.upload_selected_file_fallback);
        }

        return new SelectedUploadFileInfo(fileName, mimeType, fileSize);
    }

    private String getDisplayUploadFileName() {
        if (TextUtils.isEmpty(pendingUploadFileName)) {
            return getString(R.string.upload_selected_file_fallback);
        }
        return pendingUploadFileName;
    }

    private String getDisplayUploadFileMeta() {
        if (TextUtils.isEmpty(pendingUploadFileMeta)) {
            return getString(R.string.upload_file_meta_unknown);
        }
        return pendingUploadFileMeta;
    }

    private String getDisplayUploadSourceSummary() {
        if (TextUtils.isEmpty(pendingUploadSourceSummary)) {
            return getDisplayUploadFileName();
        }
        return pendingUploadSourceSummary;
    }

    private long resolveAnalysisBaseDuration(@Nullable String mimeType, @Nullable String fileName) {
        String safeMimeType = mimeType == null ? "" : mimeType.toLowerCase(Locale.US);
        String safeFileName = fileName == null ? "" : fileName.toLowerCase(Locale.US);

        if (safeMimeType.startsWith("audio/") || hasFileExtension(safeFileName,
                ".mp3", ".wav", ".m4a", ".aac", ".amr", ".ogg", ".3gp", ".3gpp")) {
            return 10000L;
        }
        if (safeMimeType.startsWith("video/") || hasFileExtension(safeFileName, ".mp4", ".mov", ".mkv", ".avi", ".3gp")) {
            return 5000L;
        }
        if (safeMimeType.startsWith("text/") || "application/pdf".equals(safeMimeType) ||
                hasFileExtension(safeFileName, ".txt", ".log", ".json", ".pdf", ".doc", ".docx")) {
            return 3000L;
        }
        return 4000L;
    }

    private boolean hasFileExtension(@NonNull String fileName, String... extensions) {
        for (String extension : extensions) {
            if (fileName.endsWith(extension)) {
                return true;
            }
        }
        return false;
    }

    private void applyRandomizedAnalysisDuration(long baseDurationMs) {
        double fluctuationMs = (uploadTimingRandom.nextDouble() * 900d) - 450d;
        long randomizedDurationMs = Math.max(1800L, Math.round(baseDurationMs + fluctuationMs));
        pendingUploadAnalysisDurationMs = randomizedDurationMs;
        pendingUploadAnalysisDurationText = formatSeconds(randomizedDurationMs / 1000d);
    }

    private String formatSeconds(double seconds) {
        return String.format(Locale.US, "%.2f", seconds);
    }

    private static class SelectedUploadFileInfo {
        private final String fileName;
        private final String mimeType;
        private final long fileSize;

        private SelectedUploadFileInfo(String fileName, String mimeType, long fileSize) {
            this.fileName = fileName;
            this.mimeType = mimeType;
            this.fileSize = fileSize;
        }
    }

    private void showHeroDetail(final View sourceView, final HeroCarouselAdapter.HeroItem item) {
        if (heroDetailOverlay == null || heroDetailCard == null || sourceView == null || item == null) {
            return;
        }
        if (isHeroDetailVisible) {
            return;
        }

        currentHeroAnchor = sourceView;
        isHeroDetailVisible = true;
        bindHeroDetail(item);
        heroDetailOverlay.setVisibility(View.VISIBLE);
        heroDetailOverlay.setAlpha(1f);
        heroDetailOverlay.post(new Runnable() {
            @Override
            public void run() {
                animateHeroDetailIn(sourceView);
            }
        });
    }

    private void bindHeroDetail(HeroCarouselAdapter.HeroItem item) {
        heroDetailBadge.setText(item.badgeRes);
        heroDetailTitle.setText(item.titleRes);
        heroDetailSubtitle.setText(item.subtitleRes);
        heroDetailChipPrimary.setText(item.primaryChipRes);
        heroDetailChipSecondary.setText(item.secondaryChipRes);
        heroDetailMetricLabel.setText(item.metricLabelRes);
        heroDetailMetricValue.setText(item.metricValueRes);
    }

    private void animateHeroDetailIn(View sourceView) {
        if (heroDetailOverlay == null || heroDetailCard == null) {
            return;
        }

        int[] overlayLoc = new int[2];
        int[] sourceLoc = new int[2];
        int[] cardLoc = new int[2];
        heroDetailOverlay.getLocationOnScreen(overlayLoc);
        sourceView.getLocationOnScreen(sourceLoc);
        heroDetailCard.getLocationOnScreen(cardLoc);

        float sourceCenterX = sourceLoc[0] - overlayLoc[0] + (sourceView.getWidth() / 2f);
        float sourceCenterY = sourceLoc[1] - overlayLoc[1] + (sourceView.getHeight() / 2f);
        float cardCenterX = cardLoc[0] - overlayLoc[0] + (heroDetailCard.getWidth() / 2f);
        float cardCenterY = cardLoc[1] - overlayLoc[1] + (heroDetailCard.getHeight() / 2f);

        float startScaleX = Math.max(0.72f, (float) sourceView.getWidth() / (float) heroDetailCard.getWidth());
        float startScaleY = Math.max(0.52f, (float) sourceView.getHeight() / (float) heroDetailCard.getHeight());

        heroDetailScrim.setAlpha(0f);
        heroDetailCard.setPivotX(heroDetailCard.getWidth() / 2f);
        heroDetailCard.setPivotY(heroDetailCard.getHeight() / 2f);
        heroDetailCard.setScaleX(startScaleX);
        heroDetailCard.setScaleY(startScaleY);
        heroDetailCard.setTranslationX(sourceCenterX - cardCenterX);
        heroDetailCard.setTranslationY(sourceCenterY - cardCenterY);
        heroDetailCard.setAlpha(0.88f);

        heroDetailScrim.animate()
                .alpha(1f)
                .setDuration(220)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        heroDetailCard.animate()
                .translationX(0f)
                .translationY(0f)
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setDuration(260)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void hideHeroDetail() {
        if (!isHeroDetailVisible || heroDetailOverlay == null || heroDetailCard == null) {
            return;
        }
        isHeroDetailVisible = false;

        final View sourceView = currentHeroAnchor;
        float endTranslationX = 0f;
        float endTranslationY = 0f;
        float endScaleX = 0.88f;
        float endScaleY = 0.72f;

        if (sourceView != null) {
            int[] overlayLoc = new int[2];
            int[] sourceLoc = new int[2];
            int[] cardLoc = new int[2];
            heroDetailOverlay.getLocationOnScreen(overlayLoc);
            sourceView.getLocationOnScreen(sourceLoc);
            heroDetailCard.getLocationOnScreen(cardLoc);

            float sourceCenterX = sourceLoc[0] - overlayLoc[0] + (sourceView.getWidth() / 2f);
            float sourceCenterY = sourceLoc[1] - overlayLoc[1] + (sourceView.getHeight() / 2f);
            float cardCenterX = cardLoc[0] - overlayLoc[0] + (heroDetailCard.getWidth() / 2f);
            float cardCenterY = cardLoc[1] - overlayLoc[1] + (heroDetailCard.getHeight() / 2f);

            endTranslationX = sourceCenterX - cardCenterX;
            endTranslationY = sourceCenterY - cardCenterY;
            endScaleX = Math.max(0.72f, (float) sourceView.getWidth() / (float) heroDetailCard.getWidth());
            endScaleY = Math.max(0.52f, (float) sourceView.getHeight() / (float) heroDetailCard.getHeight());
        }

        heroDetailScrim.animate()
                .alpha(0f)
                .setDuration(180)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        heroDetailCard.animate()
                .translationX(endTranslationX)
                .translationY(endTranslationY)
                .scaleX(endScaleX)
                .scaleY(endScaleY)
                .alpha(0.82f)
                .setDuration(210)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        heroDetailOverlay.setVisibility(View.GONE);
                        heroDetailCard.setTranslationX(0f);
                        heroDetailCard.setTranslationY(0f);
                        heroDetailCard.setScaleX(1f);
                        heroDetailCard.setScaleY(1f);
                        heroDetailCard.setAlpha(1f);
                        currentHeroAnchor = null;
                    }
                })
                .start();
    }

    private void setupBottomNavigation() {
        if (navSafety == null || navUpload == null || navRecords == null) {
            return;
        }

        navSafety.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchSection(SECTION_SAFETY, true);
            }
        });

        navUpload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchSection(SECTION_UPLOAD, true);
            }
        });

        navRecords.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchSection(SECTION_RECORDS, true);
            }
        });

        if (navLearning != null) {
            navLearning.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_LEARNING, true);
                }
            });
        }

        if (navProfile != null) {
            navProfile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_PROFILE, true);
                }
            });
        }
    }

    private void setupProfileSection() {
        final TextView currentMode = findViewById(R.id.profile_current_mode);
        final SharedPreferences modePreferences = getSharedPreferences("APP_MODE", MODE_PRIVATE);
        updateProfileModeLabel();
        updateProfileAvatarForMode();
        View modeManagement = findViewById(R.id.profile_mode_management);
        if (modeManagement != null) {
            modeManagement.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showProfileModeDialog(currentMode, modePreferences);
                }
            });
        }
        setupChildProfileSection();
        int[] placeholderRows = {
                R.id.profile_account_security,
                R.id.profile_family_guard,
                R.id.profile_notifications,
                R.id.profile_feedback,
                R.id.profile_about
        };
        View.OnClickListener placeholderListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, R.string.profile_feature_pending, Toast.LENGTH_SHORT).show();
            }
        };
        for (int rowId : placeholderRows) {
            View row = findViewById(rowId);
            if (row != null) {
                row.setOnClickListener(placeholderListener);
            }
        }
        View settingsRow = findViewById(R.id.profile_settings);
        if (settingsRow != null) {
            settingsRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, SettingsActivity2.class));
                }
            });
        }
    }

    private void updateProfileAvatarForMode() {
        ImageView profileAvatar = findViewById(R.id.profile_avatar_image);
        if (profileAvatar == null) {
            return;
        }
        profileAvatar.setImageResource(isElderMode
                ? R.drawable.elder_profile_avatar
                : R.drawable.youth_profile_avatar);
    }

    private void applySharedModeTheme() {
        applyUploadThemeForMode();
        applyRecordsThemeForMode();
        applyProfileThemeForMode();
    }

    private void applyUploadThemeForMode() {
        if (sectionUpload != null) {
            sectionUpload.setBackgroundResource(isElderMode
                    ? R.drawable.bg_elder_page
                    : R.drawable.bg_upload_page_surface);
        }
        if (uploadSelectionPreviewCard != null) {
            uploadSelectionPreviewCard.setBackgroundResource(isElderMode
                    ? R.drawable.bg_elder_card_warm
                    : R.drawable.bg_upload_panel);
        }
        if (uploadTypeList != null) {
            for (int i = 0; i < uploadTypeList.getChildCount(); i++) {
                View child = uploadTypeList.getChildAt(i);
                if (child instanceof UploadTypeCardView) {
                    ((UploadTypeCardView) child).setElderTheme(isElderMode);
                }
            }
        }
    }

    private void applyRecordsThemeForMode() {
        if (tabLayout == null) {
            return;
        }
        if (isElderMode) {
            int active = ContextCompat.getColor(this, R.color.elder_primary);
            int inactive = ContextCompat.getColor(this, R.color.text_secondary);
            tabLayout.setSelectedTabIndicatorColor(active);
            tabLayout.setTabTextColors(inactive, active);
            tabLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.elder_header));
        } else {
            tabLayout.setSelectedTabIndicatorColor(ContextCompat.getColor(this, R.color.colorPrimary));
            tabLayout.setTabTextColors(
                    ContextCompat.getColor(this, R.color.text_secondary),
                    ContextCompat.getColor(this, R.color.colorPrimary));
            tabLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.surface_card));
        }
    }

    private void applyProfileThemeForMode() {
        if (sectionProfile != null) {
            sectionProfile.setBackgroundResource(isElderMode
                    ? R.drawable.bg_elder_page
                    : R.drawable.bg_youth_page);
        }
        View avatarFrame = findViewById(R.id.profile_avatar_frame);
        if (avatarFrame != null) {
            avatarFrame.setBackgroundResource(isElderMode
                    ? R.drawable.bg_elder_profile_avatar
                    : R.drawable.bg_profile_avatar);
        }
        TextView profileName = findViewById(R.id.profile_user_name);
        if (profileName != null) {
            profileName.setText(isElderMode
                    ? R.string.profile_elder_user_name
                    : R.string.profile_user_name);
        }
        TextView safetyLevel = findViewById(R.id.profile_safety_level);
        if (safetyLevel != null) {
            safetyLevel.setTextColor(ContextCompat.getColor(this, isElderMode
                    ? R.color.elder_primary
                    : R.color.success_text));
        }
        View modeManagement = findViewById(R.id.profile_mode_management);
        if (modeManagement != null) {
            modeManagement.setBackgroundResource(isElderMode
                    ? R.drawable.bg_elder_profile_mode_entry
                    : R.drawable.bg_profile_mode_entry);
        }
        ImageView modeIcon = findViewById(R.id.profile_mode_icon);
        if (modeIcon != null) {
            modeIcon.setColorFilter(ContextCompat.getColor(this, isElderMode
                    ? R.color.elder_primary
                    : R.color.colorPrimary));
        }
        TextView modeTitle = findViewById(R.id.profile_mode_title);
        if (modeTitle != null) {
            modeTitle.setTextColor(ContextCompat.getColor(this, isElderMode
                    ? R.color.elder_primary_dark
                    : R.color.colorPrimaryDark));
        }
        ImageView modeChevron = findViewById(R.id.profile_mode_chevron);
        if (modeChevron != null) {
            modeChevron.setColorFilter(ContextCompat.getColor(this, isElderMode
                    ? R.color.elder_primary
                    : R.color.text_secondary));
        }
        int[] profileRows = {
                R.id.profile_account_security,
                R.id.profile_family_guard,
                R.id.profile_notifications,
                R.id.profile_feedback,
                R.id.profile_about,
                R.id.profile_settings
        };
        for (int rowId : profileRows) {
            View row = findViewById(rowId);
            if (row != null) {
                row.setBackgroundResource(isElderMode
                        ? R.drawable.bg_elder_profile_row
                        : R.drawable.bg_profile_row);
                tintFirstIcon(row, ContextCompat.getColor(this, isElderMode
                        ? R.color.elder_primary
                        : R.color.colorPrimary));
            }
        }
        TextView currentMode = findViewById(R.id.profile_current_mode);
        if (currentMode != null) {
            currentMode.setTextColor(ContextCompat.getColor(this, isElderMode
                    ? R.color.elder_primary
                    : R.color.colorPrimaryDark));
        }
    }

    private void tintFirstIcon(View row, int color) {
        if (!(row instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) row;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ImageView) {
                ((ImageView) child).setColorFilter(color);
                return;
            }
        }
    }

    private void updateProfileModeLabel() {
        TextView currentMode = findViewById(R.id.profile_current_mode);
        if (currentMode == null) {
            return;
        }
        String selectedMode = getSharedPreferences("APP_MODE", MODE_PRIVATE)
                .getString("selected_mode", "youth");
        if ("child".equals(selectedMode)) {
            currentMode.setText(R.string.profile_mode_child_short);
        } else if ("elder".equals(selectedMode)) {
            currentMode.setText(R.string.profile_mode_elder_short);
        } else {
            currentMode.setText(R.string.profile_mode_youth);
        }
    }

    private void setupElderModePages() {
        View judgeCall = findViewById(R.id.elder_home_judge_call);
        if (judgeCall != null) {
            judgeCall.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_UPLOAD, true);
                }
            });
        }

        View family = findViewById(R.id.elder_home_family);
        if (family != null) {
            family.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_RECORDS, true);
                }
            });
        }

        View helpCall = findViewById(R.id.elder_help_call_96110);
        View helpHotline = findViewById(R.id.elder_help_hotline);
        View.OnClickListener hotlineListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("ElderMode", "Dial 96110 anti-fraud hotline");
                Toast.makeText(MainActivity.this, "正在拨打 96110 反诈专线", Toast.LENGTH_SHORT).show();
            }
        };
        if (helpCall != null) {
            helpCall.setOnClickListener(hotlineListener);
        }
        if (helpHotline != null) {
            helpHotline.setOnClickListener(hotlineListener);
        }

        View helpFamily = findViewById(R.id.elder_help_family);
        if (helpFamily != null) {
            helpFamily.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity.this, "正在联系家人", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View helpMessage = findViewById(R.id.elder_help_message);
        if (helpMessage != null) {
            helpMessage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Log.d("ElderMode", "Send emergency help message");
                    Toast.makeText(MainActivity.this, "正在发送求助信息", Toast.LENGTH_SHORT).show();
                }
            });
        }

        int[] elderContactIds = {
                R.id.elder_contact_brother,
                R.id.elder_contact_daughter,
                R.id.elder_contact_son_in_law,
                R.id.elder_contact_sister
        };
        View.OnClickListener contactListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, "正在联系家人", Toast.LENGTH_SHORT).show();
            }
        };
        for (int contactId : elderContactIds) {
            View contact = findViewById(contactId);
            if (contact != null) {
                contact.setOnClickListener(contactListener);
            }
        }
        View addContact = findViewById(R.id.elder_contact_add);
        if (addContact != null) {
            addContact.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity.this, "新增家人功能正在准备中", Toast.LENGTH_SHORT).show();
                }
            });
        }

        elderNewsOverview = findViewById(R.id.elder_news_overview);
        elderNewsArticle = findViewById(R.id.elder_news_article);
        elderNewsPlayerToggle = findViewById(R.id.elder_news_player_toggle);
        elderNewsCurrentTime = findViewById(R.id.elder_news_current_time);
        elderNewsTotalTime = findViewById(R.id.elder_news_total_time);
        elderNewsPageIndicator = findViewById(R.id.elder_news_page_indicator);
        elderNewsPreviousPage = findViewById(R.id.elder_news_previous_page);
        elderNewsNextPage = findViewById(R.id.elder_news_next_page);
        elderNewsProgress = findViewById(R.id.elder_news_progress);
        elderNewsPager = findViewById(R.id.elder_news_pager);

        if (elderNewsPager != null) {
            elderNewsPager.setAdapter(new PagerAdapter() {
                @Override
                public int getCount() {
                    return ELDER_NEWS_PAGE_IMAGES.length;
                }

                @Override
                public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
                    return view == object;
                }

                @NonNull
                @Override
                public Object instantiateItem(@NonNull ViewGroup container, int position) {
                    ImageView pageImage = new ImageView(MainActivity.this);
                    pageImage.setLayoutParams(new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT));
                    pageImage.setAdjustViewBounds(true);
                    pageImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    pageImage.setImageResource(ELDER_NEWS_PAGE_IMAGES[position]);
                    pageImage.setContentDescription(ELDER_NEWS_PAGE_DESCRIPTIONS[position]);
                    container.addView(pageImage);
                    return pageImage;
                }

                @Override
                public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
                    container.removeView((View) object);
                }
            });
            elderNewsPager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
                @Override
                public void onPageSelected(int position) {
                    selectElderNewsPage(position);
                }
            });
        }

        if (elderNewsPreviousPage != null) {
            elderNewsPreviousPage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (elderNewsPager != null && elderNewsCurrentPage > 0) {
                        elderNewsPager.setCurrentItem(elderNewsCurrentPage - 1, true);
                    }
                }
            });
        }

        if (elderNewsNextPage != null) {
            elderNewsNextPage.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (elderNewsPager != null
                            && elderNewsCurrentPage < ELDER_NEWS_PAGE_IMAGES.length - 1) {
                        elderNewsPager.setCurrentItem(elderNewsCurrentPage + 1, true);
                    }
                }
            });
        }

        View newsEntry = findViewById(R.id.elder_news_entry);
        if (newsEntry != null) {
            newsEntry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showElderNewsArticle();
                }
            });
        }

        View newsDetail = findViewById(R.id.elder_news_detail);
        if (newsDetail != null) {
            newsDetail.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showElderNewsArticle();
                }
            });
        }

        View newsBack = findViewById(R.id.elder_news_back);
        if (newsBack != null) {
            newsBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showElderNewsOverview();
                }
            });
        }

        if (elderNewsPlayerToggle != null) {
            elderNewsPlayerToggle.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    toggleElderNewsPlayback();
                }
            });
        }

        if (elderNewsProgress != null) {
            elderNewsProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        elderNewsPlaybackSeconds = progress;
                        refreshElderNewsPlayer();
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });
        }
        selectElderNewsPage(0);
        refreshElderNewsPlayer();
    }

    private void showElderNewsArticle() {
        isElderNewsArticleVisible = true;
        if (elderNewsOverview != null) {
            elderNewsOverview.setVisibility(View.GONE);
        }
        if (elderNewsArticle != null) {
            elderNewsArticle.setVisibility(View.VISIBLE);
        }
        if (sectionElderNews != null) {
            sectionElderNews.scrollTo(0, 0);
        }
    }

    private void showElderNewsOverview() {
        isElderNewsArticleVisible = false;
        pauseElderNewsPlayback();
        if (elderNewsOverview != null) {
            elderNewsOverview.setVisibility(View.VISIBLE);
        }
        if (elderNewsArticle != null) {
            elderNewsArticle.setVisibility(View.GONE);
        }
        if (sectionElderNews != null) {
            sectionElderNews.scrollTo(0, 0);
        }
    }

    private void toggleElderNewsPlayback() {
        if (elderNewsPlaybackSeconds >= getCurrentElderNewsDurationSeconds()) {
            elderNewsPlaybackSeconds = 0;
        }
        isElderNewsPlaying = !isElderNewsPlaying;
        uiHandler.removeCallbacks(elderNewsProgressRunnable);
        refreshElderNewsPlayer();
        if (isElderNewsPlaying) {
            uiHandler.postDelayed(elderNewsProgressRunnable, 1000L);
        }
    }

    private void pauseElderNewsPlayback() {
        isElderNewsPlaying = false;
        uiHandler.removeCallbacks(elderNewsProgressRunnable);
        refreshElderNewsPlayer();
    }

    private void refreshElderNewsPlayer() {
        int durationSeconds = getCurrentElderNewsDurationSeconds();
        if (elderNewsProgress != null) {
            elderNewsProgress.setMax(durationSeconds);
            elderNewsProgress.setProgress(elderNewsPlaybackSeconds);
        }
        if (elderNewsCurrentTime != null) {
            elderNewsCurrentTime.setText(formatElderNewsTime(elderNewsPlaybackSeconds));
        }
        if (elderNewsTotalTime != null) {
            elderNewsTotalTime.setText(formatElderNewsTime(durationSeconds));
        }
        if (elderNewsPlayerToggle != null) {
            elderNewsPlayerToggle.setText(isElderNewsPlaying ? "❚❚  暂停" : "▶  播放");
            elderNewsPlayerToggle.setContentDescription(isElderNewsPlaying ? "暂停今日读报" : "播放今日读报");
        }
    }

    private void selectElderNewsPage(int page) {
        if (page < 0 || page >= ELDER_NEWS_PAGE_IMAGES.length) {
            return;
        }
        elderNewsCurrentPage = page;
        elderNewsPlaybackSeconds = 0;
        pauseElderNewsPlayback();
        if (elderNewsPageIndicator != null) {
            elderNewsPageIndicator.setText(String.format(Locale.getDefault(),
                    "第 %d 页 / 共 %d 页", page + 1, ELDER_NEWS_PAGE_IMAGES.length));
        }
        updateElderNewsPagingButtons();
    }

    private void updateElderNewsPagingButtons() {
        boolean hasPreviousPage = elderNewsCurrentPage > 0;
        boolean hasNextPage = elderNewsCurrentPage < ELDER_NEWS_PAGE_IMAGES.length - 1;
        if (elderNewsPreviousPage != null) {
            elderNewsPreviousPage.setEnabled(hasPreviousPage);
            elderNewsPreviousPage.setAlpha(hasPreviousPage ? 1f : 0.35f);
        }
        if (elderNewsNextPage != null) {
            elderNewsNextPage.setEnabled(hasNextPage);
            elderNewsNextPage.setAlpha(hasNextPage ? 1f : 0.35f);
        }
    }

    private int getCurrentElderNewsDurationSeconds() {
        if (elderNewsCurrentPage < 0
                || elderNewsCurrentPage >= ELDER_NEWS_PAGE_DURATIONS_SECONDS.length) {
            return ELDER_NEWS_PAGE_DURATIONS_SECONDS[0];
        }
        return ELDER_NEWS_PAGE_DURATIONS_SECONDS[elderNewsCurrentPage];
    }

    private String formatElderNewsTime(int seconds) {
        return String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60);
    }

    private void setupChildProfileSection() {
        View badgesMore = findViewById(R.id.child_profile_badges_more);
        if (badgesMore != null) {
            badgesMore.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_RECORDS, true);
                }
            });
        }

        View badgeLink = findViewById(R.id.child_profile_badge_link);
        if (badgeLink != null) {
            badgeLink.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showChildBadgeDialog("链接侦探", "你已经学会先停下来，不随便点陌生链接。");
                }
            });
        }

        View badgePhone = findViewById(R.id.child_profile_badge_phone);
        if (badgePhone != null) {
            badgePhone.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showChildBadgeDialog("电话小卫士", "遇到奇怪电话时，先问家长或老师再处理。");
                }
            });
        }

        View badgeCode = findViewById(R.id.child_profile_badge_code);
        if (badgeCode != null) {
            badgeCode.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showChildBadgeDialog("验证码守护者", "验证码不能告诉别人，你已经记住这个安全规则啦。");
                }
            });
        }

        View wrongBook = findViewById(R.id.child_profile_wrong_book);
        if (wrongBook != null) {
            wrongBook.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_RECORDS, true);
                }
            });
        }

        View parentGuard = findViewById(R.id.child_profile_parent_guard);
        if (parentGuard != null) {
            parentGuard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity.this, "家长守护页正在准备中", Toast.LENGTH_SHORT).show();
                }
            });
        }

        View contacts = findViewById(R.id.child_profile_contacts);
        if (contacts != null) {
            contacts.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_LEARNING, true);
                }
            });
        }

        View notifications = findViewById(R.id.child_profile_notifications);
        if (notifications != null) {
            notifications.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity.this,
                            R.string.child_home_notification_pending, Toast.LENGTH_SHORT).show();
                }
            });
        }

        View modeSwitch = findViewById(R.id.child_profile_mode_switch);
        if (modeSwitch != null) {
            modeSwitch.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showProfileModeDialog(null, getSharedPreferences("APP_MODE", MODE_PRIVATE));
                }
            });
        }

        View settings = findViewById(R.id.child_profile_settings);
        if (settings != null) {
            settings.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, SettingsActivity2.class));
                }
            });
        }
    }

    private void showChildBadgeDialog(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("知道啦", null)
                .show();
    }

    private void setupChildHomePage() {
        View taskButton = findViewById(R.id.child_home_task_button);
        View notificationButton = findViewById(R.id.child_home_notification);
        View messageScenario = findViewById(R.id.child_home_scenario_message);
        View callScenario = findViewById(R.id.child_home_scenario_call);
        View codeScenario = findViewById(R.id.child_home_scenario_code);

        if (taskButton != null) {
            taskButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_RECORDS, true);
                }
            });
        }
        View.OnClickListener learningListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchSection(SECTION_UPLOAD, true);
            }
        };
        if (messageScenario != null) {
            messageScenario.setOnClickListener(learningListener);
        }
        if (callScenario != null) {
            callScenario.setOnClickListener(learningListener);
        }
        if (codeScenario != null) {
            codeScenario.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    switchSection(SECTION_LEARNING, true);
                }
            });
        }
        if (notificationButton != null) {
            notificationButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity.this,
                            R.string.child_home_notification_pending, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setupChildLearnPage() {
        View startLesson = findViewById(R.id.child_learn_start);
        View review = findViewById(R.id.child_learn_review);
        View notification = findViewById(R.id.child_learn_notification);
        int[] topicIds = {
                R.id.child_learn_topic_code,
                R.id.child_learn_topic_game,
                R.id.child_learn_topic_teacher,
                R.id.child_learn_topic_phone,
                R.id.child_learn_topic_gift
        };

        View.OnClickListener challengeListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchSection(SECTION_RECORDS, true);
            }
        };
        if (startLesson != null) {
            startLesson.setOnClickListener(challengeListener);
        }
        if (review != null) {
            review.setOnClickListener(challengeListener);
        }

        View.OnClickListener topicListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this,
                        R.string.child_learn_topic_pending, Toast.LENGTH_SHORT).show();
            }
        };
        for (int topicId : topicIds) {
            View topic = findViewById(topicId);
            if (topic != null) {
                topic.setOnClickListener(topicListener);
            }
        }
        if (notification != null) {
            notification.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity.this,
                            R.string.child_home_notification_pending, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void setupChildHelpPage() {
        bindChildHelpCard(R.id.child_help_action_parents,
                R.string.child_help_action_parents, R.string.child_help_parent_tip);
        bindChildHelpCard(R.id.child_help_action_teacher,
                R.string.child_help_action_teacher, R.string.child_help_teacher_tip);
        bindChildHelpCard(R.id.child_help_action_ai,
                R.string.child_help_action_ai, R.string.child_help_ai_tip);
    }

    private void bindChildHelpCard(int viewId, final int titleResId, final int messageResId) {
        final View card = findViewById(viewId);
        if (card == null) {
            return;
        }
        card.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    view.animate().scaleX(0.97f).scaleY(0.97f).alpha(0.88f).setDuration(90).start();
                } else if (event.getAction() == MotionEvent.ACTION_UP
                        || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    view.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(120).start();
                }
                return false;
            }
        });
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(titleResId)
                        .setMessage(messageResId)
                        .setPositiveButton(R.string.child_help_dialog_confirm, null)
                        .show();
            }
        });
    }

    private void setupChildChallengePage() {
        int[] completedLevelIds = {
                R.id.child_challenge_level_1,
                R.id.child_challenge_level_2,
                R.id.child_challenge_level_3
        };
        View.OnClickListener completedListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this,
                        R.string.child_challenge_level_pending, Toast.LENGTH_SHORT).show();
            }
        };
        for (int levelId : completedLevelIds) {
            View level = findViewById(levelId);
            if (level != null) {
                level.setOnClickListener(completedListener);
            }
        }

        View currentLevel = findViewById(R.id.child_challenge_level_4);
        if (currentLevel != null) {
            currentLevel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(MainActivity.this, ChildChallengeQuestionActivity.class));
                }
            });
        }

        View lockedLevel = findViewById(R.id.child_challenge_level_5);
        if (lockedLevel != null) {
            lockedLevel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(MainActivity.this,
                            R.string.child_challenge_unlock_hint, Toast.LENGTH_SHORT).show();
                }
            });
        }

        final TextView answerA = findViewById(R.id.child_challenge_answer_a);
        final TextView answerB = findViewById(R.id.child_challenge_answer_b);
        final TextView answerC = findViewById(R.id.child_challenge_answer_c);
        final TextView feedback = findViewById(R.id.child_challenge_feedback_text);
        final View feedbackPanel = findViewById(R.id.child_challenge_feedback);
        View.OnClickListener answerListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean correct = v.getId() == R.id.child_challenge_answer_b;
                answerA.setBackgroundResource(R.drawable.bg_child_challenge_answer);
                answerB.setBackgroundResource(R.drawable.bg_child_challenge_answer);
                answerC.setBackgroundResource(R.drawable.bg_child_challenge_answer);
                answerB.setText(R.string.child_challenge_answer_b);
                answerA.setTextColor(ContextCompat.getColor(MainActivity.this,
                        R.color.child_home_text_primary));
                answerB.setTextColor(ContextCompat.getColor(MainActivity.this,
                        R.color.child_home_text_primary));
                answerC.setTextColor(ContextCompat.getColor(MainActivity.this,
                        R.color.child_home_text_primary));
                if (correct) {
                    answerB.setBackgroundResource(R.drawable.bg_child_challenge_answer_correct);
                    answerB.setText(R.string.child_challenge_answer_b_selected);
                    answerB.setTextColor(ContextCompat.getColor(MainActivity.this,
                            R.color.child_home_green_dark));
                    feedbackPanel.setBackgroundResource(R.drawable.bg_child_challenge_feedback);
                    feedback.setTextColor(ContextCompat.getColor(MainActivity.this,
                            R.color.child_home_green_dark));
                    feedback.setText(R.string.child_challenge_feedback_correct);
                } else {
                    TextView selectedAnswer = (TextView) v;
                    selectedAnswer.setBackgroundResource(R.drawable.bg_child_challenge_answer_wrong);
                    selectedAnswer.setTextColor(ContextCompat.getColor(MainActivity.this,
                            R.color.danger));
                    feedbackPanel.setBackgroundResource(R.drawable.bg_child_challenge_feedback_wrong);
                    feedback.setTextColor(ContextCompat.getColor(MainActivity.this,
                            R.color.warning));
                    feedback.setText(R.string.child_challenge_feedback_retry);
                }
                feedbackPanel.setVisibility(View.VISIBLE);
                feedbackPanel.setAlpha(0f);
                feedbackPanel.animate().alpha(1f).setDuration(180L).start();
            }
        };
        if (answerA != null && answerB != null && answerC != null
                && feedback != null && feedbackPanel != null) {
            answerA.setOnClickListener(answerListener);
            answerB.setOnClickListener(answerListener);
            answerC.setOnClickListener(answerListener);
        }
    }

    private void showProfileModeDialog(final TextView currentMode,
                                       final SharedPreferences modePreferences) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_profile_mode, null);
        final Dialog modeDialog = new Dialog(this, R.style.MaterialDialogSheet);
        modeDialog.setContentView(dialogView);
        modeDialog.setCancelable(true);

        View close = dialogView.findViewById(R.id.profile_mode_close);
        View youthOption = dialogView.findViewById(R.id.profile_mode_youth_option);
        View childOption = dialogView.findViewById(R.id.profile_mode_child_option);
        View elderOption = dialogView.findViewById(R.id.profile_mode_elder_option);
        View dialogRoot = dialogView.findViewById(R.id.profile_mode_dialog_root);
        TextView youthBadge = dialogView.findViewById(R.id.profile_mode_youth_badge);
        TextView childBadge = dialogView.findViewById(R.id.profile_mode_child_badge);
        TextView elderBadge = dialogView.findViewById(R.id.profile_mode_elder_badge);
        TextView dialogTitle = dialogView.findViewById(R.id.profile_mode_dialog_title);
        TextView dialogDescription = dialogView.findViewById(R.id.profile_mode_dialog_description);
        ImageView youthIcon = dialogView.findViewById(R.id.profile_mode_youth_icon);
        ImageView childIcon = dialogView.findViewById(R.id.profile_mode_child_icon);
        ImageView elderIcon = dialogView.findViewById(R.id.profile_mode_elder_icon);

        if (isChildMode) {
            dialogRoot.setBackgroundResource(R.drawable.bg_child_mode_dialog);
            dialogTitle.setTextColor(ContextCompat.getColor(this, R.color.child_primary_dark));
            dialogDescription.setTextColor(ContextCompat.getColor(this, R.color.child_nav_inactive));
            childIcon.setColorFilter(ContextCompat.getColor(this, R.color.child_primary));
            youthOption.setBackgroundResource(R.drawable.bg_profile_mode_reserved);
            youthBadge.setBackgroundResource(R.drawable.bg_profile_mode_badge_reserved);
            youthBadge.setText(R.string.profile_mode_switch);
            youthBadge.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            childOption.setBackgroundResource(R.drawable.bg_child_mode_active);
            childBadge.setBackgroundResource(R.drawable.bg_child_mode_badge);
            childBadge.setText(R.string.profile_mode_current);
            childBadge.setTextColor(ContextCompat.getColor(this, android.R.color.white));
            elderBadge.setText(R.string.profile_mode_switch);
        } else if (isElderMode) {
            dialogRoot.setBackgroundResource(R.drawable.bg_elder_mode_dialog);
            dialogTitle.setTextColor(ContextCompat.getColor(this, R.color.elder_primary_dark));
            dialogDescription.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            close.setBackgroundResource(R.drawable.bg_elder_icon_chip);
            ((TextView) close).setTextColor(ContextCompat.getColor(this, R.color.elder_primary));
            if (youthIcon != null) {
                youthIcon.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            }
            if (childIcon != null) {
                childIcon.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            }
            if (elderIcon != null) {
                elderIcon.setColorFilter(ContextCompat.getColor(this, R.color.elder_primary));
            }
            youthOption.setBackgroundResource(R.drawable.bg_elder_mode_reserved);
            youthBadge.setBackgroundResource(R.drawable.bg_profile_mode_badge_reserved);
            youthBadge.setText(R.string.profile_mode_switch);
            youthBadge.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            childOption.setBackgroundResource(R.drawable.bg_elder_mode_reserved);
            childBadge.setBackgroundResource(R.drawable.bg_profile_mode_badge_reserved);
            childBadge.setText(R.string.profile_mode_switch);
            childBadge.setTextColor(ContextCompat.getColor(this, R.color.text_muted));
            elderOption.setBackgroundResource(R.drawable.bg_elder_mode_active);
            elderBadge.setBackgroundResource(R.drawable.bg_elder_mode_badge);
            elderBadge.setText(R.string.profile_mode_current);
            elderBadge.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        }

        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                modeDialog.dismiss();
            }
        });
        youthOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentMode != null) {
                    currentMode.setText(R.string.profile_mode_youth);
                }
                modeDialog.dismiss();
                applyAppMode("youth", true);
            }
        });
        childOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentMode != null) {
                    currentMode.setText(R.string.profile_mode_child_short);
                }
                modeDialog.dismiss();
                applyAppMode("child", true);
            }
        });
        elderOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentMode != null) {
                    currentMode.setText(R.string.profile_mode_elder_short);
                }
                modeDialog.dismiss();
                applyAppMode("elder", true);
            }
        });

        modeDialog.show();
        if (modeDialog.getWindow() != null) {
            modeDialog.getWindow().setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            modeDialog.getWindow().setGravity(android.view.Gravity.CENTER);
        }
    }

    private void switchSection(int section, boolean animate) {
        if (isChildMode) {
            switchChildSection(section, animate);
            return;
        }
        if (section != SECTION_LEARNING && isElderNewsArticleVisible) {
            showElderNewsOverview();
        }
        setChildContentLayoutMode(false);
        currentSection = section;
        applySharedModeTheme();
        updateBottomNavigationSelection(section, animate);
        if (sectionChildMode != null) {
            sectionChildMode.setVisibility(View.GONE);
        }
        if (section == SECTION_SAFETY) {
            if (appBar != null) {
                appBar.setVisibility(View.VISIBLE);
            }
            headerBadge.setText(R.string.header_badge_safety);
            headerTitle.setText(R.string.header_title_safety);
            headerSubtitle.setText(R.string.header_subtitle_safety);
            headerCopyVisibility(false);
            tabsShell.setVisibility(View.GONE);
            sectionSafety.setVisibility(isElderMode ? View.GONE : View.VISIBLE);
            sectionUpload.setVisibility(View.GONE);
            sectionLearning.setVisibility(View.GONE);
            sectionProfile.setVisibility(View.GONE);
            if (sectionElderHome != null) {
                sectionElderHome.setVisibility(isElderMode ? View.VISIBLE : View.GONE);
            }
            if (sectionElderHelp != null) {
                sectionElderHelp.setVisibility(View.GONE);
            }
            if (sectionElderNews != null) {
                sectionElderNews.setVisibility(View.GONE);
            }
            viewPager.setVisibility(View.GONE);
            if (adView != null) {
                adView.setVisibility(View.GONE);
            }
            applyHeaderColors(isElderMode ? R.color.elder_header : R.color.safety_header,
                    isElderMode ? R.color.elder_header_dark : R.color.safety_header_dark);
        } else if (section == SECTION_UPLOAD) {
            if (appBar != null) {
                appBar.setVisibility(View.VISIBLE);
            }
            headerBadge.setText(R.string.header_badge_upload);
            headerTitle.setText(R.string.header_title_upload);
            headerSubtitle.setText(R.string.header_subtitle_upload);
            headerCopyVisibility(false);
            tabsShell.setVisibility(View.GONE);
            sectionSafety.setVisibility(View.GONE);
            sectionUpload.setVisibility(View.VISIBLE);
            sectionLearning.setVisibility(View.GONE);
            sectionProfile.setVisibility(View.GONE);
            if (sectionElderHome != null) {
                sectionElderHome.setVisibility(View.GONE);
            }
            if (sectionElderHelp != null) {
                sectionElderHelp.setVisibility(View.GONE);
            }
            if (sectionElderNews != null) {
                sectionElderNews.setVisibility(View.GONE);
            }
            viewPager.setVisibility(View.GONE);
            if (adView != null) {
                adView.setVisibility(View.GONE);
            }
            applyHeaderColors(isElderMode ? R.color.elder_header : R.color.upload_header,
                    isElderMode ? R.color.elder_header_dark : R.color.upload_header_dark);
        } else if (section == SECTION_RECORDS) {
            if (appBar != null) {
                appBar.setVisibility(View.VISIBLE);
            }
            headerBadge.setText(R.string.header_badge_records);
            headerTitle.setText(R.string.header_title_records);
            headerSubtitle.setText(R.string.header_subtitle_records);
            if (isElderMode) {
                headerBadge.setText("紧急求助");
                headerTitle.setText("一键求助");
                headerSubtitle.setText("遇到可疑电话或紧急情况，先求助，再处理。");
            }
            headerCopyVisibility(!isElderMode);
            tabsShell.setVisibility(!isElderMode && mTextToBeSearched.isEmpty() ? View.VISIBLE : View.GONE);
            sectionSafety.setVisibility(View.GONE);
            sectionUpload.setVisibility(View.GONE);
            sectionLearning.setVisibility(View.GONE);
            sectionProfile.setVisibility(View.GONE);
            if (sectionElderHome != null) {
                sectionElderHome.setVisibility(View.GONE);
            }
            if (sectionElderHelp != null) {
                sectionElderHelp.setVisibility(isElderMode ? View.VISIBLE : View.GONE);
            }
            if (sectionElderNews != null) {
                sectionElderNews.setVisibility(View.GONE);
            }
            viewPager.setVisibility(isElderMode ? View.GONE : View.VISIBLE);
            if (adView != null) {
                adView.setVisibility(View.GONE);
            }
            if (isElderMode) {
                applyHeaderColors(R.color.elder_header, R.color.elder_header_dark);
            } else {
                changeColorOfStatusAndActionBar(viewPager.getCurrentItem());
            }
        } else if (section == SECTION_LEARNING) {
            if (appBar != null) {
                appBar.setVisibility(View.VISIBLE);
            }
            if (isElderMode) {
                headerBadge.setText("每日读报");
                headerTitle.setText("防骗读报");
                headerSubtitle.setText("每天一条防骗提醒，听得懂、记得住。");
            }
            headerCopyVisibility(false);
            tabsShell.setVisibility(View.GONE);
            sectionSafety.setVisibility(View.GONE);
            sectionUpload.setVisibility(View.GONE);
            sectionLearning.setVisibility(isElderMode ? View.GONE : View.VISIBLE);
            sectionProfile.setVisibility(View.GONE);
            if (sectionElderHome != null) {
                sectionElderHome.setVisibility(View.GONE);
            }
            if (sectionElderHelp != null) {
                sectionElderHelp.setVisibility(View.GONE);
            }
            if (sectionElderNews != null) {
                sectionElderNews.setVisibility(isElderMode ? View.VISIBLE : View.GONE);
            }
            viewPager.setVisibility(View.GONE);
            if (adView != null) {
                adView.setVisibility(View.GONE);
            }
            applyHeaderColors(isElderMode ? R.color.elder_header : R.color.safety_header,
                    isElderMode ? R.color.elder_header_dark : R.color.safety_header_dark);
        } else {
            if (appBar != null) {
                appBar.setVisibility(View.VISIBLE);
            }
            headerCopyVisibility(false);
            tabsShell.setVisibility(View.GONE);
            sectionSafety.setVisibility(View.GONE);
            sectionUpload.setVisibility(View.GONE);
            sectionLearning.setVisibility(View.GONE);
            sectionProfile.setVisibility(View.VISIBLE);
            if (sectionElderHome != null) {
                sectionElderHome.setVisibility(View.GONE);
            }
            if (sectionElderHelp != null) {
                sectionElderHelp.setVisibility(View.GONE);
            }
            if (sectionElderNews != null) {
                sectionElderNews.setVisibility(View.GONE);
            }
            viewPager.setVisibility(View.GONE);
            if (adView != null) {
                adView.setVisibility(View.GONE);
            }
            applyHeaderColors(isElderMode ? R.color.elder_header : R.color.safety_header,
                    isElderMode ? R.color.elder_header_dark : R.color.safety_header_dark);
        }
    }

    private void switchChildSection(int section, boolean animate) {
        currentSection = section;
        setChildContentLayoutMode(true);
        if (appBar != null) {
            appBar.setVisibility(View.GONE);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, R.color.child_status_bar));
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        headerCopyVisibility(false);
        tabsShell.setVisibility(View.GONE);
        sectionSafety.setVisibility(View.GONE);
        sectionUpload.setVisibility(View.GONE);
        sectionLearning.setVisibility(View.GONE);
        sectionProfile.setVisibility(View.GONE);
        if (sectionElderHome != null) {
            sectionElderHome.setVisibility(View.GONE);
        }
        if (sectionElderHelp != null) {
            sectionElderHelp.setVisibility(View.GONE);
        }
        if (sectionElderNews != null) {
            sectionElderNews.setVisibility(View.GONE);
        }
        viewPager.setVisibility(View.GONE);
        if (adView != null) {
            adView.setVisibility(View.GONE);
        }
        sectionChildMode.setVisibility(View.VISIBLE);
        childPageHome.setVisibility(section == SECTION_SAFETY ? View.VISIBLE : View.GONE);
        childPageLearn.setVisibility(section == SECTION_UPLOAD ? View.VISIBLE : View.GONE);
        childPageChallenge.setVisibility(section == SECTION_RECORDS ? View.VISIBLE : View.GONE);
        childPageHelp.setVisibility(section == SECTION_LEARNING ? View.VISIBLE : View.GONE);
        childPageProfile.setVisibility(section == SECTION_PROFILE ? View.VISIBLE : View.GONE);
        updateBottomNavigationSelection(section, animate);
    }

    private void setChildContentLayoutMode(boolean childMode) {
        if (mainSectionsHost == null) {
            return;
        }
        ViewGroup.LayoutParams rawParams = mainSectionsHost.getLayoutParams();
        if (!(rawParams instanceof CoordinatorLayout.LayoutParams)) {
            return;
        }
        CoordinatorLayout.LayoutParams params = (CoordinatorLayout.LayoutParams) rawParams;
        if (childMode) {
            params.setBehavior(null);
        } else if (!(params.getBehavior() instanceof AppBarLayout.ScrollingViewBehavior)) {
            params.setBehavior(new AppBarLayout.ScrollingViewBehavior());
        }
        mainSectionsHost.setLayoutParams(params);
        mainSectionsHost.requestLayout();
    }

    private void applyAppMode(final String mode, final boolean animate) {
        final boolean childMode = "child".equals(mode);
        final boolean elderMode = "elder".equals(mode);
        getSharedPreferences("APP_MODE", MODE_PRIVATE)
                .edit()
                .putString("selected_mode", childMode ? "child" : (elderMode ? "elder" : "youth"))
                .apply();

        Runnable applyMode = new Runnable() {
            @Override
            public void run() {
                isChildMode = childMode;
                isElderMode = elderMode;
                updateFloatingRecorderForMode();
                updateNavigationForMode();
                updateProfileModeLabel();
                updateProfileAvatarForMode();
                applySharedModeTheme();
                switchSection(SECTION_SAFETY, false);
                if (sectionContainer != null && animate) {
                    sectionContainer.setAlpha(0f);
                    sectionContainer.setTranslationY(dpToPx(8));
                    sectionContainer.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(240)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();
                }
            }
        };

        if (animate && sectionContainer != null) {
            sectionContainer.animate()
                    .alpha(0f)
                    .translationY(dpToPx(5))
                    .setDuration(130)
                    .withEndAction(applyMode)
                    .start();
        } else {
            applyMode.run();
        }
    }

    private void updateFloatingRecorderForMode() {
        if (!isMyServiceRunning(ButtonService.class)) {
            return;
        }
        Intent intent = new Intent(this, ButtonService.class);
        intent.setAction(isChildMode
                ? ButtonService.ACTION_HIDE_FLOATING_BUTTON
                : ButtonService.ACTION_SHOW_FLOATING_BUTTON);
        startService(intent);
    }

    private void updateNavigationForMode() {
        if (isChildMode) {
            navSafetyLabel.setText(R.string.child_nav_home);
            navUploadLabel.setText(R.string.child_nav_learn);
            navRecordsLabel.setText(R.string.child_nav_challenge);
            navLearningLabel.setText(R.string.child_nav_help);
            navProfileLabel.setText(R.string.child_nav_profile);
            navSafetyIcon.setImageResource(R.drawable.ic_youth_home);
            navUploadIcon.setImageResource(R.drawable.ic_youth_book_open);
            navRecordsIcon.setImageResource(R.drawable.ic_child_challenge);
            navLearningIcon.setImageResource(R.drawable.ic_child_help);
            navProfileIcon.setImageResource(R.drawable.ic_profile_person);
            navRecordsIcon.setPadding(0, 0, 0, 0);
            if (bottomNavigationShell != null) {
                bottomNavigationShell.setBackgroundColor(
                        ContextCompat.getColor(this, R.color.child_bottom_nav_groove));
            }
            bottomNavigationView.setColors(
                    ContextCompat.getColor(this, R.color.child_bottom_nav_surface),
                    ContextCompat.getColor(this, R.color.child_nav_stroke));
        } else if (isElderMode) {
            navSafetyLabel.setText(R.string.nav_safety);
            navUploadLabel.setText(R.string.elder_nav_judge);
            navRecordsLabel.setText(R.string.elder_nav_help);
            navLearningLabel.setText(R.string.elder_nav_news);
            navProfileLabel.setText(R.string.nav_profile);
            navSafetyIcon.setImageResource(R.drawable.ic_youth_home);
            navUploadIcon.setImageResource(R.drawable.ic_youth_shield_clean);
            navRecordsIcon.setImageResource(R.drawable.ic_call);
            navLearningIcon.setImageResource(R.drawable.ic_youth_book_open);
            navProfileIcon.setImageResource(R.drawable.ic_profile_person);
            int recordsPadding = dpToPx(2);
            navRecordsIcon.setPadding(recordsPadding, recordsPadding, recordsPadding, recordsPadding);
            navFab.setVisibility(View.VISIBLE);
            navFab.setBackgroundResource(R.drawable.bg_nav_fab_elder);
            if (bottomNavigationShell != null) {
                bottomNavigationShell.setBackgroundColor(
                        ContextCompat.getColor(this, R.color.elder_bottom_nav_groove));
            }
            bottomNavigationView.setColors(
                    ContextCompat.getColor(this, R.color.elder_bottom_nav_surface),
                    ContextCompat.getColor(this, R.color.elder_bottom_nav_stroke));
        } else {
            navSafetyLabel.setText(R.string.nav_safety);
            navUploadLabel.setText(R.string.nav_upload);
            navRecordsLabel.setText(R.string.nav_records);
            navLearningLabel.setText(R.string.nav_learning);
            navProfileLabel.setText(R.string.nav_profile);
            navSafetyIcon.setImageResource(R.drawable.ic_youth_home);
            navUploadIcon.setImageResource(R.drawable.ic_cloud_computing);
            navRecordsIcon.setImageResource(R.drawable.ic_call);
            navLearningIcon.setImageResource(R.drawable.ic_youth_book_open);
            navProfileIcon.setImageResource(R.drawable.ic_profile_person);
            int recordsPadding = dpToPx(2);
            navRecordsIcon.setPadding(recordsPadding, recordsPadding, recordsPadding, recordsPadding);
            navFab.setVisibility(View.VISIBLE);
            navFab.setBackgroundResource(R.drawable.bg_nav_fab);
            if (bottomNavigationShell != null) {
                bottomNavigationShell.setBackgroundColor(
                        ContextCompat.getColor(this, android.R.color.transparent));
            }
            bottomNavigationView.setColors(
                    ContextCompat.getColor(this, R.color.bottom_nav_surface),
                    ContextCompat.getColor(this, R.color.bottom_nav_stroke));
        }
    }

    private void headerCopyVisibility(boolean visible) {
        if (headerBadge != null) {
            View parent = (View) headerBadge.getParent();
            if (parent != null) {
                parent.setVisibility(visible ? View.VISIBLE : View.GONE);
            }
        }
    }

    private void updateBottomNavigationSelection(final int section, final boolean animate) {
        if (navFab == null || bottomNavigationView == null) {
            return;
        }
        navFab.post(new Runnable() {
            @Override
            public void run() {
                int activeIconColor = ContextCompat.getColor(MainActivity.this,
                        isChildMode ? R.color.child_primary
                                : (isElderMode ? R.color.elder_primary : R.color.bottom_nav_active));
                int inactiveIconColor = ContextCompat.getColor(MainActivity.this,
                        isChildMode ? R.color.child_nav_inactive : R.color.text_secondary);
                int activeTextColor = activeIconColor;
                int inactiveTextColor = inactiveIconColor;

                styleNavItem(navSafetyIcon, navSafetyLabel, section == SECTION_SAFETY,
                        activeIconColor, inactiveIconColor, activeTextColor, inactiveTextColor);
                styleNavItem(navUploadIcon, navUploadLabel, section == SECTION_UPLOAD,
                        activeIconColor, inactiveIconColor, activeTextColor, inactiveTextColor);
                styleNavItem(navRecordsIcon, navRecordsLabel, section == SECTION_RECORDS,
                        activeIconColor, inactiveIconColor, activeTextColor, inactiveTextColor);
                styleNavItem(navLearningIcon, navLearningLabel, section == SECTION_LEARNING,
                        activeIconColor, inactiveIconColor, activeTextColor, inactiveTextColor);
                styleNavItem(navProfileIcon, navProfileLabel, section == SECTION_PROFILE,
                        activeIconColor, inactiveIconColor, activeTextColor, inactiveTextColor);

                View target = getTargetNavView(section);
                if (target == null) {
                    return;
                }
                float targetX = target.getX() + (target.getWidth() - navFab.getWidth()) / 2f;
                float notchCenter = target.getX() + target.getWidth() / 2f;
                bottomNavigationView.setNotchCenterX(notchCenter, animate);
                updateFabIcon(section);
                if (animate) {
                    navFab.animate()
                            .x(targetX)
                            .setDuration(320)
                            .start();
                } else {
                    navFab.setX(targetX);
                }
            }
        });
    }

    private void styleNavItem(ImageView icon, TextView label, boolean selected,
                              int activeIconColor, int inactiveIconColor,
                              int activeTextColor, int inactiveTextColor) {
        icon.setColorFilter(selected ? activeIconColor : inactiveIconColor);
        icon.animate()
                .alpha(selected ? 0f : 1f)
                .scaleX(selected ? 1.08f : 1f)
                .scaleY(selected ? 1.08f : 1f)
                .setDuration(180)
                .start();
        label.setTextColor(selected ? activeTextColor : inactiveTextColor);
        label.setAlpha(selected ? 1f : 0.82f);
        label.animate()
                .translationY(selected ? 0f : 1.5f)
                .setDuration(180)
                .start();
    }

    private View getTargetNavView(int section) {
        if (section == SECTION_SAFETY) {
            return navSafety;
        } else if (section == SECTION_UPLOAD) {
            return navUpload;
        } else if (section == SECTION_LEARNING) {
            return navLearning;
        } else if (section == SECTION_PROFILE) {
            return navProfile;
        }
        return navRecords;
    }

    private void updateFabIcon(int section) {
        if (navFabIcon == null) {
            return;
        }
        int iconSize = dpToPx(!isChildMode && section == SECTION_RECORDS ? 18 : 22);
        ViewGroup.LayoutParams iconLayoutParams = navFabIcon.getLayoutParams();
        iconLayoutParams.width = iconSize;
        iconLayoutParams.height = iconSize;
        navFabIcon.setLayoutParams(iconLayoutParams);
        if (isChildMode && section == SECTION_SAFETY) {
            navFabIcon.setImageResource(R.drawable.ic_youth_home);
        } else if (isChildMode && section == SECTION_UPLOAD) {
            navFabIcon.setImageResource(R.drawable.ic_youth_book_open);
        } else if (isChildMode && section == SECTION_RECORDS) {
            navFabIcon.setImageResource(R.drawable.ic_child_challenge);
        } else if (isChildMode && section == SECTION_LEARNING) {
            navFabIcon.setImageResource(R.drawable.ic_child_help);
        } else if (isChildMode) {
            navFabIcon.setImageResource(R.drawable.ic_profile_person);
        } else if (section == SECTION_SAFETY) {
            navFabIcon.setImageResource(R.drawable.ic_youth_home);
        } else if (section == SECTION_UPLOAD) {
            navFabIcon.setImageResource(isElderMode
                    ? R.drawable.ic_youth_shield_clean
                    : R.drawable.ic_cloud_computing);
        } else if (section == SECTION_LEARNING) {
            navFabIcon.setImageResource(R.drawable.ic_youth_book_open);
        } else if (section == SECTION_PROFILE) {
            navFabIcon.setImageResource(R.drawable.ic_profile_person);
        } else {
            navFabIcon.setImageResource(R.drawable.ic_call);
        }
        navFabIcon.setColorFilter(ContextCompat.getColor(this,
                isChildMode ? R.color.child_primary
                        : (isElderMode ? R.color.elder_primary : R.color.bottom_nav_active)));
    }

    private void setupDemoCallTrigger() {
        if (demoCallTrigger == null) {
            return;
        }
        demoCallTrigger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                uiHandler.removeCallbacks(showDemoCallRiskRunnable);
                demoCallAnswered = false;
                showDemoCallBanner(getString(R.string.demo_call_banner_badge),
                        getString(R.string.demo_call_banner_title));
            }
        });
        if (demoCallAnswer != null) {
            demoCallAnswer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    uiHandler.removeCallbacks(hideDemoCallBannerRunnable);
                    uiHandler.removeCallbacks(showDemoCallRiskRunnable);
                    demoCallAnswered = true;
                    demoCallBannerState.setText(R.string.demo_call_answered_state);
                    uiHandler.postDelayed(showDemoCallRiskRunnable, 5000);
                }
            });
        }
        if (demoCallDecline != null) {
            demoCallDecline.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    uiHandler.removeCallbacks(hideDemoCallBannerRunnable);
                    uiHandler.removeCallbacks(showDemoCallRiskRunnable);
                    if (demoCallAnswered) {
                        addDemoIncomingRecord();
                    }
                    demoCallAnswered = false;
                    hideDemoCallBanner();
                }
            });
        }
    }

    private void showDemoCallBanner(String state, String title) {
        if (demoCallBanner == null) {
            return;
        }
        uiHandler.removeCallbacks(hideDemoCallBannerRunnable);
        demoCallBannerState.setText(state);
        demoCallBannerTitle.setText(title);
        if (demoCallBannerAvatar != null && title != null && !title.isEmpty()) {
            demoCallBannerAvatar.setText(title.substring(0, 1));
        }
        demoCallBanner.setVisibility(View.VISIBLE);
        demoCallBanner.setAlpha(0f);
        demoCallBanner.setTranslationY(-120f);
        demoCallBanner.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(280)
                .start();
        uiHandler.postDelayed(hideDemoCallBannerRunnable, 3200);
    }

    private void hideDemoCallBanner() {
        if (demoCallBanner == null || demoCallBanner.getVisibility() != View.VISIBLE) {
            return;
        }
        demoCallBanner.animate()
                .alpha(0f)
                .translationY(-120f)
                .setDuration(220)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        demoCallBanner.setVisibility(View.GONE);
                    }
                })
                .start();
    }

    private void showDemoCallRiskResultDialog() {
        if (demoCallRiskResultDialog != null && demoCallRiskResultDialog.isShowing()) {
            return;
        }
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_upload_risk_result, null);
        TextView iconView = dialogView.findViewById(R.id.risk_result_icon);
        TextView badgeView = dialogView.findViewById(R.id.risk_result_badge);
        TextView titleView = dialogView.findViewById(R.id.risk_result_title);
        TextView messageView = dialogView.findViewById(R.id.risk_result_message);
        TextView sourceView = dialogView.findViewById(R.id.risk_result_source);
        TextView analysisTimeView = dialogView.findViewById(R.id.risk_result_analysis_time);
        TextView guardianNoticeView = dialogView.findViewById(R.id.risk_result_guardian_notice);
        final TextView guardianActionView = dialogView.findViewById(R.id.risk_result_action);
        final TextView closeView = dialogView.findViewById(R.id.risk_result_close);

        iconView.setText(R.string.risk_high_icon);
        iconView.setBackgroundResource(R.drawable.bg_risk_high_icon);
        iconView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        badgeView.setBackgroundResource(R.drawable.bg_risk_high_badge);
        badgeView.setTextColor(ContextCompat.getColor(this, R.color.risk_high));
        badgeView.setText(R.string.risk_level_high);
        titleView.setText(R.string.risk_high_title);
        titleView.setTextColor(ContextCompat.getColor(this, R.color.risk_high));
        messageView.setText(R.string.risk_high_message);
        if (sourceView != null) {
            sourceView.setText(getString(R.string.risk_result_source, getString(R.string.demo_call_risk_source)));
        }
        if (analysisTimeView != null) {
            analysisTimeView.setVisibility(View.GONE);
        }
        if (guardianNoticeView != null) {
            guardianNoticeView.setText(getString(R.string.demo_call_guardian_notice)
                    + "\n" + getString(R.string.demo_call_guardian_message));
            guardianNoticeView.setVisibility(View.VISIBLE);
        }
        guardianActionView.setVisibility(View.VISIBLE);
        guardianActionView.setText(R.string.risk_guardian_sent_named);
        guardianActionView.setEnabled(true);
        guardianActionView.setAlpha(1f);

        demoCallRiskResultDialog = new Dialog(this, R.style.MaterialDialogSheet);
        demoCallRiskResultDialog.setCancelable(true);
        demoCallRiskResultDialog.setContentView(dialogView);
        demoCallRiskResultDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                demoCallRiskResultDialog = null;
            }
        });
        guardianActionView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(MainActivity.this, R.string.risk_guardian_sent_named, Toast.LENGTH_SHORT).show();
            }
        });
        closeView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (demoCallRiskResultDialog != null) {
                    demoCallRiskResultDialog.dismiss();
                }
            }
        });
        demoCallRiskResultDialog.show();
        if (demoCallRiskResultDialog.getWindow() != null) {
            demoCallRiskResultDialog.getWindow().setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            demoCallRiskResultDialog.getWindow().setGravity(android.view.Gravity.CENTER);
        }
    }

    private void addDemoIncomingRecord() {
        long timestampSeconds = System.currentTimeMillis() / 1000;
        Contacts mockContact = createDemoRecord(
                getString(R.string.demo_incoming_record_name),
                getString(R.string.demo_call_banner_title),
                getString(R.string.demo_incoming_record_duration),
                getString(R.string.today),
                1,
                timestampSeconds,
                "demo_incoming__" + timestampSeconds + "__IN__2__MOCK__151"
        );
        demoIncomingMockRecords.add(mockContact);
        if (refreshlistenerobj != null) {
            refreshlistenerobj.refresh(true);
        }
        if (fr != null && fr.isAdded()) {
            fr.refresh(true);
        }
    }

    public static ArrayList<Contacts> getDemoIncomingMockRecords() {
        return new ArrayList<>(demoIncomingMockRecords);
    }

    public static ArrayList<Contacts> getDemoOutgoingMockRecords() {
        return new ArrayList<>(demoOutgoingMockRecords);
    }

    public static boolean isDemoMockRecord(Contacts contact) {
        if (contact == null || contact.getRecords() == null) {
            return false;
        }
        return contact.getRecords().startsWith("mock_seed__")
                || contact.getRecords().startsWith("demo_incoming__");
    }

    public static boolean removeDemoMockRecord(Contacts contact) {
        if (!isDemoMockRecord(contact)) {
            return false;
        }
        return removeDemoMockRecordFromList(demoIncomingMockRecords, contact)
                || removeDemoMockRecordFromList(demoOutgoingMockRecords, contact);
    }

    public static boolean removeDemoMockRecord(String recordKey) {
        if (recordKey == null || recordKey.trim().isEmpty()) {
            return false;
        }
        return removeDemoMockRecordFromList(demoIncomingMockRecords, recordKey)
                || removeDemoMockRecordFromList(demoOutgoingMockRecords, recordKey);
    }

    private void seedDemoCallHistory() {
        if (!demoIncomingMockRecords.isEmpty() || !demoOutgoingMockRecords.isEmpty()) {
            return;
        }

        long nowSeconds = System.currentTimeMillis() / 1000;

        demoIncomingMockRecords.add(createDemoRecord(
                "未知号码",
                "0755 8822 1133",
                "0:46",
                getString(R.string.today),
                1,
                nowSeconds - 4200,
                "mock_seed__in__01__MOCK__46"
        ));
        demoIncomingMockRecords.add(createDemoRecord(
                "快递客服",
                "400 820 7788",
                "4:18",
                getString(R.string.yesterday),
                2,
                nowSeconds - 86400 - 1500,
                "mock_seed__in__02__MOCK__258"
        ));
        demoIncomingMockRecords.add(createDemoRecord(
                "物业前台",
                "021 6600 1288",
                "7:05",
                "04/18/2026",
                0,
                nowSeconds - (3 * 86400) - 2400,
                "mock_seed__in__03__MOCK__425"
        ));

        demoOutgoingMockRecords.add(createDemoRecord(
                "银行客服",
                "95588",
                "1:12",
                getString(R.string.today),
                1,
                nowSeconds - 900,
                "mock_seed__out__01__MOCK__72"
        ));
        demoOutgoingMockRecords.add(createDemoRecord(
                "回拨核实",
                "010 8888 2233",
                "5:44",
                getString(R.string.today),
                1,
                nowSeconds - 7600,
                "mock_seed__out__02__MOCK__344"
        ));
        demoOutgoingMockRecords.add(createDemoRecord(
                "社区电话",
                "021 5566 9031",
                "3:27",
                getString(R.string.yesterday),
                2,
                nowSeconds - 86400 - 3200,
                "mock_seed__out__03__MOCK__207"
        ));
        demoOutgoingMockRecords.add(createDemoRecord(
                "售后回访",
                "400 100 6677",
                "9:08",
                "04/17/2026",
                0,
                nowSeconds - (4 * 86400) - 1800,
                "mock_seed__out__04__MOCK__548"
        ));
    }

    private static boolean removeDemoMockRecordFromList(ArrayList<Contacts> records, Contacts target) {
        for (int i = 0; i < records.size(); i++) {
            Contacts record = records.get(i);
            if (record.getTimestamp() == target.getTimestamp()
                    && TextUtils.equals(record.getRecords(), target.getRecords())) {
                records.remove(i);
                return true;
            }
        }
        return false;
    }

    private static boolean removeDemoMockRecordFromList(ArrayList<Contacts> records, String recordKey) {
        for (int i = 0; i < records.size(); i++) {
            Contacts record = records.get(i);
            if (TextUtils.equals(record.getRecords(), recordKey)) {
                records.remove(i);
                return true;
            }
        }
        return false;
    }

    private Contacts createDemoRecord(String name, String number, String duration, String date, int view, long timestampSeconds, String recordKey) {
        Contacts mockContact = new Contacts();
        mockContact.setName(name);
        mockContact.setNumber(number);
        mockContact.setTime(duration);
        mockContact.setDate(date);
        mockContact.setView(view);
        mockContact.setTimestamp(timestampSeconds);
        mockContact.setRecords(recordKey);
        int[] demoRiskStatuses = {
                Contacts.RISK_IDENTIFIED_SAFE,
                Contacts.RISK_IDENTIFIED_DANGER,
                Contacts.RISK_SUSPICIOUS
        };
        mockContact.setRiskStatus(demoRiskStatuses[(recordKey.hashCode() & Integer.MAX_VALUE) % demoRiskStatuses.length]);
        return mockContact;
    }



    private void changeColorOfStatusAndActionBar(int pageIndex) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (isElderMode) {
                applyHeaderColors(R.color.elder_header, R.color.elder_header_dark);
                applyRecordsThemeForMode();
                return;
            }
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
             switch (pageIndex) {
                case 0:
                    applyHeaderColors(R.color.incoming_header, R.color.incoming_header_dark);
                    break;
                case 1:
                    applyHeaderColors(R.color.outgoing_header, R.color.outgoing_header_dark);
                    break;
                default:
                    applyHeaderColors(R.color.colorPrimaryDark, R.color.smooth_red_dark);
                    break;
            }
        }
    }

    private void applyHeaderColors(int surfaceColorRes, int statusColorRes) {
        int surfaceColor = ContextCompat.getColor(this, surfaceColorRes);
        int appBarColor = ContextCompat.getColor(this, R.color.surface_card);
        int statusColor = ContextCompat.getColor(this, R.color.surface_bg);
        toolbar.setBackgroundColor(appBarColor);
        bg.setBackgroundColor(surfaceColor);
        if (appBar != null) {
            appBar.setBackgroundColor(appBarColor);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(statusColor);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
        tintToolbarIcons();
    }

    private void tintToolbarIcons() {
        if (toolbar == null) {
            return;
        }
        int tint = ContextCompat.getColor(this, R.color.text_primary);
        Drawable navigationIcon = toolbar.getNavigationIcon();
        if (navigationIcon != null) {
            Drawable wrappedNavigationIcon = DrawableCompat.wrap(navigationIcon.mutate());
            DrawableCompat.setTint(wrappedNavigationIcon, tint);
            toolbar.setNavigationIcon(wrappedNavigationIcon);
        }
        Drawable overflowIcon = toolbar.getOverflowIcon();
        if (overflowIcon != null) {
            Drawable wrappedOverflowIcon = DrawableCompat.wrap(overflowIcon.mutate());
            DrawableCompat.setTint(wrappedOverflowIcon, tint);
            toolbar.setOverflowIcon(wrappedOverflowIcon);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater=getMenuInflater();
        inflater.inflate(R.menu.menu_resourse_file,menu);
        int tint = ContextCompat.getColor(this, R.color.text_primary);
        for (int index = 0; index < menu.size(); index++) {
            MenuItem menuItem = menu.getItem(index);
            Drawable icon = menuItem.getIcon();
            if (icon != null) {
                Drawable wrappedIcon = DrawableCompat.wrap(icon.mutate());
                DrawableCompat.setTint(wrappedIcon, tint);
                menuItem.setIcon(wrappedIcon);
            }
        }
        SearchManager searchManager =
                (SearchManager) getSystemService(Context.SEARCH_SERVICE);
        mSearchView =
                (SearchView) menu.findItem(R.id.search).getActionView();
        mSearchView.setSearchableInfo(
                searchManager.getSearchableInfo(getComponentName()));
        mSearchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                mTextToBeSearched = newText;
                    queylistener2.Search_name2(newText+"");
                try {
                   queylistener3.Search_name3(newText+"");
                }catch (NullPointerException e){
                    e.printStackTrace();
                }

                if (currentSection == SECTION_RECORDS) {
                    if(!newText.isEmpty()){
                        tabsShell.setVisibility(View.GONE);
                    }else{
                        tabsShell.setVisibility(View.VISIBLE);
                    }
                }
                return true;
            }
        });
        return true;
    }
    public static void fetchSearchRecords() {
        if (queylistener != null) {
            queylistener.Search_name(mTextToBeSearched);
        }
        if (queylistener2 != null) {
            queylistener2.Search_name2(mTextToBeSearched);
        }
        if (queylistener3 != null) {
            queylistener3.Search_name3(mTextToBeSearched);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId()==R.id.setting){
            Intent intent= new Intent(MainActivity.this,SettingsActivity2.class);
            startActivity(intent);
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
            return;
        }
        if (uploadProcessingDialog != null && uploadProcessingDialog.isShowing()) {
            dismissUploadDialogs();
            return;
        }
        if (uploadRiskResultDialog != null && uploadRiskResultDialog.isShowing()) {
            dismissUploadDialogs();
            return;
        }
        if (isHeroDetailVisible) {
            hideHeroDetail();
            return;
        }
        if (isElderNewsArticleVisible) {
            showElderNewsOverview();
            return;
        }
        if (currentSection == SECTION_RECORDS && viewPager.getCurrentItem() > 0) {
            viewPager.setCurrentItem(viewPager.getCurrentItem()-1);
        } else if (currentSection != SECTION_SAFETY) {
            switchSection(SECTION_SAFETY, true);
        } else {
            super.onBackPressed();
        }
    }

    private class AsyncAdapter1 extends AsyncTask<Void, Integer, ArrayList<Contacts>> {

        @Override
        protected void onPostExecute(ArrayList<Contacts> contactses) {
            refreshlistenerobj.refresh(true);
            if (fr.isAdded()) {
                fr.refresh(true);
            }


            if (prefofsync.getBoolean("RED", true)) {
                bar.dismiss();
                SharedPreferences.Editor editor = prefofsync.edit();
                editor.putBoolean("RED", false);
                editor.apply();
                addAppToProtectedMode();
            }

           /* if (prefofsync.getBoolean("RED", true)) {
                SharedPreferences.Editor editor = prefofsync.edit();
                editor.putBoolean("RED", false);
                editor.apply();
            }*/
        }

        @Override
        protected ArrayList<Contacts> doInBackground(Void... voids) {
            ArrayList<Contacts> backphone = ContactProvider.getContacts(getApplicationContext());
            if (backphone != null) {
                storeToDatabase(backphone);
            }
            return backphone;
        }

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            SharedPreferences prefofsync = getSharedPreferences("SYNC", MODE_PRIVATE);
            if (prefofsync.getBoolean("RED", true)) {
                bar.show();
            }

        }
    }

    private void addAppToProtectedMode() {
        if ("huawei".equalsIgnoreCase(android.os.Build.MANUFACTURER) && !/*sp.getBoolean("protected",false)*/
                SharedPreferenceUtility.getProtectedModeStatus(getApplicationContext())) {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle(R.string.protected_mode_title).setMessage(R.string.add_to_protected_mode)
                    .setPositiveButton(R.string.add_to_protected_mode_positive, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int i) {
                            Intent intent = new Intent();
                            intent.setComponent(new ComponentName("com.huawei.systemmanager",
                                    "com.huawei.systemmanager.optimize.process.ProtectActivity"));
                            startActivity(intent);
                            // sp.edit().putBoolean("protected",true).commit();
                            SharedPreferenceUtility.putProtectedModeStatus(getApplicationContext());
                        }
                    }).setNegativeButton(R.string.add_to_protected_mode_negative, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int i) {
                    SharedPreferenceUtility.putProtectedModeStatus(getApplicationContext());
                }
            }).setCancelable(false).create().show();
        }
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if(Settings.canDrawOverlays(this)&&startService) {
                startService(new Intent(MainActivity.this, ButtonService.class));
            }
        }

        if (requestCode == REQUEST_PICK_UPLOAD_FILE && resultCode == Activity.RESULT_OK && data != null &&
                (data.getData() != null || data.getClipData() != null)) {
            cacheSelectedUploadFiles(data);
            startFakeUploadFlow();
        }

        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onAttachedToWindow() {
        Log.e("main","executing");
        startServices();

        super.onAttachedToWindow();
    }


    public void startServices() {
        if (!startService) {
            return;
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            startService(new Intent(MainActivity.this, ButtonService.class));
        } else {
            if (Settings.canDrawOverlays(this)) {
                startService(new Intent(MainActivity.this, ButtonService.class));
            } else {
                askPermission();
                Toast.makeText(this, getString(R.string.system_alert_permission_required), Toast.LENGTH_SHORT).show();
            }
        }
    }


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.setting) {
            Intent intent= new Intent(MainActivity.this,SettingsActivity2.class);
            startActivity(intent);
        } else if (id == R.id.fav) {
            Intent intent= new Intent(MainActivity.this,Favourite.class);
            intent.putStringArrayListExtra("RECORD",recordinglist);
            startActivity(intent);
        } else if (id == R.id.updatecontact) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && checkSelfPermission(Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.READ_CONTACTS}, PERMISSIONS_REQUEST_READ_CONTACTS);

            } else {

                //Toast.makeText(MainActivity.this, "Contact Database Updated.", Toast.LENGTH_LONG).show();

            }

        } else if (id == R.id.nav_share) {
            Intent sharingIntent = new Intent(android.content.Intent.ACTION_SEND);
            sharingIntent.setType("text/plain");
            String shareBody = getString(R.string.share_app_body, getApplicationContext().getPackageName());
            sharingIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, getString(R.string.share_app_subject));
            sharingIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
            startActivity(Intent.createChooser(sharingIntent, getString(R.string.share_via)));
        }else if (id == R.id.rate_us) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getApplicationContext().getPackageName())));
        }else if(id==R.id.recording_issue){
            Intent intent= new Intent(MainActivity.this,Recording_issue.class);
            startActivity(intent);
        }
        // support
//        else if (id == R.id.action_call) {
//            AppUtils.makePhoneCall(mActivity, Constant.CALL_NUMBER);
//        } else if (id == R.id.action_message) {
//            AppUtils.sendSMS(mActivity, Constant.CALL_NUMBER, Constant.SMS_TEXT);
         else if (id == R.id.tutorial) {
            startActivity(new Intent(MainActivity.this,TutorialActivity.class));
        }
        else if (id == R.id.action_email) {
            AppUtils.sendEmail(mActivity, Constant.EMAIL_ADDRESS, Constant.EMAIL_SUBJECT, Constant.EMAIL_BODY);
        }

        // others
        else if (id == R.id.action_rate_app) {
            AppUtils.rateThisApp(mActivity); // this feature will only work after publish the app
        } else if (id == R.id.action_exit) {
            AppUtils.appClosePrompt(mActivity);
        }





        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }
    public static  void setQueylistener(querySearch quey){
        queylistener=quey;
    }
    public interface querySearch{
        public void Search_name(String name1);
    }
    public static  void setQueylistener2(querySearch2 quey1){
        queylistener2=quey1;
    }
    public interface querySearch2{
        public void Search_name2(String name1);
    }
    public static  void setQueylistener3(querySearch3 quey3){
        queylistener3=quey3;
    }
    public interface querySearch3{
        public void Search_name3(String name1);
    }


    private  boolean checkAndRequestPermissions() {

        List<String> listPermissionsNeeded = new ArrayList<>();
        listPermissionsNeeded.clear();
        int recordaudio=ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO);//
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
                }
            }
            break;
            case PERMISSIONS_REQUEST_READ_CONTACTS:
                   //  phoneContacts=ContactProvider.getContacts(getApplicationContext());
                  //  storeToDatabase(phoneContacts);
                updatePermissionToggles();
                break;
            case PERMISSIONS_REQUEST_PHONE:
                updatePermissionToggles();
                break;
        }
    }



    private void admobbanner(){

        if (Internetconnection.checkConnection(this)) {

            AdView mAdMobAdView = (AdView) findViewById(R.id.admob_adview);
            AdRequest adRequest = new AdRequest.Builder()
                    .build();
            mAdMobAdView.loadAd(adRequest);
            final InterstitialAd mInterstitial = new InterstitialAd(this);
            mInterstitial.setAdUnitId(getString(R.string.interstitial_ad_unit));
            mInterstitial.loadAd(new AdRequest.Builder().build());
            mInterstitial.setAdListener(new AdListener() {
                @Override
                        public void onAdLoaded() {
                            // TODO Auto-generated method stub
                            super.onAdLoaded();
                            if (mInterstitial.isLoaded()&&shouldLoad) {
                                mInterstitial.show();
                                shouldLoad = false;
                            }
                        }

                @Override
                public void onAdClosed() {
                    mInterstitial.loadAd(new AdRequest.Builder().build());
                    super.onAdClosed();
                }
            });

        } else {
            AdView mAdMobAdView = (AdView) findViewById(R.id.admob_adview);
            mAdMobAdView.setVisibility(View.GONE);
        }

    }

    public static void setrefreshlistener(refreshstener quey3) {
        refreshlistenerobj = quey3;
    }

    private void tintNavigationSectionHeaders(NavigationView navigationView) {
        int headerColor = ContextCompat.getColor(this, R.color.text_secondary);
        Menu menu = navigationView.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            CharSequence title = item.getTitle();
            if (title == null) {
                continue;
            }
            SpannableString styledTitle = new SpannableString(title);
            styledTitle.setSpan(new ForegroundColorSpan(headerColor), 0, styledTitle.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            item.setTitle(styledTitle);
        }
    }

    private void applyNavigationDrawerInsets(final NavigationView navigationView) {
        final int paddingStart = navigationView.getPaddingStart();
        final int paddingTop = navigationView.getPaddingTop();
        final int paddingEnd = navigationView.getPaddingEnd();
        final int paddingBottom = navigationView.getPaddingBottom();
        final int extraTopSpacing = getResources().getDimensionPixelSize(R.dimen.space_sm);
        ViewCompat.setOnApplyWindowInsetsListener(navigationView, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View view, WindowInsetsCompat windowInsets) {
                int topInset = windowInsets.getSystemWindowInsetTop();
                view.setPadding(
                        paddingStart,
                        paddingTop + topInset + extraTopSpacing,
                        paddingEnd,
                        paddingBottom
                );
                return windowInsets;
            }
        });
        ViewCompat.requestApplyInsets(navigationView);
    }

    public interface refreshstener {
        public void refresh(boolean b);
    }

    public boolean setSearchQuery() {
        if (!(mSearchView.getQuery().toString().trim().equalsIgnoreCase(""))) {
            if (queylistener != null) {
                queylistener.Search_name(mSearchView.getQuery() + "");
            }
            if (queylistener2 != null) {
                queylistener2.Search_name2(mSearchView.getQuery() + "");
            }
            if (queylistener3 != null) {
                queylistener3.Search_name3(mSearchView.getQuery() + "");
            }
            return true;
        }
        return false;
    }



    @Override
    public void onResume() {
        super.onResume();
        Constant.sIS_FROM_ANOTHER_ACTIVITY = false;
        Constant.sFROM_MAIN_TO_ACTIVITY = false;
        updatePermissionToggles();
        switchSection(currentSection, false);


    }
    @Override
    protected void onPause() {
        super.onPause();
        uiHandler.removeCallbacks(hideDemoCallBannerRunnable);
        hideDemoCallBanner();
    }

    private void stopTimer(){
        if(mTimer1 != null){
            mTimer1.cancel();
            mTimer1.purge();
        }
    }

    private void startTimer(){
        mTimer1 = new Timer();
        mTt1 = new TimerTask() {
            public void run() {
                mTimerHandler.post(new Runnable() {
                    public void run(){
                        shouldLoad = true;
                    }
                });
            }
        };

        mTimer1.schedule(mTt1, 1, 10000);
    }

    @Override
    protected void onDestroy() {
        dismissUploadDialogs();
        uiHandler.removeCallbacks(hideDemoCallBannerRunnable);
        uiHandler.removeCallbacks(elderNewsProgressRunnable);
        try {
            stopTimer();
        }catch (Exception e){
            e.printStackTrace();
        }
        super.onDestroy();
    }
}
