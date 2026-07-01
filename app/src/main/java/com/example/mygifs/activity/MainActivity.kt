package com.example.mygifs.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.mygifs.R
import com.example.mygifs.fagment.FavoritesFragment
import com.example.mygifs.fagment.SearchFragment
import com.example.mygifs.fagment.TrendingGifsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        //bottomNavigationView.selectedItemId = R.id.it_trending

        // Đặt fragment mặc định khi khởi động ứng dụng
        supportFragmentManager.beginTransaction()
            .replace(R.id.frame_layout, SearchFragment())
            .commit()

        bottomNavigationView.setOnItemSelectedListener { item ->
            val selectedFragment: Fragment = when (item.itemId) {
                R.id.it_search -> SearchFragment()
                R.id.it_trending -> TrendingGifsFragment()
                R.id.it_favo -> FavoritesFragment()
                else -> SearchFragment()
            }
            // Thay thế fragment hiện tại bằng fragment được chọn
            supportFragmentManager.beginTransaction()
                .replace(R.id.frame_layout, selectedFragment)
                .addToBackStack(null)
                .commit()
            true
        }
    }
}

