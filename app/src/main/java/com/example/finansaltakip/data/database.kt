package com.example.finansaltakip.data

import android.content.Context
import  androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = arrayOf(islemKaydi::class),
    version = 1,
    exportSchema = false
)
abstract class Appdatabase: RoomDatabase(){
    abstract  fun islemKayit(): IslemDao
    companion object{
   @Volatile
   private  var INSTANCE : Appdatabase?=null
        fun veriTabaniGetir(context: Context): Appdatabase{
            return  INSTANCE?:synchronized(this){
                val instance = Room.databaseBuilder(context.applicationContext, Appdatabase::class.java,"finans_veritabani").build()

               INSTANCE=instance
                instance
            }
        }

    }
}





