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
    private JLabel lblKopyaBaslik;        // alt tablonun ustundeki yazi
    private int gosterilenKitapNo = 0;    // alt tabloda hangi kitabin kopyalari var (0 = hepsi)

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
        kopyaFormu.setBorder(BorderFactory.createTitledBorder(
                "Kopya — Kitap No yukarıdaki kutudan alınır. Kopya numarası bütün kütüphanede tektir"));
        txtKopyaNo = new JTextField(6);
        txtKopyaNo.setToolTipText("Boş bırakırsanız sıradaki boş numara otomatik verilir");
        JButton btnKopyaEkle = new JButton("Kopya Ekle");
        JButton btnKopyaSil = new JButton("Kopya Sil");
        kopyaFormu.add(new JLabel("Kopya No:"));
        kopyaFormu.add(txtKopyaNo);
        kopyaFormu.add(btnKopyaEkle);
        kopyaFormu.add(btnKopyaSil);
        kopyaFormu.add(new JLabel("(Kopya No boş bırakılırsa otomatik verilir)"));

        formlar.add(kitapFormu);
        formlar.add(kopyaFormu);
        add(formlar, BorderLayout.NORTH);

        // ----- Orta kısım: kitaplar (üst) + seçili kitabın kopyaları (alt) -----
        kitapModeli = duzenlenemezModel(new String[]{"Kitap No", "Ad", "Yazar", "Yıl", "Toplam Kopya", "Rafta", "Kopya Numaraları"});
        kopyaModeli = duzenlenemezModel(new String[]{"Kopya No", "Kitap No", "Kitap Adı", "Durum", "Ayrılan Üye"});
        kitapTablosu = new JTable(kitapModeli);
        kitapTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTable kopyaTablosu = new JTable(kopyaModeli);
        kopyaTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Alt kisim: baslik yazisi + "Tum Kopyalari Goster" butonu + kopya tablosu
        JPanel kopyaKismi = new JPanel(new BorderLayout());
        JPanel kopyaUst = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblKopyaBaslik = new JLabel();
        JButton btnTumKopyalar = new JButton("Tüm Kopyaları Göster");
        kopyaUst.add(lblKopyaBaslik);
        kopyaUst.add(btnTumKopyalar);
        kopyaKismi.add(kopyaUst, BorderLayout.NORTH);
        kopyaKismi.add(new JScrollPane(kopyaTablosu), BorderLayout.CENTER);

        JSplitPane bolme = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(kitapTablosu), kopyaKismi);
        bolme.setResizeWeight(0.6);
        add(bolme, BorderLayout.CENTER);

        // ----- Olaylar -----
        btnKitapEkle.addActionListener(e -> kitapEkle());
        btnKitapSil.addActionListener(e -> kitapSil());
        btnKopyaEkle.addActionListener(e -> kopyaEkle());
        btnKopyaSil.addActionListener(e -> kopyaSil());
        btnTumKopyalar.addActionListener(e -> {
            kitapTablosu.clearSelection();
            gosterilenKitapNo = 0;           // 0 = butun kitaplarin kopyalari
            kopyalariGoster();
        });

        // Kitap seçilince kutular dolar ve alttaki tabloda o kitabın kopyaları görünür
        kitapTablosu.getSelectionModel().addListSelectionListener(e -> {
            int satir = kitapTablosu.getSelectedRow();
            if (!e.getValueIsAdjusting() && satir >= 0) {
                txtKitapNo.setText(String.valueOf(kitapModeli.getValueAt(satir, 0)));
                txtAd.setText(String.valueOf(kitapModeli.getValueAt(satir, 1)));
                txtYazar.setText(String.valueOf(kitapModeli.getValueAt(satir, 2)));
                txtYil.setText(String.valueOf(kitapModeli.getValueAt(satir, 3)));
                gosterilenKitapNo = (Integer) kitapModeli.getValueAt(satir, 0);
                kopyalariGoster();
            }
        });
        // Kopya seçilince kopya numarası VE o kopyanın kitabı kutulara yazılır
        // (yoksa Kitap No kutusunda eski kitap kalır, "Kopya Ekle" yanlış kitaba ekler)
        kopyaTablosu.getSelectionModel().addListSelectionListener(e -> {
            int satir = kopyaTablosu.getSelectedRow();
            if (!e.getValueIsAdjusting() && satir >= 0) {
                txtKopyaNo.setText(String.valueOf(kopyaModeli.getValueAt(satir, 0)));
                Kitap sahibi = kutuphane.getKitaplar().kitapBul((Integer) kopyaModeli.getValueAt(satir, 1));
                if (sahibi != null) {
                    txtKitapNo.setText(String.valueOf(sahibi.getKitapNo()));
                    txtAd.setText(sahibi.getAd());
                    txtYazar.setText(sahibi.getYazar());
                    txtYil.setText(String.valueOf(sahibi.getYayinYili()));
                }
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
                    kitap.getYayinYili(), kitap.getKopyaSayisi(), raftakiSayisi(kitap), kopyaNumaralari(kitap)});
            kitap = kitap.sonraki;
        }
        kopyalariGoster();
    }

    // Kitabin kac kopyasi su an rafta (odunc alinabilir). "Toplam Kopya" odunc verilince azalmaz,
    // bu sutun azalir; boylece kullanici kac kopyanin bos oldugunu gorur.
    private int raftakiSayisi(Kitap kitap) {
        int sayi = 0;
        KitapKopyasi kopya = kitap.getIlkKopya();
        while (kopya != null) {
            if (kopya.raftaMi()) {
                sayi++;
            }
            kopya = kopya.sonraki;
        }
        return sayi;
    }

    // Kitabin kopya numaralarini "500, 501" gibi tek yaziya cevirir (kitap tablosunda gorunur)
    private String kopyaNumaralari(Kitap kitap) {
        String yazi = "";
        KitapKopyasi kopya = kitap.getIlkKopya();
        while (kopya != null) {
            if (!yazi.isEmpty()) {
                yazi += ", ";
            }
            yazi += kopya.getKopyaNo();
            kopya = kopya.sonraki;
        }
        return yazi.isEmpty() ? "-" : yazi;
    }

    // Alt tabloyu doldurur: gosterilenKitapNo 0 ise BUTUN kopyalar, degilse sadece o kitabin kopyalari
    private void kopyalariGoster() {
        kopyaModeli.setRowCount(0);
        Kitap secili = kutuphane.getKitaplar().kitapBul(gosterilenKitapNo);
        if (secili == null) {
            gosterilenKitapNo = 0;    // kitap yoksa (silinmis olabilir) hepsini goster
        }
        Kitap kitap = kutuphane.getKitaplar().getBas();
        while (kitap != null) {
            if (gosterilenKitapNo == 0 || kitap.getKitapNo() == gosterilenKitapNo) {
                KitapKopyasi kopya = kitap.getIlkKopya();
                while (kopya != null) {
                    String ayrilan = kopya.ayrildiMi() ? String.valueOf(kopya.getAyrilanUyeNo()) : "-";
                    kopyaModeli.addRow(new Object[]{kopya.getKopyaNo(), kopya.getKitapNo(), kitap.getAd(),
                            kopya.getDurum(), ayrilan});
                    kopya = kopya.sonraki;
                }
            }
            kitap = kitap.sonraki;
        }
        if (gosterilenKitapNo == 0) {
            lblKopyaBaslik.setText("Bütün kopyalar (" + kopyaModeli.getRowCount() + ") — bir kitaba tıklayınca sadece onun kopyaları görünür");
        } else {
            lblKopyaBaslik.setText("Kitap " + gosterilenKitapNo + " (" + secili.getAd() + ") kopyaları: " + kopyaModeli.getRowCount());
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
            gosterilenKitapNo = 0;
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
            int kopyaNo;
            if (txtKopyaNo.getText().trim().isEmpty()) {
                kopyaNo = kutuphane.getKitaplar().siradakiKopyaNo();   // bos birakildi: otomatik numara
            } else {
                kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            }
            kutuphane.getKitaplar().kopyaEkle(kitapNo, kopyaNo);
            Kitap kitap = kutuphane.getKitaplar().kitapBul(kitapNo);
            txtKopyaNo.setText("");
            gosterilenKitapNo = kitapNo;     // alt tabloda bu kitabin kopyalari gorunsun
            yenile();
            bilgi("Kitap " + kitapNo + " (" + kitap.getAd() + ") için " + kopyaNo
                    + " numaralı kopya eklendi (RAFTA).\nBu kitabın kopya sayısı: " + kitap.getKopyaSayisi());
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void kopyaSil() {
        try {
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            KitapKopyasi kopya = kutuphane.getKitaplar().kopyaBul(kopyaNo);
            String kitapAdi = "";
            if (kopya != null) {
                kitapAdi = " (" + kutuphane.getKitaplar().kitapBul(kopya.getKitapNo()).getAd() + ")";
            }
            int cevap = JOptionPane.showConfirmDialog(this,
                    kopyaNo + " numaralı kopya" + kitapAdi + " silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION);
            if (cevap != JOptionPane.YES_OPTION) {
                return;
            }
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

    private void hataGoster(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Hata", JOptionPane.ERROR_MESSAGE);
    }

    private void bilgi(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }
}