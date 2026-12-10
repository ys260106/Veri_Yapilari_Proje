package kutuphane;

// Swing (arayüz) kütüphaneleri
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

// Sıralama ekranı: JPanel'den miras alır (is-a), yani kendisi bir paneldir
public class SiralamaPanel extends JPanel {

    private Kutuphane kutuphane;           // sisteme ulaşmak için ana nesne
    private JTable tablo;                  // sonuçların gösterildiği tablo
    private DefaultTableModel tabloModeli; // tablonun verisini tutan model

    // Constructor: Kutuphane nesnesi dışarıdan verilir (bağımlılık enjeksiyonu)
    public SiralamaPanel(Kutuphane k) {
        this.kutuphane = k;
        setLayout(new BorderLayout(10, 10)); // 5 bölgeli yerleşim, aralık 10px

        // Üst panel: butonlar soldan sağa dizilir
        JPanel ustPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdaGore = new JButton("Kitapları Ada Göre Sırala");
        JButton btnYilaGore = new JButton("Kitapları Yıla Göre Sırala");
        JButton btnIadeTarihi = new JButton("Ödünçleri İade Tarihine Göre Sırala");

        ustPanel.add(btnAdaGore);
        ustPanel.add(btnYilaGore);
        ustPanel.add(btnIadeTarihi);
        add(ustPanel, BorderLayout.NORTH);   // butonlar üstte

        // Tablo: başta boş model, sütunlar butona basılınca belirlenir
        // isCellEditable false: tablo sadece gosterir, kullanici hucreyi degistiremez
        tabloModeli = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        tablo = new JTable(tabloModeli);
        add(new JScrollPane(tablo), BorderLayout.CENTER); // kaydırma çubuğu ile ortada

        // Buton olayları (lambda): tıklanınca ilgili metot çalışır
        btnAdaGore.addActionListener(e -> kitaplariSiralaVeGoster(true));   // true = ada göre
        btnYilaGore.addActionListener(e -> kitaplariSiralaVeGoster(false)); // false = yıla göre
        btnIadeTarihi.addActionListener(e -> oduncleriSiralaVeGoster());
    }

    // Kitapları sıralayıp tabloda gösterir; adaGore true ise Bubble, false ise Selection Sort
    private void kitaplariSiralaVeGoster(boolean adaGore) {
        try {
            // 1) Bağlı listeyi diziye çevir (sıralama metotları dizi alıyor)
            Kitap[] dizi = kutuphane.getKitaplar().diziyeCevir();

            // 2) Boşsa kullanıcıyı uyar ve çık
            if (dizi == null || dizi.length == 0) {
                JOptionPane.showMessageDialog(this, "Sıralanacak kitap bulunamadı.");
                return;
            }

            // 3) Seçime göre ilgili sıralama algoritmasını çağır
            if (adaGore) {
                kutuphane.getSiralama().kitaplariAdaGoreSirala(dizi);  // Bubble Sort
            } else {
                kutuphane.getSiralama().kitaplariYilaGoreSirala(dizi); // Selection Sort
            }

            // 4) Tablo sütunlarını ayarla ve eski satırları temizle
            tabloModeli.setColumnIdentifiers(new String[]{"Kitap No", "Kitap Adı", "Yazar", "Yayın Yılı"});
            tabloModeli.setRowCount(0);

            // 5) Sıralı dizideki her kitabı tabloya satır olarak ekle
            for (int i = 0; i < dizi.length; i++) {
                Kitap k = dizi[i];
                tabloModeli.addRow(new Object[]{
                    k.getKitapNo(),
                    k.getAd(),
                    k.getYazar(),
                    k.getYayinYili()
                });
            }
        } catch (Exception ex) {
            // Beklenmeyen hatada program çökmez, hata mesajı gösterilir
            JOptionPane.showMessageDialog(this, "Sıralama hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Ödünç kayıtlarını iade tarihine göre sıralayıp tabloda gösterir (Insertion Sort)
    private void oduncleriSiralaVeGoster() {
        try {
            // 1) Ödünç bağlı listesini diziye çevir
            Odunc[] dizi = kutuphane.getOduncler().diziyeCevir();

            // 2) Boşsa uyar ve çık
            if (dizi == null || dizi.length == 0) {
                JOptionPane.showMessageDialog(this, "Sıralanacak ödünç kaydı bulunamadı.");
                return;
            }

            // 3) Insertion Sort ile iade tarihine göre sırala
            kutuphane.getSiralama().odunclariIadeTarihineGoreSirala(dizi);

            // 4) Sütunları ayarla, eski satırları temizle
            tabloModeli.setColumnIdentifiers(new String[]{"Ödünç ID", "Kopya No", "Üye No", "Kitap No", "Beklenen İade", "Durum"});
            tabloModeli.setRowCount(0);

            // 5) Her ödünç kaydını tabloya ekle
            for (int i = 0; i < dizi.length; i++) {
                Odunc o = dizi[i];
                tabloModeli.addRow(new Object[]{
                    o.getOduncId(),
                    o.getKopyaNo(),
                    o.getUyeNo(),
                    o.getKitapNo(),
                    o.getBeklenenIade(),
                    o.isIadeEdildi() ? "İade Edildi" : "Ödünçte" // true/false yerine okunur yazı
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sıralama hatası: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}