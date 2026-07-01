package com.example.mygifs.fagment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.graphics.Color
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.mygifs.data.DatabaseHelper
import com.example.mygifs.R

class GifDetailFragment : Fragment() {

    private lateinit var heartIcon: ImageView
    private lateinit var gifImageView: ImageView
    private lateinit var databaseHelper: DatabaseHelper

    private var gifId: String = ""
    private var gifUrl: String = ""
    private var isFavorite: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Retrieve GIF details from arguments
        arguments?.let {
            gifId = it.getString("gifId") ?: ""
            gifUrl = it.getString("gifUrl") ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.detail_gifs, container, false)
        heartIcon = view.findViewById(R.id.img_favorite)
        gifImageView = view.findViewById(R.id.img_gif_detail)

        // Initialize DatabaseHelper
        databaseHelper = DatabaseHelper(requireContext())

        // Đặt bán kính bo tròn
        val cornerRadius = 20

        // Load GIF and display it
        Glide
            .with(this)
            .load(gifUrl)
            .apply(RequestOptions().transform(RoundedCorners(cornerRadius))) // Bo tròn ảnh
            .into(gifImageView)

        // Set initial heart icon color based on database status
        updateHeartIcon()

        // Set click listener for the heart icon
        heartIcon.setOnClickListener {
            toggleFavoriteStatus()
        }

        return view
    }

    private fun updateHeartIcon() {
        // Check if this GIF is in favorites and set the heart icon color accordingly
        isFavorite = databaseHelper.getFavoriteStatus(gifId) == 1
        (if (isFavorite) Color.RED else Color.DKGRAY).let { heartIcon.setColorFilter(it) }
    }

    private fun toggleFavoriteStatus() {
        isFavorite = !isFavorite
        databaseHelper.insertOrUpdateFavorite(gifId ,gifUrl, if (isFavorite) 1 else 0)
        updateHeartIcon() // Update icon color
        Log.d("database", "toggleFavoriteStatus: add gif in database success!")
    }

    companion object {
        fun newInstance(gifId: String, gifUrl: String) = GifDetailFragment().apply {
            arguments = Bundle().apply {
                putString("gifId", gifId)
                putString("gifUrl", gifUrl)
            }
        }
    }
}
