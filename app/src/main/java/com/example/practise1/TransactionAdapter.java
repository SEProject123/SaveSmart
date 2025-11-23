package com.example.practise1;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.VH> {

    private final List<Transaction> items;
    private final Context context;

    public TransactionAdapter(Context context, List<Transaction> items) {
        this.context = context;
        this.items = items;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.transaction_item, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        Transaction t = items.get(position);

        holder.title.setText(t.getTitle());
        holder.date.setText(t.getDate());
        holder.icon.setImageResource(t.getIconResId());

        String amountRaw = t.getAmount().replace("+", "").replace("-", "");
        double val = Double.parseDouble(amountRaw);

        if ("INCOME".equals(t.getType())) {
            holder.amount.setTextColor(context.getColor(R.color.green));
            holder.amount.setText("+ " + val);
        } else {
            holder.amount.setTextColor(context.getColor(R.color.red));
            holder.amount.setText("- " + val);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView title, date, amount;

        VH(View v) {
            super(v);
            icon = v.findViewById(R.id.itemIcon);
            title = v.findViewById(R.id.itemTitle);
            date = v.findViewById(R.id.itemDate);
            amount = v.findViewById(R.id.itemAmount);
        }
    }
}
