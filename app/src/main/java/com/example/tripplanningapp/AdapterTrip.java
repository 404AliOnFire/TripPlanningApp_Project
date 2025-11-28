package com.example.tripplanningapp;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import androidx.recyclerview.widget.RecyclerView;

public class AdapterTrip extends RecyclerView.Adapter<AdapterTrip.ViewHolder> {

    ArrayList<itemsPlans> items = new ArrayList<>();

    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;


    public interface OnItemClickListener {
        void onItemClick(itemsPlans item, int position);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(itemsPlans item, int position);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnItemLongClickListener(OnItemLongClickListener listener) {
        this.longClickListener = listener;
    }


    public AdapterTrip(ArrayList<itemsPlans> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType){
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item,parent,false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int positon){
        itemsPlans item = items.get(positon);

        holder.tripTitle.setText(item.getTitle());
        holder.tripCity.setText(item.getCity());

        Date date = new Date(item.getDate());
        SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String dateText = format.format(date);

        holder.tripDate.setText(dateText);
        holder.typeTrip.setText(item.getCategory());

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (clickListener != null && pos != RecyclerView.NO_POSITION) {
                clickListener.onItemClick(items.get(pos), pos);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (longClickListener != null && pos != RecyclerView.NO_POSITION) {
                longClickListener.onItemLongClick(items.get(pos), pos);
            }
            return true;
        });


    }



    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tripTitle,tripCity,tripDate,typeTrip;
        public ViewHolder(View v) {
            super(v);
            this.tripTitle = v.findViewById(R.id.tripTitle);
            this.tripCity = v.findViewById(R.id.tripCity);
            this.tripDate = v.findViewById(R.id.tripDate);
            this.typeTrip = v.findViewById(R.id.typeTrip);

        }
    }
    @Override
    public int getItemCount() {
        return items.size();
    }

}
