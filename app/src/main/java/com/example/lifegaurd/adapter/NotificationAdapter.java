package com.example.lifegaurd.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.lifegaurd.R;
import com.example.lifegaurd.model.AlertData;
import com.example.lifegaurd.model.AlertsGroup;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<AlertsGroup> notificationGroupList;

    public NotificationAdapter(List<AlertsGroup> notificationGroupList) {
        this.notificationGroupList = notificationGroupList;
    }

    @Override
    public int getItemViewType(int position) {
        return notificationGroupList.get(position).getType();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == AlertsGroup.TYPE_DATE) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_date_header, parent, false);
            return new DateViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_notification, parent, false);
            return new NotificationViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == AlertsGroup.TYPE_DATE) {
            DateViewHolder dateViewHolder = (DateViewHolder) holder;
            dateViewHolder.bind(notificationGroupList.get(position).getDate());
        } else {
            NotificationViewHolder notificationViewHolder = (NotificationViewHolder) holder;
            notificationViewHolder.bind(notificationGroupList.get(position).getNotification());
        }
    }

    @Override
    public int getItemCount() {
        return notificationGroupList.size();
    }

    // Date ViewHolder
    public static class DateViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDate;

        public DateViewHolder(View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
        }

        public void bind(String date) {
            tvDate.setText(date);
        }
    }

    // AlertData ViewHolder
    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        private TextView tvMessage, tvTime, txtCurrentDay;

        public NotificationViewHolder(View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            txtCurrentDay = itemView.findViewById(R.id.txtCurrentDay);
        }

        public void bind(AlertData alertData) {
            tvMessage.setText(alertData.getMessage());
            tvTime.setText(alertData.getTime());

            // Check if the date is "Today" and update the background of txtCurrentDay
            if ("Today".equals(alertData.getDate())) {
                txtCurrentDay.setBackgroundResource(R.drawable.circle_background);
            } else {
                txtCurrentDay.setBackgroundResource(R.drawable.circle_dark);
            }
        }
    }
}

