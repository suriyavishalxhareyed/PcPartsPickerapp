// PartsMenuAdapter.java
package com.example.pcpartspickercc.mainparts;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.pcpartspickercc.R;
import com.example.pcpartspickercc.mainparts.parts.Cpusview;
import com.example.pcpartspickercc.mainparts.parts.Gpusview;
import com.example.pcpartspickercc.mainparts.parts.Mbsview;
import com.example.pcpartspickercc.mainparts.parts.Ramsview;
import com.example.pcpartspickercc.mainparts.parts.Ssdsview;

import java.util.ArrayList;

public class PartsMenuAdapter extends RecyclerView.Adapter<PartsMenuAdapter.PartVH> {

    private ArrayList<String> partNames;
    private Context context;

    public PartsMenuAdapter(Context context, ArrayList<String> partNames) {
        this.context = context;
        this.partNames = partNames;
    }

    @Override
    public PartVH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_part_entry, parent, false);
        return new PartVH(v);
    }

    @Override
    public void onBindViewHolder(PartVH holder, int position) {
        String name = partNames.get(position);
        holder.txtPartName.setText(name);

        holder.btnOpenPart.setOnClickListener(v -> {
            Intent intent = null;
            switch (name) {
                case "CPUs":
                    intent = new Intent(context, Cpusview.class);
                    break;
                case "GPUs":
                    intent = new Intent(context, Gpusview.class);
                    break;
                case "RAM":
                    intent = new Intent(context, Ramsview.class);
                    break;
                case "SSDs":
                    intent = new Intent(context, Ssdsview.class);
                    break;
                case "Motherboards":
                    intent = new Intent(context, Mbsview.class);
                    break;
            }
            if (intent != null) {
                context.startActivity(intent);
            }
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

