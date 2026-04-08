package com.example.b22dcat145;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<Movie> movieList;
    private OnMovieClickListener listener;

    public interface OnMovieClickListener {
        void onBookClick(Movie movie);
    }

    public MovieAdapter(List<Movie> movieList, OnMovieClickListener listener) {
        this.movieList = movieList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        holder.tvTitle.setText(movie.getTitle() != null ? movie.getTitle() : "Không có tên");
        holder.tvDesc.setText(movie.getDescription() != null ? movie.getDescription() : "");

        Context context = holder.itemView.getContext();
        // Kiểm tra tránh crash nếu imageName bị null trên Firebase
        if (movie.getImageName() != null && !movie.getImageName().isEmpty()) {
            int resId = context.getResources().getIdentifier(movie.getImageName(), "drawable", context.getPackageName());
            if (resId != 0) {
                holder.ivPoster.setImageResource(resId);
            } else {
                holder.ivPoster.setImageResource(R.mipmap.ic_launcher);
            }
        } else {
            holder.ivPoster.setImageResource(R.mipmap.ic_launcher);
        }

        holder.btnBook.setOnClickListener(v -> listener.onBookClick(movie));
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvDesc;
        Button btnBook;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivMoviePoster);
            tvTitle = itemView.findViewById(R.id.tvMovieTitle);
            tvDesc = itemView.findViewById(R.id.tvMovieDesc);
            btnBook = itemView.findViewById(R.id.btnBook);
        }
    }
}