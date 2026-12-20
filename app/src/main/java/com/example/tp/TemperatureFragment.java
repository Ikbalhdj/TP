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
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class TemperatureFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor tempSensor;

    private CardView cardAvailable;
    private CardView cardUnavailable;
    private TextView tvTempCelsius;
    private TextView tvTempFahrenheit;
    private TextView tvTempSensorInfo;
    private ProgressBar pbTemperature;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_temperature, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardAvailable = view.findViewById(R.id.cardTemperatureAvailable);
        cardUnavailable = view.findViewById(R.id.cardTemperatureUnavailable);
        tvTempCelsius = view.findViewById(R.id.tvTempCelsius);
        tvTempFahrenheit = view.findViewById(R.id.tvTempFahrenheit);
        tvTempSensorInfo = view.findViewById(R.id.tvTempSensorInfo);
        pbTemperature = view.findViewById(R.id.pbTemperature);

        Context context = requireContext();
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {
            tempSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE);
            if (tempSensor == null) {
                tempSensor = sensorManager.getDefaultSensor(Sensor.TYPE_TEMPERATURE);
            }
        }

        if (tempSensor != null) {
            cardAvailable.setVisibility(View.VISIBLE);
            cardUnavailable.setVisibility(View.GONE);
            tvTempSensorInfo.setText(getString(R.string.temp_sensor_name, tempSensor.getName()));
        } else {
            cardAvailable.setVisibility(View.GONE);
            cardUnavailable.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null && tempSensor != null) {
            sensorManager.registerListener(this, tempSensor, SensorManager.SENSOR_DELAY_NORMAL);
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

        float celsius = event.values[0];
        float fahrenheit = (celsius * 9.0f / 5.0f) + 32.0f;

        tvTempCelsius.setText(getString(R.string.temp_celsius_format, celsius));
        tvTempFahrenheit.setText(getString(R.string.temp_fahrenheit_format, fahrenheit));

        int progress = Math.min(100, Math.max(0, (int) ((celsius + 20) * 100.0f / 70.0f)));
        pbTemperature.setProgress(progress);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}