package kutuphane;

/**
 * Bütün ödünç kayıtlarını çift yönlü bağlı liste ile tutar.
 * İade edilen kayıtlar silinmez, geçmiş olarak listede kalır.
 */
public class OduncListesi {
    private Odunc bas;   // Listedeki ilk kayıt
    private Odunc son;   // Listedeki son kayıt
    private int boyut;   // Kayıt sayısı

    public OduncListesi() {
        bas = null;      // Başlangıçta liste boş
        son = null;
        boyut = 0;
    }

    public Odunc getBas() {
        return bas;
    }

    public int getBoyut() {
        return boyut;
    }

    // Kaydı listenin sonuna ekler: O(1)
    public void ekle(Odunc o) {
        o.sonraki = null;
        o.onceki = null;
        if (bas == null) {       // Liste boşsa
            bas = o;             // ilk kayıt hem baş
            son = o;             // hem son olur
        } else {
            son.sonraki = o;     // Mevcut sonun arkasına bağlanır
            o.onceki = son;
            son = o;             // Yeni son eklenen kayıt olur
        }
        boyut++;
    }

    // Kopyanın iade edilmemiş kaydını bulur, yoksa null döner: O(n)
    public Odunc aktifOduncBul(int kopyaNo) {
        Odunc gecici = bas;
        while (gecici != null) {
            if (gecici.getKopyaNo() == kopyaNo && !gecici.isIadeEdildi()) {
                return gecici;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    // Kayıtları diziye kopyalar, sıralama modülü kullanır: O(n)
    public Odunc[] diziyeCevir() {
        Odunc[] dizi = new Odunc[boyut];
        Odunc gecici = bas;
        int i = 0;
        while (gecici != null) {
            dizi[i] = gecici;
            i++;
            gecici = gecici.sonraki;
        }
        return dizi;
    }
}
