package com.sarjistasyonu;

public class ACStandartUnite extends SarjUnitesi {

    private double beklemeSuresiSaat;
    private static final double BIRIM_KWH_FIYAT = 6.50;
    private static final double BEKLEME_SAAT_UCRETI = 25.0;

    public ACStandartUnite(String uniteKodu, int maksimumGucKw) {
        super(uniteKodu, maksimumGucKw);
        this.beklemeSuresiSaat = 0.0;
    }

    @Override
    public String getUniteTuru() {
        return "AC Standart";
    }

    @Override
    public double tutarHesapla(double kwh, boolean yogunSaat) {
        double enerjiTutari = kwh * BIRIM_KWH_FIYAT;
        double beklemeUcreti = beklemeSuresiSaat * BEKLEME_SAAT_UCRETI;
        return enerjiTutari + beklemeUcreti;
    }

    @Override
    public String dosyaSatiriOlustur() {
        return "AC;" + getUniteKodu() + ";" + getMaksimumGucKw() + ";0.0;" + getToplamAktarilanKwh();
    }

    public double getBeklemeSuresiSaat() {
        return beklemeSuresiSaat;
    }

    public void setBeklemeSuresiSaat(double beklemeSuresiSaat) {
        if (beklemeSuresiSaat < 0) {
            throw new IllegalArgumentException("Bekleme süresi negatif olamaz.");
        }
        this.beklemeSuresiSaat = beklemeSuresiSaat;
    }
}