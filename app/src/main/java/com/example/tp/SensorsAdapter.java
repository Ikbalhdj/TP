package com.example.tp;

import android.content.Context;
import android.hardware.Sensor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SensorsAdapter extends RecyclerView.Adapter<SensorsAdapter.SensorViewHolder> {

    public interface OnSensorClickListener {
        void onSensorClick(SensorItem sensorItem);
    }

    private final Context context;
    private final List<SensorItem> fullList;
    private final List<SensorItem> filteredList;
    private final OnSensorClickListener listener;

    public SensorsAdapter(Context context, List<SensorItem> sensorItems, OnSensorClickListener listener) {
        this.context = context;
        this.fullList = new ArrayList<>(sensorItems);
        this.filteredList = new ArrayList<>(sensorItems);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SensorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_sensor, parent, false);
        return new SensorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SensorViewHolder holder, int position) {
        SensorItem item = filteredList.get(position);
        holder.tvSensorName.setText(item.getName());
        holder.tvSensorType.setText(context.getString(R.string.type_format, item.getType(), item.getTypeName()));
        holder.tvSensorVendor.setText(context.getString(R.string.vendor_prefix, item.getVendor()));
        holder.tvSensorPower.setText(String.format(Locale.US, "%.3f mA", item.getPower()));

        if (item.isActive()) {
            holder.tvBadge.setText(R.string.status_available);
            holder.tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_badge_active));
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.status_active_text));
        } else {
            holder.tvBadge.setText(R.string.status_unavailable);
            holder.tvBadge.setBackground(ContextCompat.getDrawable(context, R.drawable.bg_badge_inactive));
            holder.tvBadge.setTextColor(ContextCompat.getColor(context, R.color.status_inactive_text));
        }

        int iconRes = getSensorIconRes(item.getType());
        holder.ivSensorIcon.setImageResource(iconRes);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSensorClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    public void filter(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(fullList);
        } else {
            String lower = query.toLowerCase(Locale.ROOT);
            for (SensorItem item : fullList) {
                if (item.getName().toLowerCase(Locale.ROOT).contains(lower)
                        || item.getVendor().toLowerCase(Locale.ROOT).contains(lower)
                        || item.getTypeName().toLowerCase(Locale.ROOT).contains(lower)) {
                    filteredList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    private int getSensorIconRes(int sensorType) {
        switch (sensorType) {
            case Sensor.TYPE_ACCELEROMETER:
            case Sensor.TYPE_LINEAR_ACCELERATION:
            case Sensor.TYPE_GRAVITY:
                return R.drawable.ic_vibration;
            case Sensor.TYPE_GYROSCOPE:
            case Sensor.TYPE_ROTATION_VECTOR:
                return R.drawable.ic_compass;
            case Sensor.TYPE_LIGHT:
            case Sensor.TYPE_PROXIMITY:
            case Sensor.TYPE_PRESSURE:
            case Sensor.TYPE_RELATIVE_HUMIDITY:
                return R.drawable.ic_sensors;
            case Sensor.TYPE_TEMPERATURE:
            case Sensor.TYPE_AMBIENT_TEMPERATURE:
                return R.drawable.ic_thermostat;
            default:
                return R.drawable.ic_sensor_chip;
        }
    }

    public static class SensorViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivSensorIcon;
        final TextView tvSensorName;
        final TextView tvSensorType;
        final TextView tvSensorVendor;
        final TextView tvSensorPower;
        final TextView tvBadge;

        public SensorViewHolder(@NonNull View itemView) {
            super(itemView);
            ivSensorIcon = itemView.findViewById(R.id.ivSensorIcon);
            tvSensorName = itemView.findViewById(R.id.tvSensorName);
            tvSensorType = itemView.findViewById(R.id.tvSensorType);
            tvSensorVendor = itemView.findViewById(R.id.tvSensorVendor);
            tvSensorPower = itemView.findViewById(R.id.tvSensorPower);
            tvBadge = itemView.findViewById(R.id.tvBadge);
        }
    }
}