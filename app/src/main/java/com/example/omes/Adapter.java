package com.example.omes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class Adapter extends RecyclerView.Adapter<Adapter.AllTokensViewHolder> {

    private final Context context;
    private final List<Model> modelList;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position); // Accept position
    }

    public Adapter(Context context, List<Model> modelList, OnItemClickListener listener) {
        this.context = context;
        this.modelList = modelList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AllTokensViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.tokencontents, parent, false);
        return new AllTokensViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AllTokensViewHolder holder, int position) {
        Model model = modelList.get(position);

        holder.meterNumber.setText(model.getMeternumber());
        holder.token.setText(model.getToken());
        holder.units.setText(model.getUnits() + " KWH");
        holder.status.setText(model.getStatus());
        holder.time.setText(model.getTime());
        holder.phone.setText(model.getPhone());
        holder.amount.setText(model.getAmount() + " TZS");

        // Pass the position to the listener
        holder.button.setOnClickListener(v -> listener.onItemClick(position));
    }

    @Override
    public int getItemCount() {

        return modelList.size();
    }

    public static class AllTokensViewHolder extends RecyclerView.ViewHolder {
        TextView meterNumber, token, units, status, time, phone, amount;
        Button button;

        public AllTokensViewHolder(@NonNull View itemView) {
            super(itemView);
            meterNumber = itemView.findViewById(R.id.tvmeternumber);
            token = itemView.findViewById(R.id.tvtoken);
            units = itemView.findViewById(R.id.tvunits);
            status = itemView.findViewById(R.id.tvstatus);
            time = itemView.findViewById(R.id.tvtime);
            phone = itemView.findViewById(R.id.tvphone);
            amount = itemView.findViewById(R.id.tvamount);
            button = itemView.findViewById(R.id.entercredits);
        }
    }
}
