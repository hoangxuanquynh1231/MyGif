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
import android.widget.EditText
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.example.mygifs.data.DataClass
import com.example.mygifs.data.DatabaseHelper
import com.example.mygifs.onClick.OnClickListener
import com.example.mygifs.onClick.OnLongClickListener
import com.example.mygifs.R
import com.example.mygifs.api.RetrofitInstance
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.Response

class SearchFragment : Fragment(), OnClickListener, OnLongClickListener {
    //private val STORAGE_PERMISSION_CODE = 555
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var gifAdapter: GifAdapter
    private var searchJob: Job? = null
    private lateinit var recyclerView: RecyclerView
    private var isLoading = false
    private lateinit var etSearch: EditText
    private val limit = 10
    private var currentOffset = 0
    private var query = ""

//        private val apiKey = "4GZIvj0OVh8tCGjyEgLlUBmYQOfzlA1X"
//    private val apiKey = "lN77FcPy3vAehAnDnghWu4dYStaFJETS"
    private val apiKey = "Np3uKA48loXKOftDrZUaQGLZiI8zb54o"
//    private val apiKey = "FvNrVKRogo06ZVXwvpbFeyIiA5pXMTsr"
//    private val apiKey = "A6nrsMQamyQjqPTiFbKH0YfnyRL0nBO0"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.recycler_view_search, container, false)
        recyclerView = view.findViewById(R.id.rcv_search)
        etSearch = view.findViewById(R.id.etSearch)

        databaseHelper = DatabaseHelper(requireContext())

        setupRecyclerView()

        if (isNetworkAvailable()) {
            loadLastQuery()
        } else {
            loadGifsSearchQuery()
        }
        // Xử lý sự kiện tìm kiếm
        etSearch.addTextChangedListener { text ->
            searchJob?.cancel() // Hủy bỏ job trước đó nếu người dùng tiếp tục gõ
            query = text.toString().trim()

            if (query.isNotEmpty()) {
                // Chỉ thực hiện tìm kiếm khi có nội dung trong ô tìm kiếm
                searchJob = viewLifecycleOwner.lifecycleScope.launch {
                    delay(1000) // Đợi 1 giây trước khi tìm kiếm
                    if (isNetworkAvailable()) {
                        currentOffset = 0 // Đặt lại offset khi tìm kiếm mới
                        searchGifs(query) // Tìm kiếm GIF từ API
                        saveSearchQuery(query) // Lưu từ khóa tìm kiếm
                    } else {
                        currentOffset = 0
                        searchGifsFromCache(query) // Tìm kiếm GIF từ cache
                        saveSearchQuery(query)
                    }
                }
            } else {
                // Khi query rỗng, load danh sách mặc định hoặc cache ngay lập tức
                if (isNetworkAvailable()) {
                    currentOffset = 0
                    loadDefaultGifs()
                    saveSearchQuery(query)
                } else {
                    currentOffset = 0
                    loadGifsFromCache()
                    Log.d("defaut", "load fefaut")
                    saveSearchQuery(query)
                }
            }
        }


        return view
    }

    private fun setupRecyclerView() {
        gifAdapter = GifAdapter(this, this)

        // Set up StaggeredGridLayoutManager with 2 columns and vertical orientation
        recyclerView.layoutManager =
            StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        recyclerView.adapter = gifAdapter

        // Add scroll listener to load more data
        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as StaggeredGridLayoutManager
                val totalItemCount = layoutManager.itemCount

                // Get the last visible item positions to check if we're near the end of the list
                val lastVisibleItemPositions = layoutManager.findLastVisibleItemPositions(null)
                val lastVisibleItemPosition = lastVisibleItemPositions.maxOrNull() ?: 0

                // Check if the user has scrolled near the end of the list
                if (lastVisibleItemPosition >= totalItemCount - 4) {
                    //currentOffset += 10
                    if (etSearch.text.isNotEmpty()) {
                        searchGifs(etSearch.text.toString().trim())
                    } else {
                        loadDefaultGifs()
                    }
                }
            }
        })
    }


    private fun loadDefaultGifs() {
        fetchGifs { offset -> RetrofitInstance.api.searchGifs(apiKey, "trend", limit, offset) }
    }

    private fun searchGifs(query: String) {
        fetchGifs { offset -> RetrofitInstance.api.searchGifs(apiKey, query, limit, offset) }
    }

    private fun fetchGifs(apiCall: suspend (Int) -> Response<DataClass.GiphyResponse>) {
        if (isLoading) return
        isLoading = true
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = apiCall(currentOffset)
                if (response.isSuccessful && response.body() != null) {
                    val gifs = response.body()!!.data
                    updateGifList(gifs)
                    currentOffset += 5
                    saveCacheGifs(gifs)
                } else {
                    Log.e("SearchFragment", "API call failed: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    private fun saveSearchQuery(query: String) {
        val sharePref = requireContext().getSharedPreferences("SearchPerferences", Context.MODE_PRIVATE)
        with(sharePref.edit()) {
            putString("last_search_quey", query)
            apply()
        }
    }

    private fun loadLastQuery() {
        val sharePref =
            requireContext().getSharedPreferences("SearchPerferences", Context.MODE_PRIVATE)
        val lastQuery = sharePref.getString("last_search_quey", "")
        if (lastQuery!!.isNotEmpty()) {
            etSearch.setText(lastQuery)
            searchGifs(lastQuery) // Thực hiện tìm kiếm với từ khóa cuối cùng

        } else {
            loadDefaultGifs() // nếu không có từ khóa cuối thì load list defaut
        }
    }

    private fun updateGifList(gifs: List<DataClass.Gif>) {
        if (currentOffset == 0) {
            gifAdapter.submitList(emptyList()) // Xóa danh sách cũ
            gifAdapter.submitList(gifs) // Khi tìm kiếm mới, chỉ hiển thị kết quả mới
        } else {
            // Nếu không, thêm vào danh sách hiện tại
            gifAdapter.addGifs(gifs)
        }
    }

    private fun saveCacheGifs(gifs: List<DataClass.Gif>) {
        gifs.take(10).forEach { (gifId, gifUrl) ->
            databaseHelper.insertSearch(gifId, gifUrl.original.url, query)
        }
    }

    private fun loadGifsFromCache() {
        val cacheGifs = databaseHelper.getAllSearchGifs()
        updateGifList(cacheGifs)
    }

    private fun loadGifsSearchQuery() {
        val cacheGifs = databaseHelper.getAllSearchGifs()
        val sharePref = requireContext().getSharedPreferences("SearchPerferences", Context.MODE_PRIVATE)
        val lastQuery = sharePref.getString("last_search_quey", "")
        if (!lastQuery.isNullOrEmpty()) {
            etSearch.setText(lastQuery)
            searchGifsFromCache(lastQuery)
        } else {
            updateGifList(cacheGifs)
        }
    }


    private fun searchGifsFromCache(query: String) {
        val cacheGifSearch = databaseHelper.getSearchGifs(query)
        updateGifList(cacheGifSearch)
    }

    private fun isNetworkAvailable(): Boolean {
        val connectivityManager =
            requireContext().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.isConnected
    }


    @SuppressLint("CommitTransaction")
    override fun onClickGif(gifId: String, gifUrl: String) {
        // xử lý sự kiện khi ấn vào item
        val fragment = GifDetailFragment.newInstance(gifId, gifUrl)
        val fragmentTransaction = requireActivity().supportFragmentManager.beginTransaction()

        // Kiểm tra nếu fragment đã tồn tại dựa trên tag
        val existingFragment =
            requireActivity().supportFragmentManager.findFragmentByTag(GifDetailFragment::class.java.simpleName)
        if (existingFragment != null) {
            // ẩn fragment hiện tại
            fragmentTransaction.hide(requireActivity().supportFragmentManager.findFragmentById(R.id.frame_layout)!!)
            //nếu tồn tại thì show detail fragment
            fragmentTransaction.show(existingFragment)
        } else {
            //nếu chưa tồn tại.Ẩn fragment hiện tại và thêm GifDetailFragment mới với tag
            fragmentTransaction.hide(requireActivity().supportFragmentManager.findFragmentById(R.id.frame_layout)!!)
            fragmentTransaction.add(
                R.id.frame_layout,
                fragment,
                GifDetailFragment::class.java.simpleName
            )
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
            setDestinationInExternalPublicDir(
                Environment.DIRECTORY_PICTURES,
                "GIF_${gif.id}.gif"
            )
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
