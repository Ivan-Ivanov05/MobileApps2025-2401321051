package bg.uni_plovdiv.fmi.movietracker.ui.details

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import bg.uni_plovdiv.fmi.movietracker.R
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.databinding.FragmentDetailsBinding
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.ui.common.AppViewModelProvider
import bg.uni_plovdiv.fmi.movietracker.ui.common.loadPoster
import bg.uni_plovdiv.fmi.movietracker.ui.common.subtitleOf
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class DetailsFragment : Fragment() {
    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DetailsViewModel by viewModels { AppViewModelProvider.Factory }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonEdit.setOnClickListener {
            findNavController().navigate(
                R.id.action_details_to_edit,
                bundleOf("movieId" to viewModel.movieId, "screenTitle" to getString(R.string.title_edit_movie)),
            )
        }
        binding.buttonShare.setOnClickListener { shareMovie() }
        binding.buttonDelete.setOnClickListener { confirmDelete() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.movie.collect { movie -> movie?.let(::render) }
            }
        }
    }

    private fun render(movie: Movie) = with(binding) {
        textTitle.text = movie.title
        textSubtitle.text = subtitleOf(movie.year, movie.genre)
        imagePoster.loadPoster(movie.posterUrl)
        val watched = movie.status == MovieStatus.WATCHED
        chipStatus.text = getString(if (watched) R.string.status_watched else R.string.status_watchlist)
        ratingBar.rating = movie.rating.toFloat()
        ratingBar.visibility = if (watched && movie.rating > 0) View.VISIBLE else View.GONE
        textOverview.text = movie.overview?.takeIf { it.isNotBlank() } ?: getString(R.string.no_overview)
        textNote.text = movie.note
        textNote.visibility = if (movie.note.isBlank()) View.GONE else View.VISIBLE
    }

    /** Share Intent - изпраща информация за филма към друго приложение (Viber, Messenger, Gmail...). */
    private fun shareMovie() {
        val text = viewModel.shareText() ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, viewModel.movie.value?.title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, getString(R.string.share_chooser)))
    }

    private fun confirmDelete() {
        val title = viewModel.movie.value?.title ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete)
            .setMessage(title)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.delete {
                    if (isAdded) findNavController().navigateUp()
                }
            }
            .show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
