package com.freelance.calculator.ui.calculator;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.freelance.calculator.R;
import com.freelance.calculator.model.*;
import com.freelance.calculator.utils.BillingManager;
import com.freelance.calculator.viewmodel.CalculatorViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import java.text.DecimalFormat;
import java.text.NumberFormat;


public class CalculatorFragment extends Fragment {


    private BillingManager billingManager;
    private TextInputEditText etOrderAmount, etHoursSpent, etHourlyRate;
    private Spinner spinnerTaxSystem, spinnerPlatform;
    private TextView tvNetProfit, tvRealProfit, tvProfitability, tvTaxAmount, tvCommissionAmount;
    private TextView tvPremiumHint;
    private MaterialButton btnCalculate, btnSaveToHistory, btnUpgradePremium;
    private MaterialCardView cardResults;
    private View layoutRealProfit, layoutProfitability;

    private CalculatorViewModel viewModel;
    private boolean isPremium = false;
    private TaxSystem selectedTaxSystem;
    private FreelancePlatform selectedPlatform;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_calculator, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация ViewModel
        viewModel = new ViewModelProvider(requireActivity()).get(CalculatorViewModel.class);

        // Инициализация View
        initViews(view);

        // Инициализация BillingManager
        billingManager = new BillingManager(requireContext(), new BillingManager.BillingUpdatesListener() {
            @Override
            public void onPremiumActivated() {
                // Обновляем UI после активации Premium
                isPremium = true;
                etHoursSpent.setEnabled(true);
                etHourlyRate.setEnabled(true);
                tvPremiumHint.setVisibility(View.GONE);

                // Сохраняем статус
                SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
                prefs.edit().putBoolean("is_premium", true).apply();

                Toast.makeText(getContext(), "Premium активирован! Перезапустите приложение для полного обновления", Toast.LENGTH_LONG).show();
            }

            @Override
            public void onPurchaseFailed(String error) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        // Проверка Premium статуса
        checkPremiumStatus();

        // Настройка Spinner'ов
        setupSpinners();

        // Настройка кнопок
        setupButtons();
    }

    private void initViews(View view) {
        etOrderAmount = view.findViewById(R.id.et_order_amount);
        etHoursSpent = view.findViewById(R.id.et_hours_spent);
        etHourlyRate = view.findViewById(R.id.et_hourly_rate);
        spinnerTaxSystem = view.findViewById(R.id.spinner_tax_system);
        spinnerPlatform = view.findViewById(R.id.spinner_platform);
        tvNetProfit = view.findViewById(R.id.tv_net_profit);
        tvRealProfit = view.findViewById(R.id.tv_real_profit);
        tvProfitability = view.findViewById(R.id.tv_profitability);
        tvTaxAmount = view.findViewById(R.id.tv_tax_amount);
        tvCommissionAmount = view.findViewById(R.id.tv_commission_amount);
        btnCalculate = view.findViewById(R.id.btn_calculate);
        btnSaveToHistory = view.findViewById(R.id.btn_save_to_history);
        btnUpgradePremium = view.findViewById(R.id.btn_upgrade_premium);
        cardResults = view.findViewById(R.id.card_results);
        layoutRealProfit = view.findViewById(R.id.layout_real_profit);
        layoutProfitability = view.findViewById(R.id.layout_profitability);
        tvPremiumHint = view.findViewById(R.id.tv_premium_hint);
    }

    private void checkPremiumStatus() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        isPremium = prefs.getBoolean("is_premium", false);

        if (!isPremium) {
            // В бесплатной версии поля времени заблокированы
            etHoursSpent.setEnabled(false);
            etHourlyRate.setEnabled(false);
            tvPremiumHint.setVisibility(View.VISIBLE);
        } else {
            etHoursSpent.setEnabled(true);
            etHourlyRate.setEnabled(true);
            tvPremiumHint.setVisibility(View.GONE);
        }
    }

    private void setupSpinners() {
        // Настройка спиннера налогов
        ArrayAdapter<TaxSystem> taxAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, TaxSystem.values());
        taxAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTaxSystem.setAdapter(taxAdapter);
        spinnerTaxSystem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedTaxSystem = TaxSystem.values()[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedTaxSystem = TaxSystem.SELF_EMPLOYED;
            }
        });

        // Настройка спиннера площадок
        ArrayAdapter<FreelancePlatform> platformAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, FreelancePlatform.values());
        platformAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPlatform.setAdapter(platformAdapter);
        spinnerPlatform.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedPlatform = FreelancePlatform.values()[position];
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedPlatform = FreelancePlatform.KWORK;
            }
        });
    }

    private void setupButtons() {
        btnCalculate.setOnClickListener(v -> calculateProfit());
        btnSaveToHistory.setOnClickListener(v -> saveToHistory());
        btnUpgradePremium.setOnClickListener(v -> upgradeToPremium());
    }

    private void calculateProfit() {
        try {
            // Получение суммы заказа
            String orderAmountStr = etOrderAmount.getText().toString();
            if (orderAmountStr.isEmpty()) {
                Toast.makeText(getContext(), "Введите сумму заказа", Toast.LENGTH_SHORT).show();
                return;
            }
            double orderAmount = Double.parseDouble(orderAmountStr);

            if (orderAmount <= 0) {
                Toast.makeText(getContext(), "Сумма заказа должна быть больше 0", Toast.LENGTH_SHORT).show();
                return;
            }

            // Получение времени (для премиум версии)
            double hoursSpent = 0;
            double hourlyRate = 0;

            if (isPremium) {
                String hoursStr = etHoursSpent.getText().toString();
                String rateStr = etHourlyRate.getText().toString();

                if (!hoursStr.isEmpty() && !hoursStr.equals("0")) {
                    hoursSpent = Double.parseDouble(hoursStr);
                }
                if (!rateStr.isEmpty() && !rateStr.equals("0")) {
                    hourlyRate = Double.parseDouble(rateStr);
                }
            }

            // Расчет
            FreelanceProfitCalculator calculator = new FreelanceProfitCalculator();
            ProfitResult result = calculator.calculate(orderAmount, selectedTaxSystem,
                    selectedPlatform, hoursSpent, hourlyRate);

            // Отображение результатов
            displayResults(result);

            // Сохранение последнего результата в ViewModel
            viewModel.setLastCalculation(result);
            viewModel.setLastOrderAmount(orderAmount);
            viewModel.setLastTaxSystem(selectedTaxSystem);
            viewModel.setLastPlatform(selectedPlatform);
            viewModel.setLastHoursSpent(hoursSpent);
            viewModel.setLastHourlyRate(hourlyRate);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Введите корректные числа", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayResults(ProfitResult result) {
        NumberFormat formatter = new DecimalFormat("#,##0.00");

        tvTaxAmount.setText(formatter.format(result.getTaxAmount()) + " ₽");
        tvCommissionAmount.setText(formatter.format(result.getCommissionAmount()) + " ₽");
        tvNetProfit.setText(formatter.format(result.getNetProfit()) + " ₽");

        // Для премиум версии показываем дополнительные показатели
        if (isPremium) {
            layoutRealProfit.setVisibility(View.VISIBLE);
            layoutProfitability.setVisibility(View.VISIBLE);
            tvRealProfit.setText(formatter.format(result.getRealProfit()) + " ₽");

            String profitabilityColor = result.getProfitability() >= 0 ? "#4CAF50" : "#F44336";
            tvProfitability.setText(String.format("%.2f%%", result.getProfitability()));
            tvProfitability.setTextColor(android.graphics.Color.parseColor(profitabilityColor));
        } else {
            layoutRealProfit.setVisibility(View.GONE);
            layoutProfitability.setVisibility(View.GONE);
        }

        cardResults.setVisibility(View.VISIBLE);
    }

    private void saveToHistory() {
        if (!isPremium) {
            Toast.makeText(getContext(), "Сохранение истории доступно в Premium версии",
                    Toast.LENGTH_LONG).show();
            return;
        }

        ProfitResult lastResult = viewModel.getLastCalculation().getValue();
        if (lastResult == null) {
            Toast.makeText(getContext(), "Сначала выполните расчет", Toast.LENGTH_SHORT).show();
            return;
        }

        Double orderAmount = viewModel.getLastOrderAmount().getValue();
        TaxSystem taxSystem = viewModel.getLastTaxSystem().getValue();
        FreelancePlatform platform = viewModel.getLastPlatform().getValue();
        Double hoursSpent = viewModel.getLastHoursSpent().getValue();
        Double hourlyRate = viewModel.getLastHourlyRate().getValue();

        if (orderAmount == null || taxSystem == null || platform == null) {
            Toast.makeText(getContext(), "Ошибка: данные не найдены", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создание записи для сохранения
        Calculation calculation = new Calculation(
                orderAmount,
                taxSystem.getDisplayName(),
                platform.getDisplayName(),
                hoursSpent != null ? hoursSpent : 0,
                hourlyRate != null ? hourlyRate : 0,
                lastResult.getNetProfit(),
                lastResult.getRealProfit(),
                lastResult.getProfitability()
        );

        // Сохранение через ViewModel
        viewModel.saveCalculation(calculation);

        Toast.makeText(getContext(), "Сохранено в историю", Toast.LENGTH_SHORT).show();
    }

    private void upgradeToPremium() {
        if (billingManager != null && billingManager.isPremium()) {
            Toast.makeText(getContext(), "Premium уже активирован", Toast.LENGTH_SHORT).show();
            return;
        }

        // Показываем диалог с выбором
        String[] options = {"Premium разово (299 ₽)", "Premium подписка (49 ₽/мес)", "Тестовый режим"};

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("⭐ Premium версия")
                .setItems(options, (dialog, which) -> {
                    if (which == 0 || which == 1) {
                        // Реальная покупка
                        if (billingManager != null) {
                            billingManager.purchasePremium(requireActivity());
                        }
                    } else if (which == 2) {
                        // Тестовый режим (для разработки)
                        enableTestMode();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void enableTestMode() {
        // Включаем Premium в тестовом режиме
        isPremium = true;
        etHoursSpent.setEnabled(true);
        etHourlyRate.setEnabled(true);
        tvPremiumHint.setVisibility(View.GONE);

        SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("is_premium", true).apply();

        Toast.makeText(getContext(), "Тестовый Premium режим активирован", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (billingManager != null) {
            billingManager.destroy();
        }
    }
}

