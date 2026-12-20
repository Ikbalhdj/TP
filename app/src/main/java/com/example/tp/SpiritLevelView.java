package com.example.tp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class SpiritLevelView extends View {

    private Paint backgroundPaint;
    private Paint ringPaint;
    private Paint targetRingPaint;
    private Paint crosshairPaint;
    private Paint bubblePaint;

    private float pitch = 0f;
    private float roll = 0f;

    public SpiritLevelView(Context context) {
        super(context);
        init(context);
    }

    public SpiritLevelView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SpiritLevelView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        backgroundPaint.setStyle(Paint.Style.FILL);
        backgroundPaint.setColor(ContextCompat.getColor(context, R.color.surface_variant));

        ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(4f);
        ringPaint.setColor(ContextCompat.getColor(context, R.color.primary));

        targetRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        targetRingPaint.setStyle(Paint.Style.STROKE);
        targetRingPaint.setStrokeWidth(6f);
        targetRingPaint.setColor(ContextCompat.getColor(context, R.color.level_target));

        crosshairPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        crosshairPaint.setStyle(Paint.Style.STROKE);
        crosshairPaint.setStrokeWidth(2f);
        crosshairPaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));

        bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubblePaint.setStyle(Paint.Style.FILL);
        bubblePaint.setColor(ContextCompat.getColor(context, R.color.level_bubble));
    }

    public void setAngles(float pitch, float roll) {
        this.pitch = pitch;
        this.roll = roll;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        if (width == 0 || height == 0) return;

        float centerX = width / 2f;
        float centerY = height / 2f;
        float maxRadius = Math.min(centerX, centerY) - 12f;
        float targetRadius = maxRadius * 0.25f;

        canvas.drawCircle(centerX, centerY, maxRadius, backgroundPaint);
        canvas.drawCircle(centerX, centerY, maxRadius, ringPaint);
        canvas.drawCircle(centerX, centerY, maxRadius * 0.6f, ringPaint);
        canvas.drawCircle(centerX, centerY, targetRadius, targetRingPaint);

        canvas.drawLine(centerX - maxRadius, centerY, centerX + maxRadius, centerY, crosshairPaint);
        canvas.drawLine(centerX, centerY - maxRadius, centerX, centerY + maxRadius, crosshairPaint);

        float maxAngle = 45f;
        float clampedRoll = Math.max(-maxAngle, Math.min(maxAngle, roll));
        float clampedPitch = Math.max(-maxAngle, Math.min(maxAngle, pitch));

        float maxOffset = maxRadius - 20f;
        float bubbleX = centerX + (clampedRoll / maxAngle) * maxOffset;
        float bubbleY = centerY + (clampedPitch / maxAngle) * maxOffset;

        boolean isCentered = Math.abs(pitch) < 3f && Math.abs(roll) < 3f;
        if (isCentered) {
            bubblePaint.setColor(ContextCompat.getColor(getContext(), R.color.level_target));
        } else {
            bubblePaint.setColor(ContextCompat.getColor(getContext(), R.color.level_bubble));
        }

        canvas.drawCircle(bubbleX, bubbleY, 20f, bubblePaint);
    }
}