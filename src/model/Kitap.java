package model;

public class Kitap {
    private final String kitapKodu;
    private String baslik;
    private String yazar;
    private Tur tur;
    private int sayfaSayisi;
    private OkumaDurumu durum;
    private int puan;

    public Kitap(String kitapKodu, String baslik, String yazar , Tur tur, int sayfaSayisi) {
        this(kitapKodu,  baslik, yazar, tur, sayfaSayisi , OkumaDurumu.OKUNACAK,  0);
    }

    public Kitap(
            String kitapKodu ,
            String baslik,
            String yazar,
            Tur tur,
            int sayfaSayisi,
            OkumaDurumu durum,
            int puan
    ) {
        this.kitapKodu = kodDogrula(kitapKodu);
        setBaslik(baslik);
        setYazar(yazar);
        setTur(tur);
        setSayfaSayisi(sayfaSayisi);
        setDurumVePuan(durum, puan);
    }

    private static String kodDogrula(String kod) {
        if (kod == null) {
            throw new IllegalArgumentException("Kitap kodu boş olamaz");
        }
        String temiz = kod.trim();
        if (!temiz.matches("^KT-\\d{3}$")) {
            throw new IllegalArgumentException("Geçersiz kitap kodu: " + kod);
        }
        return temiz;
    }

    private static String metinDogrula(String deger, String alanAdi) {
        if (deger == null) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        String temiz = deger.trim();
        if (temiz.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        if (temiz.contains(";")) {
            throw new IllegalArgumentException(alanAdi + " noktalı virgül (;) içeremez.");
        }
        return temiz;
    }

    private void setDurumVePuan(OkumaDurumu durum, int puan) {
        if (durum == null) {
            throw new IllegalArgumentException("Okuma durumu boş olamaz.");
        }
        if (durum != OkumaDurumu.BITTI) {
            if (puan != 0) {
                throw new IllegalArgumentException("Bitmemiş kitaba puan verilemez.");
            }
        } else {
            if (puan < 0 || puan > 5) {
                throw new IllegalArgumentException("Puan 0-5 aralığında olmalı.");
            }
        }
        this.durum = durum;
        this.puan = puan;
    }

    public String getKitapKodu() {
        return kitapKodu;
    }

    public String getBaslik() {
        return baslik;
    }

    public void setBaslik(String baslik) {
        this.baslik = metinDogrula(baslik, "Başlık");
    }

    public String getYazar() {
        return yazar;
    }

    public void setYazar(String yazar) {
        this.yazar = metinDogrula(yazar, "Yazar");
    }

    public Tur getTur() {
        return tur;
    }

    public void setTur(Tur tur) {
        if (tur == null) {
            throw new IllegalArgumentException("Tür boş olamaz.");
        }
        this.tur = tur;
    }

    public int getSayfaSayisi() {
        return sayfaSayisi;
    }

    public void setSayfaSayisi(int sayfaSayisi) {
        if (sayfaSayisi < 1 || sayfaSayisi > 3000) {
            throw new IllegalArgumentException("Sayfa sayısı 1-3000 aralığında olmalı.");
        }
        this.sayfaSayisi = sayfaSayisi;
    }

    public OkumaDurumu getDurum() {
        return durum;
    }

    public void setDurum(OkumaDurumu durum) {
        setDurumVePuan(durum, this.puan);
    }

    public int getPuan() {
        return puan;
    }

    public void setPuan(int puan) {
        if (this.durum != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir.");
        }
        if (puan < 1 || puan > 5) {
            throw new IllegalArgumentException("Puan 1-5 aralığında olmalı.");
        }
        this.puan = puan;
    }

    public String csvSatirinaCevir() {
        return String.join(
                ";",
                kitapKodu,
                baslik,
                yazar,
                tur.name(),
                String.valueOf(sayfaSayisi),
                durum.name(),
                String.valueOf(puan)
        );
    }

    public static Kitap csvSatirindanOlustur(String satir) {
        if (satir == null || satir.isBlank()) {
            throw new IllegalArgumentException("Boş satır.");
        }
        String[] parcalar = satir.split(";", -1);
        if (parcalar.length != 7) {
            throw new IllegalArgumentException("Eksik veya fazla alan: " + parcalar.length);
        }

        String kod = kodDogrula(parcalar[0]);
        String baslik = metinDogrula(parcalar[1], "Başlık");
        String yazar = metinDogrula(parcalar[2], "Yazar");

        Tur tur;
        try {
            tur = Tur.valueOf(parcalar[3].trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Bilinmeyen tür: " + parcalar[3]);
        }

        int sayfa;
        try {
            sayfa = Integer.parseInt(parcalar[4].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sayfa sayısı sayı değil: " + parcalar[4]);
        }

        OkumaDurumu durum;
        try {
            durum = OkumaDurumu.valueOf(parcalar[5].trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Bilinmeyen durum: " + parcalar[5]);
        }

        int puan;
        try {
            puan = Integer.parseInt(parcalar[6].trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Puan sayı değil: " + parcalar[6]);
        }

        return new Kitap(kod, baslik, yazar, tur, sayfa, durum, puan);
    }
}