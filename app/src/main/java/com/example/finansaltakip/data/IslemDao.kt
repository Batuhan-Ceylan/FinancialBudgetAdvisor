package com.example.finansaltakip.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IslemDao {
    @Insert suspend fun islemEkle(ekle: islemKaydi)
    @Delete suspend fun islemSilme(silme: islemKaydi)
    @Query ("SELECT * FROM islemler ORDER BY tarih DESC,id DESC") fun tumİslemleriGetir(): Flow<List<islemKaydi>>
}