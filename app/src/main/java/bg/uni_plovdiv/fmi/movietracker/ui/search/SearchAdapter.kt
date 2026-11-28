package bg.uni_plovdiv.fmi.movietracker.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import bg.uni_plovdiv.fmi.movietracker.databinding.ItemSearchResultBinding
import bg.uni_plovdiv.fmi.movietracker.domain.SearchResult
import bg.uni_plovdiv.fmi.movietracker.ui.common.loadPoster
import bg.uni_plovdiv.fmi.movietracker.ui.common.subtitleOf

class SearchAdapter(
    private val onAdd: (SearchResult) -> Unit,
) : ListAdapter<SearchResult, SearchAdapter.ViewHolder>(Diff) {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemSearchResultBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val binding: ItemSearchResultBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(result: SearchResult) = with(binding) {
            textTitle.text = result.title
            textSubtitle.text = subtitleOf(result.year, result.genre)
            imagePoster.loadPoster(result.posterUrl)
            buttonAdd.setOnClickListener { onAdd(result) }
        }
    }

    private object Diff : DiffUtil.ItemCallback<SearchResult>() {
        override fun areItemsTheSame(oldItem: SearchResult, newItem: SearchResult) =
            oldItem.remoteId == newItem.remoteId

        override fun areContentsTheSame(oldItem: SearchResult, newItem: SearchResult) = oldItem == newItem
    }
}
