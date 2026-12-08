package kutuphane;

import java.time.LocalDate; // Gün-ay-yıl olarak tarih tutmamızı sağlar

/**
 * Bir ödünç işlemini temsil eder.
 * Hangi üye, hangi kitabın hangi kopyasını aldı ve ne zaman iade etmesi gerekiyor bilgisini tutar.
 */
public class Odunc {
    private int oduncId;            // Ödünç işleminin benzersiz numarası
    private int kopyaNo;            // Ödünç verilen kopyanın kayıt numarası
    private int uyeNo;              // Kitabı alan üye
    private int kitapNo;            // Kopyanın ait olduğu kitap
    private LocalDate beklenenIade; // Kitabın en geç iade edilmesi gereken tarih
    private boolean iadeEdildi;     // Kitap geri geldi mi?

    // OduncListesi için bağlantılar (Uye'deki gibi)
    public Odunc sonraki;
    public Odunc onceki;

    public Odunc(int oduncId, int kopyaNo, int uyeNo, int kitapNo, LocalDate beklenenIade) {
        this.oduncId = oduncId;
        this.kopyaNo = kopyaNo;
        this.uyeNo = uyeNo;
        this.kitapNo = kitapNo;
        this.beklenenIade = beklenenIade;
        this.iadeEdildi = false; // Yeni ödünç alınan kitap henüz iade edilmemiştir
        this.sonraki = null;     // Henüz listeye bağlı değil
        this.onceki = null;
    }
// Kimlik bilgileri (oduncId, kopyaNo, uyeNo, kitapNo) değişmediği için sadece getter metotları eklendi.
    public int getOduncId() {
        return oduncId;
    }

    public int getKopyaNo() {
        return kopyaNo;
    }

    public int getUyeNo() {
        return uyeNo;
    }

    public int getKitapNo() {
        return kitapNo;
    }

    public LocalDate getBeklenenIade() {
        return beklenenIade;
    }

    public boolean isIadeEdildi() {
        return iadeEdildi;
    }

    // Bu metot, ödünç alınan kitabın iade edildiğini belirtir.
    public void iadeEt() {
        this.iadeEdildi = true;
    }

    // Kitap hala üyedeyse ve son tarih geçtiyse gecikmiştir
    public boolean gecikmisMi(LocalDate bugun) {
        return !iadeEdildi && bugun.isAfter(beklenenIade);
    }
    // toString metodu ile ödünç bilgileri ekrana yazdırılabilir.
    @Override
    public String toString() {
        return "Ödünç No: " + oduncId + " | Üye: " + uyeNo + " | Kitap: " + kitapNo
                + " | Kopya: " + kopyaNo + " | Son Tarih: " + beklenenIade
                + " | Durum: " + (iadeEdildi ? "İade edildi" : "Üyede");
    }
}
