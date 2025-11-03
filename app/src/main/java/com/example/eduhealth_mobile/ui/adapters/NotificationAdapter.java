package com.example.eduhealth_mobile.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eduhealth_mobile.databinding.ItemNotificationBinding;
import com.example.eduhealth_mobile.models.Notification;
import com.example.eduhealth_mobile.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for Notification list
 */
public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {
    private List<Notification> notifications = new ArrayList<>();
    private OnNotificationClickListener clickListener;

    public interface OnNotificationClickListener {
        void onNotificationClick(Notification notification);
    }

    public void setClickListener(OnNotificationClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications != null ? notifications : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemNotificationBinding binding = ItemNotificationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new NotificationViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notifications.get(position);
        holder.bind(notification);
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    class NotificationViewHolder extends RecyclerView.ViewHolder {
        private final ItemNotificationBinding binding;

        public NotificationViewHolder(ItemNotificationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        clickListener.onNotificationClick(notifications.get(position));
                    }
                }
            });
        }

        public void bind(Notification notification) {
            binding.notificationTitleTextView.setText(notification.getTitle());
            binding.notificationMessageTextView.setText(notification.getMessage());
            
            // Format time
            if (notification.getCreatedAt() != null && !notification.getCreatedAt().isEmpty()) {
                String relativeTime = DateUtils.getRelativeTime(notification.getCreatedAt());
                binding.notificationTimeTextView.setText(relativeTime);
            } else {
                binding.notificationTimeTextView.setText("");
            }

            // Show/hide unread indicator
            if (notification.isRead()) {
                binding.unreadIndicator.setVisibility(View.GONE);
            } else {
                binding.unreadIndicator.setVisibility(View.VISIBLE);
            }
        }
    }
}
