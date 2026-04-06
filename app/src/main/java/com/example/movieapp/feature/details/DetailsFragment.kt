package com.example.movieapp.feature.details

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.core.common.Result
import com.example.feature.details.databinding.FragmentDetailsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetailsFragment : Fragment() {

    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailsViewModel by viewModels()
    private val args: DetailsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupFavoriteButton()

        viewModel.loadMovieDetails(args.imdbId)
        viewModel.checkFavoriteStatus(args.imdbId)
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.movieDetails.collect { result ->
                when (result) {
                    is Result.Loading -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.scrollView.visibility = View.GONE
                    }
                    is Result.Success -> {
                        binding.progressBar.visibility = View.GONE
                        binding.scrollView.visibility = View.VISIBLE
                        displayMovieDetails(result.data)
                    }
                    is Result.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(
                            requireContext(),
                            "Error: ${result.exception.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isFavorite.collect { isFavorite ->
                updateFavoriteButton(isFavorite)
            }
        }
    }

    private fun displayMovieDetails(details: com.example.core.network.MovieDetails) {
        binding.apply {
            tvTitle.text = details.Title
            tvYear.text = details.Year
            tvRated.text = "Rated: ${details.Rated}"
            tvRuntime.text = "Runtime: ${details.Runtime}"
            tvGenre.text = "Genre: ${details.Genre}"
            tvDirector.text = "Director: ${details.Director}"
            tvWriter.text = "Writer: ${details.Writer}"
            tvActors.text = "Actors: ${details.Actors}"
            tvPlot.text = details.Plot
            tvImdbRating.text = "IMDb Rating: ${details.imdbRating}/10 (${details.imdbVotes} votes)"

            Glide.with(root.context)
                .load(details.Poster)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(ivPoster)
        }
    }

    private fun setupFavoriteButton() {
        binding.btnFavorite.setOnClickListener {
            viewModel.toggleFavorite(args.imdbId)
        }
    }

    private fun updateFavoriteButton(isFavorite: Boolean) {
        binding.btnFavorite.text = if (isFavorite) "❤️ Remove from Favorites" else "🤍 Add to Favorites"
        binding.btnFavorite.isEnabled = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}