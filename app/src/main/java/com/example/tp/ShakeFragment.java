package com.example.tp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class ShakeFragment extends Fragment implements SensorEventListener {

    private static final float SHAKE_THRESHOLD_G = 2.2f;
    private static final int MIN_SHAKE_INTERVAL_MS = 600;

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private CardView cardShake;
    private TextView tvShakeCount;
    private TextView tvCurrentForce;
    private ProgressBar pbForce;

    private int shakeCount = 0;
    private long lastShakeTime = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shake, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardShake = view.findViewById(R.id.cardShake);
        tvShakeCount = view.findViewById(R.id.tvShakeCount);
        tvCurrentForce = view.findViewById(R.id.tvCurrentForce);
        pbForce = view.findViewById(R.id.pbForce);

        view.findViewById(R.id.btnResetShake).setOnClickListener(v -> {
            shakeCount = 0;
            updateCountDisplay();
        });

        Context context = requireContext();
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        updateCountDisplay();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null || event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        float gX = x / SensorManager.GRAVITY_EARTH;
        float gY = y / SensorManager.GRAVITY_EARTH;
        float gZ = z / SensorManager.GRAVITY_EARTH;

        double gForce = Math.sqrt(gX * gX + gY * gY + gZ * gZ);

        tvCurrentForce.setText(getString(R.string.shake_force_format, gForce));
        pbForce.setProgress(Math.min(50, (int) (gForce * 10)));

        long currentTime = System.currentTimeMillis();
        if (gForce > SHAKE_THRESHOLD_G) {
            if (currentTime - lastShakeTime > MIN_SHAKE_INTERVAL_MS) {
                lastShakeTime = currentTime;
                shakeCount++;
                updateCountDisplay();
                triggerShakeEffect();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private void updateCountDisplay() {
        tvShakeCount.setText(getString(R.string.shake_count_format, shakeCount));
    }

    @SuppressWarnings("deprecation")
    private void triggerShakeEffect() {
        Context context = getContext();
        if (context == null) return;

        Toast.makeText(context, R.string.shake_detected_toast, Toast.LENGTH_SHORT).show();

        cardShake.animate()
                .scaleX(1.05f)
                .scaleY(1.05f)
                .setDuration(120)
                .withEndAction(() -> cardShake.animate()
                        .scaleX(1.0f)
                        .scaleY(1.0f)
                        .setDuration(120)
                        .start())
                .start();

        try {
            Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE));
                } else {
                    vibrator.vibrate(150);
                }
            }
        } catch (Exception ignored) {
        }
    }
}