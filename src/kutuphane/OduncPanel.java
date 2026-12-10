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
 * "Ödünç / İade" sekmesi: ödünç ver, iade al, sıraya gir, sıradan çık, ayırmayı iptal et.
 * Bütün kurallar OduncServisi'nde; panel sadece kutulardan okuyup servisi çağırır,
 * servis IllegalArgumentException fırlatırsa mesajı JOptionPane ile gösterir.
 * Üstte bütün ödünç kayıtları, altta kutudaki kopyanın bekleme kuyruğu görünür.
 */
public class OduncPanel extends JPanel {

    private static final int VARSAYILAN_GUN = 14;   // ödünç süresi (gün)

    private Kutuphane kutuphane;

    private JTextField txtUyeNo;
    private JTextField txtKopyaNo;
    private JTextField txtGun;
    private JLabel lblKopyaDurumu;                 // kuyruk tablosunun üstündeki bilgi yazısı

    private DefaultTableModel oduncModeli;
    private DefaultTableModel kuyrukModeli;
    private JTable kuyrukTablosu;
    private DefaultTableModel kopyaModeli;     // sagdaki "Kopyalar" tablosu

    public OduncPanel(Kutuphane k) {
        this.kutuphane = k;
        setLayout(new BorderLayout(10, 10));

        // ----- Üst kısım: kutular + iki sıra buton -----
        JPanel ust = new JPanel(new GridLayout(2, 1));

        JPanel kutular = new JPanel(new FlowLayout(FlowLayout.LEFT));
        kutular.setBorder(BorderFactory.createTitledBorder("Ödünç / İade / Bekleme"));
        txtUyeNo = new JTextField(6);
        txtKopyaNo = new JTextField(6);
        txtGun = new JTextField(String.valueOf(VARSAYILAN_GUN), 4);
        kutular.add(new JLabel("Üye No:"));
        kutular.add(txtUyeNo);
        kutular.add(new JLabel("Kopya No (sağdaki listeden seçin):"));
        kutular.add(txtKopyaNo);
        kutular.add(new JLabel("Süre (gün):"));
        kutular.add(txtGun);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnOduncVer = new JButton("Ödünç Ver");
        JButton btnIadeAl = new JButton("İade Al");
        JButton btnSirayaGir = new JButton("Sıraya Gir");
        JButton btnTalepSil = new JButton("Seçili Talebi Sil");
        JButton btnAyirmaIptal = new JButton("Ayırmayı İptal Et");
        JButton btnKuyrukGoster = new JButton("Kuyruğu Göster");
        butonlar.add(btnOduncVer);
        butonlar.add(btnIadeAl);
        butonlar.add(btnSirayaGir);
        butonlar.add(btnTalepSil);
        butonlar.add(btnAyirmaIptal);
        butonlar.add(btnKuyrukGoster);

        ust.add(kutular);
        ust.add(butonlar);
        add(ust, BorderLayout.NORTH);

        // ----- Orta kısım: ödünç kayıtları (üst) + kopyanın kuyruğu (alt) -----
        oduncModeli = duzenlenemezModel(new String[]{"Ödünç No", "Üye No", "Kitap No", "Kitap Adı", "Kopya No", "Son Tarih", "Durum"});
        kuyrukModeli = duzenlenemezModel(new String[]{"Sıra", "Talep No", "Üye No"});
        JTable oduncTablosu = new JTable(oduncModeli);
        oduncTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        kuyrukTablosu = new JTable(kuyrukModeli);
        kuyrukTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel kuyrukKismi = new JPanel(new BorderLayout());
        lblKopyaDurumu = new JLabel(" Kuyruğu görmek için Kopya No yazıp 'Kuyruğu Göster'e basın.");
        kuyrukKismi.add(lblKopyaDurumu, BorderLayout.NORTH);
        kuyrukKismi.add(new JScrollPane(kuyrukTablosu), BorderLayout.CENTER);

        JSplitPane solBolme = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(oduncTablosu), kuyrukKismi);
        solBolme.setResizeWeight(0.6);

        // Sag taraf: butun kopyalar ve durumlari. Tiklaninca Kopya No kutusu dolar,
        // boylece kullanici kopya numarasini ezberlemek zorunda kalmaz.
        kopyaModeli = duzenlenemezModel(new String[]{"Kopya No", "Kitap Adı", "Durum"});
        JTable kopyaTablosu = new JTable(kopyaModeli);
        kopyaTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel kopyaKismi = new JPanel(new BorderLayout());
        kopyaKismi.add(new JLabel(" Kopyalar (tıklayınca Kopya No'ya yazılır)"), BorderLayout.NORTH);
        kopyaKismi.add(new JScrollPane(kopyaTablosu), BorderLayout.CENTER);
        kopyaTablosu.getSelectionModel().addListSelectionListener(e -> {
            int satir = kopyaTablosu.getSelectedRow();
            if (!e.getValueIsAdjusting() && satir >= 0) {
                txtKopyaNo.setText(String.valueOf(kopyaModeli.getValueAt(satir, 0)));
                kuyruguGoster((Integer) kopyaModeli.getValueAt(satir, 0));
            }
        });

        JSplitPane bolme = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, solBolme, kopyaKismi);
        bolme.setResizeWeight(0.68);
        add(bolme, BorderLayout.CENTER);

        // ----- Olaylar -----
        btnOduncVer.addActionListener(e -> oduncVer());
        btnIadeAl.addActionListener(e -> iadeAl());
        btnSirayaGir.addActionListener(e -> sirayaGir());
        btnTalepSil.addActionListener(e -> talepSil());
        btnAyirmaIptal.addActionListener(e -> ayirmaIptal());
        btnKuyrukGoster.addActionListener(e -> {
            try {
                sayiOku(txtKopyaNo, "Kopya numarası");   // boş/yanlışsa uyarır
                yenile();
            } catch (IllegalArgumentException hata) {
                hataGoster(hata.getMessage());
            }
        });
        // Ödünç tablosunda satır seçilince üye ve kopya numarası kutulara yazılır
        oduncTablosu.getSelectionModel().addListSelectionListener(e -> {
            int satir = oduncTablosu.getSelectedRow();
            if (!e.getValueIsAdjusting() && satir >= 0) {
                txtUyeNo.setText(String.valueOf(oduncModeli.getValueAt(satir, 1)));
                txtKopyaNo.setText(String.valueOf(oduncModeli.getValueAt(satir, 4)));
                kuyruguGoster(sayiyaCevirVeyaSifir(txtKopyaNo.getText()));
            }
        });

        yenile();
    }

    // İki tabloyu da güncel veriyle doldurur. AnaPencere sekme değişince çağırır.
    public void yenile() {
        oduncModeli.setRowCount(0);
        LocalDate bugun = LocalDate.now();
        Odunc o = kutuphane.getOduncler().getBas();
        while (o != null) {
            String durum;
            if (o.isIadeEdildi()) {
                durum = "İade edildi";
            } else if (o.gecikmisMi(bugun)) {
                durum = "GECİKMİŞ";
            } else {
                durum = "Üyede";
            }
            oduncModeli.addRow(new Object[]{o.getOduncId(), o.getUyeNo(), o.getKitapNo(),
                    kitapAdi(o.getKitapNo()), o.getKopyaNo(), o.getBeklenenIade(), durum});
            o = o.sonraki;
        }
        kopyalariDoldur();
        kuyruguGoster(sayiyaCevirVeyaSifir(txtKopyaNo.getText()));
    }

    // Sagdaki tabloya butun kitaplarin butun kopyalarini durumlariyla yazar
    private void kopyalariDoldur() {
        kopyaModeli.setRowCount(0);
        Kitap kitap = kutuphane.getKitaplar().getBas();
        while (kitap != null) {
            KitapKopyasi kopya = kitap.getIlkKopya();
            while (kopya != null) {
                String durum = kopya.getDurum();
                if (kopya.ayrildiMi()) {
                    durum += " (Üye " + kopya.getAyrilanUyeNo() + ")";
                }
                kopyaModeli.addRow(new Object[]{kopya.getKopyaNo(), kitap.getAd(), durum});
                kopya = kopya.sonraki;
            }
            kitap = kitap.sonraki;
        }
    }

    // Kopyanın durumunu yazıya, bekleme kuyruğunu alt tabloya yazar
    private void kuyruguGoster(int kopyaNo) {
        kuyrukModeli.setRowCount(0);
        KitapKopyasi kopya = kutuphane.getKitaplar().kopyaBul(kopyaNo);
        if (kopya == null) {
            lblKopyaDurumu.setText(" Kuyruğu görmek için Kopya No yazıp 'Kuyruğu Göster'e basın.");
            return;
        }
        String yazi = " Kopya " + kopyaNo + " (" + kitapAdi(kopya.getKitapNo()) + ") — Durum: " + kopya.getDurum();
        if (kopya.ayrildiMi()) {
            yazi += " (Üye " + kopya.getAyrilanUyeNo() + " için ayrıldı)";
        }
        Kuyruk kuyruk = kutuphane.getOduncServisi().kuyrukGetir(kopyaNo);
        BeklemeTalebi[] talepler = kuyruk.diziyeCevir();
        yazi += " — Sırada bekleyen: " + talepler.length;
        lblKopyaDurumu.setText(yazi);
        for (int i = 0; i < talepler.length; i++) {
            kuyrukModeli.addRow(new Object[]{i + 1, talepler[i].getTalepId(), talepler[i].getUyeNo()});
        }
    }

    private void oduncVer() {
        try {
            int uyeNo = sayiOku(txtUyeNo, "Üye numarası");
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            int gun = sayiOku(txtGun, "Süre");
            if (gun <= 0) {
                throw new IllegalArgumentException("Süre en az 1 gün olmalı!");
            }
            Odunc yeni = kutuphane.getOduncServisi().oduncVer(uyeNo, kopyaNo, LocalDate.now().plusDays(gun));
            yenile();
            // Kitap adini da yaziyoruz: kopya no yerine yanlislikla kitap no yazildiysa kullanici hemen fark etsin
            bilgi("Ödünç verildi: \"" + kitapAdi(yeni.getKitapNo()) + "\" (kopya " + kopyaNo + ") → Üye " + uyeNo
                    + "\nÖdünç No: " + yeni.getOduncId() + ", son iade tarihi: " + yeni.getBeklenenIade());
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void iadeAl() {
        try {
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            Odunc odunc = kutuphane.getOduncServisi().iadeAl(kopyaNo);
            yenile();
            KitapKopyasi kopya = kutuphane.getKitaplar().kopyaBul(kopyaNo);
            String mesaj = "Üye " + odunc.getUyeNo() + ", \"" + kitapAdi(odunc.getKitapNo()) + "\" (kopya " + kopyaNo + ") iade etti.";
            if (kopya != null && kopya.ayrildiMi()) {
                mesaj += "\nKopya sıradaki üyeye ayrıldı: Üye " + kopya.getAyrilanUyeNo()
                        + "\n(Başka üye bu kopyayı alamaz.)";
            } else {
                mesaj += "\nSırada bekleyen yok, kopya rafa döndü.";
            }
            bilgi(mesaj);
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void sirayaGir() {
        try {
            int uyeNo = sayiOku(txtUyeNo, "Üye numarası");
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            BeklemeTalebi talep = kutuphane.getOduncServisi().beklemeTalebiOlustur(uyeNo, kopyaNo);
            yenile();
            bilgi("Üye " + uyeNo + " sıraya girdi. Talep No: " + talep.getTalepId()
                    + ", sıradaki yeri: " + kutuphane.getOduncServisi().kuyrukGetir(kopyaNo).getBoyut());
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    // Alttaki kuyruk tablosunda seçilen talebi siler (üye sıradan vazgeçti)
    private void talepSil() {
        try {
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            int satir = kuyrukTablosu.getSelectedRow();
            if (satir < 0) {
                throw new IllegalArgumentException("Önce alttaki kuyruk tablosundan bir talep seçin!");
            }
            int talepId = (Integer) kuyrukModeli.getValueAt(satir, 1);
            boolean silindi = kutuphane.getOduncServisi().beklemeTalebiSil(kopyaNo, talepId);
            if (!silindi) {
                throw new IllegalArgumentException("Talep bulunamadı!");
            }
            yenile();
            bilgi(talepId + " numaralı talep silindi.");
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    // Kopyanın ayrıldığı üye almaktan vazgeçti: kopya sıradakine geçer, kimse yoksa rafa döner
    private void ayirmaIptal() {
        try {
            int kopyaNo = sayiOku(txtKopyaNo, "Kopya numarası");
            kutuphane.getOduncServisi().ayirmaIptal(kopyaNo);
            yenile();
            KitapKopyasi kopya = kutuphane.getKitaplar().kopyaBul(kopyaNo);
            if (kopya.ayrildiMi()) {
                bilgi("Ayırma iptal edildi. Kopya şimdi Üye " + kopya.getAyrilanUyeNo() + " için ayrıldı.");
            } else {
                bilgi("Ayırma iptal edildi. Sırada kimse yok, kopya rafa döndü.");
            }
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    // Kitap numarasindan kitap adini bulur (kitap silinmisse bunu yazar)
    private String kitapAdi(int kitapNo) {
        Kitap kitap = kutuphane.getKitaplar().kitapBul(kitapNo);
        return (kitap == null) ? "(silinmiş kitap)" : kitap.getAd();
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