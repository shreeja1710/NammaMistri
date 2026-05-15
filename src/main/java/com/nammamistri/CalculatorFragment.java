package com.nammamistri;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.fragment.app.Fragment;

public class CalculatorFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calculator, container, false);

        EditText etLength = view.findViewById(R.id.etLength);
        EditText etWidth  = view.findViewById(R.id.etWidth);
        EditText etHeight = view.findViewById(R.id.etHeight);
        Spinner  spThickness = view.findViewById(R.id.spThickness);
        Button   btnCalc = view.findViewById(R.id.btnCalculate);
        TextView tvResult = view.findViewById(R.id.tvResult);

        String[] thicknesses = {"4 inch wall", "9 inch wall"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, thicknesses);
        spThickness.setAdapter(adapter);

        btnCalc.setOnClickListener(v -> {
            try {
                double length = Double.parseDouble(etLength.getText().toString());
                double width  = Double.parseDouble(etWidth.getText().toString());
                double height = Double.parseDouble(etHeight.getText().toString());
                int thicknessIdx = spThickness.getSelectedItemPosition();

                // Volume of wall in cubic feet
                double wallThicknessFt = (thicknessIdx == 0) ? (4.0/12) : (9.0/12);
                double volume = length * height * wallThicknessFt; // for wall
                // If floor slab: length * width * height
                double slabVolume = length * width * height;

                // Brick estimation (standard brick ~0.074 cu ft with mortar, for 9" wall)
                int bricks = (int) Math.ceil(volume / 0.074);

                // Cement bags: 1 bag per 7 cu ft of brickwork (thumb rule)
                int cementBags = (int) Math.ceil(volume / 7.0);

                // Sand: 0.5 cu ft per cu ft of brickwork
                double sandLoads = Math.ceil(volume * 0.5 / 100); // 1 tractor load ~100 cu ft

                // Concrete slab: 1:2:4 ratio => cement bags = slabVol/5.5 (approx)
                int slabCement = (int) Math.ceil(slabVolume / 5.5);
                double slabSand = slabVolume * (2.0/7);
                double slabAggregate = slabVolume * (4.0/7);

                String result =
                    "=== WALL (Length×Height) ===\n" +
                    "Volume: " + String.format("%.2f", volume) + " cu.ft\n" +
                    "🧱 Bricks: " + bricks + " nos\n" +
                    "🏗 Cement: " + cementBags + " bags\n" +
                    "🪣 Sand: " + (int)(volume*0.5) + " cu.ft (~" + (int)Math.max(1,sandLoads) + " loads)\n\n" +
                    "=== SLAB (L×W×H) ===\n" +
                    "Volume: " + String.format("%.2f", slabVolume) + " cu.ft\n" +
                    "🏗 Cement: " + slabCement + " bags\n" +
                    "🪣 Sand: " + String.format("%.1f", slabSand) + " cu.ft\n" +
                    "🪨 Aggregate: " + String.format("%.1f", slabAggregate) + " cu.ft";

                tvResult.setText(result);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Please enter all values", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }
}
