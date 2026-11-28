package com.shaikhutech.callrecorder.Transformer;

import android.view.View;

import androidx.viewpager.widget.ViewPager;

public class HeroCarouselPageTransformer implements ViewPager.PageTransformer {
    @Override
    public void transformPage(View page, float position) {
        float absPosition = Math.abs(position);
        float scale = 0.88f + ((1f - Math.min(absPosition, 1f)) * 0.12f);
        float alpha = 0.55f + ((1f - Math.min(absPosition, 1f)) * 0.45f);

        page.setScaleY(scale);
        page.setScaleX(scale);
        page.setAlpha(alpha);
        page.setTranslationX(0f);
    }
}
