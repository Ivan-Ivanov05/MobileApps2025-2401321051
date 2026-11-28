package bg.uni_plovdiv.fmi.movietracker.ui.list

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
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import bg.uni_plovdiv.fmi.movietracker.R
import bg.uni_plovdiv.fmi.movietracker.databinding.FragmentMyListBinding
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.ui.common.AppViewModelProvider
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class MyListFragment : Fragment() {
    private var _binding: FragmentMyListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MyListViewModel by viewModels { AppViewModelProvider.Factory }

    private val adapter = MovieAdapter(
        onClick = { movie ->
            findNavController().navigate(R.id.action_myList_to_details, bundleOf("movieId" to movie.id))
        },
        onToggle = { movie -> viewModel.toggleStatus(movie) },
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMyListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerMovies.adapter = adapter
        attachSwipeToDelete(binding.recyclerMovies)

        binding.filterChips.setOnCheckedStateChangeListener { _, checkedIds ->
            val status = when (checkedIds.firstOrNull()) {
                R.id.chipWatchlist -> MovieStatus.WATCHLIST
                R.id.chipWatched -> MovieStatus.WATCHED
                else -> null
            }
            viewModel.setFilter(status)
        }

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(
                R.id.action_myList_to_edit,
                bundleOf("movieId" to 0L, "screenTitle" to getString(R.string.title_add_movie)),
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.movies.collect { movies ->
                    adapter.submitList(movies)
                    binding.textEmpty.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun attachSwipeToDelete(recyclerView: RecyclerView) {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val movie = adapter.currentList[viewHolder.bindingAdapterPosition]
                viewModel.delete(movie)
                Snackbar.make(binding.root, getString(R.string.movie_deleted, movie.title), Snackbar.LENGTH_LONG)
                    .setAnchorView(binding.fabAdd)
                    .setAction(R.string.undo) { viewModel.undoDelete() }
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(recyclerView)
    }

    override fun onDestroyView() {
        binding.recyclerMovies.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
