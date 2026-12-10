package kutuphane;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * "Kitaplar" sekmesi: kitap ekle/sil, kopya ekle/sil ve listeleme.
 * Üstte kitap tablosu, altta seçili kitabın kopyaları görünür.
 * Kopyanın durumunu (RAFTA/ODUNCTE/AYRILDI) bu panel DEĞİŞTİRMEZ, sadece gösterir;
 * durumu yalnızca OduncServisi değiştirir (ortak plan).
 */
public class KitapPanel extends JPanel {

    private Kutuphane kutuphane;

    private JTextField txtKitapNo;
    private JTextField txtAd;
    private JTextField txtYazar;
    private JTextField txtYil;
    private JTextField txtKopyaNo;

    private DefaultTableModel kitapModeli;
    private DefaultTableModel kopyaModeli;
    private JTable kitapTablosu;

    public KitapPanel(Kutuphane k) {
        this.kutuphane = k;
        setLayout(new BorderLayout(10, 10));

        // ----- Üst kısım: iki satırlık form -----
        JPanel formlar = new JPanel(new GridLayout(2, 1));

        JPanel kitapFormu = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kitapFormu.setBorder(BorderFactory.createTitledBorder("Kitap"));
        txtKitapNo = new JTextField(5);
        txtAd = new JTextField(14);
        txtYazar = new JTextField(12);
        txtYil = new JTextField(5);
        JButton btnKitapEkle = new JButton("Kitap Ekle");
        JButton btnKitapSil = new JButton("Kitap Sil");
        kitapFormu.add(new JLabel("Kitap No:"));
        kitapFormu.add(txtKitapNo);
        kitapFormu.add(new JLabel("Ad:"));
        kitapFormu.add(txtAd);
        kitapFormu.add(new JLabel("Yazar:"));
        kitapFormu.add(txtYazar);
        kitapFormu.add(new JLabel("Yıl:"));
        kitapFormu.add(txtYil);
        kitapFormu.add(btnKitapEkle);
        kitapFormu.add(btnKitapSil);

        JPanel kopyaFormu = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kopyaFormu.setBorder(BorderFactory.createTitledBorder("Kopya (Kitap No yukarıdaki kutudan alınır)"));
        txtKopyaNo = new JTextField(6);
        JButton btnKopyaEkle = new JButton("Kopya Ekle");
        JButton btnKopyaSil = new JButton("Kopya Sil");
        kopyaFormu.add(new JLabel("Kopya No:"));
        kopyaFormu.add(txtKopyaNo);
        kopyaFormu.add(btnKopyaEkle);
        kopyaFormu.add(btnKopyaSil);

        formlar.add(kitapFormu);
        formlar.add(kopyaFormu);
        add(formlar, BorderLayout.NORTH);

        // ----- Orta kısım: kitaplar (üst) + seçili kitabın kopyaları (alt) -----
        kitapModeli = duzenlenemezModel(new String[]{"Kitap No", "Ad", "Yazar", "Yıl", "Kopya Sayısı"});
        kopyaModeli = duzenlenemezModel(new String[]{"Kopya No", "Kitap No", "Durum", "Ayrılan Üye"});
        kitapTablosu = new JTable(kitapModeli);
        kitapTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTable kopyaTablosu = new JTable(kopyaModeli);
        kopyaTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JSplitPane bolme = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(kitapTablosu), new JScrollPane(kopyaTablosu));
        bolme.setResizeWeight(0.6);
        add(bolme, BorderLayout.CENTER);

        // ----- Olaylar -----
        btnKitapEkle.addActionListener(e -> kitapEkle());
        btnKitapSil.addActionListener(e -> kitapSil());
        btnKopyaEkle.addActionListener(e -> kopyaEkle());
        btnKopyaSil.addActionListener(e -> kopyaSil());

        // Kitap seçilince kutular dolar ve alttaki tabloda o kitabın kopyaları görünür
        kitapTablosu.getSelectionModel().addListSelectionListener(e -> {
            int satir = kitapTablosu.getSelectedRow();
            if (!e.getValueIsAdjusting() && satir >= 0) {
                txtKitapNo.setText(String.valueOf(kitapModeli.getValueAt(satir, 0)));
                txtAd.setText(String.valueOf(kitapModeli.getValueAt(satir, 1)));
                txtYazar.setText(String.valueOf(kitapModeli.getValueAt(satir, 2)));
                txtYil.setText(String.valueOf(kitapModeli.getValueAt(satir, 3)));
                kopyalariGoster((Integer) kitapModeli.getValueAt(satir, 0));
            }
        });
        // Kopya seçilince kopya numarası kutuya yazılır
        kopyaTablosu.getSelectionModel().addListSelectionListener(e -> {
            int satir = kopyaTablosu.getSelectedRow();
            if (!e.getValueIsAdjusting() && satir >= 0) {
                txtKopyaNo.setText(String.valueOf(kopyaModeli.getValueAt(satir, 0)));
            }
        });

        yenile();
    }

    // Kitap tablosunu baştan doldurur; kutudaki kitabın kopyalarını da tazeler.
    // AnaPencere sekme değişince çağırır (ödünç verilince kopya durumu güncellensin).
    public void yenile() {
        kitapModeli.setRowCount(0);
        Kitap kitap = kutuphane.getKitaplar().getBas();
        while (kitap != null) {
            kitapModeli.addRow(new Object[]{kitap.getKitapNo(), kitap.getAd(), kitap.getYazar(),
                    kitap.getYayinYili(), kitap.getKopyaSayisi()});
            kitap = kitap.sonraki;
        }
        int kitapNo = sayiyaCevirVeyaSifir(txtKitapNo.getText());
        kopyalariGoster(kitapNo);
    }

    // Verilen kitabın kopyalarını alt tabloya yazar (kitap yoksa tablo boş kalır)
    private void kopyalariGoster(int kitapNo) {
        kopyaModeli.setRowCount(0);
        Kitap kitap = kutuphane.getKitaplar().kitapBul(kitapNo);
        if (kitap == null) {
            return;
        }
        KitapKopyasi kopya = kitap.getIlkKopya();
        while (kopya != null) {
            String ayrilan = kopya.ayrildiMi() ? String.valueOf(kopya.getAyrilanUyeNo()) : "-";
            kopyaModeli.addRow(new Object[]{kopya.getKopyaNo(), kopya.getKitapNo(), kopya.getDurum(), ayrilan});
            kopya = kopya.sonraki;
        }
    }

    private void kitapEkle() {
        try {
            int kitapNo = sayiOku(txtKitapNo, "Kitap numarası");
            int yil = sayiOku(txtYil, "Yayın yılı");
            if (yil <= 0 || yil > LocalDate.now().getYear()) {
                throw new IllegalArgumentException("Yayın yılı 1 ile " + LocalDate.now().getYear() + " arasında olmalı!");
            }
            kutuphane.getKitaplar().kitapEkle(kitapNo, txtAd.getText(), txtYazar.getText(), yil);
            kutuphane.getSorgu().indeksleriYenile();   // ad/yazar aramasında yeni kitap çıksın
            yenile();
            bilgi(kitapNo + " numaralı kitap eklendi. Şimdi kopya ekleyebilirsiniz.");
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void kitapSil() {
        try {
            int kitapNo = sayiOku(txtKitapNo, "Kitap numarası");
            int cevap = JOptionPane.showConfirmDialog(this,
                    kitapNo + " numaralı kitap bütün kopyalarıyla silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION);
            if (cevap != JOptionPane.YES_OPTION) {
                return;
            }
            kutuphane.getKitaplar().kitapSil(kitapNo);
            kutuphane.getSorgu().indeksleriYenile();
            kitapKutulariniTemizle();
            yenile();
            bilgi(kitapNo + " numaralı kitap silindi.");
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void kopyaEkle() {
        try {
            int kitapNo = sayiOku(txtKitapNo, "Kitap numarası");
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            kutuphane.getKitaplar().kopyaEkle(kitapNo, kopyaNo);
            txtKopyaNo.setText("");
            yenile();
            bilgi(kopyaNo + " numaralı kopya eklendi (RAFTA).");
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void kopyaSil() {
        try {
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            kutuphane.getKitaplar().kopyaSil(kopyaNo);
            txtKopyaNo.setText("");
            yenile();
            bilgi(kopyaNo + " numaralı kopya silindi.");
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void kitapKutulariniTemizle() {
        txtKitapNo.setText("");
        txtAd.setText("");
        txtYazar.setText("");
        txtYil.setText("");
        txtKopyaNo.setText("");
        kitapTablosu.clearSelection();
    }

    private DefaultTableModel duzenlenemezModel(String[] sutunlar) {
        return new DefaultTableModel(sutunlar, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
    }

    private int sayiOku(JTextField kutu, String alanAdi) {
        String metin = kutu.getText().trim();
        if (metin.isEmpty()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz!");
        }
        try {
            return Integer.parseInt(metin);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(alanAdi + " sayı olmalı!");
        }
    }

    // yenile() içinde kutu boş/yanlışsa hata göstermeden 0 döndürür
    private int sayiyaCevirVeyaSifir(String metin) {
        try {
            return Integer.parseInt(metin.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void hataGoster(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    private void bilgi(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }
}
