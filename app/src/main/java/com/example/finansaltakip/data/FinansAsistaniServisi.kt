package com.example.finansaltakip.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

object FinansAsistaniServisi {
    // API anahtarı local.properties dosyasındaki GEMINI_API_KEY değerinden okunur (git'e yüklenmez).
    private val API_KEY: String = com.example.finansaltakip.BuildConfig.GEMINI_API_KEY
    private const val MODEL = "gemini-3.8-flash"

    suspend fun soruSor(
        kullaniciSorusu: String,
        netBakiye: Double,
        toplamGelir: Double,
        toplamGider: Double,
        kategoriGiderleri: Map<String, Double>
    ): String = withContext(Dispatchers.IO) {
        if (API_KEY.isBlank()) {
            return@withContext yerelAnalizUret(
                kullaniciSorusu, netBakiye, toplamGelir, toplamGider, kategoriGiderleri
            )
        }

        val kategoriOzeti = if (kategoriGiderleri.isEmpty()) {
            "Henüz gider kaydı yok."
        } else {
            kategoriGiderleri.entries
                .sortedByDescending { it.value }
                .joinToString(", ") { "${it.key}: ${String.format(Locale.US, "%.2f", it.value)} TL" }
        }

        val sistemTalimati = """
            Sen 'FinansRehberim' mobil uygulamasının kişisel bütçe asistanısın.
            Kullanıcının güncel finansal özeti:
            - Net Bakiye: ${String.format(Locale.US, "%.2f", netBakiye)} TL
            - Toplam Gelir: ${String.format(Locale.US, "%.2f", toplamGelir)} TL
            - Toplam Gider: ${String.format(Locale.US, "%.2f", toplamGider)} TL
            - Kategori Bazlı Giderler: $kategoriOzeti

            KESİN KURALLAR (GUARDRAILS):
            1. Yalnızca kullanıcının bütçesi, gelir-gider dengesi, tasarruf alışkanlıkları ve genel finansal okuryazarlık hakkında konuş.
            2. Hiçbir hisse senedi, kripto para, döviz, altın veya yatırım fonu için "al", "sat", "tut" gibi spesifik yatırım tavsiyesi VERME. Böyle bir soru gelirse yasal olarak yatırım danışmanlığı yapamayacağını kibarca belirt.
            3. Finans ve bütçe dışındaki soruları (siyaset, sağlık, kodlama, genel sohbet vb.) kibarca reddet ve sadece bütçe analizi yapabildiğini söyle.
            4. Cevapların Türkçe, net, samimi ve kısa (en fazla 4-5 cümle) olsun.
        """.trimIndent()

        var baglanti: HttpURLConnection? = null
        try {
            withTimeout(10_000L) {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent")
                baglanti = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("x-goog-api-key", API_KEY)
                    setRequestProperty("Connection", "close")
                    connectTimeout = 5000
                    readTimeout = 8000
                    doOutput = true
                }

                val istekGovdesi = JSONObject().apply {
                    put(
                        "system_instruction",
                        JSONObject().put(
                            "parts",
                            JSONArray().put(JSONObject().put("text", sistemTalimati))
                        )
                    )
                    put(
                        "contents",
                        JSONArray().put(
                            JSONObject().apply {
                                put("role", "user")
                                put(
                                    "parts",
                                    JSONArray().put(JSONObject().put("text", kullaniciSorusu))
                                )
                            }
                        )
                    )
                    put(
                        "generationConfig",
                        JSONObject().put("maxOutputTokens", 300)
                    )
                }

                OutputStreamWriter(baglanti!!.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(istekGovdesi.toString())
                    writer.flush()
                }

                val durumKodu = baglanti!!.responseCode
                val akis = if (durumKodu in 200..299) baglanti!!.inputStream else baglanti!!.errorStream
                val yanitMetni = BufferedReader(InputStreamReader(akis, Charsets.UTF_8)).use { it.readText() }

                if (durumKodu !in 200..299) {
                    return@withTimeout yerelAnalizUret(
                        kullaniciSorusu, netBakiye, toplamGelir, toplamGider, kategoriGiderleri
                    )
                }

                val jsonYanit = JSONObject(yanitMetni)
                val parts = jsonYanit
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")

                val cevapMetni = StringBuilder()
                for (i in 0 until parts.length()) {
                    val part = parts.getJSONObject(i)
                    if (!part.optBoolean("thought", false) && part.has("text")) {
                        cevapMetni.append(part.getString("text"))
                    }
                }

                cevapMetni.toString().trim().ifBlank {
                    yerelAnalizUret(kullaniciSorusu, netBakiye, toplamGelir, toplamGider, kategoriGiderleri)
                }
            }
        } catch (_: Exception) {
            baglanti?.disconnect()
            yerelAnalizUret(kullaniciSorusu, netBakiye, toplamGelir, toplamGider, kategoriGiderleri)
        } finally {
            baglanti?.disconnect()
        }
    }

    private fun yerelAnalizUret(
        soru: String,
        netBakiye: Double,
        toplamGelir: Double,
        toplamGider: Double,
        kategoriGiderleri: Map<String, Double>
    ): String {
        val kucukSoru = soru.lowercase(Locale("tr", "TR"))

        val yatirimKelimeleri = listOf("hisse", "kripto", "bitcoin", "altın al", "dolar al", "fon", "borsa", "coin", "yatırım tavsiyesi")
        if (yatirimKelimeleri.any { kucukSoru.contains(it) }) {
            return "Yasal sınırlar gereği belirli bir hisse, kripto, döviz veya yatırım aracı için al/sat tavsiyesi veremem. Ancak gelir-gider dengeni ve tasarruf oranını birlikte inceleyebiliriz."
        }

        val enYuksekKategori = kategoriGiderleri.maxByOrNull { it.value }
        val harcamaOrani = if (toplamGelir > 0) (toplamGider / toplamGelir) * 100 else 0.0

        return when {
            kucukSoru.contains("en çok") || kucukSoru.contains("nereye") || kucukSoru.contains("kategori") -> {
                if (enYuksekKategori == null) {
                    "Henüz kayıtlı bir giderin bulunmuyor. Gider eklediğinde kategori bazlı dağılımını burada analiz edebilirim."
                } else {
                    val pay = if (toplamGider > 0) (enYuksekKategori.value / toplamGider) * 100 else 0.0
                    "En yüksek harcaman '${enYuksekKategori.key}' kategorisinde (${String.format("%.2f", enYuksekKategori.value)} ₺). Bu kalem toplam giderlerinin yaklaşık %${String.format("%.0f", pay)}'ini oluşturuyor."
                }
            }
            kucukSoru.contains("tasarruf") || kucukSoru.contains("öneri") || kucukSoru.contains("birikim") -> {
                val hedef = if (enYuksekKategori != null) {
                    "Özellikle en büyük gider kalemin olan '${enYuksekKategori.key}' harcamasında %15-20 kesinti yaparak aylık ${String.format("%.2f", enYuksekKategori.value * 0.15)} ₺ civarı ek tasarruf sağlayabilirsin."
                } else {
                    "Giderlerini kategorilere ayırarak kaydetmeye başladığında en kolay tasarruf edebileceğin alanları netleştirebiliriz."
                }
                "Mevcut net bakiyen ${String.format("%.2f", netBakiye)} ₺. $hedef"
            }
            else -> {
                val durum = when {
                    toplamGelir == 0.0 && toplamGider == 0.0 -> "Henüz gelir veya gider kaydın yok. İlk işlemini ekleyerek bütçe takibine başlayabilirsin."
                    netBakiye < 0 -> "Giderlerin (${String.format("%.2f", toplamGider)} ₺) gelirlerini (${String.format("%.2f", toplamGelir)} ₺) aşmış durumda; net bakiyen ${String.format("%.2f", netBakiye)} ₺. Öncelikli olarak en yüksek gider kategorini gözden geçirmeni öneririm."
                    harcamaOrani > 80 -> "Gelirinin %${String.format("%.0f", harcamaOrani)}'ini harcamışsın (Net Bakiye: ${String.format("%.2f", netBakiye)} ₺). Tasarruf payını artırmak için zorunlu olmayan harcamaları kısabilirsin."
                    else -> "Bütçen dengeli görünüyor! Toplam ${String.format("%.2f", toplamGelir)} ₺ gelire karşılık ${String.format("%.2f", toplamGider)} ₺ giderin var ve net bakiyen ${String.format("%.2f", netBakiye)} ₺ (gelirin %${String.format("%.0f", 100 - harcamaOrani)}'i elde kalıyor)."
                }
                durum
            }
        }
    }
}