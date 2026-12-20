package com.example.tp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

public class ToolsFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private CompassView compassView;
    private SpiritLevelView spiritLevelView;
    private TextView tvAzimuth;
    private TextView tvPitch;
    private TextView tvRoll;
    private TextView tvLevelStatus;

    private final float[] gravity = new float[3];
    private final float[] geomagnetic = new float[3];
    private final float[] rotationMatrix = new float[9];
    private final float[] orientation = new float[3];

    private boolean hasGravity = false;
    private boolean hasGeomagnetic = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_tools, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        compassView = view.findViewById(R.id.compassView);
        spiritLevelView = view.findViewById(R.id.spiritLevelView);
        tvAzimuth = view.findViewById(R.id.tvAzimuth);
        tvPitch = view.findViewById(R.id.tvPitch);
        tvRoll = view.findViewById(R.id.tvRoll);
        tvLevelStatus = view.findViewById(R.id.tvLevelStatus);

        Context context = requireContext();
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null) {
            if (accelerometer != null) {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
            }
            if (magnetometer != null) {
                sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
            }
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
        if (event == null || event.values == null) return;

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravity, 0, event.values.length);
            hasGravity = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, geomagnetic, 0, event.values.length);
            hasGeomagnetic = true;
        }

        if (hasGravity && hasGeomagnetic) {
            boolean success = SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic);
            if (success) {
                SensorManager.getOrientation(rotationMatrix, orientation);

                float azimuthRad = orientation[0];
                float pitchRad = orientation[1];
                float rollRad = orientation[2];

                float azimuthDeg = (float) Math.toDegrees(azimuthRad);
                if (azimuthDeg < 0) azimuthDeg += 360f;

                float pitchDeg = (float) Math.toDegrees(pitchRad);
                float rollDeg = (float) Math.toDegrees(rollRad);

                compassView.setAzimuth(azimuthDeg);
                spiritLevelView.setAngles(pitchDeg, rollDeg);

                int bearing = Math.round(azimuthDeg);
                String direction = getCardinalDirection(bearing);
                tvAzimuth.setText(getString(R.string.azimuth_format, bearing, direction));

                tvPitch.setText(getString(R.string.pitch_format, pitchDeg));
                tvRoll.setText(getString(R.string.roll_format, rollDeg));

                boolean isCentered = Math.abs(pitchDeg) < 3.0f && Math.abs(rollDeg) < 3.0f;
                if (isCentered) {
                    tvLevelStatus.setText(R.string.level_status_centered);
                    tvLevelStatus.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.bg_badge_active));
                    tvLevelStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_active_text));
                } else {
                    tvLevelStatus.setText(R.string.level_status_tilted);
                    tvLevelStatus.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.bg_badge_inactive));
                    tvLevelStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_inactive_text));
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    private String getCardinalDirection(int azimuth) {
        if (azimuth >= 337.5 || azimuth < 22.5) return "N";
        if (azimuth >= 22.5 && azimuth < 67.5) return "NE";
        if (azimuth >= 67.5 && azimuth < 112.5) return "E";
        if (azimuth >= 112.5 && azimuth < 157.5) return "SE";
        if (azimuth >= 157.5 && azimuth < 202.5) return "S";
        if (azimuth >= 202.5 && azimuth < 247.5) return "SW";
        if (azimuth >= 247.5 && azimuth < 292.5) return "W";
        if (azimuth >= 292.5 && azimuth < 337.5) return "NW";
        return "N";
    }
}