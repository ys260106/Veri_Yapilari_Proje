package kutuphane;

import java.time.LocalDate;

// Yusuf Şahin'in modülünün konsol testi: KendiHashMap, DinamikDizi ve SorguSistemi'nin 6 araması.
// Kendi main metodu var, programın ana Main sınıfından bağımsız çalıştırılır.
// Her kontrol "OK" ya da "HATA" yazar; en sonda toplam sonuç çıkar.
public class SorguTest {

    private static int hataSayisi = 0;

    private static void kontrol(boolean kosul, String mesaj) {
        if (kosul) {
            System.out.println("OK   " + mesaj);
        } else {
            System.out.println("HATA " + mesaj);
            hataSayisi++;
        }
    }

    public static void main(String[] args) {
        hashMapTestleri();
        dinamikDiziTestleri();
        sorguTestleri();
        System.out.println();
        if (hataSayisi == 0) {
            System.out.println("TUM TESTLER GECTI");
        } else {
            System.out.println(hataSayisi + " TEST BASARISIZ");
        }
    }

    // ---------------- 1) KENDI HASH MAP ----------------
    private static void hashMapTestleri() {
        System.out.println("--- KendiHashMap ---");
        KendiHashMap<String, Integer> h = new KendiHashMap<>();
        h.put("elma", 1);
        h.put("armut", 2);
        kontrol(h.get("elma") == 1 && h.get("armut") == 2, "put / get");
        kontrol(h.get("kiraz") == null, "olmayan anahtar null döner");
        h.put("elma", 10);
        kontrol(h.get("elma") == 10 && h.getBoyut() == 2, "aynı anahtar güncellenir, boyut artmaz");
        kontrol(h.containsKey("armut") && !h.containsKey("kiraz"), "containsKey");
        kontrol(h.remove("armut") == 2 && h.get("armut") == null && h.getBoyut() == 1, "remove");
        kontrol(h.remove("yok") == null, "olmayanı silmek null döner");

        // "Aa" ve "BB" Java'da aynı hashCode'a sahiptir: ikisi aynı kutuya düşer (çakışma / zincirleme)
        KendiHashMap<String, String> c = new KendiHashMap<>();
        c.put("Aa", "birinci");
        c.put("BB", "ikinci");
        kontrol("birinci".equals(c.get("Aa")) && "ikinci".equals(c.get("BB")), "aynı kutuya düşen iki anahtar (zincirleme)");
        c.remove("Aa");
        kontrol(c.get("Aa") == null && "ikinci".equals(c.get("BB")), "zincirin başından silince diğeri kalır");

        // Büyüme (rehash): 10.000 kayıttan sonra hepsi hâlâ bulunmalı
        KendiHashMap<Integer, Integer> buyuk = new KendiHashMap<>();
        for (int i = 1; i <= 10000; i++) {
            buyuk.put(i, i * 2);
        }
        boolean hepsiVar = true;
        for (int i = 1; i <= 10000; i++) {
            Integer d = buyuk.get(i);
            if (d == null || d != i * 2) {
                hepsiVar = false;
            }
        }
        kontrol(hepsiVar && buyuk.getBoyut() == 10000, "10.000 kayıt: tablo büyüdükten sonra hepsi bulundu");

        buyuk.temizle();
        kontrol(buyuk.getBoyut() == 0 && buyuk.get(5) == null, "temizle");
    }

    // ---------------- 2) DINAMIK DIZI ----------------
    private static void dinamikDiziTestleri() {
        System.out.println("--- DinamikDizi ---");
        DinamikDizi<Integer> d = new DinamikDizi<>();
        for (int i = 0; i < 100; i++) {         // başlangıç kapasitesi 8, birkaç kez büyümeli
            d.ekle(i);
        }
        kontrol(d.getBoyut() == 100 && d.get(0) == 0 && d.get(99) == 99, "100 eleman eklendi, sıra korundu");
        try {
            d.get(100);
            kontrol(false, "sınır dışı indeks hata vermeliydi");
        } catch (IndexOutOfBoundsException e) {
            kontrol(true, "sınır dışı indeks hata verdi: " + e.getMessage());
        }
    }

    // ---------------- 3) SORGU SISTEMI ----------------
    private static void sorguTestleri() {
        System.out.println("--- SorguSistemi ---");
        Kutuphane k = new Kutuphane();
        k.getUyeler().uyeKaydet(101, "Ali Yılmaz");
        k.getUyeler().uyeKaydet(102, "Ayşe Kaya");
        k.getKitaplar().kitapEkle(1, "İnce Memed", "Yaşar Kemal", 1955);
        k.getKitaplar().kitapEkle(2, "Kuyucaklı Yusuf", "Sabahattin Ali", 1937);
        k.getKitaplar().kitapEkle(3, "Kürk Mantolu Madonna", "Sabahattin Ali", 1943);
        k.getKitaplar().kitapEkle(4, "Saatleri Ayarlama Enstitüsü", "Ahmet Hamdi Tanpınar", 1961);
        k.getKitaplar().kopyaEkle(1, 1);
        k.getKitaplar().kopyaEkle(2, 2);
        k.getKitaplar().kopyaEkle(3, 3);
        SorguSistemi s = k.getSorgu();
        s.indeksleriYenile();   // paneller ekleme/silmeden sonra bunu çağırır

        // 1. kitap adı (Türkçe harfler, büyük/küçük harf, fazla boşluk)
        kontrol(s.kitapAdiylaAra("ince memed").getBoyut() == 1, "kitap adı: 'ince memed' -> İnce Memed");
        kontrol(s.kitapAdiylaAra("  KÜRK   MANTOLU MADONNA ").getBoyut() == 1, "kitap adı: büyük harf + fazla boşluk");
        kontrol(s.kitapAdiylaAra("Olmayan Kitap").getBoyut() == 0, "kitap adı: bulunamayınca boş sonuç (null değil)");

        // 2. yazar
        kontrol(s.yazaraGoreAra("sabahattin ali").getBoyut() == 2, "yazar: Sabahattin Ali'nin 2 kitabı");
        kontrol(s.yazaraGoreAra("AHMET HAMDI TANPINAR").getBoyut() == 1, "yazar: 'HAMDI' (noktasız I) ile de bulunur");
        kontrol(s.yazaraGoreAra("yasar kemal").getBoyut() == 0, "yazar: 'ş' yerine 's' yazınca bulunmaz (farklı harf)");

        // Sonuç dışarıdan değiştirilse bile indeks bozulmamalı
        s.yazaraGoreAra("sabahattin ali").ekle(new Kitap(99, "Hayalet", "X", 2000));
        kontrol(s.yazaraGoreAra("sabahattin ali").getBoyut() == 2, "sonuca eleman eklemek arama tablosunu bozmaz");

        // 3. üye no
        kontrol(s.uyeNoIleAra(101) != null && s.uyeNoIleAra(101).getAdSoyad().equals("Ali Yılmaz"), "üye no: 101 bulundu");
        kontrol(s.uyeNoIleAra(999) == null, "üye no: olmayan üye null");
        try {
            s.uyeNoIleAra(0);
            kontrol(false, "üye no 0 hata vermeliydi");
        } catch (IllegalArgumentException e) {
            kontrol(true, "üye no 0 -> hata: " + e.getMessage());
        }

        // Ödünç verip 4-5-6. aramaları dene
        OduncServisi servis = k.getOduncServisi();
        servis.oduncVer(101, 1, LocalDate.now().plusDays(14));
        servis.oduncVer(101, 2, LocalDate.now().plusDays(7));
        servis.oduncVer(102, 3, LocalDate.now().plusDays(3));
        servis.iadeAl(2);
        // geciken kayıt: dosyadan yükleniyormuş gibi tarihi geçmiş bir ödünç ekle
        k.getKitaplar().kopyaEkle(4, 4);
        Odunc eski = new Odunc(50, 4, 102, 4, LocalDate.now().minusDays(5));
        servis.dosyadanOduncEkle(eski);

        // 4. üyenin ödünçleri
        kontrol(s.uyeninOduncleri(101).getBoyut() == 2, "üyenin ödünçleri: 101'in 2 kaydı (biri iade)");
        kontrol(s.uyeninOduncleri(102).getBoyut() == 2, "üyenin ödünçleri: 102'nin 2 kaydı");

        // 5. duruma göre
        kontrol(s.durumaGoreAra(false).getBoyut() == 3, "durum: üyede olan 3 ödünç");
        kontrol(s.durumaGoreAra(true).getBoyut() == 1, "durum: iade edilen 1 ödünç");

        // 6. gecikenler
        DinamikDizi<Odunc> geciken = s.gecikenler(LocalDate.now());
        kontrol(geciken.getBoyut() == 1 && geciken.get(0).getOduncId() == 50, "gecikenler: sadece 50 numaralı ödünç");
        kontrol(s.gecikenler(LocalDate.now().plusDays(10)).getBoyut() == 2, "gecikenler: 10 gün sonra 3 günlük ödünç de gecikmiş olur (14 günlük olmaz)");

        // Eklenen kayıt aramada çıkmalı, silinen kayıt indeksleriYenile'den sonra çıkmamalı
        k.getKitaplar().kitapEkle(5, "Içimizdeki Şeytan", "Sabahattin Ali", 1940);
        s.indeksleriYenile();
        kontrol(s.yazaraGoreAra("Sabahattin Ali").getBoyut() == 3, "yeni kitap eklenince yazar araması 3 sonuç");
        kontrol(s.kitapAdiylaAra("içimizdeki şeytan").getBoyut() == 1, "'Içimizdeki' (noktasız I) 'içimizdeki' ile bulunur");
        k.getKitaplar().kitapSil(5);
        s.indeksleriYenile();
        kontrol(s.yazaraGoreAra("Sabahattin Ali").getBoyut() == 2, "kitap silinince aramada artık çıkmıyor");
        k.getUyeler().uyeKaydet(103, "Can Öz");
        k.getOduncServisi().uyeSil(103);
        s.indeksleriYenile();
        kontrol(s.uyeNoIleAra(103) == null, "üye silinince üye no aramasında çıkmıyor");
    }
}
