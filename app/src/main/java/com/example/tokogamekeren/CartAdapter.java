package com.example.tokogamekeren;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    public interface OnCartAction {
        void onRemove(CartItem item);
        void onQtyChange(CartItem item, int newQty);
    }

    private Context context;
    private List<CartItem> items;
    private OnCartAction listener;

    public CartAdapter(Context context, List<CartItem> items, OnCartAction listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = items.get(position);

        holder.tvTitle.setText(item.title);
        holder.tvPrice.setText("Rp " + item.price);
        holder.tvQty.setText(String.valueOf(item.qty));
        holder.tvSubtotal.setText("Subtotal: Rp " + (item.price * item.qty));

        // Tampilkan gambar jika ada URL-nya
        if (item.imageUrl != null && !item.imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_game_placeholder) // placeholder jika gambar loading
                    .error(R.drawable.ic_error_image) // gambar jika error
                    .into(holder.ivGameImage);
        } else {
            holder.ivGameImage.setImageResource(R.drawable.ic_game_placeholder);
        }

        holder.btnIncrease.setOnClickListener(v -> {
            int newQty = item.qty + 1;
            listener.onQtyChange(item, newQty);
        });

        holder.btnDecrease.setOnClickListener(v -> {
            if (item.qty > 1) {
                int newQty = item.qty - 1;
                listener.onQtyChange(item, newQty);
            }
        });

        holder.btnRemove.setOnClickListener(v -> {
            listener.onRemove(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivGameImage; // BARU
        TextView tvTitle, tvPrice, tvQty, tvSubtotal;
        Button btnIncrease, btnDecrease, btnRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);

            ivGameImage = itemView.findViewById(R.id.ivCartImage); // BARU
            tvTitle = itemView.findViewById(R.id.tvCartTitle);
            tvPrice = itemView.findViewById(R.id.tvCartPrice);
            tvQty = itemView.findViewById(R.id.tvCartQty);
            tvSubtotal = itemView.findViewById(R.id.tvCartSubtotal);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnRemove = itemView.findViewById(R.id.btnRemoveCart);
        }
    }
}