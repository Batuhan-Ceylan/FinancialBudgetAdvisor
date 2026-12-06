package com.example.finansaltakip.uix

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finansaltakip.data.islemKaydi
import com.example.finansaltakip.viewmodel.FinansViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun Acilis(viewModel: FinansViewModel, modifier: Modifier = Modifier) {
    val netBakiye by viewModel.netBakiye.collectAsState()
    val toplamGider by viewModel.toplamGider.collectAsState()
    val toplamGelir by viewModel.toplamGelir.collectAsState()
    val islemler by viewModel.tumIslemler.collectAsState()
    val kategoriGiderleri by viewModel.kategoriGiderler.collectAsState()
    var pencereAcikMi by remember { mutableStateOf(false) }
    var asistanAcikMi by remember { mutableStateOf(false) }

    val yesilRenk = Color(0xFF4CAF50)
    val kirmiziRenk = Color(0xFFE57373)
    val altinRenk = Color(0xFFE5B94E)
    val koyuIkonRenk = Color(0xFF1A1D21)

    val toplamHacim = toplamGelir + toplamGider
    val gelirOrani = if (toplamHacim > 0.0) (toplamGelir / toplamHacim).toFloat() else 0.5f

    val gelirSerisi = islemler.filter { it.tur == "Gelir" }.map { it.tutar }.reversed()
    val giderSerisi = islemler.filter { it.tur == "Gider" }.map { it.tutar }.reversed()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FinansRehberim",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { asistanAcikMi = true },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(altinRenk)
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = "Finans Asistanı",
                        tint = koyuIkonRenk
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { pencereAcikMi = true },
                shape = CircleShape,
                containerColor = altinRenk,
                contentColor = koyuIkonRenk
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Yeni işlem ekle"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Üst Bakiye Kartı (Hero Card)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Net Bakiye",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format("%.2f ₺", netBakiye),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LinearProgressIndicator(
                        progress = { gelirOrani },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = yesilRenk,
                        trackColor = kirmiziRenk
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = "Toplam Gelir",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format("+%.2f ₺", toplamGelir),
                                color = yesilRenk,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Toplam Gider",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = String.format("-%.2f ₺", toplamGider),
                                color = kirmiziRenk,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // 2. Orta Analiz Grafikleri (Halka + Eğri)
            AnalizBolumu(
                kategoriGiderleri = kategoriGiderleri,
                gelirSerisi = gelirSerisi,
                giderSerisi = giderSerisi
            )

            // 3. Son İşlemler Listesi
            Text(
                text = "Son İşlemler",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (islemler.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Henüz işlem kaydı bulunmuyor",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(islemler) { islem ->
                        val gelirMi = islem.tur == "Gelir"
                        val tutarRengi = if (gelirMi) yesilRenk else kirmiziRenk
                        val isaret = if (gelirMi) "+" else "-"

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = islem.kategori,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 16.sp
                                    )
                                    if (islem.aciklama.isNotBlank()) {
                                        Text(
                                            text = islem.aciklama,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (islem.tarih.isNotBlank()) {
                                        Text(
                                            text = islem.tarih,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = String.format("%s%.2f ₺", isaret, islem.tutar),
                                        color = tutarRengi,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    IconButton(onClick = { viewModel.islemSil(silmeislemi = islem) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "İşlemi Sil",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 4. İşlem Ekleme Açılır Penceresi
    if (pencereAcikMi) {
        var tutar by remember { mutableStateOf("") }
        var kategori by remember { mutableStateOf("") }
        var aciklama by remember { mutableStateOf("") }
        var gelirMi by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { pencereAcikMi = false },
            title = { Text("Yeni İşlem Ekle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tutar,
                        onValueChange = { tutar = it },
                        label = { Text("Tutar") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    OutlinedTextField(
                        value = kategori,
                        onValueChange = { kategori = it },
                        label = { Text("Kategori (Örn: Market, Maaş)") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = aciklama,
                        onValueChange = { aciklama = it },
                        label = { Text("Açıklama") },
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { gelirMi = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (gelirMi) yesilRenk else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (gelirMi) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(if (gelirMi) "✓ Gelir" else "Gelir")
                        }
                        Button(
                            onClick = { gelirMi = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!gelirMi) kirmiziRenk else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (!gelirMi) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(if (!gelirMi) "✓ Gider" else "Gider")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val sayisalTutar = tutar.replace(",", ".").toDoubleOrNull()
                        if (sayisalTutar != null && kategori.isNotBlank()) {
                            val guncelTarih = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("tr", "TR")).format(Date())
                            viewModel.islemEkle(
                                yeniIslem = islemKaydi(
                                    tutar = sayisalTutar,
                                    kategori = kategori,
                                    aciklama = aciklama,
                                    tur = if (gelirMi) "Gelir" else "Gider",
                                    tarih = guncelTarih
                                )
                            )
                            pencereAcikMi = false
                        }
                    }
                ) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { pencereAcikMi = false }) {
                    Text("İptal")
                }
            }
        )
    }

    // 5. Yapay Zeka Finans Asistanı Paneli
    if (asistanAcikMi) {
        AsistanPenceresi(
            netBakiye = netBakiye,
            toplamGelir = toplamGelir,
            toplamGider = toplamGider,
            kategoriGiderleri = kategoriGiderleri,
            onKapat = { asistanAcikMi = false }
        )
    }
}