package com.example.finansaltakip.uix

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finansaltakip.data.FinansAsistaniServisi
import kotlinx.coroutines.launch

private data class SohbetMesaji(
    val metin: String,
    val kullaniciMi: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AsistanPenceresi(
    netBakiye: Double,
    toplamGelir: Double,
    toplamGider: Double,
    kategoriGiderleri: Map<String, Double>,
    onKapat: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val altinRenk = Color(0xFFE5B94E)
    val koyuIkonRenk = Color(0xFF1A1D21)

    val mesajlar = remember {
        mutableStateListOf(
            SohbetMesaji(
                metin = "Merhaba! Güncel gelir-gider verilerini inceleyip bütçe analizi ve tasarruf önerileri sunabilirim. Ne sormak istersin?",
                kullaniciMi = false
            )
        )
    }
    var girdi by remember { mutableStateOf("") }
    var yukleniyorMu by remember { mutableStateOf(false) }

    fun mesajGonder(soru: String) {
        val temizSoru = soru.trim()
        if (temizSoru.isBlank() || yukleniyorMu) return

        mesajlar.add(SohbetMesaji(metin = temizSoru, kullaniciMi = true))
        girdi = ""
        yukleniyorMu = true

        scope.launch {
            val cevap = FinansAsistaniServisi.soruSor(
                kullaniciSorusu = temizSoru,
                netBakiye = netBakiye,
                toplamGelir = toplamGelir,
                toplamGider = toplamGider,
                kategoriGiderleri = kategoriGiderleri
            )
            mesajlar.add(SohbetMesaji(metin = cevap, kullaniciMi = false))
            yukleniyorMu = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onKapat,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.82f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Finans Asistanı",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Yasal Sorumluluk Reddi Bandı
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(altinRenk.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = altinRenk,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Yatırım tavsiyesi değildir. Yalnızca genel bütçe bilgilendirmesi amaçlıdır.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Mesaj Akışı
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(mesajlar) { mesaj ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (mesaj.kullaniciMi) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 290.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (mesaj.kullaniciMi) altinRenk
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = mesaj.metin,
                                fontSize = 14.sp,
                                color = if (mesaj.kullaniciMi) koyuIkonRenk else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (yukleniyorMu) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = altinRenk
                            )
                            Text(
                                text = "Verilerin analiz ediliyor...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Hazır Soru Butonları
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Bütçem nasıl görünüyor?",
                    "En çok nereye harcadım?",
                    "Tasarruf önerisi ver"
                ).forEach { hazirSoru ->
                    AssistChip(
                        onClick = { mesajGonder(hazirSoru) },
                        label = { Text(hazirSoru, fontSize = 12.sp) }
                    )
                }
            }

            // Mesaj Yazma Kutusu
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = girdi,
                    onValueChange = { girdi = it },
                    placeholder = { Text("Bütçenle ilgili sor...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                IconButton(
                    onClick = { mesajGonder(girdi) },
                    enabled = !yukleniyorMu && girdi.isNotBlank(),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(altinRenk)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Gönder",
                        tint = koyuIkonRenk
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}