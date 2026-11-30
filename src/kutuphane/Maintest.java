package kutuphane;

import java.time.LocalDate;
public class Maintest {
    public static void main(String[] args) {
    // Servisin kullanacağı listeler ve örnek veriler
    UyeListesi uyeler = new UyeListesi();
    KitapListesi kitaplar = new KitapListesi();
    OduncListesi oduncler = new OduncListesi();
    uyeler.uyeKaydet(1, "Ali Yilmaz");
    uyeler.uyeKaydet(2, "Ayse Kaya");
    uyeler.uyeKaydet(3, "Mehmet Demir");
    kitaplar.kitapEkle(200, "Kurk Mantolu Madonna", "Sabahattin Ali", 1943);
    kitaplar.kopyaEkle(200, 1);
    OduncServisi servis=new OduncServisi(uyeler, kitaplar, oduncler);

     servis.oduncVer(1, 1, LocalDate.now().plusDays(14) );
     servis.beklemeTalebiOlustur(2, 1);
     servis.beklemeTalebiOlustur(3, 1);
     servis.iadeAl(1);
     servis.beklemeTalebiSil(1, 2);

     // Kopya iadeden sonra ilk bekleyen 2 numaralı üyeye ayrılmış olmalı
     System.out.println(kitaplar.kopyaBul(1));
     try {
         servis.oduncVer(3, 1, LocalDate.now().plusDays(14));   // 3 alamamalı
     } catch (IllegalArgumentException e) {
         System.out.println("HATA: " + e.getMessage());
     }
     try {
         servis.oduncVer(2, 1, LocalDate.now().plusDays(14));   // 2 alabilir
         servis.beklemeTalebiOlustur(3, 1);
         servis.beklemeTalebiOlustur(3, 1);                     // Aynı üye ikinci kez, hata vermeli
     } catch (IllegalArgumentException e) {
         System.out.println("HATA: " + e.getMessage());
     }
     System.out.println("Toplam odunc kaydi: " + oduncler.getBoyut());
      }
}