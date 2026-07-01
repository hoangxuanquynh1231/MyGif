package com.example.mygifs.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "GifsDatabase"
        private const val DATABASE_VERSION = 4

        const val TABLE_FAVORITES = "favorites"
        const val TABLE_SEARCH_OFF = "searches"
        const val TABLE_TRENDING_OFF = "trends"

        const val COLUMN_ID = "id"
        const val COLUMN_GIF_URL = "gif_url"
        const val COLUMN_STATUS = "status"
        const val COLUMN_GIF_QUERY = "search"


        private val createTable = "CREATE TABLE $TABLE_FAVORITES (" +
                "$COLUMN_ID TEXT PRIMARY KEY, " +
                "$COLUMN_GIF_URL TEXT, " +
                "$COLUMN_STATUS INTEGER)"

        private val createTableSearchOff = "CREATE TABLE $TABLE_SEARCH_OFF (" +
                "$COLUMN_ID TEXT PRIMARY KEY, " +
                "$COLUMN_GIF_URL TEXT, " +
                "$COLUMN_GIF_QUERY TEXT)"

        private val createTableTrendOff = "CREATE TABLE $TABLE_TRENDING_OFF (" +
                "$COLUMN_ID TEXT PRIMARY KEY, " +
                "$COLUMN_GIF_URL TEXT)"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(createTableSearchOff)
        db.execSQL(createTableTrendOff)
        db.execSQL(createTable)

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SEARCH_OFF")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRENDING_OFF")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FAVORITES")
        onCreate(db)

    }

    fun insertOrUpdateFavorite(id: String, gifUrl: String, status: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, id)
            put(COLUMN_GIF_URL, gifUrl)
            put(COLUMN_STATUS, status)
        }
        db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun insertSearch(id: String, gifUrl: String, query: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, id)
            put(COLUMN_GIF_URL, gifUrl)
            put(COLUMN_GIF_QUERY, query)
        }
        db.insertWithOnConflict(TABLE_SEARCH_OFF, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun insertTrend(id: String, gifUrl: String) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_ID, id)
            put(COLUMN_GIF_URL, gifUrl)
        }
        db.insertWithOnConflict(TABLE_TRENDING_OFF, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getFavoriteStatus(id: String): Int {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_FAVORITES, arrayOf(COLUMN_STATUS),
            "$COLUMN_ID = ?", arrayOf(id), null, null, null
        )
        return if (cursor.moveToFirst()) {
            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_STATUS))
        } else {
            0 // Default to 0 if not found
        }.also { cursor.close() }
    }

    fun getAllFavoriteGifs(): List<DataClass.Gif> {
        val gifList = mutableListOf<DataClass.Gif>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_FAVORITES,
            arrayOf(
                COLUMN_ID,
                COLUMN_GIF_URL,
                COLUMN_STATUS
            ),
            "$COLUMN_STATUS = ?",
            arrayOf("1"), // Lấy các GIF có status = 1
            null,
            null,
            null
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val url = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GIF_URL)) // Tên cột URL

                // Tạo đối tượng OriginalImage
                val originalImage = DataClass.OriginalImage(url)
                // Tạo đối tượng GifImages
                val gifImages = DataClass.GifImages(originalImage)
                // Tạo đối tượng Gif
                gifList.add(DataClass.Gif(id, gifImages))

            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return gifList
    }

    fun getAllSearchGifs(): List<DataClass.Gif> {
        val gifList = mutableListOf<DataClass.Gif>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_SEARCH_OFF,
            arrayOf(
                COLUMN_ID,
                COLUMN_GIF_URL
            ),
            null, // Bỏ điều kiện lọc theo status
            null, // Bỏ giá trị tham số cho điều kiện lọc
            null,
            null,
            "$COLUMN_ID DESC",
            "40"
        )

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val url = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GIF_URL)) // Tên cột URL

                // Tạo đối tượng OriginalImage
                val originalImage = DataClass.OriginalImage(url)
                // Tạo đối tượng GifImages
                val gifImages = DataClass.GifImages(originalImage)
                // Tạo đối tượng Gif
                gifList.add(DataClass.Gif(id, gifImages))

            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return gifList
    }

    fun getSearchGifs(key: String): List<DataClass.Gif> {
        val gifList = mutableListOf<DataClass.Gif>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_SEARCH_OFF,
            arrayOf(
                COLUMN_ID,
                COLUMN_GIF_URL,
                COLUMN_GIF_QUERY
            ),
            "$COLUMN_GIF_QUERY LIKE ?", // Bỏ điều kiện lọc theo status
            arrayOf("%$key%"), // Bỏ giá trị tham số cho điều kiện lọc
            null,
            null,
            null
        )

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val url = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GIF_URL)) // Tên cột URL

                // Tạo đối tượng OriginalImage
                val originalImage = DataClass.OriginalImage(url)
                // Tạo đối tượng GifImages
                val gifImages = DataClass.GifImages(originalImage)
                // Tạo đối tượng Gif
                gifList.add(DataClass.Gif(id, gifImages))

            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return gifList
    }


    fun getAllTrendGifs(): List<DataClass.Gif> {
        val gifList = mutableListOf<DataClass.Gif>()
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_TRENDING_OFF,
            arrayOf(
                COLUMN_ID,
                COLUMN_GIF_URL
            ),
            null,
            null,
            null,
            null,
            "$COLUMN_ID DESC",
            "34"
        )
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val url = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GIF_URL)) // Tên cột URL

                // Tạo đối tượng OriginalImage
                val originalImage = DataClass.OriginalImage(url)
                // Tạo đối tượng GifImages
                val gifImages = DataClass.GifImages(originalImage)
                // Tạo đối tượng Gif
                gifList.add(DataClass.Gif(id, gifImages))

            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return gifList
    }


}
