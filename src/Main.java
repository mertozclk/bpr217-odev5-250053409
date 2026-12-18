import depo.*;
import model.*;
import servis.Kitaplik;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        String ogrIsim="Mert Özçelik";
        long ogrNo=250053409L;
        System.out.println("BPR217 Ödev 5 | "+ogrIsim +" | " +ogrNo);

        KitapDeposu depo = new CsvKitapDeposu();
        Kitaplik kitaplik = verileriYukle(depo);

        boolean devam = true;
        while (devam) {
            menuyuYazdir();
            String secim = SCANNER.nextLine().trim();

            switch (secim) {
                case "1" -> kitapEkleMenusu(kitaplik);
                case "2" -> kitaplariListeleMenusu(kitaplik);
                case "3" -> kitaplariFiltreleMenusu(kitaplik);
                case "4" -> okumaOturumuEkleMenusu(kitaplik);
                case "5" -> puanVerMenusu(kitaplik);
                case "6" -> istatistikleriGoster(kitaplik);
                case "7" -> kitapSilMenusu(kitaplik);
                case "8" -> verileriKaydet(depo, kitaplik);
                case "0" -> {
                    verileriKaydet(depo, kitaplik);
                    devam = false;
                    System.out.println("Çıkış yapıldı.");
                }
                default -> System.out.println("Geçersiz seçim. Lütfen 0-8 arası bir değer girin.");
            }
        }
    }

    private static Kitaplik verileriYukle(KitapDeposu depo) {
        try {
            List<Kitap> kitaplar = depo.kitaplariYukle();
            List<OkumaOturumu> oturumlar = depo.oturumlariYukle();
            return new Kitaplik(kitaplar, oturumlar);
        } catch (IOException e) {
            System.out.println("Veriler yüklenirken hata oluştu: " + e.getMessage());
            return new Kitaplik(List.of(), List.of());
        }
    }

    private static void verileriKaydet(KitapDeposu depo, Kitaplik kitaplik) {
        try {
            depo.kitaplariKaydet(kitaplik.getKitaplar());
            depo.oturumlariKaydet(kitaplik.getOturumlar());
            System.out.println("Veriler başarıyla kaydedildi.");
        } catch (IOException e) {
            System.out.println("Kaydetme sırasında hata oluştu: " + e.getMessage());
        }
    }

    private static void menuyuYazdir() {
        System.out.println("\n--- OKUMA GÜNLÜĞÜ ---");
        System.out.println("1) Kitap ekle");
        System.out.println("2) Kitapları listele");
        System.out.println("3) Kitapları filtrele");
        System.out.println("4) Okuma oturumu ekle");
        System.out.println("5) Puan ver");
        System.out.println("6) İstatistikler");
        System.out.println("7) Kitap sil");
        System.out.println("8) Kaydet");
        System.out.println("0) Kaydet ve çık");
        System.out.print("Seçiminiz: ");
    }

    private static void kitapEkleMenusu(Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu (ör. KT-007): ");
            String kod = SCANNER.nextLine();
            System.out.print("Başlık: ");
            String baslik = SCANNER.nextLine();
            System.out.print("Yazar: ");
            String yazar = SCANNER.nextLine();
            Tur tur = turSec();
            int sayfaSayisi = tamSayiOku("Sayfa sayısı (1-3000): ");

            Kitap yeniKitap = new Kitap(kod, baslik, yazar, tur, sayfaSayisi);
            kitaplik.kitapEkle(yeniKitap);
            System.out.println("Kitap eklendi: " + yeniKitap.getBaslik());
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void kitaplariListeleMenusu(Kitaplik kitaplik) {
        System.out.println("\nSıralama seçin:");
        System.out.println("1) Başlığa göre (A-Z)");
        System.out.println("2) Önce türe, sonra başlığa göre");
        System.out.println("3) Sayfa sayısına göre (büyükten küçüğe)");
        System.out.print("Seçiminiz: ");
        String secim = SCANNER.nextLine().trim();

        Comparator<Kitap> siralama = switch (secim) {
            case "1" -> Comparator.comparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER);
            case "2" -> Comparator.comparing(Kitap::getTur)
                    .thenComparing(Kitap::getBaslik, String.CASE_INSENSITIVE_ORDER);
            case "3" -> Comparator.comparing(Kitap::getSayfaSayisi).reversed();
            default -> null;
        };

        if (siralama == null) {
            System.out.println("Geçersiz sıralama seçimi.");
            return;
        }

        List<Kitap> sirali = kitaplik.sirala(siralama);
        kitaplariYazdir(sirali);
    }

    private static void kitaplariFiltreleMenusu(Kitaplik kitaplik) {
        System.out.println("\nFiltre seçin:");
        System.out.println("1) Bitenler");
        System.out.println("2) 300 sayfadan uzunlar");
        System.out.println("3) Seçilen türdekiler");
        System.out.println("4) Yazar adına göre ara");
        System.out.print("Seçiminiz: ");
        String secim = SCANNER.nextLine().trim();

        List<Kitap> sonuc;
        switch (secim) {
            case "1" -> sonuc = kitaplik.filtrele(
                    kitap -> kitap.getDurum() == OkumaDurumu.BITTI
            );
            case "2" -> sonuc = kitaplik.filtrele(
                    kitap -> kitap.getSayfaSayisi() > 300
            );
            case "3" -> {
                try {
                    Tur secilenTur = turSec();
                    sonuc = kitaplik.filtrele(kitap -> kitap.getTur() == secilenTur);
                } catch (IllegalArgumentException e) {
                    System.out.println("Hata: " + e.getMessage());
                    return;
                }
            }
            case "4" -> {
                System.out.print("Aranacak yazar metni: ");
                String aranan = SCANNER.nextLine().trim().toLowerCase();
                sonuc = kitaplik.filtrele(
                        kitap -> kitap.getYazar().toLowerCase().contains(aranan)
                );
            }
            default -> {
                System.out.println("Geçersiz filtre seçimi.");
                return;
            }
        }

        kitaplariYazdir(sonuc);
    }

    private static void okumaOturumuEkleMenusu(Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu: ");
            String kod = SCANNER.nextLine();

            System.out.print("Tarih (yyyy-aa-gg, boş bırakılırsa bugün): ");
            String tarihMetni = SCANNER.nextLine().trim();
            LocalDate tarih = tarihMetni.isEmpty()
                    ? LocalDate.now()
                    : LocalDate.parse(tarihMetni);

            int okunanSayfa = tamSayiOku("Okunan sayfa sayısı: ");
            kitaplik.oturumEkle(kod, tarih, okunanSayfa);
            System.out.println("Okuma oturumu eklendi.");
        } catch (DateTimeParseException e) {
            System.out.println("Hata: Geçersiz tarih biçimi (yyyy-aa-gg olmalı).");
        } catch (IllegalArgumentException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void puanVerMenusu(Kitaplik kitaplik) {
        try {
            System.out.print("Kitap kodu: ");
            String kod = SCANNER.nextLine();
            int puan = tamSayiOku("Puan (1-5): ");
            kitaplik.puanVer(kod, puan);
            System.out.println("Puan kaydedildi.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Hata: " + e.getMessage());
        }
    }

    private static void istatistikleriGoster(Kitaplik kitaplik) {
        List<Kitap> kitaplar = kitaplik.getKitaplar();
        System.out.println("\n--- İSTATİSTİKLER ---");
        System.out.println("Toplam kitap sayısı: " + kitaplar.size());

        System.out.println("Duruma göre kitap sayıları:");
        Map<OkumaDurumu, Integer> durumSayilari = kitaplik.durumaGoreKitapSayilari();
        durumSayilari.forEach((durum, sayi) ->
                System.out.println("  " + durum + ": " + sayi)
        );

        System.out.println("Tür bazında okunan sayfa:");
        Map<Tur, Integer> turSayfalari = kitaplik.turBazindaOkunanSayfa();
        if (turSayfalari.isEmpty()) {
            System.out.println("  Henüz okuma oturumu kaydı yok.");
        } else {
            turSayfalari.forEach((tur, sayfa) ->
                    System.out.println("  " + tur.getGorunenAd() + ": " + sayfa + " sayfa")
            );
        }

        Optional<Kitap> enCok = kitaplik.enCokSayfaOkunanKitap();
        if (enCok.isPresent()) {
            Kitap kitap = enCok.get();
            int toplam = kitaplik.toplamOkunanSayfa(kitap.getKitapKodu());
            System.out.println("Oturumlarda en çok sayfa okunan kitap: "
                    + kitap.getBaslik() + " (" + toplam + " sayfa)");
        } else {
            System.out.println("Oturumlarda en çok sayfa okunan kitap: Henüz oturum yok.");
        }

        Optional<Double> ortalama = kitaplik.ortalamaPuan();
        if (ortalama.isPresent()) {
            System.out.printf("Puan verilmiş bitmiş kitapların ortalama puanı: %.2f%n",
                    ortalama.get());
        } else {
            System.out.println("Ortalama puan: Henüz puan verilmiş bitmiş kitap yok.");
        }
    }

    private static void kitapSilMenusu(Kitaplik kitaplik) {
        System.out.print("Silinecek kitap kodu: ");
        String kod = SCANNER.nextLine();
        if (kitaplik.kitapSil(kod)) {
            System.out.println("Kitap ve ilgili oturumlar silindi.");
        } else {
            System.out.println("Bu koda sahip kitap bulunamadı: " + kod);
        }
    }

    private static void kitaplariYazdir(List<Kitap> liste) {
        if (liste.isEmpty()) {
            System.out.println("Listelenecek kitap bulunamadı.");
            return;
        }
        liste.forEach(kitap -> System.out.printf(
                "%s | %s | %s | %s | %d sayfa | %s | Puan: %d%n",
                kitap.getKitapKodu(),
                kitap.getBaslik(),
                kitap.getYazar(),
                kitap.getTur().getGorunenAd(),
                kitap.getSayfaSayisi(),
                kitap.getDurum(),
                kitap.getPuan()
        ));
    }

    private static Tur turSec() {
        Tur[] turler = Tur.values();
        System.out.println("Tür seçin:");
        for (int i = 0; i < turler.length; i++) {
            System.out.println((i + 1) + ") " + turler[i].getGorunenAd());
        }
        int secim = tamSayiOku("Tür no: ");
        if (secim < 1 || secim > turler.length) {
            throw new IllegalArgumentException("Geçersiz tür seçimi.");
        }
        return turler[secim - 1];
    }

    private static int tamSayiOku(String mesaj) {
        while (true) {
            System.out.print(mesaj);
            String girdi = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(girdi);
            } catch (NumberFormatException e) {
                System.out.println("Lütfen geçerli bir tam sayı girin.");
            }
        }
    }
}