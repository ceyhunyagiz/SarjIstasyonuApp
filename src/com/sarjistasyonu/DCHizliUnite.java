package com.sarjistasyonu;

public class DCHizliUnite extends SarjUnitesi {

    private double hizmetCarpani;
    private static final double BIRIM_KWH_FIYAT = 9.00;

    public DCHizliUnite(String uniteKodu, int maksimumGucKw, double hizmetCarpani) {
        super(uniteKodu, maksimumGucKw);
        setHizmetCarpani(hizmetCarpani);
    }

    @Override
    public String getUniteTuru() {
        return "DC Hızlı";
    }

    @Override
    public double tutarHesapla(double kwh, boolean yogunSaat) {
        return kwh * BIRIM_KWH_FIYAT * hizmetCarpani;
    }

    @Override
    public String dosyaSatiriOlustur() {
        return "DC;" + getUniteKodu() + ";" + getMaksimumGucKw() + ";" + hizmetCarpani + ";" + getToplamAktarilanKwh();
    }

    public double getHizmetCarpani() {
        return hizmetCarpani;
    }

    public void setHizmetCarpani(double hizmetCarpani) {
        if (hizmetCarpani < 1.0) {
            throw new IllegalArgumentException("Hizmet çarpanı en az 1.0 olmalıdır.");
        }
        this.hizmetCarpani = hizmetCarpani;
    }
}