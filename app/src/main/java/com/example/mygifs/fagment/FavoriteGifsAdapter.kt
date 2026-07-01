package com.example.mygifs.fagment

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mygifs.data.DataClass
import com.example.mygifs.onClick.OnClickListener
import com.example.mygifs.onClick.OnLongClickListener
import com.example.mygifs.R


class FavoriteGifsAdapter(private val gifList: List<DataClass.Gif>,
                          private val listener: OnClickListener,
                          private val longListenter : OnLongClickListener
) : ListAdapter<DataClass.Gif, FavoriteGifsAdapter.GifViewHolder>(DiffCallback) {

    inner class GifViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val gifImageView: ImageView = view.findViewById(R.id.img_gif)

        fun bind(gif: DataClass.Gif) {
            Glide
                .with(itemView.context)
                .load(gif.images.original.url)
                //.apply(RequestOptions().transform(RoundedCorners(cornerRadius))) // Bo tròn ảnh
                .into(gifImageView)

            // Xử lý sự kiện nhấn vào ảnh GIF
            gifImageView.setOnClickListener {
                listener.onClickGif(gif.id, gif.images.original.url)
                Log.d("GifAdapter", "GIF clicked: ${gif.id}")
            }

            // Xử lý sự kiện nhấn giữ vào ảnh GIF
            gifImageView.setOnLongClickListener {
                longListenter.onLongClick(gif)
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GifViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_gifs, parent, false)
        return GifViewHolder(view)
    }

    override fun onBindViewHolder(holder: GifViewHolder, position: Int) {
        val gif = gifList[position]
       holder.bind(gif)

    }

    override fun getItemCount(): Int {
        return gifList.size
    }

    companion object DiffCallback : DiffUtil.ItemCallback<DataClass.Gif>() {
        override fun areItemsTheSame(oldItem: DataClass.Gif, newItem: DataClass.Gif): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: DataClass.Gif, newItem: DataClass.Gif): Boolean {
            return oldItem == newItem
        }
    }
}
