package com.shaikhutech.callrecorder.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import com.shaikhutech.callrecorder.R;
import com.squareup.picasso.Picasso;

public class LearningCourseCardView extends LinearLayout {
    private final ImageView coverView;
    private final TextView tagView;
    private final TextView titleView;
    private final TextView descriptionView;
    private final TextView metaView;

    public LearningCourseCardView(Context context) {
        this(context, null);
    }

    public LearningCourseCardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        LayoutInflater.from(context).inflate(R.layout.view_learning_course_card, this, true);
        coverView = findViewById(R.id.learning_course_cover);
        tagView = findViewById(R.id.learning_course_tag);
        titleView = findViewById(R.id.learning_course_title);
        descriptionView = findViewById(R.id.learning_course_description);
        metaView = findViewById(R.id.learning_course_meta);
    }

    public void bind(@DrawableRes int coverRes, String category, String title, String description, String meta) {
        Picasso.with(getContext())
                .load(coverRes)
                .resize(232, 224)
                .centerCrop()
                .into(coverView);
        tagView.setText(category);
        titleView.setText(title);
        descriptionView.setText(description);
        metaView.setText(meta);
    }
}
