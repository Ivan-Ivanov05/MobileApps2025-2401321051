package bg.uni_plovdiv.fmi.movietracker.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import bg.uni_plovdiv.fmi.movietracker.R
import bg.uni_plovdiv.fmi.movietracker.databinding.FragmentSearchBinding
import bg.uni_plovdiv.fmi.movietracker.ui.common.AppViewModelProvider
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {
    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SearchViewModel by viewModels { AppViewModelProvider.Factory }
    private val adapter = SearchAdapter(onAdd = { viewModel.addToList(it) })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.recyclerResults.adapter = adapter
        binding.inputSearch.doAfterTextChanged { viewModel.onQueryChanged(it?.toString().orEmpty()) }
        binding.inputSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.retry()
                true
            } else {
                false
            }
        }
        binding.buttonRetry.setOnClickListener { viewModel.retry() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect(::render) }
                launch {
                    viewModel.events.collect { event ->
                        val message = when (event) {
                            is SearchEvent.Added -> getString(R.string.added_to_list, event.title)
                            is SearchEvent.AlreadyInList -> getString(R.string.already_in_list, event.title)
                        }
                        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun render(state: SearchUiState) = with(binding) {
        progress.visibility = if (state is SearchUiState.Loading) View.VISIBLE else View.GONE
        adapter.submitList((state as? SearchUiState.Success)?.results.orEmpty())
        buttonRetry.visibility = if (state is SearchUiState.Error) View.VISIBLE else View.GONE
        val message = when (state) {
            SearchUiState.Idle -> getString(R.string.search_idle)
            SearchUiState.Empty -> getString(R.string.search_empty)
            is SearchUiState.Error ->
                getString(if (state.isNetwork) R.string.error_no_internet else R.string.error_generic)
            else -> null
        }
        layoutMessage.visibility = if (message == null) View.GONE else View.VISIBLE
        textMessage.text = message
    }

    override fun onDestroyView() {
        binding.recyclerResults.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
