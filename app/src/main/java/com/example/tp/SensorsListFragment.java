package com.example.tp;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SensorsListFragment extends Fragment implements SensorsAdapter.OnSensorClickListener {

    private TextView tvTotalSensors;
    private TextView tvActiveSensors;
    private SearchView searchView;
    private RecyclerView recyclerViewSensors;
    private SensorsAdapter adapter;
    private final List<SensorItem> sensorItemList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sensors_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTotalSensors = view.findViewById(R.id.tvTotalSensors);
        tvActiveSensors = view.findViewById(R.id.tvActiveSensors);
        searchView = view.findViewById(R.id.searchView);
        recyclerViewSensors = view.findViewById(R.id.recyclerViewSensors);

        recyclerViewSensors.setLayoutManager(new LinearLayoutManager(requireContext()));

        loadSensors();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (adapter != null) adapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) adapter.filter(newText);
                return true;
            }
        });
    }

    private void loadSensors() {
        Context context = requireContext();
        SensorManager sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);

        sensorItemList.clear();
        if (sensorManager != null) {
            List<Sensor> allSensors = sensorManager.getSensorList(Sensor.TYPE_ALL);
            for (Sensor s : allSensors) {
                sensorItemList.add(new SensorItem(s));
            }
        }

        tvTotalSensors.setText(getString(R.string.summary_total_sensors, sensorItemList.size()));
        tvActiveSensors.setText(getString(R.string.summary_active_sensors, sensorItemList.size()));

        adapter = new SensorsAdapter(context, sensorItemList, this);
        recyclerViewSensors.setAdapter(adapter);
    }

    @Override
    public void onSensorClick(SensorItem sensorItem) {
        if (sensorItem != null && sensorItem.getSensor() != null) {
            SensorDetailBottomSheetDialog dialog = SensorDetailBottomSheetDialog.newInstance(sensorItem.getType());
            dialog.show(getParentFragmentManager(), "sensor_detail");
        }
    }
}