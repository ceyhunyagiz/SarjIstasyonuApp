package com.sarjistasyonu;

public abstract class SarjUnitesi implements Ucretlendirilebilir {

    private String uniteKodu;
    private int maksimumGucKw;
    private boolean kullanimdaMi;
    private double toplamAktarilanKwh;

    public SarjUnitesi(String uniteKodu, int maksimumGucKw) {
        setUniteKodu(uniteKodu);
        setMaksimumGucKw(maksimumGucKw);
        this.kullanimdaMi = false;
        this.toplamAktarilanKwh = 0.0;
    }

    public void sarjBaslat() {
        this.kullanimdaMi = true;
    }

    public void sarjBitir(double aktarilanKwh) {
        if (aktarilanKwh > 0) {
            this.toplamAktarilanKwh += aktarilanKwh;
        }
        this.kullanimdaMi = false;
    }

    public abstract String getUniteTuru();

    // uniteler.txt dosyasına yazmak için sade CSV satırı
    public abstract String dosyaSatiriOlustur();

    public void bilgiGoster() {
        String durum = kullanimdaMi ? "DOLU" : "BOŞ";
        System.out.println("Kod: " + uniteKodu
                + " | Tür: " + getUniteTuru()
                + " | Güç: " + maksimumGucKw + " kW"
                + " | Durum: " + durum
                + " | Toplam Aktarılan: " + String.format("%.2f", toplamAktarilanKwh) + " kWh");
    }

    public String getUniteKodu() {
        return uniteKodu;
    }

    public void setUniteKodu(String uniteKodu) {
        if (uniteKodu == null || uniteKodu.trim().isEmpty()) {
            throw new IllegalArgumentException("Ünite kodu boş olamaz.");
        }
        this.uniteKodu = uniteKodu.trim().toUpperCase();
    }

    public int getMaksimumGucKw() {
        return maksimumGucKw;
    }

    public void setMaksimumGucKw(int maksimumGucKw) {
        if (maksimumGucKw <= 0) {
            throw new IllegalArgumentException("Maksimum güç 0'dan büyük olmalıdır.");
        }
        this.maksimumGucKw = maksimumGucKw;
    }

    public boolean isKullanimdaMi() {
        return kullanimdaMi;
    }

    public void setKullanimdaMi(boolean kullanimdaMi) {
        this.kullanimdaMi = kullanimdaMi;
    }

    public double getToplamAktarilanKwh() {
        return toplamAktarilanKwh;
    }

    public void setToplamAktarilanKwh(double toplamAktarilanKwh) {
        if (toplamAktarilanKwh < 0) {
            throw new IllegalArgumentException("Toplam aktarılan enerji negatif olamaz.");
        }
        this.toplamAktarilanKwh = toplamAktarilanKwh;
    }
}