package com.example.mygifs.onClick

import com.example.mygifs.data.DataClass

interface OnLongClickListener {
    fun onLongClick(gif : DataClass.Gif)
}