package com.example.tp;

import android.hardware.Sensor;

public class SensorItem {
    private final Sensor sensor;
    private boolean active;
    private float[] values;
    private int accuracy;

    public SensorItem(Sensor sensor) {
        this.sensor = sensor;
        this.active = true;
        this.values = new float[0];
        this.accuracy = 0;
    }

    public Sensor getSensor() {
        return sensor;
    }

    public String getName() {
        return sensor != null ? sensor.getName() : "";
    }

    public String getVendor() {
        return sensor != null ? sensor.getVendor() : "";
    }

    public float getPower() {
        return sensor != null ? sensor.getPower() : 0.0f;
    }

    public int getType() {
        return sensor != null ? sensor.getType() : 0;
    }

    public float getMaximumRange() {
        return sensor != null ? sensor.getMaximumRange() : 0.0f;
    }

    public float getResolution() {
        return sensor != null ? sensor.getResolution() : 0.0f;
    }

    public int getMinDelay() {
        return sensor != null ? sensor.getMinDelay() : 0;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public float[] getValues() {
        return values;
    }

    public void setValues(float[] values) {
        this.values = values;
    }

    public int getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(int accuracy) {
        this.accuracy = accuracy;
    }

    public String getTypeName() {
        if (sensor == null) return "UNKNOWN";
        switch (sensor.getType()) {
            case Sensor.TYPE_ACCELEROMETER:
                return "Accelerometer";
            case Sensor.TYPE_MAGNETIC_FIELD:
                return "Magnetic Field";
            case Sensor.TYPE_ORIENTATION:
                return "Orientation";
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
            case Sensor.TYPE_RELATIVE_HUMIDITY:
                return "Relative Humidity";
            case Sensor.TYPE_STEP_COUNTER:
                return "Step Counter";
            case Sensor.TYPE_STEP_DETECTOR:
                return "Step Detector";
            case Sensor.TYPE_HEART_RATE:
                return "Heart Rate";
            default:
                return "Sensor (" + sensor.getType() + ")";
        }
    }
}