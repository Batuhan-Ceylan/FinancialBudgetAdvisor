# FinancialBudgetAdvisor (FinansRehberim)

Gelir ve giderlerimi takip etmek için yazdığım basit bir Android uygulaması. Kotlin ve Jetpack Compose öğrenirken geliştirdim.

## Neler yapabiliyor

- Gelir ve gider ekleyip silebiliyorsunuz (tutar, kategori, açıklama, tarih)
- Toplam gelir, toplam gider ve net bakiye ana ekranda gösteriliyor
- Giderlerin kategorilere göre dağılımı ve gelir-gider grafiği var
- Bir asistan penceresi var. Bütçeyle ilgili soru sorunca Gemini API üzerinden cevap veriyor. API anahtarı yoksa ya da internet yoksa basit bir yerel analizle cevap veriyor.
- Veriler telefonda Room veritabanında tutuluyor

## Kullandıklarım

- Kotlin
- Jetpack Compose (Material 3)
- Room
- ViewModel, StateFlow, Coroutines
- Gemini API

## Çalıştırmak için

1. Projeyi klonlayın ve Android Studio ile açın.
2. Asistanın Gemini ile çalışması için `local.properties` dosyasına API anahtarınızı ekleyin:

```
GEMINI_API_KEY=api_anahtariniz
```

Anahtar eklemezseniz uygulama yine çalışır, asistan sadece yerel analiz yapar.

3. Gradle sync yapıp çalıştırın.

## Notlar

Asistan servisi ve grafik ekranlarını yazarken yapay zekâ araçlarından yardım aldım.
