package kutuphane;

/**
 * Kayit ve silme modulunun konsol testi.
 * Calistirma: java -cp out kutuphane.UyeKitapTest
 * Kurala aykiri islemler IllegalArgumentException firlatir; test bunu yakalayip "HATA:" diye yazar.
 */
public class UyeKitapTest {

    // Hata vermesi beklenen islemi calistirir, mesaji ekrana yazar
    private static void dene(Runnable islem) {
        try {
            islem.run();
            System.out.println("!! HATA BEKLENIYORDU AMA ISLEM YAPILDI");
        } catch (IllegalArgumentException e) {
            System.out.println("HATA: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        // ---------- UYELER ----------
        System.out.println("===== UYE TESTI =====");
        UyeListesi uyeler = new UyeListesi();
        uyeler.uyeKaydet(101, "Ali Yilmaz");
        uyeler.uyeKaydet(102, "Ayse Kaya");
        uyeler.uyeKaydet(103, "Mehmet Demir");
        dene(() -> uyeler.uyeKaydet(101, "Tekrar"));        // ayni numara
        dene(() -> uyeler.uyeKaydet(104, "   "));           // bos ad
        dene(() -> uyeler.uyeKaydet(105, "Ali;Veli"));      // ; iceren ad
        dene(() -> uyeler.uyeKaydet(-1, "Eksi"));           // gecersiz numara

        uyeler.uyeBul(101).oduncArtir();                    // 101'in elinde kitap var
        dene(() -> uyeler.uyeSil(101));                     // elinde kitap var
        uyeler.uyeBul(101).oduncAzalt();                    // kitabi iade etti
        dene(() -> uyeler.uyeSil(999));                     // olmayan uye

        System.out.println("102 silindi mi? " + uyeler.uyeSil(102));   // ortadaki uye
        System.out.println("-- Bastan sona:");
        uyeler.listele();                                   // 101, 103
        System.out.println("-- Sondan basa:");
        uyeler.tersListele();                               // 103, 101
        System.out.println("Dizideki uye sayisi: " + uyeler.diziyeCevir().length);   // 2

        // ---------- KITAPLAR VE KOPYALAR ----------
        System.out.println();
        System.out.println("===== KITAP TESTI =====");
        KitapListesi kitaplar = new KitapListesi();
        kitaplar.kitapEkle(1, "Kurk Mantolu Madonna", "Sabahattin Ali", 1943);
        kitaplar.kitapEkle(2, "Tutunamayanlar", "Oguz Atay", 1972);
        dene(() -> kitaplar.kitapEkle(1, "Baska Kitap", "Biri", 2000));   // ayni numara
        dene(() -> kitaplar.kitapEkle(3, "", "Biri", 2000));              // bos ad
        dene(() -> kitaplar.kitapEkle(4, "Ad", "Yazar;X", 2000));         // ; iceren yazar

        kitaplar.kopyaEkle(1, 500);
        kitaplar.kopyaEkle(1, 501);
        kitaplar.kopyaEkle(2, 600);
        dene(() -> kitaplar.kopyaEkle(2, 500));             // 500 zaten var
        dene(() -> kitaplar.kopyaEkle(9, 700));             // 9 numarali kitap yok
        kitaplar.listele();

        // ---------- SILME KURALLARI ----------
        System.out.println();
        System.out.println("===== SILME KURALLARI =====");
        KitapKopyasi kopya = kitaplar.kopyaBul(500);
        kopya.setDurum(KitapKopyasi.ODUNCTE);               // OduncServisi'nin yapacagini taklit
        dene(() -> kitaplar.kopyaSil(500));                 // oduncteki kopya silinmez
        dene(() -> kitaplar.kitapSil(1));                   // oduncte kopyasi olan kitap silinmez

        kopya.setDurum(KitapKopyasi.RAFTA);                 // kopya rafa dondu
        System.out.println("Raftaki kopya silindi mi? " + kitaplar.kopyaSil(500));   // true
        System.out.println("Kitap 2 silindi mi? " + kitaplar.kitapSil(2));           // true

        System.out.println("-- Son durum:");
        kitaplar.listele();                                 // sadece kitap 1 ve kopya 501
    }
}
