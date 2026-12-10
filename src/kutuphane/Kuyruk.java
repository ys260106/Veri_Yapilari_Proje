package kutuphane;

/**
 * Bağlı liste tabanlı kuyruk veri yapısı (FIFO: ilk giren ilk çıkar).
 * Her kitap kopyası için ayrı bir bekleme kuyruğu oluşturulur.
 * Düğüm olarak BeklemeTalebi nesneleri doğrudan birbirine bağlanır.
 */
public class Kuyruk {

    private BeklemeTalebi bas; // Sıranın başındaki talep (ilk çıkacak olan)
    private BeklemeTalebi son; // Sıranın sonundaki talep (yeni talep buraya eklenir)
    private int boyut;         // Kuyruktaki talep sayısı

    public Kuyruk() {
        bas = null;            // Başlangıçta kuyruk boş
        son = null;
        boyut = 0;
    }

    // Talebi kuyruğun sonuna ekler
    public void kuyrugaEkle(BeklemeTalebi talep) {
        talep.sonraki = null;    // Sona eklenen talebin arkasında eleman yok
        if (bosMu()) {           // Kuyruk boşsa
            bas = talep;         // Yeni talep hem baş
            son = talep;         // hem son olur
        } else {
            son.sonraki = talep; // Mevcut sonun arkasına bağlanır
            son = talep;         // Yeni son, eklenen talep olur
        }
        boyut++;                 // Eleman sayısı artırılır
    }

    // Kuyruğun başındaki talebi çıkarır ve döndürür: O(1)
    public BeklemeTalebi kuyruktanCikar() {
        if (bosMu()) {           // Kuyruk boşsa
            return null;         // Çıkarılacak eleman yok
        }
        BeklemeTalebi ilk = bas; // Baştaki talep saklanır
        bas = bas.sonraki;       // Baş bir sonraki talebe kaydırılır
        if (bas == null) {       // Kuyrukta eleman kalmadıysa
            son = null;          // Son da boşaltılır
        }
        ilk.sonraki = null;      // Çıkan talebin kuyrukla bağlantısı koparılır
        boyut--;                 // Eleman sayısı azaltılır
        return ilk;              // Çıkan talep döndürülür
    }

    // Baştaki talebi çıkarmadan döndürür: O(1)
    public BeklemeTalebi ilkiGoster() {
        return bas;
    }

    // Kuyruğun boş olup olmadığını döndürür burada returnda if (bas == null) ile de kontrol edilir
    public boolean bosMu() {
        return bas == null;
    }

    // Kuyruktaki eleman sayısını döndürür
    public int getBoyut() {
        return boyut;
    }

    // Üyenin kuyrukta olup olmadığını kontrol eder (aynı üye iki kez bekleyemez): O(n)
    public boolean kuyruktaUyeVarMi(int uyeNo) {
        BeklemeTalebi gecici = bas;           // Baştan başlanır
        while (gecici != null) {              // Kuyruğun sonuna kadar gezilir
            if (gecici.getUyeNo() == uyeNo) { // Üye bulunduysa
                return true;
            }
            gecici = gecici.sonraki;          // Sonraki talebe geçilir
        }
        return false;                         // Üye kuyrukta yok
    }

    // Üye sıradan vazgeçerse talebini aradan siler: O(n)
    public boolean talepSil(int talepId) {
        BeklemeTalebi onceki = null;             // Silinecekten bir önceki talep
        BeklemeTalebi gecici = bas;              // Baştan başlanır
        while (gecici != null) {
            if (gecici.getTalepId() == talepId) {
                if (onceki == null) {            // Baştaki siliniyorsa
                    bas = gecici.sonraki;        // baş bir sonrakine kayar
                } else {
                    onceki.sonraki = gecici.sonraki; // Silinen atlanır
                }
                if (gecici == son) {             // Sondaki silindiyse
                    son = onceki;                // son bir geri gelir
                }
                gecici.sonraki = null;
                boyut--;
                return true;
            }
            onceki = gecici;
            gecici = gecici.sonraki;
        }
        return false;                            // Talep bulunamadı
    }

    // Üye silinirken o üyenin bu kuyruktaki BÜTÜN taleplerini siler: O(n)
    // Silinen talep sayısını döndürür
    public int uyeTalepleriniSil(int uyeNo) {
        int silinen = 0;
        BeklemeTalebi onceki = null;
        BeklemeTalebi gecici = bas;
        while (gecici != null) {
            BeklemeTalebi sonraki = gecici.sonraki;   // Bağ koparılmadan önce saklanır
            if (gecici.getUyeNo() == uyeNo) {
                if (onceki == null) {                 // Baştaki siliniyor
                    bas = sonraki;
                } else {
                    onceki.sonraki = sonraki;         // Aradaki atlanır
                }
                if (gecici == son) {                  // Sondaki silindiyse son geri gelir
                    son = onceki;
                }
                gecici.sonraki = null;
                boyut--;
                silinen++;
            } else {
                onceki = gecici;                      // Silinmeyen düğüm "önceki" olur
            }
            gecici = sonraki;
        }
        return silinen;
    }

    // Kuyruğu bozmadan diziye kopyalar (OduncPanel tabloda göstermek için kullanır): O(n)
    public BeklemeTalebi[] diziyeCevir() {
        BeklemeTalebi[] dizi = new BeklemeTalebi[boyut];
        BeklemeTalebi gecici = bas;
        int i = 0;
        while (gecici != null) {
            dizi[i] = gecici;
            i++;
            gecici = gecici.sonraki;
        }
        return dizi;
    }

    // Kuyruktaki talepleri sırasıyla yazdırır: O(n)
    public void listele() {
        if (bosMu()) {
            System.out.println("Sırada bekleyen yok");
            return;
        }
        BeklemeTalebi gecici = bas;                   // Baştan başlanır
        int sira = 1;                                 // Sıra numarası
        while (gecici != null) {                      // Sona kadar gezilir
            System.out.println(sira + ". " + gecici); // Talep yazdırılır
            gecici = gecici.sonraki;                  // Sonraki talebe geçilir
            sira++;
        }
    }
}