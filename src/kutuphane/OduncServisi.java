package kutuphane;

import java.time.LocalDate;

public class OduncServisi {

    // Hangi kopyanın kuyruğu hangisi onu tutan düğüm (KendiHashMap hazır olunca değişecek)
    private static class KuyrukDugumu {
        int kopyaNo;
        Kuyruk kuyruk = new Kuyruk();
        KuyrukDugumu sonraki;
    }

    private UyeListesi uyeler;
    private KitapListesi kitaplar;
    private OduncListesi oduncler;
    private KuyrukDugumu kuyruklar;   // Kuyruk listesinin başı
    private int sonOduncId;           // Son verilen ödünç numarası

    // Listeler Kutuphane sınıfından gelir, böylece herkes aynı veriyi kullanır
    public OduncServisi(UyeListesi uyeler, KitapListesi kitaplar, OduncListesi oduncler) {
        this.uyeler = uyeler;
        this.kitaplar = kitaplar;
        this.oduncler = oduncler;
    }

    // kitap odunc verme kontrolu
    public Odunc oduncVer(int uyeNo,int kopyaNo, LocalDate beklenenIadeTarihi) {
      Uye uye = uyeler.uyeBul(uyeNo);
      KitapKopyasi kopya = kitaplar.kopyaBul(kopyaNo);
      if (uye == null || kopya == null) {
          throw new IllegalArgumentException("Üye veya kopya bulunamadı!");
      }
      if (beklenenIadeTarihi == null || beklenenIadeTarihi.isBefore(LocalDate.now())) {
          throw new IllegalArgumentException("İade tarihi bugünden önce olamaz!");
      }
      if (kopya.oduncteMi()) {
          throw new IllegalArgumentException("Kopya şu an ödünçte, sıraya girebilirsiniz.");
      }
      // Sıradaki üyeye ayrılan kopya başka üyeye verilmez
      if (kopya.ayrildiMi() && kopya.getAyrilanUyeNo() != uyeNo) {
          throw new IllegalArgumentException("Kopya " + kopya.getAyrilanUyeNo() + " numaralı üyeye ayrıldı!");
      }
      int kitapNo = kopya.getKitapNo();
      sonOduncId++;
      Odunc yeni = new Odunc(sonOduncId, kopyaNo, uyeNo, kitapNo, beklenenIadeTarihi);
      oduncler.ekle(yeni);
      kopya.setDurum(KitapKopyasi.ODUNCTE);  // Kopya artık üyede
      kopya.setAyrilanUyeNo(-1);
      uye.oduncArtir();                      // Üyenin elindeki kitap sayısı artar
      System.out.println(uyeNo+" numaralı kişi "+kitapNo+" numaralı kitabın "+kopyaNo+" kopyasını ödünç almıştır");
      return yeni;
    }

    // kitap iade alma ve sıradakine ayırma
    public Odunc iadeAl(int kopyaNo) {
      Odunc odunc = oduncler.aktifOduncBul(kopyaNo);
      if (odunc == null) {
          throw new IllegalArgumentException("Bu kopyanın aktif ödünç kaydı yok!");
      }
      int uyeNo = odunc.getUyeNo();
      int kitapNo = odunc.getKitapNo();
      odunc.iadeEt();                        // Kayıt silinmez, iade edildi olarak kalır
      Uye uye = uyeler.uyeBul(uyeNo);
      if (uye != null) {
          uye.oduncAzalt();
      }
      siradakineAyir(kitaplar.kopyaBul(kopyaNo));
      System.out.println(uyeNo+" numaralı kişi "+kitapNo+" numaralı kitabın iadesini yapmıştır");
      return odunc;
    }

    // kitap almak icin sıraya girme
    public BeklemeTalebi beklemeTalebiOlustur(int uyeNo,int kopyaNo) {
     KitapKopyasi kopya = kitaplar.kopyaBul(kopyaNo);
     if (uyeler.uyeBul(uyeNo) == null || kopya == null) {
         throw new IllegalArgumentException("Üye veya kopya bulunamadı!");
     }
     if (kopya.raftaMi()) {                 // Raftaysa sıraya gerek yok
         throw new IllegalArgumentException("Kopya rafta, doğrudan ödünç alabilirsiniz.");
     }
     Odunc aktif = oduncler.aktifOduncBul(kopyaNo);
     if ((aktif != null && aktif.getUyeNo() == uyeNo) || kopya.getAyrilanUyeNo() == uyeNo) {
         throw new IllegalArgumentException("Bu kopya zaten sizde veya size ayrıldı!");
     }
     Kuyruk kuyruk = kuyrukGetir(kopyaNo);
     // Aynı üye aynı kopya için iki kez bekleyemez
     if (kuyruk.kuyruktaUyeVarMi(uyeNo)) {
         throw new IllegalArgumentException("Bu kopya için zaten sıradasınız!");
     }
     int kitapNo = kopya.getKitapNo();
     BeklemeTalebi talep = new BeklemeTalebi(uyeNo, kitapNo, kopyaNo);
     kuyruk.kuyrugaEkle(talep);
     System.out.println(uyeNo+" numaralı kişi "+kitapNo+" numaralı kitabın "+kopyaNo+" kopyasını almak için bekleme talebi oluşturmuştur");
     return talep;
    }

    // sıradan vazgeçme veyaa silme
    public boolean beklemeTalebiSil(int kopyaNo, int talepId) {
     boolean silindi = kuyrukGetir(kopyaNo).talepSil(talepId);
     if (silindi) {
     System.out.println(talepId+" numaralı talep silinmiştir"); 
     }
     return silindi;
      }

    // Kopya ayrılan üye vazgeçerse kopya sıradakine geçer
    public void ayirmaIptal(int kopyaNo) {
        KitapKopyasi kopya = kitaplar.kopyaBul(kopyaNo);
        if (kopya == null || !kopya.ayrildiMi()) {
            throw new IllegalArgumentException("Bu kopya kimseye ayrılmamış!");
        }
        siradakineAyir(kopya);
    }

    // Kopyanın kuyruğunu döndürür, ilk kez soruluyorsa boş kuyruk açar
    public Kuyruk kuyrukGetir(int kopyaNo) {
        KuyrukDugumu gecici = kuyruklar;
        while (gecici != null) {
            if (gecici.kopyaNo == kopyaNo) {
                return gecici.kuyruk;
            }
            gecici = gecici.sonraki;
        }
        KuyrukDugumu yeni = new KuyrukDugumu();   // Bulunamadı, yeni kuyruk listenin başına eklenir
        yeni.kopyaNo = kopyaNo;
        yeni.sonraki = kuyruklar;
        kuyruklar = yeni;
        return yeni.kuyruk;
    }

    // Dosyadan okunan ödünç kaydını ekler (DosyaIslemleri kullanır)
    public void dosyadanOduncEkle(Odunc o) {
        oduncler.ekle(o);
        if (o.getOduncId() > sonOduncId) {     // Numaralar kaldığı yerden devam etsin
            sonOduncId = o.getOduncId();
        }
        Uye uye = uyeler.uyeBul(o.getUyeNo());
        if (!o.isIadeEdildi() && uye != null) { // Kitap hala üyedeyse sayısı geri gelsin
            uye.oduncArtir();
        }
    }

    // Dosyadan okunan talebi kopyanın kuyruğuna ekler (DosyaIslemleri kullanır)
    public void dosyadanTalepEkle(BeklemeTalebi t) {
        kuyrukGetir(t.getKopyaNo()).kuyrugaEkle(t);
    }

    // Kuyruktaki ilk üyeye kopyayı ayırır, sıra boşsa kopya rafa döner
    private void siradakineAyir(KitapKopyasi kopya) {
        Kuyruk kuyruk = kuyrukGetir(kopya.getKopyaNo());
        while (!kuyruk.bosMu()) {
            BeklemeTalebi talep = kuyruk.kuyruktanCikar();
            if (uyeler.uyeBul(talep.getUyeNo()) != null) {  // Silinen üye atlanır
                kopya.setDurum(KitapKopyasi.AYRILDI);
                kopya.setAyrilanUyeNo(talep.getUyeNo());
                return;
            }
        }
        kopya.setDurum(KitapKopyasi.RAFTA);
        kopya.setAyrilanUyeNo(-1);
    }
}