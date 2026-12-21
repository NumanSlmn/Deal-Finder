package com.example.dealfinder.ui.assistant;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dealfinder.R;

/**
 * Sohbet balonlarını (kullanıcı, asistan, hata) listeleyen RecyclerView adaptörü.
 */
public class ChatAdapter extends ListAdapter<ChatItem, ChatAdapter.ChatViewHolder> {

    private static final int VIEW_USER = 0;
    private static final int VIEW_ASSISTANT = 1;
    private static final int VIEW_ERROR = 2;

    public ChatAdapter() {
        super(DIFF);
    }

    @Override
    public int getItemViewType(int position) {
        switch (getItem(position).getType()) {
            case USER:
                return VIEW_USER;
            case ERROR:
                return VIEW_ERROR;
            default:
                return VIEW_ASSISTANT;
        }
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout;
        if (viewType == VIEW_USER) {
            layout = R.layout.item_chat_user;
        } else if (viewType == VIEW_ERROR) {
            layout = R.layout.item_chat_error;
        } else {
            layout = R.layout.item_chat_assistant;
        }
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatItem item = getItem(position);
        if (item.getType() == ChatItem.Type.ASSISTANT) {
            int accent = ContextCompat.getColor(holder.itemView.getContext(), R.color.neon_cyan);
            holder.text.setText(ChatMarkdown.render(item.getText(), accent));
        } else {
            holder.text.setText(item.getText());
        }
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        final TextView text;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.tvMessage);
        }
    }

    private static final DiffUtil.ItemCallback<ChatItem> DIFF = new DiffUtil.ItemCallback<ChatItem>() {
        @Override
        public boolean areItemsTheSame(@NonNull ChatItem oldItem, @NonNull ChatItem newItem) {
            // Mesajlar değişmez nesnelerdir; aynı referans aynı mesajdır
            return oldItem == newItem;
        }

        @Override
        public boolean areContentsTheSame(@NonNull ChatItem oldItem, @NonNull ChatItem newItem) {
            return oldItem.getType() == newItem.getType() && oldItem.getText().equals(newItem.getText());
        }
    };
}
