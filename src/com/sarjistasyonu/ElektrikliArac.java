package com.sarjistasyonu;

public class ElektrikliArac {

    private String plaka;
    private String model;
    private double bataryaKapasitesiKwh;
    private int mevcutSarjYuzdesi;

    public ElektrikliArac(String plaka, String model, double bataryaKapasitesiKwh, int mevcutSarjYuzdesi) {
        setPlaka(plaka);
        setModel(model);
        setBataryaKapasitesiKwh(bataryaKapasitesiKwh);
        setMevcutSarjYuzdesi(mevcutSarjYuzdesi);
    }

    public double eksikEnerjiHesapla() {
        double eksikYuzde = 100 - mevcutSarjYuzdesi;
        return (bataryaKapasitesiKwh * eksikYuzde) / 100.0;
    }

    public void bilgiGoster() {
        System.out.println("Plaka: " + plaka
                + " | Model: " + model
                + " | Batarya: " + bataryaKapasitesiKwh + " kWh"
                + " | Mevcut Şarj: %" + mevcutSarjYuzdesi
                + " | Gereken Enerji: " + String.format("%.2f", eksikEnerjiHesapla()) + " kWh");
    }

    public String dosyaSatiriOlustur() {
        return plaka + ";" + model + ";" + bataryaKapasitesiKwh + ";" + mevcutSarjYuzdesi;
    }

    public String getPlaka() {
        return plaka;
    }

    public void setPlaka(String plaka) {
        if (plaka == null || plaka.trim().isEmpty()) {
            throw new IllegalArgumentException("Plaka boş olamaz.");
        }
        this.plaka = plaka.trim().toUpperCase();
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Araç modeli boş olamaz.");
        }
        this.model = model.trim();
    }

    public double getBataryaKapasitesiKwh() {
        return bataryaKapasitesiKwh;
    }

    public void setBataryaKapasitesiKwh(double bataryaKapasitesiKwh) {
        if (bataryaKapasitesiKwh < 1.0) {
            throw new IllegalArgumentException("Batarya kapasitesi en az 1 kWh olmalıdır.");
        }
        this.bataryaKapasitesiKwh = bataryaKapasitesiKwh;
    }

    public int getMevcutSarjYuzdesi() {
        return mevcutSarjYuzdesi;
    }

    public void setMevcutSarjYuzdesi(int mevcutSarjYuzdesi) {
        if (mevcutSarjYuzdesi < 0 || mevcutSarjYuzdesi > 100) {
            throw new IllegalArgumentException("Şarj yüzdesi 0 ile 100 arasında olmalıdır.");
        }
        this.mevcutSarjYuzdesi = mevcutSarjYuzdesi;
    }
}