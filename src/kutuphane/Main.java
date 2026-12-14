package kutuphane;

// Pencere kapanma olayını yakalamak için gerekli sınıflar
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.SwingUtilities;

// Programın başlangıç noktası: Java burada main metodundan çalışmaya başlar
public class Main {

    public static void main(String[] args) {
        // Arayüzü Swing'in kendi iş parçacığında (Event Dispatch Thread) başlatır
        SwingUtilities.invokeLater(() -> {
            // 0) Programın görünümü ayarlanır (renkler, yazı tipi, butonlar), paneller değişmez
            Gorunum.uygula();

            // 1) Sistemin merkezi oluşturulur (listeler, servisler, sıralama içinde)
            Kutuphane kutuphane = new Kutuphane();

            // 2) Dosya işlemleri nesnesi oluşturulur ve kayıtlı veriler sisteme yüklenir
            DosyaIslemleri dosya = new DosyaIslemleri();
            dosya.yukle(kutuphane);

            // 3) Ana pencere oluşturulur, aynı Kutuphane nesnesi verilir
            AnaPencere pencere = new AnaPencere(kutuphane);

            // 4) Pencere kapanırken verileri kaydetmek için olay dinleyici eklenir
            // WindowAdapter: sadece ihtiyacımız olan metodu yazmamızı sağlar
            pencere.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    dosya.kaydet(kutuphane); // kapanırken tüm veriyi dosyalara yaz
                }
            });

            // 5) Pencereyi görünür yap (yapmazsak ekranda hiçbir şey çıkmaz)
            pencere.setVisible(true);
        });
    }
}