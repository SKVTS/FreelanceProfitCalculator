package com.freelance.calculator.ui.history;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.freelance.calculator.R;
import com.freelance.calculator.model.Calculation;
import com.freelance.calculator.utils.ExportManager;
import com.freelance.calculator.viewmodel.CalculatorViewModel;
import java.util.List;

public class HistoryFragment extends Fragment {

    private ExportManager exportManager;
    private String currentExportPath;
    private RecyclerView rvHistory;
    private LinearLayout layoutEmpty;
    private ProgressBar progressBar;
    private CalculatorViewModel viewModel;
    private HistoryAdapter adapter;
    private boolean isPremium;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        exportManager = new ExportManager(requireContext());

        // Проверка Premium статуса
        SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        isPremium = prefs.getBoolean("is_premium", false);

        // Инициализация ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(CalculatorViewModel.class);

        // Инициализация View
        rvHistory = view.findViewById(R.id.rv_history);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        progressBar = view.findViewById(R.id.progress_bar);

        // Настройка RecyclerView
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoryAdapter(isPremium);
        adapter.setDeleteListener(calculation -> {
            viewModel.deleteCalculation(calculation);
            Toast.makeText(getContext(), "Запись удалена", Toast.LENGTH_SHORT).show();
        });
        rvHistory.setAdapter(adapter);

        // Наблюдаем за списком расчетов
        viewModel.getCalculations().observe(getViewLifecycleOwner(), calculations -> {
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
            if (calculations == null || calculations.isEmpty()) {
                rvHistory.setVisibility(View.GONE);
                layoutEmpty.setVisibility(View.VISIBLE);
            } else {
                rvHistory.setVisibility(View.VISIBLE);
                layoutEmpty.setVisibility(View.GONE);
                adapter.setCalculations(calculations);
            }
        });

        // Кнопка "Удалить все"
        view.findViewById(R.id.btn_delete_all).setOnClickListener(v -> {
            if (!isPremium) {
                Toast.makeText(getContext(), "Premium версия необходима для удаления всех записей", Toast.LENGTH_LONG).show();
                return;
            }

            new androidx.appcompat.app.AlertDialog.Builder(getContext())
                    .setTitle("Удалить все записи")
                    .setMessage("Вы уверены?")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        viewModel.deleteAllCalculations();
                        Toast.makeText(getContext(), "Все записи удалены", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        });

        // Кнопка экспорта
        view.findViewById(R.id.btn_export).setOnClickListener(v -> {
            if (!isPremium) {
                Toast.makeText(getContext(), "Экспорт доступен в Premium версии", Toast.LENGTH_LONG).show();
                return;
            }

            List<Calculation> calculations = viewModel.getCalculations().getValue();
            if (calculations == null || calculations.isEmpty()) {
                Toast.makeText(getContext(), "Нет данных для экспорта", Toast.LENGTH_SHORT).show();
                return;
            }

            showExportDialog(calculations);
        });



        // Загрузка истории
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
        viewModel.loadAllCalculations();
    }

    private void showExportDialog(List<Calculation> calculations) {
        String[] options = {"Экспорт в CSV (Excel)", "Экспорт в PDF"};

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Выберите формат")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        exportToCSV(calculations);
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void exportToCSV(List<Calculation> calculations) {
        Toast.makeText(getContext(), "Экспорт в CSV...", Toast.LENGTH_SHORT).show();

        exportManager.exportToCSV(calculations, new ExportManager.ExportCallback() {
            @Override
            public void onSuccess(String filePath) {
                currentExportPath = filePath;
                showShareDialog();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }


    private void showShareDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Экспорт завершен")
                .setMessage("Файл сохранен. Открыть и поделиться?")
                .setPositiveButton("Открыть", (dialog, which) -> {
                    if (exportManager != null && currentExportPath != null) {
                        exportManager.shareFile(currentExportPath);
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}