package servis;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import model.Kitap;
import model.OkumaDurumu;
import model.OkumaOturumu;
import model.Tur;

public class Kitaplik {
    private final List<Kitap> kitaplar;
    private final List<OkumaOturumu> oturumlar;

    public Kitaplik(List<Kitap> kitaplar, List<OkumaOturumu> oturumlar) {
        this.kitaplar = new ArrayList<>(kitaplar);
        this.oturumlar = new ArrayList<>(oturumlar);
    }

    public List<Kitap> getKitaplar() {
        return new ArrayList<>(kitaplar);
    }

    public List<OkumaOturumu> getOturumlar() {
        return new ArrayList<>(oturumlar);
    }

    public void kitapEkle(Kitap kitap) {

        if (kitap == null) {throw new IllegalArgumentException("Kitap boş olamaz");}
        boolean varMi = kitaplar.stream()
                .anyMatch(mevcut -> mevcut.getKitapKodu().equalsIgnoreCase(kitap.getKitapKodu()));

        if (varMi) {
            throw new IllegalArgumentException("Bu kitap kodu zaten kayıtlı: " + kitap.getKitapKodu());
        }
        kitaplar.add(kitap);
    }

    public Optional<Kitap> kitapBul(String kitapKodu) {

        if (kitapKodu == null) {

            return Optional.empty();
        }

        String aranan = kitapKodu.trim();

        for (Kitap kitap : kitaplar) {

            if (kitap.getKitapKodu().equalsIgnoreCase(aranan)) {
                return Optional.of(kitap);
            }

        }
        return Optional.empty();
    }

    public List<Kitap> filtrele(Predicate<Kitap> kosul) {
        List<Kitap> sonuc = new ArrayList<>();

        for (Kitap kitap : kitaplar) {

            if (kosul.test(kitap)) {
                sonuc.add(kitap);
            }

        }
        return sonuc;
    }

    public List<Kitap> sirala(Comparator<Kitap> siralama) {
        List<Kitap> kopya = new ArrayList<>(kitaplar);

        kopya.sort(siralama);
        return kopya;
    }

    public void oturumEkle(String kitapKodu, LocalDate tarih, int okunanSayfa) {
        Kitap kitap = kitapBul(kitapKodu)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Kitap bulunamadı : " + kitapKodu
                ));


        if (kitap.getDurum() == OkumaDurumu.BITTI) {
            throw new IllegalArgumentException("Bitmiş bir kitaba yeni okuma oturumu eklenemez");
        }

        if (okunanSayfa <= 0) {
            throw new IllegalArgumentException("Okunan sayfa sayısı 0dan büyük olmalı");
        }

        int mevcutToplam = toplamOkunanSayfa(kitap.getKitapKodu());
        int yeniToplam = mevcutToplam + okunanSayfa;

        if (yeniToplam > kitap.getSayfaSayisi()) {

            throw new IllegalArgumentException("Toplam okunan sayfa (" + yeniToplam + "), kitabın sayfa sayısını (" + kitap.getSayfaSayisi() + ") aşamaz.");
        }

        OkumaOturumu oturum = new OkumaOturumu(kitap.getKitapKodu(), tarih, okunanSayfa);
        oturumlar.add(oturum);

        if (kitap.getDurum() == OkumaDurumu.OKUNACAK) {

            kitap.setDurum(OkumaDurumu.OKUNUYOR);
        }

        if (yeniToplam == kitap.getSayfaSayisi()) {
            kitap.setDurum(OkumaDurumu.BITTI);
        }
    }

    public int toplamOkunanSayfa(String kitapKodu) {
        int toplam = 0;

        for (OkumaOturumu oturum : oturumlar) {

            if (oturum.kitapKodu().equalsIgnoreCase(kitapKodu)) {
                toplam += oturum.okunanSayfa();

            }

        }

        return toplam;
    }

    public boolean kitapSil(String kitapKodu) {

        String aranan = kitapKodu == null ? "" : kitapKodu.trim();

        boolean silindi = kitaplar.removeIf(kitap -> kitap.getKitapKodu().equalsIgnoreCase(aranan));

        if (silindi) {
            oturumlar.removeIf(oturum -> oturum.kitapKodu().equalsIgnoreCase(aranan));
        }
        return silindi;
    }

    public Map<Tur, Integer> turBazindaOkunanSayfa() {
        Map<Tur, Integer> sonuc = new EnumMap<>(Tur.class);

        for (OkumaOturumu oturum : oturumlar) {

            kitapBul(oturum.kitapKodu()).ifPresent(kitap ->
                    sonuc.merge(kitap.getTur(), oturum.okunanSayfa(), Integer::sum));
        }
        return sonuc;
    }

    public Map<String, List<OkumaOturumu>> kitapBazindaOturumlar() {
        Map<String, List<OkumaOturumu>> gruplar = new HashMap<>();

        for (OkumaOturumu oturum : oturumlar) {
            gruplar.computeIfAbsent(oturum.kitapKodu(), kod -> new ArrayList<>()).add(oturum);
        }

        return gruplar;
    }

    public void puanVer(String kitapKodu, int puan) {
        Kitap kitap = kitapBul(kitapKodu).orElseThrow(() -> new IllegalArgumentException("Kitap bulunamadı: " + kitapKodu         ));

        if (kitap.getDurum() != OkumaDurumu.BITTI) {
            throw new IllegalStateException("Yalnızca bitmiş kitaplara puan verilebilir.");
        }

        kitap.setPuan(puan);

    }

    public Map<OkumaDurumu, Integer> durumaGoreKitapSayilari() {
        Map<OkumaDurumu, Integer> sayilar = new EnumMap<>(OkumaDurumu.class);

        for (OkumaDurumu durum : OkumaDurumu.values()) {
            sayilar.put(durum, 0);
        }

        for (Kitap kitap : kitaplar) {
            sayilar.merge(kitap.getDurum(), 1, Integer::sum);
        }
        return sayilar;
    }

    public Optional<Kitap> enCokSayfaOkunanKitap() {
        Map<String, Integer> kitapToplamlari = new HashMap<>();

        for (OkumaOturumu oturum : oturumlar) {

            kitapToplamlari.merge(
                    oturum.kitapKodu(),
                    oturum.okunanSayfa(),
                    Integer::sum
            );
        }

        String enCokKod = null;

        int enCokSayfa = 0;

        for (Map.Entry<String, Integer> kayit : kitapToplamlari.entrySet()) {

            if (kayit.getValue() > enCokSayfa) {
                enCokSayfa = kayit.getValue();
                enCokKod = kayit.getKey();
            }

        }

        if (enCokKod == null) {
            return Optional.empty();
        }

        return kitapBul(enCokKod);
    }

    public Optional<Double> ortalamaPuan() {
        int toplam = 0;
        int adet = 0;
        for (Kitap kitap : kitaplar) {

            if (kitap.getDurum() == OkumaDurumu.BITTI && kitap.getPuan() > 0) {
                toplam += kitap.getPuan();
                adet++;
            }

        }


        if (adet == 0) {
            return Optional.empty();
        }
        return Optional.of((double) toplam / adet);
    }
}