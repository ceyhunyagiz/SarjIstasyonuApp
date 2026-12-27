package com.sarjistasyonu;

public class UltraHizliUnite extends SarjUnitesi {

    private double pikSaatFarki;
    private static final double BIRIM_KWH_FIYAT = 11.50;

    public UltraHizliUnite(String uniteKodu, int maksimumGucKw, double pikSaatFarki) {
        super(uniteKodu, maksimumGucKw);
        setPikSaatFarki(pikSaatFarki);
    }

    @Override
    public String getUniteTuru() {
        return "Ultra Hızlı";
    }

    @Override
    public double tutarHesapla(double kwh, boolean yogunSaat) {
        double gecerliFiyat = BIRIM_KWH_FIYAT;
        if (yogunSaat) {
            gecerliFiyat += pikSaatFarki;
        }
        return kwh * gecerliFiyat;
    }

    @Override
    public String dosyaSatiriOlustur() {
        return "UH;" + getUniteKodu() + ";" + getMaksimumGucKw() + ";" + pikSaatFarki + ";" + getToplamAktarilanKwh();
    }

    public double getPikSaatFarki() {
        return pikSaatFarki;
    }

    public void setPikSaatFarki(double pikSaatFarki) {
        if (pikSaatFarki < 0) {
            throw new IllegalArgumentException("Yoğun saat farkı negatif olamaz.");
        }
        this.pikSaatFarki = pikSaatFarki;
    }
}