package kutuphane;

import java.io.File;
import java.time.LocalDate;

// Ömer'in modülünün konsol testi: 3 sıralama algoritması + dosyaya kaydet/yükle.
// Kendi main metodu var, programın ana Main sınıfından bağımsız çalıştırılır.
// Her kontrol "OK" ya da "HATA" yazar; en sonda toplam sonuç çıkar.
public class SiralamaTest {

    private static int hataSayisi = 0;

    // Koşul doğruysa OK, yanlışsa HATA yazar ve hata sayısını artırır
    private static void kontrol(boolean kosul, String mesaj) {
        if (kosul) {
            System.out.println("OK   " + mesaj);
        } else {
            System.out.println("HATA " + mesaj);
            hataSayisi++;
        }
    }

    public static void main(String[] args) {
        siralamaTestleri();
        dosyaTestleri();
        System.out.println();
        if (hataSayisi == 0) {
            System.out.println("TUM TESTLER GECTI");
        } else {
            System.out.println(hataSayisi + " TEST BASARISIZ");
        }
    }

    // ---------------- 1) SIRALAMA ----------------
    private static void siralamaTestleri() {
        KutuphaneSiralama siralama = new KutuphaneSiralama();

        // 5 kitaplık sırasız dizi (Türkçe harfler ve küçük harfle başlayan ad bilerek var)
        Kitap[] kitaplar = new Kitap[]{
            new Kitap(1, "Suç ve Ceza", "Dostoyevski", 1866),
            new Kitap(2, "Beyaz Zambaklar Ülkesinde", "Grigory Petrov", 1923),
            new Kitap(3, "Kürk Mantolu Madonna", "Sabahattin Ali", 1943),
            new Kitap(4, "Çalıkuşu", "Reşat Nuri Güntekin", 1922),
            new Kitap(5, "ask", "Deneme Yazar", 2001)
        };

        System.out.println("--- Ada Göre (Bubble Sort) ---");
        siralama.kitaplariAdaGoreSirala(kitaplar);
        yazdir(kitaplar);
        kontrol(kitaplar[0].getAd().equals("ask"), "ilk kitap 'ask'");
        kontrol(kitaplar[2].getAd().equals("Çalıkuşu"), "Ç harfi C'den sonra, D'den önce");
        kontrol(kitaplar[4].getAd().equals("Suç ve Ceza"), "son kitap 'Suç ve Ceza'");

        System.out.println("--- Yayın Yılına Göre (Selection Sort) ---");
        siralama.kitaplariYilaGoreSirala(kitaplar);
        yazdir(kitaplar);
        boolean yilSirali = true;
        for (int i = 1; i < kitaplar.length; i++) {
            if (kitaplar[i - 1].getYayinYili() > kitaplar[i].getYayinYili()) {
                yilSirali = false;
            }
        }
        kontrol(yilSirali, "yıllar küçükten büyüğe");

        System.out.println("--- İade Tarihine Göre (Insertion Sort) ---");
        Odunc[] oduncler = new Odunc[]{
            new Odunc(1, 501, 101, 1, LocalDate.of(2026, 12, 20)),
            new Odunc(2, 502, 102, 2, LocalDate.of(2026, 12, 5)),
            new Odunc(3, 503, 103, 3, LocalDate.of(2026, 12, 12))
        };
        siralama.odunclariIadeTarihineGoreSirala(oduncler);
        for (int i = 0; i < oduncler.length; i++) {
            System.out.println("Ödünç ID: " + oduncler[i].getOduncId() + " -> Son Tarih: " + oduncler[i].getBeklenenIade());
        }
        kontrol(oduncler[0].getOduncId() == 2 && oduncler[1].getOduncId() == 3 && oduncler[2].getOduncId() == 1,
                "iade sırası 2, 3, 1");

        // Kenar durumlar: boş dizi ve null hata vermemeli
        siralama.kitaplariAdaGoreSirala(new Kitap[0]);
        siralama.kitaplariYilaGoreSirala(null);
        siralama.odunclariIadeTarihineGoreSirala(null);
        kontrol(true, "boş dizi / null çökmeden geçti");

        // diziyeCevir ile alınan dizi sıralanınca asıl bağlı liste bozulmamalı
        KitapListesi liste = new KitapListesi();
        liste.kitapEkle(10, "Zeytin", "A", 2000);
        liste.kitapEkle(11, "Armut", "B", 1990);
        Kitap[] dizi = liste.diziyeCevir();
        siralama.kitaplariAdaGoreSirala(dizi);
        kontrol(dizi[0].getKitapNo() == 11, "dizi sıralandı (Armut önce)");
        kontrol(liste.getBas().getKitapNo() == 10, "asıl liste bozulmadı (Zeytin hâlâ başta)");
    }

    // ---------------- 2) DOSYA KAYDET / YÜKLE ----------------
    private static void dosyaTestleri() {
        System.out.println("--- Dosya Kaydet / Yükle ---");
        // Gerçek veri dosyalarının üstüne yazmamak için geçici klasör kullanılır
        File klasor = new File(System.getProperty("java.io.tmpdir"), "kutuphane_test");
        klasor.mkdirs();
        String[] adlar = {"uyeler.txt", "kitaplar.txt", "kopyalar.txt", "oduncler.txt", "talepler.txt"};
        for (String ad : adlar) {
            new File(klasor, ad).delete(); // önceki testten kalan dosyaları temizle
        }
        DosyaIslemleri dosya = new DosyaIslemleri(klasor.getPath());

        // Planın son test senaryosu (ORTAK_PLAN 9.5)
        Kutuphane k = new Kutuphane();
        OduncServisi s = k.getOduncServisi();
        LocalDate sonTarih = LocalDate.now().plusDays(14);
        k.getUyeler().uyeKaydet(101, "Ali Yılmaz");
        k.getUyeler().uyeKaydet(102, "Ayşe Kaya");
        k.getUyeler().uyeKaydet(103, "Çağrı Öztürk");
        k.getKitaplar().kitapEkle(1, "Kürk Mantolu Madonna", "Sabahattin Ali", 1943);
        k.getKitaplar().kopyaEkle(1, 500);
        s.oduncVer(101, 500, sonTarih);
        s.beklemeTalebiOlustur(102, 500);
        s.beklemeTalebiOlustur(103, 500);
        s.iadeAl(500);
        kontrol(k.getKitaplar().kopyaBul(500).ayrildiMi(), "iade sonrası kopya 500 AYRILDI (102'ye)");
        try {
            s.oduncVer(103, 500, sonTarih);
            kontrol(false, "103 ayrılmış kopyayı alamamalıydı");
        } catch (IllegalArgumentException e) {
            kontrol(true, "103 alamaz: " + e.getMessage());
        }
        s.oduncVer(102, 500, sonTarih);
        kontrol(k.getKitaplar().kopyaBul(500).oduncteMi(), "102 aldı, kopya ODUNCTE");

        dosya.kaydet(k);

        // Program kapandı ve yeniden açıldı gibi: yeni Kutuphane + yukle
        Kutuphane k2 = new Kutuphane();
        dosya.yukle(k2);
        kontrol(k2.getUyeler().getBoyut() == 3, "3 üye geri geldi");
        kontrol(k2.getKitaplar().getBoyut() == 1, "1 kitap geri geldi");
        kontrol(k2.getOduncler().getBoyut() == 2, "2 ödünç kaydı geri geldi");
        kontrol(k2.getKitaplar().kopyaBul(500).oduncteMi(), "kopya 500 hâlâ ODUNCTE");
        kontrol(k2.getUyeler().uyeBul(102).getAcikOduncSayisi() == 1, "102'nin açık ödünç sayısı 1");
        kontrol(k2.getUyeler().uyeBul(102).getAdSoyad().equals("Ayşe Kaya"), "Türkçe karakterler bozulmadı");
        BeklemeTalebi ilk = k2.getOduncServisi().kuyrukGetir(500).ilkiGoster();
        kontrol(ilk != null && ilk.getUyeNo() == 103, "kuyrukta 103 bekliyor (sıra korundu)");
        kontrol(k2.getSorgu().yazaraGoreAra("sabahattin ali").getBoyut() == 1, "sorgu indeksi yüklemeden sonra kuruldu");

        // Yüklemeden sonra yeni ödünç numarası kaldığı yerden devam etmeli (1 ve 2 vardı -> 3)
        k2.getKitaplar().kopyaEkle(1, 501);
        Odunc yeni = k2.getOduncServisi().oduncVer(101, 501, sonTarih);
        kontrol(yeni.getOduncId() == 3, "yeni ödünç numarası 3 (çakışma yok)");
    }

    private static void yazdir(Kitap[] d) {
        for (int i = 0; i < d.length; i++) {
            System.out.println(d[i].getYayinYili() + " - " + d[i].getAd());
        }
    }
}