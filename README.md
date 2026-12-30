# Taksi Uygulaması Projesi

Java ile geliştirilen taksi kayıt ve ücret hesaplama uygulamasının A ve B sürümleri, akış şeması/ekran görüntüleri ve sunum notları bu depodadır.

## Klasör Yapısı
- `A_Surumu/` — `TaksiuygulamasiA.java`
- `B_Surumu/` — B sürümü kodu
- `gorseller/` — Ekran görüntüleri ve akış şeması
- `sunum/` — Sunum notları/dosyası

## Çalıştırma (A Sürümü)
```bash
javac -encoding UTF-8 A_Surumu/TaksiuygulamasiA.java
java -cp A_Surumu TaksiuygulamasiA
```

## A Sürümü Özeti
- `kapasite = 50` standart diziler (`yolcular`, `mesafeler`, `ucretler`), `ArrayList` yok.
- `while` ve `switch` menü; boş ad/soyad engeli, `0-500 km` kontrolü, vakit için `1`/`2`.
- Ücret: `200 + km * 10` tabanına akşam (`1.10`), Cuma (`0.75`) ve `>= 10 km` (`0.85`).

## B Sürümü Karşılaştırma
- **3 Prompt:**
  1. "Taksi kayıt ve ücret hesaplama uygulamasını `Scanner.nextLine()` ve 50 elemanlı standart dizilerle yaz; `ArrayList` ve `hasNext` kullanma."
  2. "Ad/soyad boş geçilemesin, mesafe `0-500 km` aralığında doğrulansın ve vakit yalnızca `1` veya `2` kabul edilsin."
  3. "Ücret hesabını `200 + km * 10` tabanında akşam (`1.10`), Cuma (`0.75`) ve `>= 10 km` (`0.85`) çarpanlarıyla güncelleyip kayıt no ile arama ekle."
- **Öncesi / Sonrası:** İlk taslakta hatalı tip girişi ve sınır dışı değerlerde program hata veriyordu; doğrulama döngüleri eklendikten sonra geçersiz girişlerde program kapanmadan uyarı verip tekrar istemeye başladı.
- **Test Tablosu:**

| Senaryo | Girdi | Beklenen | A Sürümü | B Sürümü |
| :--- | :--- | :--- | :--- | :--- |
| Boş ad | `""` | Tekrar ister | Tekrar ister | *B sürümüne göre doldur* |
| Geçersiz km | `600` / `-5` | Hata verir | Hata verir | *B sürümüne göre doldur* |
| Geçersiz vakit | `3` | `1` veya `2` ister | `1` veya `2` ister | *B sürümüne göre doldur* |
| Boş liste | `2` | `Henuz kayit yok.` | `Henuz kayit yok.` | *B sürümüne göre doldur* |

- **Somut Farklar:**
  1. A sürümü ders sınırlarına sadık kalarak ilkel diziler ve manuel karakter kontrolü kullanır; B sürümünde ise farklı yapı/yardımcı tercihleri görülebilir.
  2. Hata mesajları ve menü/arama çıktılarının biçimi sürümler arasında değişebilir.
