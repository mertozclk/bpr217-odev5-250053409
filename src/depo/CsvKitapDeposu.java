package depo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import model.Kitap;
import model.OkumaOturumu;

public class CsvKitapDeposu implements KitapDeposu {
    private static final Path KLASOR_YOLU = Path.of("veri");
    private static final Path KITAPLAR_DOSYASI = KLASOR_YOLU.resolve("kitaplar.csv");
    private static final Path OTURUMLAR_DOSYASI = KLASOR_YOLU.resolve("oturumlar.csv");

    private static final String KITAPLAR_BASLIK =
            "kitapkodu;baslik;yazar;tur;sayfaSayisi;durum;puan";
    private static final String OTURUMLAR_BASLIK =
            "kitapkodu;tarih;okunanSayfa";

    @Override
    public void kitaplariKaydet(List<Kitap> kitaplar) throws IOException {
        Files.createDirectories(KLASOR_YOLU);
        try (BufferedWriter writer = Files.newBufferedWriter(
                KITAPLAR_DOSYASI, StandardCharsets.UTF_8)) {
            writer.write(KITAPLAR_BASLIK);
            writer.newLine();
            for (Kitap kitap : kitaplar) {
                writer.write(kitap.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<Kitap> kitaplariYukle() throws IOException {
        List<Kitap> kitaplar = new ArrayList<>();
        if (Files.notExists(KITAPLAR_DOSYASI)) {
            System.out.println("kitaplar.csv bulunamadı, boş liste ile başlanıyor");
            return kitaplar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                KITAPLAR_DOSYASI, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue;
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    Kitap kitap = Kitap.csvSatirindanOlustur(satir);
                    kitaplar.add(kitap);
                    yuklenen++;
                } catch (IllegalArgumentException e) {
                    atlanan++;
                    System.out.println(
                            "kitaplar.csv " + satirNo + ". satır atlandı: " + e.getMessage()
                    );
                }
            }
        }

        System.out.println(
                "Kitap yükleme özeti Yüklendi: " + yuklenen + ", Atlandı : " + atlanan
        );
        return kitaplar;
    }

    @Override
    public void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException {
        Files.createDirectories(KLASOR_YOLU);
        try (BufferedWriter writer = Files.newBufferedWriter(
                OTURUMLAR_DOSYASI, StandardCharsets.UTF_8)) {
            writer.write(OTURUMLAR_BASLIK);
            writer.newLine();
            for (OkumaOturumu oturum : oturumlar) {
                writer.write(oturum.csvSatirinaCevir());
                writer.newLine();
            }
        }
    }

    @Override
    public List<OkumaOturumu> oturumlariYukle() throws IOException {
        List<OkumaOturumu> oturumlar = new ArrayList<>();
        if (Files.notExists(OTURUMLAR_DOSYASI)) {
            System.out.println("oturumlar.csv bulunamadı, boş liste ile başlanıyor.........");
            return oturumlar;
        }

        int yuklenen = 0;
        int atlanan = 0;
        int satirNo = 0;

        try (BufferedReader reader = Files.newBufferedReader(
                OTURUMLAR_DOSYASI, StandardCharsets.UTF_8)) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                if (satirNo == 1) {
                    continue;
                }
                if (satir.isBlank()) {
                    continue;
                }
                try {
                    OkumaOturumu oturum = OkumaOturumu.csvSatirindanOlustur(satir);
                    oturumlar.add(oturum);
                    yuklenen++;
                } catch (IllegalArgumentException e) {
                    atlanan++;
                    System.out.println(
                            "oturumlar.csv " + satirNo + ". satır atlandı: " + e.getMessage()
                    );
                }
            }
        }

        System.out.println(
                "Oturum yükleme özeti Yüklendi!: " + yuklenen + ", bu da atlandı : " + atlanan
        );
        return oturumlar;
    }
}