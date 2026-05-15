package com.nammamistri;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;

import com.nammamistri.db.AppDatabase;
import com.nammamistri.db.Rate;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RatesFragment extends Fragment {

    private final ArrayList<String> displayList = new ArrayList<>();
    private final ArrayList<Rate>   rateObjs    = new ArrayList<>();
    private ArrayAdapter<String>    adapter;
    private AppDatabase             db;
    private final ExecutorService   exec = Executors.newSingleThreadExecutor();
    private boolean                 defaultsSeeded = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_rates, container, false);

        db = AppDatabase.getInstance(requireContext());

        EditText etMaterial = view.findViewById(R.id.etMaterial);
        EditText etPrice    = view.findViewById(R.id.etPrice);
        EditText etUnit     = view.findViewById(R.id.etUnit);
        Button   btnAdd     = view.findViewById(R.id.btnAddRate);
        ListView lvRates    = view.findViewById(R.id.lvRates);

        adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, displayList);
        lvRates.setAdapter(adapter);

        // Seed defaults if empty
        exec.execute(() -> {
            List<Rate> existing = db.rateDao().getAll();
            if (existing.isEmpty()) {
                seedDefaults();
            }
            requireActivity().runOnUiThread(this::loadRates);
        });

        btnAdd.setOnClickListener(v -> {
            String mat   = etMaterial.getText().toString().trim();
            String price = etPrice.getText().toString().trim();
            String unit  = etUnit.getText().toString().trim();

            if (mat.isEmpty() || price.isEmpty() || unit.isEmpty()) {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Rate r = new Rate();
            r.material = mat;
            r.price    = Double.parseDouble(price);
            r.unit     = unit;

            exec.execute(() -> {
                db.rateDao().insert(r);
                requireActivity().runOnUiThread(() -> {
                    loadRates();
                    etMaterial.setText("");
                    etPrice.setText("");
                    etUnit.setText("");
                });
            });
        });

        lvRates.setOnItemLongClickListener((parent, v, pos, id) -> {
            if (pos >= rateObjs.size()) return false;
            Rate toDelete = rateObjs.get(pos);
            exec.execute(() -> {
                db.rateDao().delete(toDelete);
                requireActivity().runOnUiThread(() -> {
                    loadRates();
                    Toast.makeText(requireContext(), "Rate removed", Toast.LENGTH_SHORT).show();
                });
            });
            return true;
        });

        return view;
    }

    private void seedDefaults() {
        String[][] defaults = {
            {"Cement (OPC 53)", "380", "bag"},
            {"Bricks (Standard)", "8", "piece"},
            {"Sand (River)", "2500", "load"},
            {"Aggregate (20mm)", "1800", "load"},
            {"Steel (TMT 8mm)", "65", "kg"}
        };
        for (String[] d : defaults) {
            Rate r = new Rate();
            r.material = d[0];
            r.price    = Double.parseDouble(d[1]);
            r.unit     = d[2];
            db.rateDao().insert(r);
        }
    }

    private void loadRates() {
        exec.execute(() -> {
            List<Rate> list = db.rateDao().getAll();
            requireActivity().runOnUiThread(() -> {
                displayList.clear();
                rateObjs.clear();
                for (Rate r : list) {
                    rateObjs.add(r);
                    displayList.add(r.material + " | Rs." + (int) r.price + " per " + r.unit);
                }
                adapter.notifyDataSetChanged();
            });
        });
    }
}
