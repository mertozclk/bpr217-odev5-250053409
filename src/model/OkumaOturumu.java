package model;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public record OkumaOturumu(String kitapKodu, LocalDate tarih, int okunanSayfa) {
    public OkumaOturumu {
        if (kitapKodu == null || !kitapKodu.trim().matches("^KT-\\d{3}$")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu: " + kitapKodu);
        }
        kitapKodu = kitapKodu.trim();
        if (tarih == null) {
            throw new IllegalArgumentException("Tarih boş olamaz.");
        }
        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa pozitif olmalı.");
        }
    }

    public String csvSatirinaCevir() {
        return kitapKodu + ";" + tarih + ";" + okunanSayfa;
    }

    public static OkumaOturumu csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("Boş oturum satırı");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 3) {
            throw new IllegalArgumentException("Eksik oturum alanı");
        }

        String kod = parcalar[0].trim();
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(parcalar[1].trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Geçersiz tarih:  " + parcalar[1]);
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[2].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Okunan sayfa sayı değil!!: " + parcalar[2]);
        }

        return new OkumaOturumu(kod, tarih, sayfa);
    }
}