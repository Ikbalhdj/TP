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
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.Locale;

public class SensorDetailBottomSheetDialog extends BottomSheetDialogFragment implements SensorEventListener {

    private static final String ARG_SENSOR_TYPE = "sensor_type";

    public static SensorDetailBottomSheetDialog newInstance(int sensorType) {
        SensorDetailBottomSheetDialog fragment = new SensorDetailBottomSheetDialog();
        Bundle args = new Bundle();
        args.putInt(ARG_SENSOR_TYPE, sensorType);
        fragment.setArguments(args);
        return fragment;
    }

    private SensorManager sensorManager;
    private Sensor targetSensor;

    private TextView tvDetailTitle;
    private TextView tvDetailSubtitle;
    private TextView tvDetailAccuracy;
    private TextView tvLiveValues;
    private TextView tvDetailVendor;
    private TextView tvDetailPower;
    private TextView tvDetailMaxRange;
    private TextView tvDetailResolution;
    private TextView tvDetailMinDelay;
    private ProgressBar pbValue1;
    private ProgressBar pbValue2;
    private ProgressBar pbValue3;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_sensor_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvDetailTitle = view.findViewById(R.id.tvDetailTitle);
        tvDetailSubtitle = view.findViewById(R.id.tvDetailSubtitle);
        tvDetailAccuracy = view.findViewById(R.id.tvDetailAccuracy);
        tvLiveValues = view.findViewById(R.id.tvLiveValues);
        tvDetailVendor = view.findViewById(R.id.tvDetailVendor);
        tvDetailPower = view.findViewById(R.id.tvDetailPower);
        tvDetailMaxRange = view.findViewById(R.id.tvDetailMaxRange);
        tvDetailResolution = view.findViewById(R.id.tvDetailResolution);
        tvDetailMinDelay = view.findViewById(R.id.tvDetailMinDelay);
        pbValue1 = view.findViewById(R.id.pbValue1);
        pbValue2 = view.findViewById(R.id.pbValue2);
        pbValue3 = view.findViewById(R.id.pbValue3);

        view.findViewById(R.id.btnCloseDetail).setOnClickListener(v -> dismiss());

        Context context = requireContext();
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        int sensorType = getArguments() != null ? getArguments().getInt(ARG_SENSOR_TYPE, -1) : -1;
        if (sensorManager != null && sensorType != -1) {
            targetSensor = sensorManager.getDefaultSensor(sensorType);
        }

        if (targetSensor != null) {
            tvDetailTitle.setText(targetSensor.getName());
            tvDetailSubtitle.setText(context.getString(R.string.type_format, targetSensor.getType(), getTypeName(targetSensor.getType())));
            tvDetailVendor.setText(context.getString(R.string.vendor_prefix, targetSensor.getVendor()));
            tvDetailPower.setText(String.format(Locale.US, "Power: %.3f mA", targetSensor.getPower()));
            tvDetailMaxRange.setText(String.format(Locale.US, "Max Range: %.2f", targetSensor.getMaximumRange()));
            tvDetailResolution.setText(String.format(Locale.US, "Resolution: %.5f", targetSensor.getResolution()));
            tvDetailMinDelay.setText(context.getString(R.string.delay_format, targetSensor.getMinDelay()));
            tvLiveValues.setText("Waiting for sensor readings...");
        } else {
            tvDetailTitle.setText("Sensor Not Available");
            tvLiveValues.setText("Unable to attach listener for this sensor.");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null && targetSensor != null) {
            sensorManager.registerListener(this, targetSensor, SensorManager.SENSOR_DELAY_UI);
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
        if (event == null || event.values == null || event.values.length == 0) return;

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < event.values.length; i++) {
            sb.append(String.format(Locale.US, "Val[%d]: %8.3f\n", i, event.values[i]));
        }
        tvLiveValues.setText(sb.toString().trim());

        if (event.values.length > 0) {
            pbValue1.setVisibility(View.VISIBLE);
            int val1 = Math.min(100, Math.max(0, (int) (Math.abs(event.values[0]) * 5)));
            pbValue1.setProgress(val1);
        } else {
            pbValue1.setVisibility(View.GONE);
        }

        if (event.values.length > 1) {
            pbValue2.setVisibility(View.VISIBLE);
            int val2 = Math.min(100, Math.max(0, (int) (Math.abs(event.values[1]) * 5)));
            pbValue2.setProgress(val2);
        } else {
            pbValue2.setVisibility(View.GONE);
        }

        if (event.values.length > 2) {
            pbValue3.setVisibility(View.VISIBLE);
            int val3 = Math.min(100, Math.max(0, (int) (Math.abs(event.values[2]) * 5)));
            pbValue3.setProgress(val3);
        } else {
            pbValue3.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String accuracyText;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:
                accuracyText = getString(R.string.accuracy_high);
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM:
                accuracyText = getString(R.string.accuracy_medium);
                break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:
                accuracyText = getString(R.string.accuracy_low);
                break;
            default:
                accuracyText = getString(R.string.accuracy_unreliable);
                break;
        }
        tvDetailAccuracy.setText(getString(R.string.accuracy_title, accuracyText));
    }

    private String getTypeName(int type) {
        switch (type) {
            case Sensor.TYPE_ACCELEROMETER:
                return "Accelerometer";
            case Sensor.TYPE_MAGNETIC_FIELD:
                return "Magnetic Field";
            case Sensor.TYPE_GYROSCOPE:
                return "Gyroscope";
            case Sensor.TYPE_LIGHT:
                return "Light";
            case Sensor.TYPE_PRESSURE:
                return "Pressure";
            case Sensor.TYPE_TEMPERATURE:
            case Sensor.TYPE_AMBIENT_TEMPERATURE:
                return "Ambient Temperature";
            case Sensor.TYPE_PROXIMITY:
                return "Proximity";
            case Sensor.TYPE_GRAVITY:
                return "Gravity";
            case Sensor.TYPE_LINEAR_ACCELERATION:
                return "Linear Acceleration";
            case Sensor.TYPE_ROTATION_VECTOR:
                return "Rotation Vector";
            case Sensor.TYPE_STEP_COUNTER:
                return "Step Counter";
            default:
                return "Custom Sensor";
        }
    }
}