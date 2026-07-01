package com.example.mygifs.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.mygifs.R
import com.example.mygifs.databinding.LoadingLayoutBinding

class LoadingActivity : AppCompatActivity() {

    private lateinit var binding: LoadingLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = LoadingLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //load gif
        Glide
            .with(this)
            .asGif()
            .load(R.drawable.animation_load)
            .centerCrop()
            .into(binding.imgLoading)

        // Delay for 2 seconds before navigating to MainActivity
        Handler(Looper.getMainLooper()).postDelayed({
            // Start MainActivity
            startActivity(Intent(this, MainActivity::class.java))
            finish()  // Close loading activity
        }, 1370 ) // 2000 milliseconds = 2 seconds
    }
}