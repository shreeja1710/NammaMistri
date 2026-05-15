package com.nammamistri;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.fragment.app.Fragment;

import com.nammamistri.db.AppDatabase;
import com.nammamistri.db.Worker;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LabourFragment extends Fragment {

    private final ArrayList<String>  displayList = new ArrayList<>();
    private final ArrayList<Worker>  workerObjs  = new ArrayList<>();
    private ArrayAdapter<String>     listAdapter;
    private TextView                 tvTotal;
    private AppDatabase              db;
    private final ExecutorService    exec = Executors.newSingleThreadExecutor();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_labour, container, false);

        db = AppDatabase.getInstance(requireContext());

        EditText etName    = view.findViewById(R.id.etWorkerName);
        EditText etWage    = view.findViewById(R.id.etDailyWage);
        EditText etDays    = view.findViewById(R.id.etDaysWorked);
        EditText etAdvance = view.findViewById(R.id.etAdvance);
        Button   btnAdd    = view.findViewById(R.id.btnAddWorker);
        ListView lvWorkers = view.findViewById(R.id.lvWorkers);
        tvTotal            = view.findViewById(R.id.tvTotalWages);

        listAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, displayList);
        lvWorkers.setAdapter(listAdapter);

        loadWorkers();

        btnAdd.setOnClickListener(v -> {
            String name    = etName.getText().toString().trim();
            String wageStr = etWage.getText().toString().trim();
            String daysStr = etDays.getText().toString().trim();
            String advStr  = etAdvance.getText().toString().trim();

            if (name.isEmpty() || wageStr.isEmpty() || daysStr.isEmpty()) {
                Toast.makeText(requireContext(),
                        getString(R.string.fill_required), Toast.LENGTH_SHORT).show();
                return;
            }

            Worker w = new Worker();
            w.name       = name;
            w.dailyWage  = Double.parseDouble(wageStr);
            w.daysWorked = Double.parseDouble(daysStr);
            w.advance    = advStr.isEmpty() ? 0 : Double.parseDouble(advStr);

            exec.execute(() -> {
                db.workerDao().insert(w);
                requireActivity().runOnUiThread(() -> {
                    loadWorkers();
                    etName.setText("");
                    etWage.setText("");
                    etDays.setText("");
                    etAdvance.setText("");
                });
            });
        });

        lvWorkers.setOnItemLongClickListener((parent, v, pos, id) -> {
            if (pos >= workerObjs.size()) return false;
            Worker toDelete = workerObjs.get(pos);
            exec.execute(() -> {
                db.workerDao().delete(toDelete);
                requireActivity().runOnUiThread(() -> {
                    loadWorkers();
                    Toast.makeText(requireContext(),
                            getString(R.string.worker_removed), Toast.LENGTH_SHORT).show();
                });
            });
            return true;
        });

        return view;
    }

    private void loadWorkers() {
        exec.execute(() -> {
            List<Worker> list = db.workerDao().getAll();
            requireActivity().runOnUiThread(() -> {
                displayList.clear();
                workerObjs.clear();
                double grand = 0;
                for (Worker w : list) {
                    workerObjs.add(w);
                    displayList.add(w.name
                            + " | Days:" + (int) w.daysWorked
                            + " | Total:Rs." + (int) w.getTotal()
                            + " | Adv:Rs." + (int) w.advance
                            + " | Bal:Rs." + (int) w.getBalance());
                    grand += w.getTotal();
                }
                listAdapter.notifyDataSetChanged();
                tvTotal.setText("Total Wages: Rs." + (int) grand);
            });
        });
    }
}
