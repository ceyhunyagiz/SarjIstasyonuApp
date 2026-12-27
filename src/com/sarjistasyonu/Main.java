package com.sarjistasyonu;

import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        IstasyonYonetimi yonetim = new IstasyonYonetimi();
        boolean calisiyor = true;

        System.out.println("==================================================");
        System.out.println("  ELEKTRİKLİ ARAÇ ŞARJ İSTASYONU YÖNETİM SİSTEMİ  ");
        System.out.println("==================================================");

        while (calisiyor) {
            menuyuGoster();
            int secim = tamSayiAl("Seçiminiz (0-9): ");

            switch (secim) {
                case 1:
                    yonetim.uniteleriListele();
                    break;
                case 2:
                    yonetim.araclariListele();
                    break;
                case 3:
                    yeniUniteEkle(yonetim);
                    break;
                case 4:
                    yeniAracEkle(yonetim);
                    break;
                case 5:
                    sarjBaslatMenusu(yonetim);
                    break;
                case 6:
                    sarjBitirMenusu(yonetim);
                    break;
                case 7:
                    yonetim.raporGoster();
                    break;
                case 8:
                    yonetim.dosyadanGecmisOku();
                    break;
                case 9:
                    silmeMenusu(yonetim);
                    break;
                case 0:
                    System.out.println("Sistemden çıkılıyor... İyi günler!");
                    calisiyor = false;
                    break;
                default:
                    System.out.println("Uyarı: Lütfen 0 ile 9 arasında geçerli bir sayı giriniz.");
            }
        }
        scanner.close();
    }

    private static void menuyuGoster() {
        System.out.println("\n-------------------- ANA MENÜ --------------------");
        System.out.println("1 - Şarj Ünitelerini Listele (BOŞ/DOLU)");
        System.out.println("2 - Kayıtlı Araçları Listele");
        System.out.println("3 - Yeni Şarj Ünitesi Ekle");
        System.out.println("4 - Yeni Elektrikli Araç Ekle");
        System.out.println("5 - Şarj İşlemi Başlat (Üniteyi DOLU Yap)");
        System.out.println("6 - Şarjı Bitir / Fiş Kes (Üniteyi BOŞ Yap)");
        System.out.println("7 - Geçmiş İşlemleri ve Gelir Raporunu Göster");
        System.out.println("8 - islemler.txt Kayıt Tablosunu Oku");
        System.out.println("9 - Araç veya Ünite Sil");
        System.out.println("0 - Çıkış");
        System.out.println("--------------------------------------------------");
    }

    private static void yeniUniteEkle(IstasyonYonetimi yonetim) {
        System.out.println("\nÜnite Türü Seçiniz:");
        System.out.println("1 - AC Standart (22 kW)");
        System.out.println("2 - DC Hızlı (120 kW)");
        System.out.println("3 - Ultra Hızlı (300 kW)");
        int tur = tamSayiAl("Tür seçimi (1-3): ");

        if (tur < 1 || tur > 3) {
            System.out.println("Hata: Geçersiz ünite türü seçildi.");
            return;
        }

        String kod;
        while (true) {
            kod = bosOlmayanMetinAl("Ünite Kodu (örn: AC-02): ").toUpperCase();
            if (yonetim.uniteKoduVarMi(kod)) {
                System.out.println("Hata: Bu ünite kodu zaten kayıtlı. Farklı bir kod giriniz.");
            } else {
                break;
            }
        }

        while (true) {
            try {
                int guc = tamSayiAl("Maksimum Güç (kW): ");
                if (tur == 1) {
                    yonetim.uniteEkle(new ACStandartUnite(kod, guc));
                } else if (tur == 2) {
                    double carpan = ondalikSayiAl("Hizmet Çarpanı (en az 1.0, örn: 1.25): ");
                    yonetim.uniteEkle(new DCHizliUnite(kod, guc, carpan));
                } else {
                    double pikFark = ondalikSayiAl("Yoğun Saat Farkı (TL/kWh, örn: 2.50): ");
                    yonetim.uniteEkle(new UltraHizliUnite(kod, guc, pikFark));
                }
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Hata: " + e.getMessage() + " Lütfen tekrar deneyin.");
            }
        }
    }

    private static void yeniAracEkle(IstasyonYonetimi yonetim) {
        String plaka;
        while (true) {
            plaka = bosOlmayanMetinAl("\nAraç Plakası (örn: 34 ABC 123): ").toUpperCase();
            if (yonetim.plakaVarMi(plaka)) {
                System.out.println("Hata: Bu plaka zaten sistemde kayıtlı.");
            } else {
                break;
            }
        }

        String model = bosOlmayanMetinAl("Araç Modeli (örn: Togg T10X): ");

        while (true) {
            try {
                double kapasite = ondalikSayiAl("Batarya Kapasitesi (kWh, en az 1): ");
                int yuzde = tamSayiAl("Mevcut Şarj Yüzdesi (0-100): ");
                ElektrikliArac yeniArac = new ElektrikliArac(plaka, model, kapasite, yuzde);
                yonetim.aracEkle(yeniArac);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Hata: " + e.getMessage() + " Lütfen tekrar giriniz.");
            }
        }
    }

    private static void sarjBaslatMenusu(IstasyonYonetimi yonetim) {
        if (yonetim.getAracSayisi() == 0) {
            System.out.println("Uyarı: Sistemde kayıtlı araç bulunmamaktadır.");
            return;
        }
        if (yonetim.getUniteSayisi() == 0) {
            System.out.println("Uyarı: Sistemde kayıtlı şarj ünitesi bulunmamaktadır.");
            return;
        }

        yonetim.araclariListele();
        int aracSecim = tamSayiAl("Şarj edilecek araç numarası: ") - 1;
        if (aracSecim < 0 || aracSecim >= yonetim.getAracSayisi()) {
            System.out.println("Hata: Geçersiz araç numarası.");
            return;
        }

        ElektrikliArac secilenArac = yonetim.getArac(aracSecim);
        if (secilenArac.getMevcutSarjYuzdesi() >= 100) {
            System.out.println("Uyarı: " + secilenArac.getPlaka() + " aracının şarjı zaten %100 dolu!");
            return;
        }
        if (yonetim.aracSarjdaMi(secilenArac)) {
            System.out.println("Uyarı: Bu araç şu an zaten şarjda!");
            return;
        }

        yonetim.uniteleriListele();
        int uniteSecim = tamSayiAl("Kullanılacak ünite numarası: ") - 1;
        if (uniteSecim < 0 || uniteSecim >= yonetim.getUniteSayisi()) {
            System.out.println("Hata: Geçersiz ünite numarası.");
            return;
        }

        SarjUnitesi secilenUnite = yonetim.getUnite(uniteSecim);
        if (secilenUnite.isKullanimdaMi()) {
            System.out.println("Uyarı: Seçilen ünite şu an DOLU!");
            return;
        }

        double eksikEnerji = secilenArac.eksikEnerjiHesapla();
        System.out.println("Aracın %100 dolması için gereken enerji: " + String.format("%.2f", eksikEnerji) + " kWh");

        double yuklenecekKwh;
        while (true) {
            yuklenecekKwh = ondalikSayiAl("Yüklenecek enerji miktarı (kWh): ");
            if (yuklenecekKwh <= 0) {
                System.out.println("Hata: Yüklenecek enerji 0'dan büyük olmalıdır.");
            } else if (yuklenecekKwh > eksikEnerji + 0.01) {
                System.out.println("Hata: Batarya kapasitesini aşamazsınız! En fazla "
                        + String.format("%.2f", eksikEnerji) + " kWh yükleyebilirsiniz.");
            } else {
                break;
            }
        }

        // Sadece Ultra Hızlı ünitede yoğun saat sorulur
        boolean yogunSaat = false;
        if (secilenUnite instanceof UltraHizliUnite) {
            yogunSaat = evetHayirAl("Yoğun (pik) saat mi? (E/H): ");
        }

        // Sadece AC Standart ünitede bekleme süresi sorulur
        double beklemeSaati = 0.0;
        if (secilenUnite instanceof ACStandartUnite) {
            while (true) {
                beklemeSaati = ondalikSayiAl("Şarj sonrası bekleme süresi (saat, yoksa 0): ");
                if (beklemeSaati < 0) {
                    System.out.println("Hata: Bekleme süresi negatif olamaz.");
                } else {
                    break;
                }
            }
        }

        yonetim.sarjBaslat(aracSecim, uniteSecim, yuklenecekKwh, yogunSaat, beklemeSaati);
    }

    private static void sarjBitirMenusu(IstasyonYonetimi yonetim) {
        if (yonetim.getAktifSarjSayisi() == 0) {
            System.out.println("Şu an tamamlanacak (DOLU) bir şarj işlemi bulunmuyor.");
            return;
        }
        yonetim.aktifSarjlariListele();
        int secim = tamSayiAl("Bitirilecek işlem numarası: ") - 1;
        yonetim.sarjBitirVeFisKes(secim);
    }

    private static void silmeMenusu(IstasyonYonetimi yonetim) {
        System.out.println("\n1 - Araç Sil");
        System.out.println("2 - Şarj Ünitesi Sil");
        int tur = tamSayiAl("Seçiminiz (1-2): ");
        if (tur == 1) {
            if (yonetim.getAracSayisi() == 0) {
                System.out.println("Silinecek araç bulunmuyor.");
                return;
            }
            yonetim.araclariListele();
            int index = tamSayiAl("Silinecek araç numarası: ") - 1;
            yonetim.aracSil(index);
        } else if (tur == 2) {
            if (yonetim.getUniteSayisi() == 0) {
                System.out.println("Silinecek ünite bulunmuyor.");
                return;
            }
            yonetim.uniteleriListele();
            int index = tamSayiAl("Silinecek ünite numarası: ") - 1;
            yonetim.uniteSil(index);
        } else {
            System.out.println("Geçersiz seçim.");
        }
    }

    private static String bosOlmayanMetinAl(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim();
            if (!girdi.isEmpty()) {
                return girdi;
            }
            System.out.println("Hata: Bu alan boş bırakılamaz.");
        }
    }

    private static boolean evetHayirAl(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim().toUpperCase();
            if (girdi.equals("E")) {
                return true;
            } else if (girdi.equals("H")) {
                return false;
            }
            System.out.println("Hata: Lütfen sadece E veya H giriniz.");
        }
    }

    private static int tamSayiAl(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim();
            try {
                return Integer.parseInt(girdi);
            } catch (NumberFormatException e) {
                System.out.println("Hata: Lütfen geçerli bir tam sayı giriniz.");
            }
        }
    }

    private static double ondalikSayiAl(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = scanner.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(girdi);
            } catch (NumberFormatException e) {
                System.out.println("Hata: Lütfen geçerli bir sayı giriniz (örn: 25.5).");
            }
        }
    }
}