package bg.uni_plovdiv.fmi.movietracker.ui.edit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import bg.uni_plovdiv.fmi.movietracker.R
import bg.uni_plovdiv.fmi.movietracker.databinding.FragmentEditMovieBinding
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.domain.ValidationError
import bg.uni_plovdiv.fmi.movietracker.ui.common.AppViewModelProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class EditMovieFragment : Fragment() {
    private var _binding: FragmentEditMovieBinding? = null
    private val binding get() = _binding!!
    private val viewModel: EditMovieViewModel by viewModels { AppViewModelProvider.Factory }
    private var formFilled = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditMovieBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // След rotation EditText-ите сами пазят текста си - попълваме само първия път.
        formFilled = savedInstanceState != null

        binding.toggleStatus.addOnButtonCheckedListener { _, _, _ -> updateRatingVisibility() }
        binding.buttonSave.setOnClickListener { viewModel.save(readForm()) }
        setupBackConfirmation()

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.state.collect(::render) }
                launch {
                    viewModel.events.collect { event ->
                        if (event is EditEvent.Saved) {
                            Toast.makeText(requireContext(), R.string.movie_saved, Toast.LENGTH_SHORT).show()
                            findNavController().navigateUp()
                        }
                    }
                }
            }
        }
    }

    /** При „назад“ с незапазени промени пита потребителя дали да ги изхвърли. */
    private fun setupBackConfirmation() {
        val callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!viewModel.hasUnsavedChanges(readForm())) {
                    leave()
                    return
                }
                MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.discard_title)
                    .setMessage(R.string.discard_message)
                    .setNegativeButton(R.string.keep_editing, null)
                    .setPositiveButton(R.string.discard) { _, _ -> leave() }
                    .show()
            }

            private fun leave() {
                isEnabled = false
                findNavController().navigateUp()
            }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, callback)
    }

    private fun render(state: EditUiState) {
        if (state.isLoaded && !formFilled) {
            formFilled = true
            with(binding) {
                inputTitle.setText(state.form.title)
                inputYear.setText(state.form.year)
                inputGenre.setText(state.form.genre)
                inputOverview.setText(state.form.overview)
                inputNote.setText(state.form.note)
                ratingInput.rating = state.form.rating.toFloat()
                toggleStatus.check(
                    if (state.form.status == MovieStatus.WATCHED) R.id.buttonWatched else R.id.buttonWatchlist,
                )
            }
        }
        updateRatingVisibility()
        binding.layoutTitle.error =
            if (ValidationError.TITLE_REQUIRED in state.errors) getString(R.string.error_title_required) else null
        binding.layoutYear.error =
            if (ValidationError.YEAR_INVALID in state.errors) getString(R.string.error_year_invalid) else null
    }

    private fun updateRatingVisibility() {
        // Оценка има смисъл само за вече гледан филм
        binding.ratingInput.isEnabled = binding.toggleStatus.checkedButtonId == R.id.buttonWatched
        binding.ratingInput.alpha = if (binding.ratingInput.isEnabled) 1f else 0.4f
    }

    private fun readForm() = with(binding) {
        MovieForm(
            title = inputTitle.text?.toString().orEmpty(),
            year = inputYear.text?.toString().orEmpty(),
            genre = inputGenre.text?.toString().orEmpty(),
            overview = inputOverview.text?.toString().orEmpty(),
            note = inputNote.text?.toString().orEmpty(),
            status = if (toggleStatus.checkedButtonId == R.id.buttonWatched) {
                MovieStatus.WATCHED
            } else {
                MovieStatus.WATCHLIST
            },
            rating = ratingInput.rating.toInt(),
        )
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
