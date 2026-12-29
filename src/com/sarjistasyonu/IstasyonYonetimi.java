package com.sarjistasyonu;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class IstasyonYonetimi {

    private ArrayList<SarjUnitesi> uniteler;
    private ArrayList<ElektrikliArac> araclar;
    private ArrayList<SarjIslemi> islemler;

    // Şarjı devam eden (DOLU) oturumları tutan geçici liste
    private ArrayList<ElektrikliArac> aktifAraclar;
    private ArrayList<SarjUnitesi> aktifUniteler;
    private ArrayList<Double> aktifEnerjiler;
    private ArrayList<Boolean> aktifYogunSaatler;
    private ArrayList<Double> aktifBeklemeSaatleri;

    private int sonrakiIslemId;

    private static final String UNITELER_DOSYASI = "uniteler.txt";
    private static final String ARACLAR_DOSYASI = "araclar.txt";
    private static final String ISLEMLER_DOSYASI = "islemler.txt";

    public IstasyonYonetimi() {
        this.uniteler = new ArrayList<>();
        this.araclar = new ArrayList<>();
        this.islemler = new ArrayList<>();

        this.aktifAraclar = new ArrayList<>();
        this.aktifUniteler = new ArrayList<>();
        this.aktifEnerjiler = new ArrayList<>();
        this.aktifYogunSaatler = new ArrayList<>();
        this.aktifBeklemeSaatleri = new ArrayList<>();

        this.sonrakiIslemId = 1;

        uniteleriDosyadanYukle();
        araclariDosyadanYukle();
        islemleriDosyadanYukle();
    }

    // ---------- MÜKERRER KONTROLLER ----------
    public boolean uniteKoduVarMi(String kod) {
        String aranan = kod.trim().toUpperCase();
        for (SarjUnitesi u : uniteler) {
            if (u.getUniteKodu().equalsIgnoreCase(aranan)) {
                return true;
            }
        }
        return false;
    }

    public boolean plakaVarMi(String plaka) {
        String aranan = plaka.trim().toUpperCase();
        for (ElektrikliArac a : araclar) {
            if (a.getPlaka().equalsIgnoreCase(aranan)) {
                return true;
            }
        }
        return false;
    }

    public boolean aracSarjdaMi(ElektrikliArac arac) {
        return aktifAraclar.contains(arac);
    }

    // ---------- EKLEME / SİLME ----------
    public void uniteEkle(SarjUnitesi unite) {
        uniteler.add(unite);
        uniteleriDosyayaKaydet();
        System.out.println("Başarılı: " + unite.getUniteKodu() + " istasyona eklendi ve kaydedildi.");
    }

    public void aracEkle(ElektrikliArac arac) {
        araclar.add(arac);
        araclariDosyayaKaydet();
        System.out.println("Başarılı: " + arac.getPlaka() + " plakalı araç kaydedildi.");
    }

    public void uniteSil(int index) {
        if (index < 0 || index >= uniteler.size()) {
            System.out.println("Hata: Geçersiz ünite seçimi.");
            return;
        }
        SarjUnitesi silinecek = uniteler.get(index);
        if (silinecek.isKullanimdaMi()) {
            System.out.println("Uyarı: Bu ünite şu an DOLU, önce şarjı bitirmelisiniz!");
            return;
        }
        uniteler.remove(index);
        uniteleriDosyayaKaydet();
        System.out.println("Başarılı: " + silinecek.getUniteKodu() + " ünitesi silindi.");
    }

    public void aracSil(int index) {
        if (index < 0 || index >= araclar.size()) {
            System.out.println("Hata: Geçersiz araç seçimi.");
            return;
        }
        ElektrikliArac silinecek = araclar.get(index);
        if (aracSarjdaMi(silinecek)) {
            System.out.println("Uyarı: Bu araç şu an şarjda, önce şarjı bitirmelisiniz!");
            return;
        }
        araclar.remove(index);
        araclariDosyayaKaydet();
        System.out.println("Başarılı: " + silinecek.getPlaka() + " plakalı araç silindi.");
    }

    // ---------- LİSTELEME ----------
    public void uniteleriListele() {
        System.out.println("\n=== ŞARJ ÜNİTELERİ ===");
        if (uniteler.isEmpty()) {
            System.out.println("Sistemde kayıtlı ünite bulunmamaktadır.");
            return;
        }
        for (int i = 0; i < uniteler.size(); i++) {
            System.out.print((i + 1) + ". ");
            uniteler.get(i).bilgiGoster();
        }
    }

    public void araclariListele() {
        System.out.println("\n=== KAYITLI ARAÇLAR ===");
        if (araclar.isEmpty()) {
            System.out.println("Sistemde kayıtlı araç bulunmamaktadır.");
            return;
        }
        for (int i = 0; i < araclar.size(); i++) {
            System.out.print((i + 1) + ". ");
            araclar.get(i).bilgiGoster();
        }
    }

    public void aktifSarjlariListele() {
        System.out.println("\n=== DEVAM EDEN (DOLU) ŞARJ İŞLEMLERİ ===");
        if (aktifUniteler.isEmpty()) {
            System.out.println("Şu an şarjda olan araç bulunmuyor.");
            return;
        }
        for (int i = 0; i < aktifUniteler.size(); i++) {
            System.out.println((i + 1) + ". Ünite: " + aktifUniteler.get(i).getUniteKodu()
                    + " (" + aktifUniteler.get(i).getUniteTuru() + ")"
                    + " | Araç: " + aktifAraclar.get(i).getPlaka()
                    + " | Planlanan Enerji: " + String.format("%.2f", aktifEnerjiler.get(i)) + " kWh");
        }
    }

    // ---------- ŞARJ BAŞLAT / BİTİR (GERÇEKÇİ BOŞ-DOLU AKIŞI) ----------
    public void sarjBaslat(int aracIndex, int uniteIndex, double yuklenecekKwh, boolean yogunSaat, double beklemeSaati) {
        ElektrikliArac arac = araclar.get(aracIndex);
        SarjUnitesi unite = uniteler.get(uniteIndex);

        if (unite.isKullanimdaMi()) {
            System.out.println("Uyarı: Seçilen ünite şu an DOLU!");
            return;
        }
        if (aracSarjdaMi(arac)) {
            System.out.println("Uyarı: Bu araç zaten başka bir ünitede şarj oluyor!");
            return;
        }
        if (arac.getMevcutSarjYuzdesi() >= 100) {
            System.out.println("Uyarı: Bu aracın bataryası zaten %100 dolu!");
            return;
        }

        unite.sarjBaslat(); // Üniteyi DOLU yap
        aktifAraclar.add(arac);
        aktifUniteler.add(unite);
        aktifEnerjiler.add(yuklenecekKwh);
        aktifYogunSaatler.add(yogunSaat);
        aktifBeklemeSaatleri.add(beklemeSaati);

        System.out.println("Başarılı: " + arac.getPlaka() + " aracı " + unite.getUniteKodu()
                + " ünitesinde şarja bağlandı. Ünite durumu: DOLU.");
    }

    // Hem konsol hem GUI ile uyumlu (Main.java dönüş değerini kullanmasa da sorunsuz çalışır)
    public SarjIslemi sarjBitirVeFisKes(int aktifIndex) {
        if (aktifIndex < 0 || aktifIndex >= aktifUniteler.size()) {
            System.out.println("Hata: Geçersiz aktif işlem seçimi.");
            return null;
        }

        ElektrikliArac arac = aktifAraclar.remove(aktifIndex);
        SarjUnitesi unite = aktifUniteler.remove(aktifIndex);
        double yuklenenKwh = aktifEnerjiler.remove(aktifIndex);
        boolean yogunSaat = aktifYogunSaatler.remove(aktifIndex);
        double beklemeSaati = aktifBeklemeSaatleri.remove(aktifIndex);

        if (unite instanceof ACStandartUnite) {
            ((ACStandartUnite) unite).setBeklemeSuresiSaat(beklemeSaati);
        }

        SarjIslemi islem = new SarjIslemi(sonrakiIslemId, arac, unite, yuklenenKwh, yogunSaat);
        sonrakiIslemId++;
        islemler.add(islem);

        // AC bekleme süresini işlem sonrası sıfırla (sonraki hesaplara sızmasın)
        if (unite instanceof ACStandartUnite) {
            ((ACStandartUnite) unite).setBeklemeSuresiSaat(0.0);
        }

        unite.sarjBitir(yuklenenKwh); // Üniteyi BOŞ yap ve kWh ekle

        double eklenenYuzde = (yuklenenKwh / arac.getBataryaKapasitesiKwh()) * 100.0;
        int yeniYuzde = (int) Math.round(arac.getMevcutSarjYuzdesi() + eklenenYuzde);
        if (yeniYuzde > 100) {
            yeniYuzde = 100;
        }
        arac.setMevcutSarjYuzdesi(yeniYuzde);

        uniteleriDosyayaKaydet();
        araclariDosyayaKaydet();
        islemleriDosyayaKaydet();

        islem.fisYazdir();
        System.out.println("Ünite durumu: BOŞ | Kayıtlar .txt dosyalarına kaydedildi.");
        return islem;
    }

    // ---------- RAPORLAMA ----------
    public void raporGoster() {
        System.out.println("\n=== GEÇMİŞ ŞARJ İŞLEMLERİ VE GELİR RAPORU ===");
        if (islemler.isEmpty()) {
            System.out.println("Henüz tamamlanmış bir şarj işlemi bulunmuyor.");
            return;
        }
        double toplamGelir = 0.0;
        double toplamEnerji = 0.0;
        for (SarjIslemi islem : islemler) {
            islem.fisYazdir();
            toplamGelir += islem.getToplamTutar();
            toplamEnerji += islem.getYuklenenKwh();
        }
        System.out.println("Toplam İşlem Sayısı : " + islemler.size());
        System.out.println("Toplam Enerji       : " + String.format("%.2f", toplamEnerji) + " kWh");
        System.out.println("TOPLAM GELİR        : " + String.format("%.2f", toplamGelir) + " TL");
    }

    // Konsola okunabilir tablo şeklinde yazdırır (dosya formatını bozmadan)
    public void dosyadanGecmisOku() {
        File dosya = new File(ISLEMLER_DOSYASI);
        if (!dosya.exists()) {
            System.out.println("Henüz kaydedilmiş bir " + ISLEMLER_DOSYASI + " dosyası bulunmuyor.");
            return;
        }

        System.out.println("\n=== " + ISLEMLER_DOSYASI + " KAYIT TABLOSU ===");
        System.out.printf("%-4s | %-12s | %-22s | %-6s | %-11s | %-8s | %-6s | %-10s%n",
                "ID", "Plaka", "Model", "Ünite", "Tür", "kWh", "Yoğun", "Tutar");
        System.out.println("------------------------------------------------------------------------------------------------");

        try (Scanner okuyucu = new Scanner(dosya)) {
            int satirSayisi = 0;
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine().trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                if (parcalar.length == 8) {
                    double kwh = Double.parseDouble(parcalar[5]);
                    double tutar = Double.parseDouble(parcalar[7]);
                    System.out.printf("%-4s | %-12s | %-22s | %-6s | %-11s | %-8.2f | %-6s | %-10.2f%n",
                            parcalar[0], parcalar[1], parcalar[2], parcalar[3], parcalar[4], kwh, parcalar[6], tutar);
                    satirSayisi++;
                }
            }
            if (satirSayisi == 0) {
                System.out.println("Dosya şu an boş.");
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Dosya okuma hatası: " + e.getMessage());
        }
    }

    // ---------- DOSYA KAYDETME / YÜKLEME ----------
    private void uniteleriDosyayaKaydet() {
        try (FileWriter writer = new FileWriter(UNITELER_DOSYASI)) {
            for (SarjUnitesi u : uniteler) {
                writer.write(u.dosyaSatiriOlustur() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Ünite kaydetme hatası: " + e.getMessage());
        }
    }

    private void uniteleriDosyadanYukle() {
        File dosya = new File(UNITELER_DOSYASI);
        if (!dosya.exists()) {
            uniteler.add(new ACStandartUnite("AC-01", 22));
            uniteler.add(new DCHizliUnite("DC-01", 120, 1.25));
            uniteler.add(new UltraHizliUnite("UH-01", 300, 2.50));
            uniteleriDosyayaKaydet();
            return;
        }

        try (Scanner okuyucu = new Scanner(dosya)) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine().trim();
                if (satir.isEmpty()) continue;
                String[] p = satir.split(";");
                if (p.length == 5) {
                    String tur = p[0];
                    String kod = p[1];
                    int guc = Integer.parseInt(p[2]);
                    double ekstra = Double.parseDouble(p[3]);
                    double toplamKwh = Double.parseDouble(p[4]);

                    SarjUnitesi u = null;
                    if (tur.equals("AC")) {
                        u = new ACStandartUnite(kod, guc);
                    } else if (tur.equals("DC")) {
                        u = new DCHizliUnite(kod, guc, ekstra);
                    } else if (tur.equals("UH")) {
                        u = new UltraHizliUnite(kod, guc, ekstra);
                    }

                    if (u != null) {
                        u.setToplamAktarilanKwh(toplamKwh);
                        uniteler.add(u);
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Ünite yükleme hatası: " + e.getMessage());
        }
    }

    private void araclariDosyayaKaydet() {
        try (FileWriter writer = new FileWriter(ARACLAR_DOSYASI)) {
            for (ElektrikliArac a : araclar) {
                writer.write(a.dosyaSatiriOlustur() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Araç kaydetme hatası: " + e.getMessage());
        }
    }

    private void araclariDosyadanYukle() {
        File dosya = new File(ARACLAR_DOSYASI);
        if (!dosya.exists()) {
            araclar.add(new ElektrikliArac("34 TUG 2023", "Togg T10X V1", 52.4, 30));
            araclar.add(new ElektrikliArac("41 KCL 456", "Tesla Model Y", 60.0, 20));
            araclariDosyayaKaydet();
            return;
        }

        try (Scanner okuyucu = new Scanner(dosya)) {
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine().trim();
                if (satir.isEmpty()) continue;
                String[] p = satir.split(";");
                if (p.length == 4) {
                    araclar.add(new ElektrikliArac(
                            p[0], p[1], Double.parseDouble(p[2]), Integer.parseInt(p[3])));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Araç yükleme hatası: " + e.getMessage());
        }
    }

    private void islemleriDosyayaKaydet() {
        try (FileWriter writer = new FileWriter(ISLEMLER_DOSYASI)) {
            for (SarjIslemi islem : islemler) {
                writer.write(islem.dosyaSatiriOlustur() + "\n");
            }
        } catch (IOException e) {
            System.out.println("İşlem kaydetme hatası: " + e.getMessage());
        }
    }

    private void islemleriDosyadanYukle() {
        File dosya = new File(ISLEMLER_DOSYASI);
        if (!dosya.exists()) {
            return;
        }

        try (Scanner okuyucu = new Scanner(dosya)) {
            int maxId = 0;
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine().trim();
                if (satir.isEmpty()) continue;
                String[] p = satir.split(";");
                if (p.length == 8) {
                    int id = Integer.parseInt(p[0]);
                    boolean yogun = p[6].equalsIgnoreCase("Evet");
                    SarjIslemi islem = new SarjIslemi(
                            id, p[1], p[2], p[3], p[4],
                            Double.parseDouble(p[5]), yogun, Double.parseDouble(p[7]));
                    islemler.add(islem);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
            this.sonrakiIslemId = maxId + 1;
        } catch (IOException | NumberFormatException e) {
            System.out.println("İşlem yükleme hatası: " + e.getMessage());
        }
    }

    // ---------- GETTER METOTLARI ----------
    public int getUniteSayisi() {
        return uniteler.size();
    }

    public int getAracSayisi() {
        return araclar.size();
    }

    public int getAktifSarjSayisi() {
        return aktifUniteler.size();
    }

    public SarjUnitesi getUnite(int index) {
        return uniteler.get(index);
    }

    public ElektrikliArac getArac(int index) {
        return araclar.get(index);
    }

    // GUI tabloları için liste getter metotları
    public ArrayList<SarjUnitesi> getUniteler() {
        return uniteler;
    }

    public ArrayList<ElektrikliArac> getAraclar() {
        return araclar;
    }

    public ArrayList<SarjIslemi> getIslemler() {
        return islemler;
    }

    public ArrayList<ElektrikliArac> getAktifAraclar() {
        return aktifAraclar;
    }

    public ArrayList<SarjUnitesi> getAktifUniteler() {
        return aktifUniteler;
    }

    public ArrayList<Double> getAktifEnerjiler() {
        return aktifEnerjiler;
    }

    public ArrayList<Boolean> getAktifYogunSaatler() {
        return aktifYogunSaatler;
    }
}