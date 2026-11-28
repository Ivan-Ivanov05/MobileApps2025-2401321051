package bg.uni_plovdiv.fmi.movietracker.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import bg.uni_plovdiv.fmi.movietracker.R
import bg.uni_plovdiv.fmi.movietracker.data.local.Movie
import bg.uni_plovdiv.fmi.movietracker.databinding.ItemMovieBinding
import bg.uni_plovdiv.fmi.movietracker.domain.MovieStatus
import bg.uni_plovdiv.fmi.movietracker.ui.common.loadPoster
import bg.uni_plovdiv.fmi.movietracker.ui.common.subtitleOf

class MovieAdapter(
    private val onClick: (Movie) -> Unit,
    private val onToggle: (Movie) -> Unit,
) : ListAdapter<Movie, MovieAdapter.ViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: Movie) = with(binding) {
            val context = root.context
            textTitle.text = movie.title
            textSubtitle.text = subtitleOf(movie.year, movie.genre)
            imagePoster.loadPoster(movie.posterUrl)
            val watched = movie.status == MovieStatus.WATCHED
            chipStatus.text = context.getString(if (watched) R.string.status_watched else R.string.status_watchlist)
            ratingBar.rating = movie.rating.toFloat()
            ratingBar.visibility = if (watched && movie.rating > 0) android.view.View.VISIBLE else android.view.View.GONE
            buttonToggle.setIconResource(if (watched) R.drawable.ic_list else R.drawable.ic_check)
            buttonToggle.contentDescription =
                context.getString(if (watched) R.string.mark_watchlist else R.string.mark_watched)
            buttonToggle.setOnClickListener { onToggle(movie) }
            root.setOnClickListener { onClick(movie) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie) = oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Movie, newItem: Movie) = oldItem == newItem
    }
}
