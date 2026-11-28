package com.shaikhutech.callrecorder.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import com.shaikhutech.callrecorder.R;

public class HeroCarouselAdapter extends PagerAdapter {
    private static final int LOOP_COUNT = 1000;
    private OnHeroClickListener onHeroClickListener;

    public static class HeroItem {
        public final int badgeRes;
        public final int titleRes;
        public final int subtitleRes;
        public final int primaryChipRes;
        public final int secondaryChipRes;
        public final int metricLabelRes;
        public final int metricValueRes;

        public HeroItem(int badgeRes, int titleRes, int subtitleRes, int primaryChipRes,
                        int secondaryChipRes, int metricLabelRes, int metricValueRes) {
            this.badgeRes = badgeRes;
            this.titleRes = titleRes;
            this.subtitleRes = subtitleRes;
            this.primaryChipRes = primaryChipRes;
            this.secondaryChipRes = secondaryChipRes;
            this.metricLabelRes = metricLabelRes;
            this.metricValueRes = metricValueRes;
        }
    }

    public interface OnHeroClickListener {
        void onHeroClick(View sourceView, HeroItem item);
    }

    private final LayoutInflater inflater;
    private final HeroItem[] items;

    public HeroCarouselAdapter(Context context, HeroItem[] items) {
        this.inflater = LayoutInflater.from(context);
        this.items = items;
    }

    @Override
    public int getCount() {
        if (items.length <= 1) {
            return items.length;
        }
        return items.length * LOOP_COUNT;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        View view = inflater.inflate(R.layout.item_hero_carousel, container, false);
        final HeroItem item = items[getRealPosition(position)];

        bind(view, R.id.hero_badge, item.badgeRes);
        bind(view, R.id.hero_title, item.titleRes);
        bind(view, R.id.hero_subtitle, item.subtitleRes);
        bind(view, R.id.hero_chip_primary, item.primaryChipRes);
        bind(view, R.id.hero_chip_secondary, item.secondaryChipRes);
        View clickTarget = view.findViewById(R.id.hero_card);
        if (clickTarget == null) {
            clickTarget = view;
        }
        final View finalClickTarget = clickTarget;
        clickTarget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onHeroClickListener != null) {
                    onHeroClickListener.onHeroClick(finalClickTarget, item);
                }
            }
        });

        container.addView(view);
        return view;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }

    private void bind(View root, int viewId, int textRes) {
        TextView textView = root.findViewById(viewId);
        if (textView != null) {
            textView.setText(textRes);
        }
    }

    public int getRealPosition(int position) {
        if (items.length == 0) {
            return 0;
        }
        return position % items.length;
    }

    public int getStartPosition() {
        if (items.length == 0) {
            return 0;
        }
        int mid = getCount() / 2;
        return mid - (mid % items.length);
    }

    public void setOnHeroClickListener(OnHeroClickListener onHeroClickListener) {
        this.onHeroClickListener = onHeroClickListener;
    }
}
