package com.shaikhutech.callrecorder.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.shaikhutech.callrecorder.R;

public class CurvedBottomBarBackgroundView extends View {
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    private float notchCenterX = -1f;
    private float topInset;
    private float cornerRadius;
    private float notchRadius;
    private float curveWidth;
    private float notchDepth;
    private ValueAnimator animator;

    public CurvedBottomBarBackgroundView(Context context) {
        super(context);
        init();
    }

    public CurvedBottomBarBackgroundView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CurvedBottomBarBackgroundView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(ContextCompat.getColor(getContext(), R.color.bottom_nav_surface));

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(dp(0.6f));
        strokePaint.setColor(ContextCompat.getColor(getContext(), R.color.bottom_nav_stroke));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        topInset = dp(8);
        cornerRadius = dp(22);
        notchRadius = dp(24);
        curveWidth = dp(24);
        notchDepth = dp(18);
        if (notchCenterX < 0f) {
            notchCenterX = w / 2f;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        float leftCurveStart = Math.max(cornerRadius, notchCenterX - notchRadius - curveWidth);
        float rightCurveEnd = Math.min(width - cornerRadius, notchCenterX + notchRadius + curveWidth);
        float notchBottomY = topInset + notchDepth;

        path.reset();
        path.moveTo(0, height);
        path.lineTo(0, topInset + cornerRadius);
        path.quadTo(0, topInset, cornerRadius, topInset);
        path.lineTo(leftCurveStart, topInset);
        path.cubicTo(
                notchCenterX - notchRadius, topInset,
                notchCenterX - notchRadius + dp(6), notchBottomY,
                notchCenterX, notchBottomY
        );
        path.cubicTo(
                notchCenterX + notchRadius - dp(6), notchBottomY,
                notchCenterX + notchRadius, topInset,
                rightCurveEnd, topInset
        );
        path.lineTo(width - cornerRadius, topInset);
        path.quadTo(width, topInset, width, topInset + cornerRadius);
        path.lineTo(width, height);
        path.close();

        canvas.drawPath(path, fillPaint);
        canvas.drawPath(path, strokePaint);
    }

    public void setNotchCenterX(float targetCenterX, boolean animate) {
        if (animate) {
            if (animator != null) {
                animator.cancel();
            }
            animator = ValueAnimator.ofFloat(notchCenterX, targetCenterX);
            animator.setDuration(320);
            animator.setInterpolator(new AccelerateDecelerateInterpolator());
            animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator valueAnimator) {
                    notchCenterX = (float) valueAnimator.getAnimatedValue();
                    invalidate();
                }
            });
            animator.start();
        } else {
            notchCenterX = targetCenterX;
            invalidate();
        }
    }

    public void setColors(int fillColor, int strokeColor) {
        fillPaint.setColor(fillColor);
        strokePaint.setColor(strokeColor);
        invalidate();
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
