package com.sarjistasyonu;

public class SarjIslemi {

    private int islemId;
    private String plaka;
    private String model;
    private String uniteKodu;
    private String uniteTuru;
    private double yuklenenKwh;
    private boolean yogunSaat;
    private double toplamTutar;

    // Yeni şarj işlemi oluştururken kullanılır (Polymorphism burada çalışır)
    public SarjIslemi(int islemId, ElektrikliArac arac, SarjUnitesi unite, double yuklenenKwh, boolean yogunSaat) {
        this.islemId = islemId;
        this.plaka = arac.getPlaka();
        this.model = arac.getModel();
        this.uniteKodu = unite.getUniteKodu();
        this.uniteTuru = unite.getUniteTuru();
        this.yuklenenKwh = yuklenenKwh;
        this.yogunSaat = yogunSaat;
        this.toplamTutar = unite.tutarHesapla(yuklenenKwh, yogunSaat);
    }

    // islemler.txt dosyasından geçmiş kayıt yüklerken kullanılır
    public SarjIslemi(int islemId, String plaka, String model, String uniteKodu, String uniteTuru,
                      double yuklenenKwh, boolean yogunSaat, double toplamTutar) {
        this.islemId = islemId;
        this.plaka = plaka;
        this.model = model;
        this.uniteKodu = uniteKodu;
        this.uniteTuru = uniteTuru;
        this.yuklenenKwh = yuklenenKwh;
        this.yogunSaat = yogunSaat;
        this.toplamTutar = toplamTutar;
    }

    public void fisYazdir() {
        System.out.println("--------------------------------------------------");
        System.out.println("İŞLEM FİŞİ #" + islemId);
        System.out.println("Araç       : " + plaka + " (" + model + ")");
        System.out.println("Ünite      : " + uniteKodu + " - " + uniteTuru);
        System.out.println("Enerji     : " + String.format("%.2f", yuklenenKwh) + " kWh");
        System.out.println("Yoğun Saat : " + (yogunSaat ? "Evet" : "Hayır"));
        System.out.println("TOPLAM     : " + String.format("%.2f", toplamTutar) + " TL");
        System.out.println("--------------------------------------------------");
    }

    // Dosyaya parse edilebilir sade formatta yazılır (nokta ondalıklı)
    public String dosyaSatiriOlustur() {
        return islemId + ";" + plaka + ";" + model + ";" + uniteKodu + ";" + uniteTuru + ";"
                + yuklenenKwh + ";" + (yogunSaat ? "Evet" : "Hayir") + ";" + toplamTutar;
    }

    public int getIslemId() {
        return islemId;
    }

    public String getPlaka() {
        return plaka;
    }

    public String getModel() {
        return model;
    }

    public String getUniteKodu() {
        return uniteKodu;
    }

    public String getUniteTuru() {
        return uniteTuru;
    }

    public double getYuklenenKwh() {
        return yuklenenKwh;
    }

    public boolean isYogunSaat() {
        return yogunSaat;
    }

    public double getToplamTutar() {
        return toplamTutar;
    }
}