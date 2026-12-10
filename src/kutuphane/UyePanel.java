package kutuphane;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * "Üyeler" sekmesi: üye ekleme, silme ve listeleme.
 * Ortak plan: XPanel extends JPanel, kurucu XPanel(Kutuphane k).
 * Kurala aykırı işlemlerde listeler IllegalArgumentException fırlatır,
 * bu panel mesajı JOptionPane ile kullanıcıya gösterir.
 */
public class UyePanel extends JPanel {

    private Kutuphane kutuphane;            // bütün sistem (listeler + servisler)
    private JTextField txtUyeNo;            // üye numarası kutusu
    private JTextField txtAdSoyad;          // ad soyad kutusu
    private DefaultTableModel tabloModeli;  // tablonun verisi
    private JTable tablo;                   // üyelerin listelendiği tablo

    public UyePanel(Kutuphane k) {
        this.kutuphane = k;
        setLayout(new BorderLayout(10, 10));

        // ----- Üst kısım: giriş kutuları ve butonlar -----
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Üye İşlemleri"));
        txtUyeNo = new JTextField(6);
        txtAdSoyad = new JTextField(18);
        JButton btnEkle = new JButton("Üye Ekle");
        JButton btnSil = new JButton("Üye Sil");
        JButton btnTemizle = new JButton("Temizle");
        form.add(new JLabel("Üye No:"));
        form.add(txtUyeNo);
        form.add(new JLabel("Ad Soyad:"));
        form.add(txtAdSoyad);
        form.add(btnEkle);
        form.add(btnSil);
        form.add(btnTemizle);
        add(form, BorderLayout.NORTH);

        // ----- Orta kısım: üye tablosu (hücreler düzenlenemez) -----
        tabloModeli = new DefaultTableModel(new String[]{"Üye No", "Ad Soyad", "Elindeki Kitap"}, 0) {
            @Override
            public boolean isCellEditable(int satir, int sutun) {
                return false;
            }
        };
        tablo = new JTable(tabloModeli);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        // ----- Olaylar -----
        btnEkle.addActionListener(e -> uyeEkle());
        btnSil.addActionListener(e -> uyeSil());
        btnTemizle.addActionListener(e -> kutulariTemizle());
        // Tabloda bir satıra tıklanınca bilgileri kutulara yaz (silmek kolaylaşsın)
        tablo.getSelectionModel().addListSelectionListener(e -> {
            int satir = tablo.getSelectedRow();
            if (!e.getValueIsAdjusting() && satir >= 0) {
                txtUyeNo.setText(String.valueOf(tabloModeli.getValueAt(satir, 0)));
                txtAdSoyad.setText(String.valueOf(tabloModeli.getValueAt(satir, 1)));
            }
        });

        yenile();
    }

    // Tabloyu listedeki güncel verilerle baştan doldurur.
    // AnaPencere sekme değişince bunu çağırır (ödünç verilince "Elindeki Kitap" güncellensin).
    public void yenile() {
        tabloModeli.setRowCount(0);
        Uye u = kutuphane.getUyeler().getBas();
        while (u != null) {
            tabloModeli.addRow(new Object[]{u.getUyeNo(), u.getAdSoyad(), u.getAcikOduncSayisi()});
            u = u.sonraki;
        }
    }

    private void uyeEkle() {
        try {
            int uyeNo = sayiOku(txtUyeNo, "Üye numarası");
            kutuphane.getUyeler().uyeKaydet(uyeNo, txtAdSoyad.getText());
            kutuphane.getSorgu().indeksleriYenile();   // arama tablosu yeni üyeyi bilsin
            yenile();
            kutulariTemizle();
            bilgi(uyeNo + " numaralı üye eklendi.");
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void uyeSil() {
        try {
            int uyeNo = sayiOku(txtUyeNo, "Üye numarası");
            int cevap = JOptionPane.showConfirmDialog(this,
                    uyeNo + " numaralı üye silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION);
            if (cevap != JOptionPane.YES_OPTION) {
                return;
            }
            // UyeListesi.uyeSil DEĞİL: OduncServisi.uyeSil üyenin bekleme taleplerini
            // ve ona ayrılmış kopyaları da temizler (README ve OduncServisi notu)
            kutuphane.getOduncServisi().uyeSil(uyeNo);
            kutuphane.getSorgu().indeksleriYenile();
            yenile();
            kutulariTemizle();
            bilgi(uyeNo + " numaralı üye silindi.");
        } catch (IllegalArgumentException hata) {
            hataGoster(hata.getMessage());
        }
    }

    private void kutulariTemizle() {
        txtUyeNo.setText("");
        txtAdSoyad.setText("");
        tablo.clearSelection();
    }

    // Kutudaki yazıyı tam sayıya çevirir; sayı değilse Türkçe mesajla hata fırlatır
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