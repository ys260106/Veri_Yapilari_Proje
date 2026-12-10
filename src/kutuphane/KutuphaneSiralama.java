package kutuphane;

public class KutuphaneSiralama {
    // iki stringi alfabetik karşılaştırır
    // negatif: a önce 0: eşit pozitif: a sonra
    
    private static final String ALFABE = "aAbBcCçÇdDeEfFgGğĞhHıIiİjJkKlLmMnNoOöÖpPqQrRsSşŞtTuUüÜvVwWxXyYzZ";
    
    
    // Harfin Turkce alfabedeki sirasi; buyuk ve kucuk harf ayni siradadir.
    // Harf degilse (bosluk, rakam) harflerden once gelir.
    private int harfSirasi(char c) {
        for (int i = 0; i < ALFABE.length(); i++) {
            if (ALFABE.charAt(i) == c) {
                return i / 2;
            }
        }
        return c - 100000;
    }

    private int metinKarsilastir(String a, String b) {
        // null kontrolleri: null olan küçük sayılır hata vermez
        //ikisi null ise 0 sadece ilki null ise -1 sadece ikincisi null ise 1 döndürüyor
        //null olan küçük sayılıyor
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        
         // kısa olan kelimenin uzunluğu kadar karşılaştır
         //harf harf karşılaştırırken kısa olanın sonunu geçersek indeks hatası alırız
        int minUzunluk = a.length() < b.length() ? a.length() : b.length();
        //ilk farklı harfi bulunca karakter kodlarının farkını döndürüyorum fark negatifse ilk harf alfabede önce gelir
        for (int i = 0; i < minUzunluk; i++) {
            char c1 = a.charAt(i);
            char c2 = b.charAt(i);
            // ilk farklı harfte karar ver
            int s1 = harfSirasi(c1);    
            int s2 = harfSirasi(c2);
            if (s1 != s2) {
                return s1 - s2;
            }
        }
      // kısa olan kelimenin tüm harfleri aynıysa uzunluk farkını döndürüyorum
      //kısa olan önce geliyor
        return a.length() - b.length();
    }

    //bubble sort - kitapları adına göre sıralar
    //bubble sort yan yana iki elemanı karşılaştırır yanlış sıradaysa yerlerini değiştirir
    //her turda en büyük eleman dizinin sonuna çıkar
    public void kitaplariAdaGoreSirala(Kitap[] d) {
        if (d == null) { // dizi null ise hata vermemesi için metottan çıkıyorum
            return;
        }
        int n = d.length; //n dizinin eleman sayısı
         //dış döngüde tur sayısı belirleniyor
        for (int i = 0; i < n - 1; i++) {
            boolean degisti = false; // bu turda yer degistirme oldu mu
             // iç döngü komşuları karşılaştırıyor
            for (int j = 0; j < n - i - 1; j++) {
                String ad1 = d[j].getAd();
                String ad2 = d[j + 1].getAd();
                // kitaplarının adlarını alıp metinKarsilastir ile karşılaştırıyor
                // sonuç sıfırdan büyükse soldaki alfabede sağdakinden sonra geliyor
                if (metinKarsilastir(ad1, ad2) > 0) {
                    // yer değiştirme
                    Kitap temp = d[j];
                    d[j] = d[j + 1];
                    d[j + 1] = temp;
                    degisti = true;
                }
            }
            // hic yer degismediyse dizi zaten sirali, kalan turlara gerek yok (en iyi durum O(n))
            if (!degisti) {
                break;
            }
        }
    }

    //selection sort - kitapları yayın yılına göre sıralar
    //selection sort her turda sıralanmamış kısımdaki en küçük elemanı bulup o kısmın başına koyar
    public void kitaplariYilaGoreSirala(Kitap[] d) {
        if (d == null) {
            return;
        }
        int n = d.length;
        // i: şu an doldurulacak pozisyon
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;  // şimdilik en küçük i
            // geri kalan kısımda en küçük yılı ara
            for (int j = i + 1; j < n; j++) {
                if (d[j].getYayinYili() < d[minIndex].getYayinYili()) {
                    minIndex = j; // daha küçük bulundu
                }
            }
             // iç döngü bitince en küçük bulunmuş oluyor 
             //minIndex != i ise yer değiştiriyorum
            if (minIndex != i) {
                Kitap temp = d[i];
                d[i] = d[minIndex];
                d[minIndex] = temp;
            }
        }
    }

    // insertion sort- ödünçleri beklenen iade tarihine göre sıralar
    // dizinin sol tarafını sıralı kabul edip her yeni elemanı o sıralı kısımda doğru yere ekliyorum
    public void odunclariIadeTarihineGoreSirala(Odunc[] d) {
        if (d == null) {
            return;
        }
        int n = d.length;
        // 1 den başlıyor d[0] tek başına sıralı kabul edilir
        for (int i = 1; i < n; i++) {
            Odunc anahtar = d[i]; // yerleştirilecek elemanı saklıyor
            int j = i - 1;        // sıralı kısmın son elemanı

             // tarihi anahtardan sonra olanları bir sağa kaydırıyor
             //j >= 0 olduğu sürece ve d[j] nin iade tarihi anahtardan sonraysa d[j] yi bir sağa kaydırıyor
            while (j >= 0 && d[j].getBeklenenIade().isAfter(anahtar.getBeklenenIade())) {
                d[j + 1] = d[j]; 
                j--;
            }
            d[j + 1] = anahtar;  // döngü bitince doğru boşluğu bulmuş oluyor
        }
    }
}