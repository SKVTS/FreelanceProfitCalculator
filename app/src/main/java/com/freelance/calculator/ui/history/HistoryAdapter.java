package com.freelance.calculator.ui.history;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.freelance.calculator.R;
import com.freelance.calculator.model.Calculation;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private List<Calculation> calculations = new ArrayList<>();
    private OnItemDeleteListener deleteListener;
    private boolean isPremium;

    public interface OnItemDeleteListener {
        void onDelete(Calculation calculation);
    }

    public HistoryAdapter(boolean isPremium) {
        this.isPremium = isPremium;
    }

    public void setCalculations(List<Calculation> calculations) {
        this.calculations = calculations != null ? calculations : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setDeleteListener(OnItemDeleteListener listener) {
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Calculation calc = calculations.get(position);
        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

        holder.tvOrderAmount.setText(formatter.format(calc.getOrderAmount()) + " ₽");
        holder.tvDate.setText(dateFormat.format(calc.getCalculationDate()));
        holder.tvTax.setText(calc.getTaxSystem());
        holder.tvPlatform.setText(calc.getPlatform());
        holder.tvNetProfit.setText(formatter.format(calc.getNetProfit()) + " ₽");

        if (isPremium) {
            holder.layoutRealProfit.setVisibility(View.VISIBLE);
            holder.layoutProfitability.setVisibility(View.VISIBLE);
            holder.tvRealProfit.setText(formatter.format(calc.getRealProfit()) + " ₽");
            holder.tvProfitability.setText(String.format("%.2f%%", calc.getProfitability()));
        } else {
            holder.layoutRealProfit.setVisibility(View.GONE);
            holder.layoutProfitability.setVisibility(View.GONE);
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(calc);
            }
        });
    }

    @Override
    public int getItemCount() {
        return calculations.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderAmount, tvDate, tvTax, tvPlatform, tvNetProfit, tvRealProfit, tvProfitability;
        ImageButton btnDelete;
        LinearLayout layoutRealProfit, layoutProfitability;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderAmount = itemView.findViewById(R.id.tv_order_amount);
            tvDate = itemView.findViewById(R.id.tv_date);
            tvTax = itemView.findViewById(R.id.tv_tax);
            tvPlatform = itemView.findViewById(R.id.tv_platform);
            tvNetProfit = itemView.findViewById(R.id.tv_net_profit);
            tvRealProfit = itemView.findViewById(R.id.tv_real_profit);
            tvProfitability = itemView.findViewById(R.id.tv_profitability);
            btnDelete = itemView.findViewById(R.id.btn_delete_item);
            layoutRealProfit = itemView.findViewById(R.id.layout_real_profit_item);
            layoutProfitability = itemView.findViewById(R.id.layout_profitability_item);
        }
    }
}