package kutuphane;

public class KitapListesi {
   private Kitap bas;    //ilk kitap
   private Kitap son;   //son litap
   private int boyut; //kitap sayisini temsil ediyor.   


public KitapListesi(){
    this.bas = null;
    this.son = null;
    this.boyut = 0;
}
public Kitap getBas(){
    return bas;
}
public Kitap getSon(){
    return son;
}
public int getBoyut(){
    return boyut;
}

 // Kitap numarasina gore arar. Bulamazsa null doner.

public Kitap kitapBul(int kitapNo) {
    Kitap gecici = bas;
    while (gecici!=null) {
        if (gecici.getKitapNo() == kitapNo){
            return gecici;
        }
        gecici = gecici.sonraki;
    }
    return null;
}
//Yeni kitabı liste sonuna ekler ve aynı numaralı kitap varsa eklemez false döner returnde.
 public boolean kitapEkle(int kitapNo, String ad, String yazar, int yil) {
        if (kitapNo <= 0) {
            throw new IllegalArgumentException("Kitap numarası 0'dan büyük olmalı!");
        }
        metinKontrol(ad, "Kitap adı");
        metinKontrol(yazar, "Yazar");
        if (kitapBul(kitapNo) != null) {
            throw new IllegalArgumentException(kitapNo + " numaralı kitap zaten kayıtlı!");
        }
        Kitap yeni = new Kitap(kitapNo, ad.trim(), yazar.trim(), yil);
        if (bas == null) {          // liste bossa ilk kitap hem bas hem son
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

    
     // Kitabi kopyalariyla birlikte siler.
     // kopyalarin hepsi rafta degilse (oduncte/ayrilmis varsa) silinmez.
     
    public boolean kitapSil(int kitapNo) {
        Kitap silinecek = kitapBul(kitapNo);
        if (silinecek == null) {
            throw new IllegalArgumentException(kitapNo + " numaralı kitap bulunamadı!");
        }
        if (!silinecek.tumKopyalarRaftaMi()) {
            throw new IllegalArgumentException(kitapNo + " numaralı kitabın ödünçte veya ayrılmış kopyası var, silinemez!");
        }
        // UyeListesi.uyeSil ile ayni mantik: onceki ve sonrakini birbirine bagla
        if (silinecek.onceki != null) {
            silinecek.onceki.sonraki = silinecek.sonraki;
        } else {
            bas = silinecek.sonraki;          // bastaki siliniyor
        }
        if (silinecek.sonraki != null) {
            silinecek.sonraki.onceki = silinecek.onceki;
        } else {
            son = silinecek.onceki;           // sondaki siliniyor
        }
        silinecek.sonraki = null;
        silinecek.onceki = null;
        boyut--;
        return true;
    }

    
     //Kitaba yeni kopya ekler. Kopya RAFTA baslar.
     //kopyaNo BÜTÜN SİSTEMDE TEKTİR.
     
    public boolean kopyaEkle(int kitapNo, int kopyaNo) {
        Kitap kitap = kitapBul(kitapNo);
        if (kopyaNo <= 0) {
            throw new IllegalArgumentException("Kopya numarası 0'dan büyük olmalı!");
        }
        if (kitap == null) {
            throw new IllegalArgumentException(kitapNo + " numaralı kitap bulunamadı, önce kitabı ekleyin!");
        }
        KitapKopyasi mevcut = kopyaBul(kopyaNo);   // baska kitapta bile olsa ayni numara olamaz
        if (mevcut != null) {
            Kitap sahibi = kitapBul(mevcut.getKitapNo());
            throw new IllegalArgumentException(kopyaNo + " numaralı kopya zaten var (Kitap " + sahibi.getKitapNo()
                    + ": " + sahibi.getAd() + ")!\nKopya numarası bütün kütüphanede tektir, her kitapta 1'den başlamaz."
                    + "\nKullanılabilecek numara: " + siradakiKopyaNo());
        }
        kitap.kopyaEkle(new KitapKopyasi(kopyaNo, kitapNo));
        return true;
    }


     //Kopyayi butun kitaplarda arar. Bulamazsa null doner.
     // kopyaNo tek oldugu icin kitapNo gerekmez (OduncServisi bunu kullanir).
     
    public KitapKopyasi kopyaBul(int kopyaNo) {
        Kitap gecici = bas;
        while (gecici != null) {
            KitapKopyasi k = gecici.kopyaBul(kopyaNo);   // bu kitabin kopyalarina bak
            if (k != null) {
                return k;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

  
     // Kopyayi siler.
      // Kural: kopya rafta degilse silinmez.
     
    public boolean kopyaSil(int kopyaNo) {
        KitapKopyasi kopya = kopyaBul(kopyaNo);
        if (kopya == null) {
            throw new IllegalArgumentException(kopyaNo + " numaralı kopya bulunamadı!");
        }
        if (!kopya.raftaMi()) {
            throw new IllegalArgumentException(kopyaNo + " numaralı kopya şu an " + kopya.getDurum() + ", silinemez!");
        }
        Kitap kitap = kitapBul(kopya.getKitapNo());   // kopyanin ait oldugu kitap
        return kitap.kopyaCikar(kopyaNo);
    }

    
      //Kitaplari bir diziye kopyalar (siralama modulu kullanir).
      //Dizide yer degistirmek asil listeyi bozmaz.
    
    public Kitap[] diziyeCevir() {
        Kitap[] dizi = new Kitap[boyut];
        Kitap gecici = bas;
        int i = 0;
        while (gecici != null) {
            dizi[i] = gecici;
            i++;
            gecici = gecici.sonraki;
        }
        return dizi;
    }

    // Kullanilmamis ilk uygun kopya numarasi: sistemdeki en buyuk kopya numarasi + 1 (hic yoksa 1).
    // Kopya numarasi butun sistemde tek oldugu icin panel bos birakilan kutuya bunu yazar.
    public int siradakiKopyaNo() {
        int enBuyuk = 0;
        Kitap kitap = bas;
        while (kitap != null) {
            KitapKopyasi kopya = kitap.getIlkKopya();
            while (kopya != null) {
                if (kopya.getKopyaNo() > enBuyuk) {
                    enBuyuk = kopya.getKopyaNo();
                }
                kopya = kopya.sonraki;
            }
            kitap = kitap.sonraki;
        }
        return enBuyuk + 1;
    }

    // Ad/yazar bos olamaz ve ';' iceremez (; dosyada alan ayiricidir)
    private void metinKontrol(String metin, String alanAdi) {
        if (metin == null || metin.trim().isEmpty()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz!");
        }
        if (metin.indexOf(';') >= 0) {
            throw new IllegalArgumentException(alanAdi + " ';' karakteri içeremez!");
        }
    }

    //Tum kitaplari ve kopyalarini ekrana yazdirir. 
    public void listele() {
        if (bas == null) {
            System.out.println("Kayitli Kitap Yok!");
            return;
        }
        Kitap gecici = bas;
        while (gecici != null) {
            System.out.println(gecici);
            KitapKopyasi k = gecici.getIlkKopya();
            while (k != null) {
                System.out.println("    " + k);   // kopyalari iceriden yaz
                k = k.sonraki;
            }
            gecici = gecici.sonraki;
        }
    }
}