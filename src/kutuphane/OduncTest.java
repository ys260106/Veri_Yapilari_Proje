package kutuphane;

import java.time.LocalDate;

// Ödünç, iade ve bekleme sırası testi
public class OduncTest {

    public static void main(String[] args) {
        UyeListesi uyeler = new UyeListesi();
        KitapListesi kitaplar = new KitapListesi();
        OduncListesi oduncler = new OduncListesi();
        OduncServisi servis = new OduncServisi(uyeler, kitaplar, oduncler);

        uyeler.uyeKaydet(101, "Ali Yilmaz");
        uyeler.uyeKaydet(102, "Ayse Kaya");
        uyeler.uyeKaydet(103, "Mehmet Demir");
        kitaplar.kitapEkle(1, "Kurk Mantolu Madonna", "Sabahattin Ali", 1943);
        kitaplar.kopyaEkle(1, 500);
        LocalDate sonTarih = LocalDate.now().plusDays(14);

        // 1. Ödünç verme
        System.out.println("\n===== 1. ODUNC VERME =====");
        System.out.println(servis.oduncVer(101, 500, sonTarih));
        try {
            servis.oduncVer(103, 500, sonTarih);           // Kopya 101'de, hata vermeli
        } catch (IllegalArgumentException e) {
            System.out.println("HATA: " + e.getMessage());
        }

        // 2. Sıraya girme
        System.out.println("\n===== 2. BEKLEME SIRASI =====");
        servis.beklemeTalebiOlustur(102, 500);
        BeklemeTalebi talep103 = servis.beklemeTalebiOlustur(103, 500);
        try {
            servis.beklemeTalebiOlustur(102, 500);        // Aynı üye ikinci kez, hata vermeli
        } catch (IllegalArgumentException e) {
            System.out.println("HATA: " + e.getMessage());
        }
        servis.kuyrukGetir(500).listele();

        // 3. İade, kopya ilk bekleyene ayrılır
        System.out.println("\n===== 3. IADE =====");
        servis.iadeAl(500);
        System.out.println(kitaplar.kopyaBul(500));       // 102'ye ayrılmalı
        try {
            servis.oduncVer(103, 500, sonTarih);           // 103 alamamalı
        } catch (IllegalArgumentException e) {
            System.out.println("HATA: " + e.getMessage());
        }
        System.out.println(servis.oduncVer(102, 500, sonTarih));

        // 4. Sıradan vazgeçme
        System.out.println("\n===== 4. SIRADAN VAZGECME =====");
        System.out.println("103 talebi silindi mi? " + servis.beklemeTalebiSil(500, talep103.getTalepId()));
        servis.iadeAl(500);
        System.out.println(kitaplar.kopyaBul(500));       // Sıra boş, rafta olmalı

        // 5. Ayırma iptali
        System.out.println("\n===== 5. AYIRMA IPTALI =====");
        servis.oduncVer(101, 500, sonTarih);
        servis.beklemeTalebiOlustur(102, 500);
        servis.beklemeTalebiOlustur(103, 500);
        servis.iadeAl(500);                               // 102'ye ayrıldı
        servis.ayirmaIptal(500);                          // 102 vazgeçti, 103'e geçer
        System.out.println(kitaplar.kopyaBul(500));

        // 6. Gecikme kontrolü
        System.out.println("\n===== 6. GECIKME =====");
        Odunc son = servis.oduncVer(103, 500, sonTarih);
        System.out.println("Bugun gecikmis mi? " + son.gecikmisMi(LocalDate.now()));
        System.out.println("20 gun sonra gecikmis mi? " + son.gecikmisMi(LocalDate.now().plusDays(20)));
        System.out.println("Toplam odunc kaydi: " + oduncler.getBoyut());

        // 7. Üye silme: kopya ayrılmış üye silinince kopya sıradakine geçmeli
        System.out.println("\n===== 7. UYE SILME =====");
        uyeler.uyeKaydet(104, "Zeynep Ak");
        kitaplar.kopyaEkle(1, 501);
        servis.oduncVer(101, 501, sonTarih);
        servis.beklemeTalebiOlustur(102, 501);
        servis.beklemeTalebiOlustur(104, 501);
        servis.iadeAl(501);                               // 102'ye ayrıldı
        try {
            servis.uyeSil(103);                           // 103'ün elinde kopya 500 var
        } catch (IllegalArgumentException e) {
            System.out.println("HATA: " + e.getMessage());
        }
        servis.uyeSil(102);                               // 102 silinir, kopya 104'e geçmeli
        System.out.println(kitaplar.kopyaBul(501));       // AYRILDI (Uye 104 icin)
        servis.uyeSil(104);                               // 104 de silinir, sıra boş
        System.out.println(kitaplar.kopyaBul(501));       // RAFTA
        System.out.println("501 kuyrugu bos mu? " + servis.kuyrukGetir(501).bosMu());
    }
}