package com.suriya.pcpartspickerapp.mainparts;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;
import com.suriya.pcpartspickerapp.mainparts.parts.GenericPartSelectionActivity;

import java.util.ArrayList;

public class PartsMenuAdapter extends RecyclerView.Adapter<PartsMenuAdapter.PartVH> {

    private final ArrayList<String> partNames;
    private final Context context;

    public PartsMenuAdapter(Context context, ArrayList<String> partNames) {
        this.context = context;
        this.partNames = partNames;
    }

    @NonNull
    @Override
    public PartVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_part_entry, parent, false);
        return new PartVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PartVH holder, int position) {
        String name = partNames.get(position);
        holder.txtPartName.setText(name);

        holder.btnOpenPart.setOnClickListener(v -> {
            // Reusing the same activity for ALL parts
            Intent intent = new Intent(context, GenericPartSelectionActivity.class);
            intent.putExtra("CATEGORY", name);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return partNames.size();
    }

    static class PartVH extends RecyclerView.ViewHolder {
        TextView txtPartName;
        Button btnOpenPart;
        PartVH(View itemView) {
            super(itemView);
            txtPartName = itemView.findViewById(R.id.txtPartName);
            btnOpenPart = itemView.findViewById(R.id.btnOpenPart);
        }
    }
}
