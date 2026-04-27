package com.suriya.pcpartspickerapp.ai;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.suriya.pcpartspickerapp.cart.CartItem;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suriya.pcpartspickerapp.R;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private List<ChatMessage> messages;

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        holder.txtMessage.setText(msg.getText());

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.txtMessage.getLayoutParams();
        params.setMargins(8, 12, 8, 12);
        
        GradientDrawable drawable = new GradientDrawable();

        if (msg.isUser()) {
            params.gravity = Gravity.END;
            drawable.setCornerRadii(new float[]{36f, 36f, 8f, 36f, 36f, 36f, 36f, 36f}); // sharp bottom-left/right depending on RTL, assuming sharp bottom-right for user
            // To get primary color from theme
            int colorPrimary = holder.itemView.getContext().getResources().getColor(R.color.brand_green, holder.itemView.getContext().getTheme());
            drawable.setColor(colorPrimary);
            holder.txtMessage.setTextColor(Color.WHITE);
        } else {
            params.gravity = Gravity.START;
            drawable.setCornerRadii(new float[]{8f, 36f, 36f, 36f, 36f, 36f, 36f, 36f}); // sharp top-left
            // Light grey for AI bubbles
            drawable.setColor(Color.parseColor("#E0E0E0"));
            holder.txtMessage.setTextColor(Color.BLACK);
        }
        
        holder.txtMessage.setLayoutParams(params);
        holder.txtMessage.setBackground(drawable);
        // Modern padding
        holder.txtMessage.setPadding(40, 24, 40, 24);

        if (msg.getProduct() != null) {
            holder.btnAddToCart.setVisibility(View.VISIBLE);
            holder.btnAddToCart.setText("🛒 Add " + msg.getProduct().getName() + " to Cart");
            holder.btnAddToCart.setOnClickListener(v -> {
                com.suriya.pcpartspickerapp.model.Product p = msg.getProduct();
                CartItem.add(p.getName(), String.valueOf(p.getPrice()), 1, p.getAmazonUrl(), p.getAsin());
                Toast.makeText(v.getContext(), "Added " + p.getName() + " to cart!", Toast.LENGTH_SHORT).show();
                // Redirect to cart for confirmation
                v.getContext().startActivity(new Intent(v.getContext(), com.suriya.pcpartspickerapp.cart.CartActivity.class));
            });
        } else {
            holder.btnAddToCart.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtMessage;
        Button btnAddToCart;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtMessage = itemView.findViewById(R.id.txtMessage);
            btnAddToCart = itemView.findViewById(R.id.btnChatAddToCart);
        }
    }
}
