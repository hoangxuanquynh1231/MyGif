package com.example.mygifs.data

class DataClass {

    data class GiphyResponse(
        val data: List<Gif>
    )

    data class Gif(
        val id: String,
        val images: GifImages
    )

    data class GifImages(
        val original: OriginalImage
    )

    data class OriginalImage(
        val url: String
    )

}