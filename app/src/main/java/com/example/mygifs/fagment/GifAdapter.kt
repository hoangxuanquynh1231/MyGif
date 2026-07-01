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
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.mygifs.data.DataClass
import com.example.mygifs.onClick.OnClickListener
import com.example.mygifs.onClick.OnLongClickListener
import com.example.mygifs.R

class GifAdapter(private val listener: OnClickListener,
                 private val longListenter : OnLongClickListener
) : ListAdapter<DataClass.Gif, GifAdapter.GifViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GifViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_gifs, parent, false)
        return GifViewHolder(view)
    }

    override fun onBindViewHolder(holder: GifViewHolder, position: Int) {
        val gif = getItem(position)
        holder.bind(gif)
    }

    inner class GifViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val imageView = view.findViewById<ImageView>(R.id.img_gif)

        // Đặt bán kính bo tròn
        val cornerRadius = 5

        fun bind(gif: DataClass.Gif) {
            Glide
                .with(itemView.context)
                .load(gif.images.original.url)
                .placeholder(R.drawable.loading_item)
                .centerCrop()
                .apply(RequestOptions().transform(RoundedCorners(cornerRadius))) // Bo tròn ảnh
                .into(imageView)

            // Xử lý sự kiện nhấn vào ảnh GIF
            imageView.setOnClickListener {
                listener.onClickGif(gif.id, gif.images.original.url)
                Log.d("GifAdapter", "GIF clicked: ${gif.id}")
            }

            // Xử lý sự kiện nhấn giữ vào ảnh GIF
            imageView.setOnLongClickListener {
                longListenter.onLongClick(gif)
                true
            }
        }
    }

    fun addGifs(newGifs: List<DataClass.Gif>) {
        if (newGifs.isNotEmpty()) {
            // Lấy danh sách hiện tại, toMutableList dùng để chuyển đổi thành danh sách có thể thay đổi
            val currentList = currentList.toMutableList()
            // Lọc GIF mới để chỉ thêm những GIF chưa có trong currentList
            val newGifsFilter = newGifs.filter { newGif -> currentList.none { it.id == newGif.id} }
            currentList.addAll(newGifsFilter) // Thêm GIF mới vào danh sách hiện tại
            submitList(currentList) // Cập nhật danh sách cho RecyclerView
        }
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
