package com.example.finansaltakip.uix
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AnalizBolumu(
    kategoriGiderleri: Map<String, Double>,
    gelirSerisi: List<Double>,
    giderSerisi: List<Double>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HalkaGrafikKarti(
            kategoriGiderleri = kategoriGiderleri,
            modifier = Modifier.weight(1f)
        )
        EgriGrafikKarti(
            gelirler = gelirSerisi,
            giderler = giderSerisi,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun HalkaGrafikKarti(
    kategoriGiderleri: Map<String, Double>,
    modifier: Modifier = Modifier
) {
    val palet = listOf(
        Color(0xFF81C784), // Yumuşak Yeşil
        Color(0xFF64B5F6), // Mavi
        Color(0xFFBA68C8), // Mor
        Color(0xFFFFB74D), // Turuncu
        Color(0xFFE57373)  // Mercan Kırmızısı
    )

    val siraliKategoriler = kategoriGiderleri.entries
        .filter { it.value > 0.0 }
        .sortedByDescending { it.value }
        .take(4)

    val toplamGider = siraliKategoriler.sumOf { it.value }

    Card(
        modifier = modifier.height(210.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.size(110.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val kalinlik = 16.dp.toPx()
                    val cap = size.minDimension - kalinlik
                    val solUst = Offset((size.width - cap) / 2f, (size.height - cap) / 2f)
                    val boyut = Size(cap, cap)

                    if (toplamGider <= 0.0) {
                        drawArc(
                            color = Color.Gray.copy(alpha = 0.25f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = solUst,
                            size = boyut,
                            style = Stroke(width = kalinlik)
                        )
                    } else {
                        var baslangicAcisi = -90f
                        val bosluk = if (siraliKategoriler.size > 1) 4f else 0f

                        siraliKategoriler.forEachIndexed { index, entry ->
                            val aci = ((entry.value / toplamGider) * 360.0).toFloat()
                            drawArc(
                                color = palet[index % palet.size],
                                startAngle = baslangicAcisi,
                                sweepAngle = (aci - bosluk).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = solUst,
                                size = boyut,
                                style = Stroke(width = kalinlik, cap = StrokeCap.Butt)
                            )
                            baslangicAcisi += aci
                        }
                    }
                }

                if (toplamGider <= 0.0) {
                    Text(
                        text = "Gider yok",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Alt Kategori Lejantı (2x2 Düzen)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                siraliKategoriler.chunked(2).forEachIndexed { satirIndex, satir ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        satir.forEachIndexed { sutunIndex, entry ->
                            val renkIndex = satirIndex * 2 + sutunIndex
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(palet[renkIndex % palet.size])
                                )
                                Text(
                                    text = entry.key,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EgriGrafikKarti(
    gelirler: List<Double>,
    giderler: List<Double>,
    modifier: Modifier = Modifier
) {
    val yesilRenk = Color(0xFF4CAF50)
    val kirmiziRenk = Color(0xFFE57373)

    Card(
        modifier = modifier.height(210.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Üst Gelir - Gider Lejantı
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(yesilRenk)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Gelir", fontSize = 11.sp)

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(kirmiziRenk)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Gider", fontSize = 11.sp)
            }

            if (gelirler.isEmpty() && giderler.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Veri bekleniyor",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val maxDeger = (gelirler + giderler).maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 12.dp, bottom = 4.dp)
                ) {
                    egriCiz(veriler = gelirler, maxDeger = maxDeger, renk = yesilRenk)
                    egriCiz(veriler = giderler, maxDeger = maxDeger, renk = kirmiziRenk)
                }
            }
        }
    }
}

private fun DrawScope.egriCiz(
    veriler: List<Double>,
    maxDeger: Double,
    renk: Color
) {
    if (veriler.isEmpty()) return

    val ustBosluk = size.height * 0.1f
    val kullanilabilirYukseklik = size.height * 0.85f

    if (veriler.size == 1) {
        val y = size.height - ((veriler[0] / maxDeger).toFloat() * kullanilabilirYukseklik) - ustBosluk
        drawCircle(color = renk, radius = 4.dp.toPx(), center = Offset(size.width / 2f, y))
        return
    }

    val adimX = size.width / (veriler.size - 1)
    val noktalar = veriler.mapIndexed { index, deger ->
        val x = index * adimX
        val y = size.height - ((deger / maxDeger).toFloat() * kullanilabilirYukseklik) - ustBosluk
        Offset(x, y)
    }

    val cizgiYolu = Path().apply {
        moveTo(noktalar.first().x, noktalar.first().y)
        for (i in 1 until noktalar.size) {
            val onceki = noktalar[i - 1]
            val simdiki = noktalar[i]
            val ortaX = (onceki.x + simdiki.x) / 2f
            cubicTo(ortaX, onceki.y, ortaX, simdiki.y, simdiki.x, simdiki.y)
        }
    }

    val dolguYolu = Path().apply {
        addPath(cizgiYolu)
        lineTo(noktalar.last().x, size.height)
        lineTo(noktalar.first().x, size.height)
        close()
    }

    drawPath(
        path = dolguYolu,
        brush = Brush.verticalGradient(
            colors = listOf(renk.copy(alpha = 0.28f), Color.Transparent)
        )
    )

    drawPath(
        path = cizgiYolu,
        color = renk,
        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
    )
}