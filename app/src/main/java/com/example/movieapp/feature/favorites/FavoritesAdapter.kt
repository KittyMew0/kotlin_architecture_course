package com.example.movieapp.feature.favorites

package com.example.feature.favorites

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.core.network.MovieSummary
import com.example.feature.favorites.databinding.ItemFavoriteBinding

class FavoritesAdapter(
    private val onItemClick: (MovieSummary) -> Unit,
    private val onRemoveClick: (MovieSummary) -> Unit
) : RecyclerView.Adapter<FavoritesAdapter.FavoritesViewHolder>() {

    private var favorites = listOf<MovieSummary>()

    fun submitList(newFavorites: List<MovieSummary>) {
        favorites = newFavorites
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritesViewHolder {
        val binding = ItemFavoriteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return FavoritesViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FavoritesViewHolder, position: Int) {
        holder.bind(favorites[position])
    }

    override fun getItemCount() = favorites.size

    inner class FavoritesViewHolder(
        private val binding: ItemFavoriteBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieSummary) {
            binding.tvTitle.text = movie.Title
            binding.tvYear.text = movie.Year

            Glide.with(binding.root.context)
                .load(movie.Poster)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(binding.ivPoster)

            binding.root.setOnClickListener {
                onItemClick(movie)
            }

            binding.btnRemove.setOnClickListener {
                onRemoveClick(movie)
            }
        }
    }
}