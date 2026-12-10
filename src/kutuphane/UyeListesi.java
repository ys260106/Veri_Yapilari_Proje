package kutuphane;

/**
 * Butun uyeleri cift yonlu bagli liste ile RAM'de yonetir.
 * Hazir koleksiyon (ArrayList, LinkedList vb.) kullanilmaz.
 * Diger moduller uyelere bu sinif uzerinden ulasir.
 * Kurala aykiri islemlerde IllegalArgumentException firlatilir (panel JOptionPane ile gosterir).
 */
public class UyeListesi {
    private Uye bas;      // listedeki ilk uye
    private Uye son;      // listedeki son uye (sona eklemeyi hizlandirir)
    private int boyut;    // toplam uye sayisi

    public UyeListesi() {
        this.bas = null;
        this.son = null;
        this.boyut = 0;
    }

    public Uye getBas() {
        return bas;
    }

    public Uye getSon() {
        return son;
    }

    public int getBoyut() {
        return boyut;
    }

    /**
     * Uye numarasina gore uyeyi bulur.
     * Odunc verme ve arama islemlerinden once uyenin var olup olmadigini kontrol etmek icin kullanilir.
     * Bulamazsa null doner.
     */
    public Uye uyeBul(int uyeNo) {
        Uye gecici = bas;
        while (gecici != null) {
            if (gecici.getUyeNo() == uyeNo) {
                return gecici;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    /**
     * Yeni uyeyi sisteme kaydeder, listenin sonuna ekler.
     * Numara 0'dan buyuk olmali, ad bos olamaz ve ';' iceremez, ayni numara iki kez olamaz.
     */
    public boolean uyeKaydet(int uyeNo, String adSoyad) {
        if (uyeNo <= 0) {
            throw new IllegalArgumentException("Üye numarası 0'dan büyük olmalı!");
        }
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ad soyad boş olamaz!");
        }
        if (adSoyad.indexOf(';') >= 0) {      // ; dosyada alan ayiricidir, kayit bozulur
            throw new IllegalArgumentException("Ad soyad ';' karakteri içeremez!");
        }
        if (uyeBul(uyeNo) != null) {
            throw new IllegalArgumentException(uyeNo + " numaralı üye zaten kayıtlı!");
        }
        Uye yeni = new Uye(uyeNo, adSoyad.trim());
        if (bas == null) {          // liste bossa ilk uye hem bas hem son olur
            bas = yeni;
            son = yeni;
        } else {                    // doluysa sona baglanir
            son.sonraki = yeni;
            yeni.onceki = son;
            son = yeni;
        }
        boyut++;
        return true;
    }

    /**
     * Uyeyi listeden siler. Kural: uyenin aktif odunc kitabi varsa silinmez.
     * Silerken dugumun onceki/sonraki baglantilari birbirine baglanir,
     * sonra dugumun kendi baglantilari temizlenir.
     * NOT: UyePanel bunu dogrudan cagirmaz, OduncServisi.uyeSil() cagirir
     * (o, uyenin bekleme taleplerini ve ona ayrilmis kopyalari da temizler).
     */
    public boolean uyeSil(int uyeNo) {
        Uye silinecek = uyeBul(uyeNo);
        if (silinecek == null) {
            throw new IllegalArgumentException(uyeNo + " numaralı üye bulunamadı!");
        }
        if (!silinecek.silinebilirMi()) {
            throw new IllegalArgumentException(uyeNo + " numaralı üyenin aktif ödünç kaydı var, silinemez!");
        }
        if (silinecek.onceki != null) {
            silinecek.onceki.sonraki = silinecek.sonraki;
        } else {
            bas = silinecek.sonraki;      // bastaki uye siliniyor
        }
        if (silinecek.sonraki != null) {
            silinecek.sonraki.onceki = silinecek.onceki;
        } else {
            son = silinecek.onceki;       // sondaki uye siliniyor
        }
        silinecek.sonraki = null;         // bellek sizintisini onlemek icin
        silinecek.onceki = null;          // referanslar temizlenir
        boyut--;
        return true;
    }

    /**
     * Uyeleri bir diziye kopyalar.
     * Siralama ve sorgu modulleri bu diziyi kullanir.
     * Dizide yer degistirmek asil listeyi bozmaz.
     */
    public Uye[] diziyeCevir() {
        Uye[] dizi = new Uye[boyut];   // uye sayisi kadar yer ac
        Uye gecici = bas;              // bastan basla
        int i = 0;
        while (gecici != null) {       // listenin sonuna kadar git
            dizi[i] = gecici;          // uyeyi diziye koy
            i++;
            gecici = gecici.sonraki;   // bir sonraki uyeye gec
        }
        return dizi;
    }

    /** Tum uyeleri bastan sona ekrana yazdirir. */
    public void listele() {
        if (bas == null) {
            System.out.println("Kayitli Uye Yok!");
            return;
        }
        Uye gecici = bas;
        while (gecici != null) {
            System.out.println(gecici);
            gecici = gecici.sonraki;
        }
    }

    /** Sondan basa yazdirir. Listenin cift yonlu calistigini gosterir. */
    public void tersListele() {
        Uye gecici = son;
        while (gecici != null) {
            System.out.println(gecici);
            gecici = gecici.onceki;
        }
    }
}
