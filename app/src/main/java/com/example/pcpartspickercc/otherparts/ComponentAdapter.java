package com.example.pcpartspickercc.otherparts;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.R;

import java.util.List;

public class ComponentAdapter extends RecyclerView.Adapter<ComponentAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(String componentName);
    }

    private List<String> componentList;
    private OnItemClickListener listener;

    public ComponentAdapter(List<String> componentList, OnItemClickListener listener) {
        this.componentList = componentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_component, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String componentName = componentList.get(position);
        holder.txtComponentName.setText(componentName);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(componentName));
    }

    @Override
    public int getItemCount() {
        return componentList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtComponentName;
        ViewHolder(View itemView) {
            super(itemView);
            txtComponentName = itemView.findViewById(R.id.txtComponentName);
        }
    }
}

