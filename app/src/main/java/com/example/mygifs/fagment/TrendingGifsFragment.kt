package com.example.mygifs.fagment

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.mygifs.data.DataClass
import com.example.mygifs.data.DatabaseHelper
import com.example.mygifs.api.GiphyApiService
import com.example.mygifs.onClick.OnClickListener
import com.example.mygifs.onClick.OnLongClickListener
import com.example.mygifs.R
import com.example.mygifs.api.RetrofitInstance
import kotlinx.coroutines.launch
import retrofit2.Response

class TrendingGifsFragment : Fragment(), OnClickListener, OnLongClickListener {
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var gifAdapter: GifAdapter
    private var isLoading = false
    private var currentOffset = 0
    private val limit = 10
    private lateinit var recyclerView: RecyclerView

//    private val apiKey = "4GZIvj0OVh8tCGjyEgLlUBmYQOfzlA1X"
    private val apiKey = "lN77FcPy3vAehAnDnghWu4dYStaFJETS"
//    private val apiKey = "Np3uKA48loXKOftDrZUaQGLZiI8zb54o"
//    private val apiKey = "FvNrVKRogo06ZVXwvpbFeyIiA5pXMTsr"
//    private val apiKey = "A6nrsMQamyQjqPTiFbKH0YfnyRL0nBO0"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.recycler_view_trending, container, false)

        databaseHelper = DatabaseHelper(requireContext())

        recyclerView = view.findViewById(R.id.rcvTrending)

        setupRecyclerView()

        if (isNetworkAvailable()) {
            loadGifs(currentOffset)
        } else {
            loadGifsFromCache()
        }

        return view
    }

    private fun setupRecyclerView() {
        gifAdapter = GifAdapter(this, this)
        recyclerView.layoutManager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        recyclerView.adapter = gifAdapter

        // Thiết lập sự kiện cuộn để tải thêm dữ liệu khi đến gần cuối danh sách
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as StaggeredGridLayoutManager
                val totalItemCount = layoutManager.itemCount
                val lastVisibleItemPosition =
                    layoutManager.findLastVisibleItemPositions(null).maxOrNull() ?: 0

                if (!isLoading && lastVisibleItemPosition >= totalItemCount - 4) {
                    //currentOffset += 6
                    loadGifs(currentOffset)
                }
            }
        })
    }

    private fun loadGifs(offset: Int) {

        isLoading = true
        val giphyApiService = RetrofitInstance.api // Sử dụng RetrofitInstance để lấy api
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = fetchTrendingGifs(giphyApiService, apiKey, limit, offset)
                if (response.isSuccessful && response.body() != null) {
                    val newGifs = response.body()!!.data

                    gifAdapter.addGifs(newGifs)
                    currentOffset += 6
                    saveCacheGifs(newGifs)

                    if (newGifs.isEmpty()) {
                        Log.d("ListGifsFragment", "No GIFs found")
                    }
                } else {
                    Log.e("ListGifsFragment", "API call failed: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
//                Toast.makeText(requireContext(), "loading", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }

        }

    }

    private suspend fun fetchTrendingGifs(
        apiService: GiphyApiService,
        apiKey: String,
        limit: Int,
        offset: Int
    ): Response<DataClass.GiphyResponse> {
        return apiService.getTrendingGifs(apiKey, limit, offset)
    }

    private fun saveCacheGifs(gifs: List<DataClass.Gif>) {
        gifs.take(30).forEach { (gifId, gifUrl) ->
            databaseHelper.insertTrend(gifId, gifUrl.original.url)
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun loadGifsFromCache() {
        val cacheGifs = this.databaseHelper.getAllTrendGifs()
        gifAdapter.submitList(cacheGifs)
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.isConnected
    }

    @SuppressLint("CommitTransaction")
    override fun onClickGif(gifId: String, gifUrl: String) {
        // Xử lý sự kiện khi một GIF được nhấn
        val fragment = GifDetailFragment.newInstance(gifId, gifUrl)

        val fragmentManager = requireActivity().supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()

        // Kiểm tra nếu fragment đã tồn tại dựa trên tag
        val existFragment = fragmentManager.findFragmentByTag(GifDetailFragment::class.java.simpleName)
        //nếu tồn tại thì ẩn fragment hiện tại và hiển thị fragment detail
        if (existFragment != null){
            fragmentTransaction.hide(fragmentManager.findFragmentById(R.id.frame_layout)!!)
            fragmentTransaction.show(existFragment)
        }else{
            //nếu chưa thì thêm fragment detail mới vào tag
            fragmentTransaction.hide(fragmentManager.findFragmentById(R.id.frame_layout)!!)
            fragmentTransaction.add(R.id.frame_layout, fragment, GifDetailFragment::class.java.simpleName)
        }
        fragmentTransaction.addToBackStack(null).commit()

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
        val downloadManager = requireContext().getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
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

