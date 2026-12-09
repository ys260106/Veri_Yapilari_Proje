package kutuphane;

import java.time.LocalDate; // tarih nesnesi için

// Test sınıfı: sıralama algoritmalarının doğru çalışıp çalışmadığını konsolda gösterir
// Kendi main metodu var, programın ana Main sınıfından bağımsız çalıştırılır
public class SiralamaTest {

    public static void main(String[] args) {
        // Test edeceğimiz sıralama sınıfından nesne oluştur
        KutuphaneSiralama siralama = new KutuphaneSiralama();

        // Test verisi: 3 kitaplık nesne dizisi, bilerek sırasız verildi
        Kitap[] kitaplar = new Kitap[]{
            new Kitap(1, "Suç ve Ceza", "Dostoyevski", 1866),
            new Kitap(2, "Beyaz Zambaklar Ülkesinde", "Grigory Petrov", 1923),
            new Kitap(3, "Kürk Mantolu Madonna", "Sabahattin Ali", 1943),
            new Kitap(4, "Çalıkuşu", "Reşat Nuri Güntekin", 1922),
            new Kitap(5, "ask", "Deneme Yazar", 2001) // kucuk harfle baslayan kitap
        };
// Beklenen ada gore sira: ask, Beyaz Zambaklar Ülkesinde, Çalıkuşu, Kürk Mantolu Madonna, Suç ve Ceza
        // TEST 1: Bubble Sort, kitap adına göre
        System.out.println("--- Ada Göre Sıralama ---");
        siralama.kitaplariAdaGoreSirala(kitaplar);   // dizi yerinde sıralanır
        for (int i = 0; i < kitaplar.length; i++) {  // sonucu ekrana yaz
            System.out.println(kitaplar[i].getAd() + " (" + kitaplar[i].getYayinYili() + ")");
        }

        // TEST 2: Selection Sort, yayın yılına göre (aynı dizi, tekrar sıralanır)
        System.out.println("\n--- Yayın Yılına Göre Sıralama ---");
        siralama.kitaplariYilaGoreSirala(kitaplar);
        for (int i = 0; i < kitaplar.length; i++) {
            System.out.println(kitaplar[i].getYayinYili() + " - " + kitaplar[i].getAd());
        }

        // Test verisi: 3 ödünç kaydı, iade tarihleri sırasız
        // LocalDate.of(yıl, ay, gün) ile tarih nesnesi oluşturulur
        Odunc[] oduncler = new Odunc[]{
            new Odunc(1, 501, 101, 1, LocalDate.of(2026, 12, 20)),
            new Odunc(2, 502, 102, 2, LocalDate.of(2026, 12, 5)),
            new Odunc(3, 503, 103, 3, LocalDate.of(2026, 12, 12))
        };

        // TEST 3: Insertion Sort, beklenen iade tarihine göre
        System.out.println("\n--- İade Tarihine Göre Sıralama ---");
        siralama.odunclariIadeTarihineGoreSirala(oduncler);
        for (int i = 0; i < oduncler.length; i++) {
        System.out.println("Ödünç ID: " + oduncler[i].getOduncId() + " -> Son Tarih: " + oduncler[i].getBeklenenIade());
        }
    }
}