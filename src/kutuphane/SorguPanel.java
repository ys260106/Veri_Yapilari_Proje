package kutuphane;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * "Sorgulama" sekmesi: SorguSistemi'nin 6 arama türünü kullanıcıya açar.
 * Ortak plan: XPanel extends JPanel, kurucu XPanel(Kutuphane k).
 * Panel listeleri DEĞİŞTİRMEZ, sadece k.getSorgu() üzerinden okur.
 * Kitap adı / yazar / üye no aramaları hash tablosundan O(1),
 * ödünç aramaları ödünç listesini gezerek O(n) yapılır.
 */
public class SorguPanel extends JPanel {

    // Açılır listedeki arama türleri (sıra önemli: indeksleri aşağıda kullanılıyor)
    private static final String[] ARAMA_TURLERI = {
        "Kitap adına göre",            // 0 -> kitapAdiylaAra
        "Yazara göre",                 // 1 -> yazaraGoreAra
        "Üye numarasına göre",         // 2 -> uyeNoIleAra
        "Üyenin ödünçleri",            // 3 -> uyeninOduncleri
        "Şu an üyede olan ödünçler",   // 4 -> durumaGoreAra(false)
        "İade edilmiş ödünçler",       // 5 -> durumaGoreAra(true)
        "Geciken ödünçler (bugün)"     // 6 -> gecikenler(bugün)
    };

    private Kutuphane kutuphane;
    private JComboBox<String> cmbTur;
    private JTextField txtAranan;
    private JLabel lblIpucu;
    private JLabel lblSonuc;
    private DefaultTableModel tabloModeli;
    private boolean aramaYapildi = false;   // sekme değişince son aramayı tazelemek için

    public SorguPanel(Kutuphane k) {
        this.kutuphane = k;
        setLayout(new BorderLayout(10, 10));

        // ----- Üst kısım: arama türü + kutu + buton -----
        JPanel ust = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ust.setBorder(BorderFactory.createTitledBorder("Sorgulama"));
        cmbTur = new JComboBox<>(ARAMA_TURLERI);
        txtAranan = new JTextField(20);
        JButton btnAra = new JButton("Ara");
        lblIpucu = new JLabel();
        ust.add(new JLabel("Arama türü:"));
        ust.add(cmbTur);
        ust.add(new JLabel("Aranan:"));
        ust.add(txtAranan);
        ust.add(btnAra);
        ust.add(lblIpucu);
        add(ust, BorderLayout.NORTH);

        // ----- Orta kısım: sonuç tablosu (hücreler düzenlenemez) -----
        tabloModeli = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        add(new JScrollPane(new JTable(tabloModeli)), BorderLayout.CENTER);

        // ----- Alt kısım: kaç sonuç bulundu -----
        lblSonuc = new JLabel(" Arama türünü seçip Ara'ya basın.");
        add(lblSonuc, BorderLayout.SOUTH);

        // ----- Olaylar -----
        btnAra.addActionListener(e -> ara(true));
        txtAranan.addActionListener(e -> ara(true));        // kutuda Enter'a basınca da arar
        cmbTur.addActionListener(e -> turDegisti());

        turDegisti();
    }

    // AnaPencere sekme değişince çağırır: başka sekmede kitap/üye eklenmiş olabilir,
    // arama tablolarını yeniden kurar ve son aramayı güncel veriyle tekrarlar.
    public void yenile() {
        kutuphane.getSorgu().indeksleriYenile();
        if (aramaYapildi) {
            ara(false);
        }
    }

    // Seçilen arama türüne göre kutuyu açıp kapatır ve ipucunu değiştirir
    private void turDegisti() {
        int tur = cmbTur.getSelectedIndex();
        boolean kutuGerekli = tur <= 3;      // 4, 5, 6 numaralı aramalar giriş istemez
        txtAranan.setEnabled(kutuGerekli);
        if (tur == 0) {
            lblIpucu.setText("Kitabın tam adı (büyük/küçük harf fark etmez)");
        } else if (tur == 1) {
            lblIpucu.setText("Yazarın tam adı (büyük/küçük harf fark etmez)");
        } else if (tur == 2 || tur == 3) {
            lblIpucu.setText("Üye numarası (sayı)");
        } else {
            lblIpucu.setText("Kutuya bir şey yazmanıza gerek yok");
        }
    }

    // Seçilen türe göre SorguSistemi'ni çağırır ve sonucu tabloya yazar.
    // hataGoster false ise (sekme yenilenirken) hata penceresi açılmaz.
    private void ara(boolean hataGoster) {
        SorguSistemi sorgu = kutuphane.getSorgu();
        int tur = cmbTur.getSelectedIndex();
        try {
            if (tur == 0) {
                kitaplariGoster(sorgu.kitapAdiylaAra(txtAranan.getText()));
            } else if (tur == 1) {
                kitaplariGoster(sorgu.yazaraGoreAra(txtAranan.getText()));
            } else if (tur == 2) {
                uyeyiGoster(sorgu.uyeNoIleAra(sayiOku()));
            } else if (tur == 3) {
                int uyeNo = sayiOku();
                if (sorgu.uyeNoIleAra(uyeNo) == null) {
                    throw new IllegalArgumentException(uyeNo + " numaralı üye bulunamadı!");
                }
                oduncleriGoster(sorgu.uyeninOduncleri(uyeNo));
            } else if (tur == 4) {
                oduncleriGoster(sorgu.durumaGoreAra(false));
            } else if (tur == 5) {
                oduncleriGoster(sorgu.durumaGoreAra(true));
            } else {
                oduncleriGoster(sorgu.gecikenler(LocalDate.now()));
            }
            aramaYapildi = true;
        } catch (IllegalArgumentException hata) {
            if (hataGoster) {
                JOptionPane.showMessageDialog(this, hata.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Kitap sonuçlarını tabloya yazar
    private void kitaplariGoster(DinamikDizi<Kitap> sonuc) {
        tabloModeli.setColumnIdentifiers(new String[]{"Kitap No", "Ad", "Yazar", "Yıl", "Toplam Kopya", "Rafta"});
        tabloModeli.setRowCount(0);
        for (int i = 0; i < sonuc.getBoyut(); i++) {
            Kitap kitap = sonuc.get(i);
            tabloModeli.addRow(new Object[]{kitap.getKitapNo(), kitap.getAd(), kitap.getYazar(),
                    kitap.getYayinYili(), kitap.getKopyaSayisi(), raftakiSayisi(kitap)});
        }
        sonucYaz(sonuc.getBoyut(), "kitap");
    }

    // Tek üyeyi tabloya yazar (bulunamazsa tablo boş kalır)
    private void uyeyiGoster(Uye uye) {
        tabloModeli.setColumnIdentifiers(new String[]{"Üye No", "Ad Soyad", "Elindeki Kitap"});
        tabloModeli.setRowCount(0);
        if (uye != null) {
            tabloModeli.addRow(new Object[]{uye.getUyeNo(), uye.getAdSoyad(), uye.getAcikOduncSayisi()});
        }
        sonucYaz(uye == null ? 0 : 1, "üye");
    }

    // Ödünç sonuçlarını tabloya yazar
    private void oduncleriGoster(DinamikDizi<Odunc> sonuc) {
        tabloModeli.setColumnIdentifiers(new String[]{"Ödünç No", "Üye No", "Üye Adı", "Kitap Adı",
            "Kopya No", "Son Tarih", "Durum"});
        tabloModeli.setRowCount(0);
        LocalDate bugun = LocalDate.now();
        for (int i = 0; i < sonuc.getBoyut(); i++) {
            Odunc o = sonuc.get(i);
            String durum;
            if (o.isIadeEdildi()) {
                durum = "İade edildi";
            } else if (o.gecikmisMi(bugun)) {
                durum = "GECİKMİŞ";
            } else {
                durum = "Üyede";
            }
            tabloModeli.addRow(new Object[]{o.getOduncId(), o.getUyeNo(), uyeAdi(o.getUyeNo()),
                    kitapAdi(o.getKitapNo()), o.getKopyaNo(), o.getBeklenenIade(), durum});
        }
        sonucYaz(sonuc.getBoyut(), "ödünç kaydı");
    }

    private void sonucYaz(int adet, String ne) {
        if (adet == 0) {
            lblSonuc.setText(" Sonuç bulunamadı.");
        } else {
            lblSonuc.setText(" " + adet + " " + ne + " bulundu.");
        }
    }

    // Kitabın raftaki (ödünç alınabilir) kopya sayısı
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

    // Üye numarasından ad (üye silinmişse bunu yazar) — hash tablosundan O(1)
    private String uyeAdi(int uyeNo) {
        Uye uye = kutuphane.getSorgu().uyeNoIleAra(uyeNo);
        return (uye == null) ? "(silinmiş üye)" : uye.getAdSoyad();
    }

    private String kitapAdi(int kitapNo) {
        Kitap kitap = kutuphane.getKitaplar().kitapBul(kitapNo);
        return (kitap == null) ? "(silinmiş kitap)" : kitap.getAd();
    }

    // Kutudaki yazıyı üye numarasına çevirir; sayı değilse Türkçe mesajla hata fırlatır
    private int sayiOku() {
        String metin = txtAranan.getText().trim();
        if (metin.isEmpty()) {
            throw new IllegalArgumentException("Üye numarası boş olamaz!");
        }
        try {
            return Integer.parseInt(metin);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Üye numarası sayı olmalı!");
        }
    }
}
