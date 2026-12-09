package kutuphane;

// Swing kütüphaneleri
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

// Programın ana penceresi: JFrame'den miras alır (is-a), yani kendisi bir penceredir
public class AnaPencere extends JFrame {

    private JTabbedPane sekmeler; // üstte sekmeleri olan panel (her sekme ayrı bir ekran)

    // Constructor: Kutuphane nesnesi dışarıdan verilir, sekmelere dağıtılır
    public AnaPencere(Kutuphane k) {
        setTitle("Kütüphane Ödünç ve İade Takip Sistemi"); // pencere başlığı
        setSize(900, 600);                                 // genişlik x yükseklik (piksel)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);    // pencere kapanınca program tamamen kapanır
        setLocationRelativeTo(null);                       // pencereyi ekranın ortasında aç

        sekmeler = new JTabbedPane();                      // boş sekme paneli oluştur
        
       // Her modülün sekmesi, hepsi aynı Kutuphane nesnesini alır
       sekmeler.addTab("Üyeler", new UyePanel(k));
       sekmeler.addTab("Kitaplar", new KitapPanel(k));
       sekmeler.addTab("Ödünç / İade", new OduncPanel(k));
       sekmeler.addTab("Sorgulama", new SorguPanel(k));

        // Arkadaşlarının modülleri main dalına birleştiğinde bu 4 satır açılacak:
        // sekmeler.addTab("Üyeler", new UyePanel(k));
        // sekmeler.addTab("Kitaplar", new KitapPanel(k));
        // sekmeler.addTab("Ödünç / İade", new OduncPanel(k));
        // sekmeler.addTab("Sorgulama", new SorguPanel(k));

        // Benim modülüm: "Sıralama" sekmesi, aynı Kutuphane nesnesini panele verir
        sekmeler.addTab("Sıralama", new SiralamaPanel(k));

        add(sekmeler); // sekme panelini pencereye ekle
    }
}