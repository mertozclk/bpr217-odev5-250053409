package depo;

import java.io.IOException;
import java.util.List;
import model.Kitap;
import model.OkumaOturumu;

public interface KitapDeposu {
    void kitaplariKaydet(List<Kitap> kitaplar) throws IOException;

    List<Kitap> kitaplariYukle() throws IOException;

    void oturumlariKaydet(List<OkumaOturumu> oturumlar) throws IOException;

    List<OkumaOturumu> oturumlariYukle() throws IOException;
}