package com.example.omes;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.AllNewsViewHolder> {

        Context context;
        List<NewsModel> modelList;
        OnItemClickListener listener;

        public interface OnItemClickListener {
            void onItemClick(NewsModel model);
        }

        public NewsAdapter(Context context, List<NewsModel> modelList, OnItemClickListener listener) {
            this.context = context;
            this.modelList = modelList;
            this.listener = listener;
        }

        @NonNull
        @Override
        public AllNewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.newscontents, parent, false);
            return new AllNewsViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AllNewsViewHolder holder, int position) {
            NewsModel model = modelList.get(position);

            holder.heading.setText(model.getHeading());
            holder.description.setText(model.getDescription());
            holder.dateCreated.setText(model.getDateCreated());

            // Click listener for whole item
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(model);
                }
            });
        }

        @Override
        public int getItemCount() {
            return modelList.size();
        }

        public static class AllNewsViewHolder extends RecyclerView.ViewHolder {
            TextView heading, description, dateCreated;

            public AllNewsViewHolder(@NonNull View itemView) {
                super(itemView);
                heading = itemView.findViewById(R.id.news_heading);
                description = itemView.findViewById(R.id.news_description);
                dateCreated = itemView.findViewById(R.id.news_time);
            }
        }
    }
