package com.shaikhutech.callrecorder.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.shaikhutech.callrecorder.R;

public class UploadTypeCardView extends LinearLayout {
    private final LinearLayout contentView;
    private final View iconContainer;
    private final ImageView iconView;
    private final TextView titleView;
    private final TextView descriptionView;
    private String uploadType;

    public UploadTypeCardView(Context context) {
        this(context, null);
    }

    public UploadTypeCardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        LayoutInflater.from(context).inflate(R.layout.view_upload_type_card, this, true);
        contentView = findViewById(R.id.upload_type_card_content);
        iconView = findViewById(R.id.upload_type_icon);
        iconContainer = iconView != null && iconView.getParent() instanceof View
                ? (View) iconView.getParent()
                : null;
        titleView = findViewById(R.id.upload_type_title);
        descriptionView = findViewById(R.id.upload_type_description);
    }

    public void bind(String type, @DrawableRes int iconRes, @StringRes int titleRes,
                     @StringRes int descriptionRes, OnClickListener listener) {
        uploadType = type;
        iconView.setImageResource(iconRes);
        iconView.setColorFilter(ContextCompat.getColor(getContext(), R.color.colorPrimary));
        titleView.setText(titleRes);
        descriptionView.setText(descriptionRes);
        contentView.setOnClickListener(listener);
        setOnClickListener(listener);
    }

    public void setElderTheme(boolean elderTheme) {
        contentView.setBackgroundResource(elderTheme
                ? R.drawable.bg_elder_upload_type_card
                : R.drawable.bg_upload_type_card);
        if (iconContainer != null) {
            iconContainer.setBackgroundResource(elderTheme
                    ? R.drawable.bg_elder_upload_type_icon
                    : R.drawable.bg_upload_type_icon);
        }
        iconView.setColorFilter(ContextCompat.getColor(getContext(), elderTheme
                ? R.color.elder_primary
                : R.color.colorPrimary));
    }

    public String getUploadType() {
        return uploadType;
    }
}
