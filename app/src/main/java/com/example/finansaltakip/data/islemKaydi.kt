package com.example.finansaltakip.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity (tableName = "islemler")


data class islemKaydi(
    @PrimaryKey(autoGenerate = true)
    val  id: Int = 0,
    val  tutar: Double = 0.00,
    val tur: String,
    val kategori: String,
    val aciklama: String="",
    val tarih: String

)
