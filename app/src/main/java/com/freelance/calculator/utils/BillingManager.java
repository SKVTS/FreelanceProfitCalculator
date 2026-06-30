package com.freelance.calculator.utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.android.billingclient.api.*;
import java.util.ArrayList;
import java.util.List;

public class BillingManager implements PurchasesUpdatedListener, BillingClientStateListener {

    private static final String PREMIUM_SKU = "premium_access"; // ID продукта
    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_PREMIUM = "is_premium";

    private final Context context;
    private BillingClient billingClient;
    private BillingUpdatesListener billingUpdatesListener;
    private boolean isConnected = false;

    public interface BillingUpdatesListener {
        void onPremiumActivated();
        void onPurchaseFailed(String error);
    }

    public BillingManager(Context context, BillingUpdatesListener listener) {
        this.context = context;
        this.billingUpdatesListener = listener;

        setupBillingClient();
    }

    private void setupBillingClient() {
        billingClient = BillingClient.newBuilder(context)
                .setListener(this)
                .enablePendingPurchases()
                .build();
        billingClient.startConnection(this);
    }

    @Override
    public void onBillingSetupFinished(@NonNull BillingResult billingResult) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
            isConnected = true;
            // Проверяем, есть ли уже активная подписка
            checkExistingPurchase();
        }
    }

    @Override
    public void onBillingServiceDisconnected() {
        isConnected = false;
        // Пытаемся переподключиться
        setupBillingClient();
    }

    @Override
    public void onPurchasesUpdated(@NonNull BillingResult billingResult, @Nullable List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (Purchase purchase : purchases) {
                if (purchase.getProducts().contains(PREMIUM_SKU) &&
                        purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                    handlePremiumPurchase(purchase);
                }
            }
        } else if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.USER_CANCELED) {
            if (billingUpdatesListener != null) {
                billingUpdatesListener.onPurchaseFailed("Покупка отменена");
            }
        } else {
            if (billingUpdatesListener != null) {
                billingUpdatesListener.onPurchaseFailed("Ошибка: " + billingResult.getDebugMessage());
            }
        }
    }

    private void handlePremiumPurchase(Purchase purchase) {
        // Подтверждаем покупку (для не подписок)
        if (!purchase.isAcknowledged()) {
            AcknowledgePurchaseParams acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.getPurchaseToken())
                    .build();

            billingClient.acknowledgePurchase(acknowledgeParams, billingResult -> {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    activatePremium();
                }
            });
        } else {
            activatePremium();
        }
    }

    private void activatePremium() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_PREMIUM, true).apply();

        if (billingUpdatesListener != null) {
            billingUpdatesListener.onPremiumActivated();
        }

        Toast.makeText(context, "Premium активирован! Спасибо за покупку!", Toast.LENGTH_LONG).show();
    }

    private void checkExistingPurchase() {
        if (!isConnected) return;

        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build();

        billingClient.queryPurchasesAsync(params, (billingResult, purchases) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                for (Purchase purchase : purchases) {
                    if (purchase.getProducts().contains(PREMIUM_SKU) &&
                            purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                        activatePremium();
                        break;
                    }
                }
            }
        });
    }

    public void purchasePremium(Activity activity) {
        if (!isConnected) {
            Toast.makeText(context, "Подключение к Google Play недоступно", Toast.LENGTH_SHORT).show();
            return;
        }

        // Запрос информации о продукте
        List<QueryProductDetailsParams.Product> productList = new ArrayList<>();
        productList.add(QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PREMIUM_SKU)
                .setProductType(BillingClient.ProductType.INAPP)
                .build());

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(productList)
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, productDetailsList) -> {
            if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK &&
                    productDetailsList != null && !productDetailsList.isEmpty()) {

                ProductDetails productDetails = productDetailsList.get(0);
                List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = new ArrayList<>();
                productDetailsParamsList.add(BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(productDetails)
                        .build());

                BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(productDetailsParamsList)
                        .build();

                billingClient.launchBillingFlow(activity, flowParams);
            } else {
                Toast.makeText(context, "Не удалось загрузить информацию о продукте", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public boolean isPremium() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_PREMIUM, false);
    }

    public void destroy() {
        if (billingClient != null) {
            billingClient.endConnection();
        }
    }
}
