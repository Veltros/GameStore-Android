package com.example.tokogamekeren;

import android.content.Context;
import android.content.Intent;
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

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {
    private Context context;
    private List<Game> games;
    private OnItemAction listener;
    private boolean isAdmin;
    private int userId; // BARU: untuk detail game

    // Constructor untuk User
    public GameAdapter(Context context, List<Game> games, OnItemAction listener, boolean isAdmin, int userId) {
        this.context = context;
        this.games = games;
        this.listener = listener;
        this.isAdmin = isAdmin;
        this.userId = userId;
    }

    // Constructor untuk Admin (kompatibilitas)
    public GameAdapter(Context context, List<Game> games, OnItemAction listener, boolean isAdmin) {
        this(context, games, listener, isAdmin, -1);
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        Game game = games.get(position);

        holder.tvTitle.setText(game.getTitle());
        holder.tvPrice.setText("Rp " + game.getPrice());
        holder.tvDescription.setText(game.getDescription());

        // Load gambar
        if (game.getImageUrl() != null && !game.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(game.getImageUrl())
                    .placeholder(R.drawable.ic_game_placeholder)
                    .error(R.drawable.ic_error_image)
                    .into(holder.ivGameImage);
        } else {
            holder.ivGameImage.setImageResource(R.drawable.ic_game_placeholder);
        }

        // Tampilkan tombol sesuai role
        if (isAdmin) {
            holder.btnAddToCart.setVisibility(View.GONE);
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);
        } else {
            holder.btnAddToCart.setVisibility(View.VISIBLE);
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(game));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(game));
        holder.btnAddToCart.setOnClickListener(v -> listener.onAddToCart(game));

        // BARU: Click listener untuk item game (buka detail)
        holder.itemView.setOnClickListener(v -> {
            if (!isAdmin) { // Hanya untuk user, admin tidak perlu detail
                Intent intent = new Intent(context, GameDetailActivity.class);
                intent.putExtra("gameId", game.getId());
                intent.putExtra("userId", userId);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return games.size();
    }

    public static class GameViewHolder extends RecyclerView.ViewHolder {
        ImageView ivGameImage;
        TextView tvTitle, tvPrice, tvDescription;
        Button btnEdit, btnDelete, btnAddToCart;

        public GameViewHolder(@NonNull View itemView) {
            super(itemView);
            ivGameImage = itemView.findViewById(R.id.ivGameImage);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}