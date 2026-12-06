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

## Uç durumlar

Asistanın sadece bütçe konusunda konuşması için Gemini'ye bir sistem talimatı (system prompt) veriyorum. Bazı durumlarda nasıl davrandığı:

- **Yatırım ve spekülasyon soruları:** Bitcoin, kripto, hisse, borsa, döviz, altın ya da fon için "al/sat/tut" gibi tavsiye vermiyor. Yasal olarak yatırım danışmanlığı yapamayacağını söyleyip konuyu bütçeye ve tasarrufa çeviriyor. Bu kontrol API olmadan çalışan yerel modda da var. Mesajda "bitcoin", "coin", "borsa", "hisse" gibi kelimeler geçerse tavsiye vermiyor.
- **Finans dışı sorular:** Siyaset, sağlık, kodlama gibi konularda cevap vermiyor, sadece bütçe analizi yapabildiğini söylüyor.
- **İnternet yok, API anahtarı yok veya API hata verdi:** İstek 10 saniyede cevap gelmezse ya da hata dönerse uygulama çökmüyor. Kayıtlı verilere bakarak yerel bir analizle cevap veriyor.
- **Hiç kayıt yoksa:** İlk işlemi eklemeyi öneriyor.
- **Giderler gelirden fazlaysa:** Net bakiyenin eksiye düştüğünü söyleyip en çok harcama yapılan kategoriyi gözden geçirmeyi öneriyor.
- **Gelirin %80'inden fazlası harcandıysa:** Zorunlu olmayan harcamaları azaltmayı öneriyor.
- **Boş mesaj:** Gönder butonu aktif olmuyor. Asistan cevap yazarken yeni mesaj gönderilemiyor.
- **Uzun cevaplar:** Cevaplar en fazla 4-5 cümle olacak şekilde sınırlı.
- **İşlem eklerken:** Tutar sayı değilse ya da kategori boşsa kayıt eklenmiyor. Virgüllü tutarlar da kabul ediliyor (örn. 12,50).

## Notlar

Asistan servisi ve grafik ekranlarını yazarken yapay zekâ araçlarından yardım aldım.
