package com.sarjistasyonu;

//  ücretlendirme sözleşmesi
public interface Ucretlendirilebilir {
    
    // Gövdesiz metot: Her alt sınıf (AC, DC, Ultra) bu metodu kendi tarifesine göre dolduracak
    double tutarHesapla(double kwh, boolean yogunSaat);
}