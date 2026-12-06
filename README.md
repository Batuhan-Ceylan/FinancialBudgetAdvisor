# 💰 FinansRehberim – Financial Budget Advisor

FinansRehberim, gelir ve giderlerinizi kolayca takip etmenizi sağlayan, **yapay zekâ destekli bütçe asistanı** içeren bir Android uygulamasıdır. Jetpack Compose ile modern bir arayüz sunar, verileri cihazda **Room** veritabanında saklar ve **Google Gemini API** ile kişisel bütçenize özel öneriler üretir.

## ✨ Özellikler

- ➕ **Gelir / Gider Ekleme:** Tutar, kategori, açıklama ve tarih bilgisiyle işlem kaydı oluşturma
- 🗑️ **İşlem Silme:** Kayıtlı işlemleri listeden kaldırma
- 📊 **Bakiye Özeti:** Toplam gelir, toplam gider ve net bakiyenin anlık hesaplanması
- 🍩 **Grafikler:** Kategori bazlı gider dağılımı (halka grafik) ve gelir-gider eğrisi
- 🤖 **Finans Asistanı:** Gemini tabanlı, bütçenize göre kısa ve Türkçe öneriler veren sohbet penceresi
  - Spesifik yatırım tavsiyesi (hisse, kripto, döviz vb.) vermez
  - Finans dışı soruları kibarca reddeder
  - İnternet veya API anahtarı olmadığında **çevrimdışı yerel analiz** ile cevap üretir
- 💾 **Yerel Depolama:** Tüm veriler cihazda Room veritabanında tutulur

## 🛠️ Kullanılan Teknolojiler

| Alan | Teknoloji |
|---|---|
| Dil | Kotlin |
| Arayüz | Jetpack Compose, Material 3 |
| Mimari | MVVM (ViewModel + StateFlow) |
| Veritabanı | Room (KSP) |
| Asenkron | Kotlin Coroutines & Flow |
| Yapay Zekâ | Google Gemini API (REST) |
| Min SDK | 24 (Android 7.0) |

## 📁 Proje Yapısı

```
app/src/main/java/com/example/finansaltakip/
├── MainActivity.kt              # Uygulama giriş noktası
├── data/
│   ├── database.kt              # Room veritabanı tanımı
│   ├── IslemDao.kt              # Veritabanı erişim nesnesi (DAO)
│   ├── islemKaydi.kt            # İşlem entity'si
│   └── FinansAsistaniServisi.kt # Gemini API + yerel analiz servisi
├── viewmodel/
│   └── FinansViewModel.kt       # Bakiye, gelir, gider ve kategori hesaplamaları
├── uix/
│   ├── AnaEkran.kt              # Ana ekran
│   ├── AsistanPenceresi.kt      # Yapay zekâ asistan penceresi
│   └── Grafikler.kt             # Halka ve eğri grafikler
└── ui/theme/                    # Renk, tema ve yazı tipi ayarları
```

## 🚀 Kurulum

1. Depoyu klonlayın:
   ```bash
   git clone https://github.com/Batuhan-Ceylan/FinancialBudgetAdvisor.git
   ```
2. Projeyi **Android Studio** ile açın.
3. (İsteğe bağlı) [Google AI Studio](https://aistudio.google.com/app/apikey) üzerinden bir Gemini API anahtarı alın ve proje kök dizinindeki `local.properties` dosyasına ekleyin:
   ```properties
   GEMINI_API_KEY=buraya_api_anahtariniz
   ```
   > ⚠️ `local.properties` dosyası `.gitignore` içindedir. API anahtarınızı **asla** koda yazmayın veya depoya yüklemeyin.
   >
   > Anahtar eklenmezse asistan, yerel (çevrimdışı) analiz moduyla çalışmaya devam eder.
4. Gradle senkronizasyonunu tamamlayın ve uygulamayı bir emülatörde veya cihazda çalıştırın ▶️

## 👤 Geliştirici

**Batuhan Ceylan** – [@Batuhan-Ceylan](https://github.com/Batuhan-Ceylan)
