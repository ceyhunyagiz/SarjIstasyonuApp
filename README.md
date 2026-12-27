# Elektrikli Araç Şarj İstasyonu ve Enerji Yönetim Sistemi

Bu proje, **Marmara Üniversitesi Bilgisayar Programcılığı** Nesne Yönelimli Programlama (OOP) dersi final ödevi kapsamında geliştirilmiş konsol tabanlı bir **Java** uygulamasıdır.

Grafik arayüz (GUI) veya SQL veritabanı kullanılmadan; doğrudan **OOP ilkeleri** (kapsülleme, kalıtım, soyutlama, arayüz, çok biçimlilik), `ArrayList` koleksiyon yönetimi, `try-catch` hata yakalama ve **`.txt` dosya kalıcılığı (File I/O)** üzerine kurulmuştur.

## Özellikler

* **Üç Farklı Şarj Ünitesi Türü:**
  * **AC Standart (22 kW):** Birim kWh ücreti + şarj sonrası bekleme (işgal) süresi ücreti.
  * **DC Hızlı (120 kW):** Birim kWh ücreti × hizmet çarpanı.
  * **Ultra Hızlı (300 kW):** Yoğun (pik) saatlerde kWh başına dinamik fiyat farkı.
* **Gerçekçi BOŞ / DOLU Akışı:** Şarj başlatıldığında ünite `DOLU` durumuna geçer; şarj bitirilip fiş kesildiğinde tekrar `BOŞ` olur.
* **Kapsamlı Veri Doğrulama & Kapsülleme:**
  * Domain sınıflarındaki `setter` metotları `IllegalArgumentException` fırlatarak geçersiz değerleri reddeder.
  * `%100` dolu araca şarj başlatılamaz, batarya kapasitesinden fazla enerji yüklenemez.
  * Mükerrer plaka ve ünite kodu girişi engellenir.
  * Hem nokta (`15.5`) hem virgül (`15,5`) ondalık ayracı desteklenir.
* **Kalıcı Veri Yönetimi:** Ünite, araç ve geçmiş işlem verileri `uniteler.txt`, `araclar.txt` ve `islemler.txt` dosyalarında tutulur; program kapatılıp açıldığında otomatik olarak belleğe geri yüklenir.
* **Araç / Ünite Silme:** `DOLU` olmayan üniteler ve şarjda olmayan araçlar güvenle silinebilir.
* **Raporlama:** Geçmiş şarj fişleri, toplam aktarılan enerji ve toplam istasyon geliri raporlanır.

## Proje Mimarisi (`com.sarjistasyonu`)

| Dosya | Tür | Görev |
| :--- | :--- | :--- |
| `Ucretlendirilebilir.java` | Interface | Tüm şarj üniteleri için `tutarHesapla()` metodunu zorunlu kılar. |
| `SarjUnitesi.java` | Abstract Class | Ünite kodu, gücü, doluluk durumu ve toplam enerjiyi tutan ata sınıf. |
| `ACStandartUnite.java` | Subclass | Bekleme süreli standart AC şarj tarifesi. |
| `DCHizliUnite.java` | Subclass | Hizmet çarpanlı hızlı DC şarj tarifesi. |
| `UltraHizliUnite.java` | Subclass | Yoğun saat farkı uygulayan ultra hızlı şarj tarifesi. |
| `ElektrikliArac.java` | Model | Plaka, model, batarya kapasitesi ve şarj yüzdesi hesabı. |
| `SarjIslemi.java` | Model | Araç, ünite, enerji ve tutar bilgisini tutup fiş üretir. |
| `IstasyonYonetimi.java` | Manager | `ArrayList` listelerini, aktif oturumları ve `.txt` işlemlerini yönetir. |
| `Main.java` | Entry Point | Konsol menüsü ve kullanıcı girdi doğrulaması (`try-catch`). |

## Nasıl Çalıştırılır?

### Gereksinimler
* **JDK 17** veya üzeri (Java 25 ile test edilmiştir).

### 1. Eclipse IDE ile Çalıştırma
1. Depoyu indirin veya klonlayın:
   ```bash
   git clone [https://github.com/ceyhunyagiz/SarjIstasyonuApp.git](https://github.com/ceyhunyagiz/SarjIstasyonuApp.git)
   ```
2. Eclipse'te **File > Import... > General > Existing Projects into Workspace** yolunu izleyin.
3. `SarjIstasyonuApp` klasörünü seçip **Finish** butonuna basın.
4. `src > com.sarjistasyonu > Main.java` dosyasını açıp üstteki yeşil **Run** butonuna tıklayın.

### 2. Visual Studio Code ile Çalıştırma
1. VS Code içinde **Extension Pack for Java** (Microsoft) eklentisini kurun.
2. **File > Open Folder...** ile `SarjIstasyonuApp` klasörünü açın.
3. Sol panelden `src > com > sarjistasyonu > Main.java` dosyasını açın (`bin/` içindeki `.class` dosyasına değil, `src/` içindeki `.java` dosyasına tıklayın).
4. Sağ üstteki **Run Java** (`▶`) butonuna basın.

### 3. Terminal (Komut Satırı) ile Çalıştırma
Proje ana klasöründe terminali açıp şu komutları çalıştırın:
```bash
javac -d bin src/com/sarjistasyonu/*.java
java -cp bin com.sarjistasyonu.Main
```

## Kullanım Özeti
Program ilk çalıştığında örnek olarak 3 şarj ünitesi (`AC-01`, `DC-01`, `UH-01`) ve 2 elektrikli araç otomatik oluşturulur. Menüden:
* **1–2:** Üniteleri (`BOŞ/DOLU`) ve araçları listele
* **3–4:** Yeni ünite veya araç ekle
* **5:** Şarj başlat (ünite `DOLU` olur)
* **6:** Şarjı bitir, fiş kes (ünite `BOŞ` olur ve `.txt` dosyalarına kaydedilir)
* **7–8:** Gelir raporunu ve `islemler.txt` kayıt tablosunu görüntüle
* **9:** Araç veya ünite sil

## Geliştirici
* **Ceyhun Yağız Yılmaz** — Marmara Üniversitesi, Bilgisayar Programcılığı