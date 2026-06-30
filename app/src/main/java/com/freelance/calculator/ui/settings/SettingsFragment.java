package com.freelance.calculator.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.freelance.calculator.R;
import com.freelance.calculator.utils.BillingManager;
import com.google.android.material.button.MaterialButton;

public class SettingsFragment extends Fragment {

    private BillingManager billingManager;

    private MaterialButton btnUpgrade;
    private boolean isPremium;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Проверка Premium статуса
        SharedPreferences prefs = requireActivity().getSharedPreferences("app_prefs", Context.MODE_PRIVATE);
        isPremium = prefs.getBoolean("is_premium", false);

        btnUpgrade = view.findViewById(R.id.btn_upgrade);

        if (isPremium) {
            btnUpgrade.setText("Premium уже активирован");
            btnUpgrade.setEnabled(false);
        } else {
            btnUpgrade.setOnClickListener(v -> upgradeToPremium());
        }
    }

    private void upgradeToPremium() {
        // TODO: Интеграция с Google Play Billing
        Toast.makeText(getContext(), "Premium версия: 299 ₽ разово или 49 ₽/мес\n\nФункции:\n• Учет времени\n• Сохранение истории\n• Анализ рентабельности\n• Экспорт данных",
                Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (billingManager != null) {
            billingManager.destroy();
        }
    }
}
