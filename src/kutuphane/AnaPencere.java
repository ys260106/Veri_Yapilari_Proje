package kutuphane;

// Swing kütüphaneleri
import java.awt.Component;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;

// Programın ana penceresi: JFrame'den miras alır (is-a), yani kendisi bir penceredir
public class AnaPencere extends JFrame {

    private JTabbedPane sekmeler; // üstte sekmeleri olan panel (her sekme ayrı bir ekran)

    // Constructor: Kutuphane nesnesi dışarıdan verilir, sekmelere dağıtılır
    public AnaPencere(Kutuphane k) {
        setTitle("Kütüphane Ödünç ve İade Takip Sistemi"); // pencere başlığı
        setSize(1000, 650);                                // genişlik x yükseklik (piksel)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);    // pencere kapanınca program tamamen kapanır
        setLocationRelativeTo(null);                       // pencereyi ekranın ortasında aç

        sekmeler = new JTabbedPane();                      // boş sekme paneli oluştur

        // Her modülün sekmesi, hepsi aynı Kutuphane nesnesini alır
        sekmeler.addTab("Üyeler", new UyePanel(k));
        sekmeler.addTab("Kitaplar", new KitapPanel(k));
        sekmeler.addTab("Ödünç / İade", new OduncPanel(k));
        sekmeler.addTab("Sorgulama", new SorguPanel(k));

        // Benim modülüm: "Sıralama" sekmesi, aynı Kutuphane nesnesini panele verir
        sekmeler.addTab("Sıralama", new SiralamaPanel(k));

        // Bir sekmede yapılan değişiklik diğer sekmede de görünsün diye
        // sekme değişince açılan panelin tablosu güncel veriyle yeniden doldurulur
        // (ör. Ödünç sekmesinde kitap verilince Üyeler sekmesindeki "Elindeki Kitap" artar)
        sekmeler.addChangeListener(e -> seciliSekmeyiYenile());

        add(sekmeler); // sekme panelini pencereye ekle
    }

    // Seçili panel hangisiyse onun yenile() metodunu çağırır
    private void seciliSekmeyiYenile() {
        Component secili = sekmeler.getSelectedComponent();
        if (secili instanceof UyePanel) {
            ((UyePanel) secili).yenile();
        } else if (secili instanceof KitapPanel) {
            ((KitapPanel) secili).yenile();
        } else if (secili instanceof OduncPanel) {
            ((OduncPanel) secili).yenile();
        } else if (secili instanceof SorguPanel) {
            ((SorguPanel) secili).yenile();
        }
    }
}