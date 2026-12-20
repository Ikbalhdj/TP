package com.example.tp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class CompassView extends View {

    private Paint dialPaint;
    private Paint borderPaint;
    private Paint tickPaint;
    private Paint textPaint;
    private Paint needleNorthPaint;
    private Paint needleSouthPaint;
    private Paint centerCapPaint;
    private Path northNeedlePath;
    private Path southNeedlePath;

    private float azimuth = 0f;

    public CompassView(Context context) {
        super(context);
        init(context);
    }

    public CompassView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CompassView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        dialPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dialPaint.setStyle(Paint.Style.FILL);
        dialPaint.setColor(ContextCompat.getColor(context, R.color.surface_variant));

        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(6f);
        borderPaint.setColor(ContextCompat.getColor(context, R.color.primary));

        tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tickPaint.setStyle(Paint.Style.STROKE);
        tickPaint.setStrokeWidth(3f);
        tickPaint.setColor(ContextCompat.getColor(context, R.color.text_secondary));

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(36f);
        textPaint.setFakeBoldText(true);
        textPaint.setColor(ContextCompat.getColor(context, R.color.text_primary));

        needleNorthPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        needleNorthPaint.setStyle(Paint.Style.FILL);
        needleNorthPaint.setColor(ContextCompat.getColor(context, R.color.compass_needle_north));

        needleSouthPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        needleSouthPaint.setStyle(Paint.Style.FILL);
        needleSouthPaint.setColor(ContextCompat.getColor(context, R.color.compass_needle_south));

        centerCapPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerCapPaint.setStyle(Paint.Style.FILL);
        centerCapPaint.setColor(Color.WHITE);

        northNeedlePath = new Path();
        southNeedlePath = new Path();
    }

    public void setAzimuth(float azimuth) {
        this.azimuth = azimuth;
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
        float radius = Math.min(centerX, centerY) - 12f;

        canvas.drawCircle(centerX, centerY, radius, dialPaint);
        canvas.drawCircle(centerX, centerY, radius, borderPaint);

        canvas.save();
        canvas.rotate(-azimuth, centerX, centerY);

        for (int i = 0; i < 360; i += 30) {
            float tickLength = (i % 90 == 0) ? 20f : 10f;
            canvas.drawLine(centerX, centerY - radius, centerX, centerY - radius + tickLength, tickPaint);
            canvas.rotate(30, centerX, centerY);
        }

        float textY = centerY - radius + 48f;
        textPaint.setColor(ContextCompat.getColor(getContext(), R.color.compass_needle_north));
        canvas.drawText("N", centerX, textY, textPaint);

        textPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_primary));
        canvas.drawText("S", centerX, centerY + radius - 24f, textPaint);
        canvas.drawText("E", centerX + radius - 36f, centerY + 12f, textPaint);
        canvas.drawText("W", centerX - radius + 36f, centerY + 12f, textPaint);

        northNeedlePath.reset();
        northNeedlePath.moveTo(centerX, centerY - radius + 55f);
        northNeedlePath.lineTo(centerX - 16f, centerY);
        northNeedlePath.lineTo(centerX + 16f, centerY);
        northNeedlePath.close();
        canvas.drawPath(northNeedlePath, needleNorthPaint);

        southNeedlePath.reset();
        southNeedlePath.moveTo(centerX, centerY + radius - 55f);
        southNeedlePath.lineTo(centerX - 16f, centerY);
        southNeedlePath.lineTo(centerX + 16f, centerY);
        southNeedlePath.close();
        canvas.drawPath(southNeedlePath, needleSouthPaint);

        canvas.drawCircle(centerX, centerY, 14f, centerCapPaint);
        canvas.drawCircle(centerX, centerY, 8f, borderPaint);

        canvas.restore();
    }
}