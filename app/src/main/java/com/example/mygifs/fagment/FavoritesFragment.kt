package com.example.mygifs.fagment

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.mygifs.data.DataClass
import com.example.mygifs.data.DatabaseHelper
import com.example.mygifs.onClick.OnClickListener
import com.example.mygifs.onClick.OnLongClickListener
import com.example.mygifs.R

class FavoritesFragment : Fragment(), OnClickListener, OnLongClickListener {
    private lateinit var textView: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FavoriteGifsAdapter
    private lateinit var databaseHelper: DatabaseHelper

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.recycler_view_favorite, container, false)

        textView = view.findViewById(R.id.txt_noGif)
        recyclerView = view.findViewById(R.id.rcv_favorite)
        recyclerView.layoutManager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL) // 2 cột

        // Khởi tạo DatabaseHelper
        databaseHelper = DatabaseHelper(requireContext())

        // Lấy danh sách GIF yêu thích từ database
        val favoriteGifs = databaseHelper.getAllFavoriteGifs()
        if (favoriteGifs.isEmpty()) {
            textView.setText("No Favorite Gif")
        } else {

            // Gán dữ liệu cho adapter
            adapter = FavoriteGifsAdapter(favoriteGifs, this, this)
            recyclerView.adapter = adapter
        }

        return view
    }

    override fun onClickGif(gifId: String, gifUrl: String) {
        // Xử lý sự kiện khi một GIF được nhấn
        val fragment = GifDetailFragment.newInstance(gifId, gifUrl)
        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout, fragment)
            .addToBackStack(null)
            .commit()
    }

    override fun onLongClick(gif: DataClass.Gif) {
        showOptional(gif)
    }

    private fun showOptional(gif: DataClass.Gif) {
        val option = arrayOf("save gif", "share")

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("choose an option")
            .setItems(option) { _, which ->
                when (which) {
                    0 -> saveGifToPhone(gif)
                    1 -> share(gif)
                }
            }
            .show()
    }

    private fun saveGifToPhone(gif: DataClass.Gif) {
        // Get the URL of the GIF to download
        val gifUrl = gif.images.original.url

        // Use DownloadManager to download the GIF
        val request = DownloadManager.Request(Uri.parse(gifUrl)).apply {
            setTitle("Downloading GIF")
            setDescription("Saving ${gif.id} to your gallery")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "GIF_${gif.id}.gif")
        }

        // Get the DownloadManager and start the download
        val downloadManager =
            requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        downloadManager.enqueue(request)

        // Notify user
        Toast.makeText(requireContext(), "Downloading GIF...", Toast.LENGTH_SHORT).show()
    }

    private fun share(gif: DataClass.Gif) {
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, gif.images.original.url)
        startActivity(Intent.createChooser(intent, "Share gif"))
    }
}