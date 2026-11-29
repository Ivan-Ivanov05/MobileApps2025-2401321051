package bg.uni_plovdiv.fmi.movietracker.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.SearchView
import androidx.core.view.MenuProvider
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
import bg.uni_plovdiv.fmi.movietracker.data.settings.ThemePreferences
import bg.uni_plovdiv.fmi.movietracker.databinding.FragmentMyListBinding
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStats
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.SortOrder
import bg.uni_plovdiv.fmi.movietracker.domain.ThemeMode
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
        setupMenu()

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
                launch { viewModel.stats.collect(::renderStats) }
                viewModel.movies.collect { movies ->
                    adapter.submitList(movies)
                    val query = viewModel.query.value
                    binding.textEmpty.text =
                        if (query.isBlank()) getString(R.string.empty_list) else getString(R.string.no_match, query)
                    binding.textEmpty.visibility = if (movies.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    private fun renderStats(stats: MovieStats) {
        binding.textStats.visibility = if (stats.total == 0) View.GONE else View.VISIBLE
        val average = stats.averageRating
        binding.textStats.text = if (average == null) {
            getString(R.string.stats_no_rating, stats.total, stats.watched)
        } else {
            getString(R.string.stats_with_rating, stats.total, stats.watched, average)
        }
    }

    private fun setupMenu() {
        requireActivity().addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_my_list, menu)
                    setupSearch(menu.findItem(R.id.action_search))
                }

                override fun onPrepareMenu(menu: Menu) {
                    val checkedId = when (viewModel.sort.value) {
                        SortOrder.DATE -> R.id.sort_date
                        SortOrder.TITLE -> R.id.sort_title
                        SortOrder.RATING -> R.id.sort_rating
                    }
                    menu.findItem(checkedId)?.isChecked = true
                    val themeId = when (ThemePreferences(requireContext()).themeMode) {
                        ThemeMode.SYSTEM -> R.id.theme_system
                        ThemeMode.LIGHT -> R.id.theme_light
                        ThemeMode.DARK -> R.id.theme_dark
                    }
                    menu.findItem(themeId)?.isChecked = true
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    themeFor(menuItem.itemId)?.let { mode ->
                        changeTheme(mode)
                        return true
                    }
                    val order = when (menuItem.itemId) {
                        R.id.sort_date -> SortOrder.DATE
                        R.id.sort_title -> SortOrder.TITLE
                        R.id.sort_rating -> SortOrder.RATING
                        else -> return false
                    }
                    viewModel.setSort(order)
                    requireActivity().invalidateMenu()
                    return true
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED,
        )
    }

    private fun themeFor(itemId: Int): ThemeMode? = when (itemId) {
        R.id.theme_system -> ThemeMode.SYSTEM
        R.id.theme_light -> ThemeMode.LIGHT
        R.id.theme_dark -> ThemeMode.DARK
        else -> null
    }

    /** Записва избора и сменя темата веднага (Activity-то се пресъздава автоматично). */
    private fun changeTheme(mode: ThemeMode) {
        val prefs = ThemePreferences(requireContext())
        if (prefs.themeMode == mode) return
        prefs.themeMode = mode
        AppCompatDelegate.setDefaultNightMode(mode.nightMode)
    }

    private fun setupSearch(item: MenuItem) {
        val searchView = item.actionView as SearchView
        searchView.queryHint = getString(R.string.search_my_list)
        val current = viewModel.query.value
        if (current.isNotEmpty()) {
            item.expandActionView()
            searchView.setQuery(current, false)
        }
        searchView.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean = false

                override fun onQueryTextChange(newText: String?): Boolean {
                    viewModel.setQuery(newText.orEmpty())
                    return true
                }
            },
        )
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
