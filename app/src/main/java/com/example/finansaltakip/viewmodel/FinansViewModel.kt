package com.example.finansaltakip.viewmodel
import kotlinx.coroutines.flow.combine
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finansaltakip.data.Appdatabase
import com.example.finansaltakip.data.islemKaydi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class FinansViewModel(application: Application): AndroidViewModel(application) {
    private val dao = Appdatabase.veriTabaniGetir(application).islemKayit()
    val tumIslemler = dao.tumİslemleriGetir().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(500),
        initialValue = emptyList()
    );
    val toplamGelir: StateFlow<Double> = tumIslemler
        .map { liste ->
            liste.filter { it.tur == "Gelir" }
                .sumOf { it.tutar }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )
    val toplamGider: StateFlow<Double> = tumIslemler
        .map { liste ->
            liste.filter { it.tur == "Gider" }
                .sumOf { it.tutar }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )
    val netBakiye: StateFlow<Double> = combine(toplamGelir, toplamGider) { gelir, gider ->
        gelir - gider
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )
    val kategoriGiderler =
        tumIslemler.map { liste ->
            liste.filter { it.tur == "Gider" }.groupBy { it.kategori }
                .mapValues { (_, kayitlar) -> kayitlar.sumOf { it.tutar } }


        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyMap()
        )

    fun islemEkle(yeniIslem: islemKaydi) {
        viewModelScope.launch {
            dao.islemEkle(yeniIslem)
        }

    }

    fun islemSil(silmeislemi: islemKaydi) {
        viewModelScope.launch {
            dao.islemSilme(silmeislemi)
        }
    }
}





