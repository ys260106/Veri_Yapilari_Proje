package kutuphane;

import java.time.LocalDate;

public class SorguSistemi {
    // Asıl verilerin tutulduğu arkadaşlarımızın bağlı listeleri.
    // Biz bu listelere ekleme/silme yapmayız, sadece okuma (read-only) yaparız.
    private KitapListesi kitaplar;
    private UyeListesi uyeler;
    private OduncListesi oduncler;

    // Sabit bilgileri (kitap adı, yazar, üye no) O(1) hızında bulmak için kendi yazdığımız HashMap indeksleri.
    // Bir yazarın veya kitap adının birden fazla sonucu olabileceği için değer olarak DinamikDizi<Kitap> tutuyoruz (1'e çok eşleme).
    // Her üye numarası sistemde tek olduğu için değer olarak doğrudan tek Uye nesnesi tutuyoruz (1'e 1 eşleme).
    private KendiHashMap<String, DinamikDizi<Kitap>> adaGore;
    private KendiHashMap<String, DinamikDizi<Kitap>> yazaraGore;
    private KendiHashMap<Integer, Uye> uyeNoyaGore;

    public SorguSistemi(KitapListesi k, UyeListesi u, OduncListesi o) {
        this.kitaplar = k;
        this.uyeler = u;
        this.oduncler = o;
        this.adaGore = new KendiHashMap<>();
        this.yazaraGore = new KendiHashMap<>();
        this.uyeNoyaGore = new KendiHashMap<>();
        indeksleriYenile();
    }

    // "Orhan Pamuk" ile " orhan pamuk " aynı hash kutusuna düşsün diye
    // baştaki/sondaki boşlukları silip tüm harfleri küçültüyoruz.
    private String normalle(String metin) {
        return metin.trim().toLowerCase();
    }

    // Yeni kitap/üye eklendiğinde veya silindiğinde arama tablolarını güncel listelerle baştan kurar.
    public void indeksleriYenile() {
        // Önce eski tabloları O(1) sürede sıfırlıyoruz ki silinen kayıtlar hayalet olarak kalmasın.
        adaGore.temizle();
        yazaraGore.temizle();
        uyeNoyaGore.temizle();

        // 1. M. Yusuf'un KitapListesi çift yönlü bağlı listesini baştan sona gezip ad ve yazar indekslerini kur
        if (kitaplar != null) {
            Kitap mevcutKitap = kitaplar.getBas();
            while (mevcutKitap != null) {
                if (mevcutKitap.getAd() != null) {
                    String adAnahtar = normalle(mevcutKitap.getAd());
                    DinamikDizi<Kitap> adListesi = adaGore.get(adAnahtar);
                    // Bu isimde ilk defa kitap geliyorsa önce boş bir DinamikDizi açıp tabloya koyuyoruz
                    if (adListesi == null) {
                        adListesi = new DinamikDizi<>();
                        adaGore.put(adAnahtar, adListesi);
                    }
                    adListesi.ekle(mevcutKitap);
                }

                if (mevcutKitap.getYazar() != null) {
                    String yazarAnahtar = normalle(mevcutKitap.getYazar());
                    DinamikDizi<Kitap> yazarListesi = yazaraGore.get(yazarAnahtar);
                    // Bu yazarın ilk kitabıysa yeni DinamikDizi aç, sonraki kitaplarını aynı dizinin içine ekle
                    if (yazarListesi == null) {
                        yazarListesi = new DinamikDizi<>();
                        yazaraGore.put(yazarAnahtar, yazarListesi);
                    }
                    yazarListesi.ekle(mevcutKitap);
                }

                mevcutKitap = mevcutKitap.sonraki;
            }
        }

        // 2. M. Yusuf'un UyeListesi çift yönlü bağlı listesini baştan sona gezip üye numarası indeksini kur
        if (uyeler != null) {
            Uye mevcutUye = uyeler.getBas();
            while (mevcutUye != null) {
                uyeNoyaGore.put(mevcutUye.getUyeNo(), mevcutUye);
                mevcutUye = mevcutUye.sonraki;
            }
        }
    }

    // 1. Sorgu: Kitap adına göre O(1) HashMap indeks araması
    public DinamikDizi<Kitap> kitapAdiylaAra(String ad) {
        // Ortak plan gereği kural dışı boş girişlerde IllegalArgumentException fırlatırız, panel JOptionPane ile gösterir
        if (ad == null || ad.trim().isEmpty()) {
            throw new IllegalArgumentException("Aranacak kitap adı boş olamaz.");
        }
        DinamikDizi<Kitap> sonuc = adaGore.get(normalle(ad));
        // Sonuç bulunamazsa null yerine içi boş DinamikDizi döndürürüz (arayüzde NullPointerException olmasın diye)
        return (sonuc != null) ? sonuc : new DinamikDizi<>();
    }

    // 2. Sorgu: Yazara göre O(1) HashMap indeks araması
    public DinamikDizi<Kitap> yazaraGoreAra(String yazar) {
        if (yazar == null || yazar.trim().isEmpty()) {
            throw new IllegalArgumentException("Aranacak yazar adı boş olamaz.");
        }
        DinamikDizi<Kitap> sonuc = yazaraGore.get(normalle(yazar));
        return (sonuc != null) ? sonuc : new DinamikDizi<>();
    }

    // 3. Sorgu: Üye numarasına göre O(1) HashMap indeks araması
    public Uye uyeNoIleAra(int uyeNo) {
        if (uyeNo <= 0) {
            throw new IllegalArgumentException("Üye numarası 0'dan büyük olmalıdır.");
        }
        return uyeNoyaGore.get(uyeNo);
    }

    // 4. Sorgu: Belirli bir üyenin tüm ödünç kayıtlarını Faruk'un OduncListesi bağlı listesi üzerinden tarar — O(n)
    public DinamikDizi<Odunc> uyeninOduncleri(int uyeNo) {
        if (uyeNo <= 0) {
            throw new IllegalArgumentException("Üye numarası 0'dan büyük olmalıdır.");
        }
        DinamikDizi<Odunc> sonuc = new DinamikDizi<>();
        if (oduncler == null) {
            return sonuc;
        }

        Odunc mevcut = oduncler.getBas();
        while (mevcut != null) {
            if (mevcut.getUyeNo() == uyeNo) {
                sonuc.ekle(mevcut);
            }
            mevcut = mevcut.sonraki;
        }
        return sonuc;
    }

    // 5. Sorgu: İade durumuna göre filtreleme (true = iade edildi, false = aktif ödünçte) — O(n)
    // İade durumu sürekli değiştiği için HashMap yerine bağlı listeyi taramak her zaman en güncel sonucu verir.
    public DinamikDizi<Odunc> durumaGoreAra(boolean iadeEdildi) {
        DinamikDizi<Odunc> sonuc = new DinamikDizi<>();
        if (oduncler == null) {
            return sonuc;
        }

        Odunc mevcut = oduncler.getBas();
        while (mevcut != null) {
            if (mevcut.isIadeEdildi() == iadeEdildi) {
                sonuc.ekle(mevcut);
            }
            mevcut = mevcut.sonraki;
        }
        return sonuc;
    }

    // 6. Sorgu: Verilen tarihe göre gecikmiş aktif ödünçleri bulur — O(n)
    // Gecikme zamana (güne) bağlı dinamik bir durum olduğu için HashMap ile indekslenemez, liste gezilir.
    public DinamikDizi<Odunc> gecikenler(LocalDate bugun) {
        LocalDate kontrolTarihi = (bugun != null) ? bugun : LocalDate.now();
        DinamikDizi<Odunc> sonuc = new DinamikDizi<>();
        if (oduncler == null) {
            return sonuc;
        }

        Odunc mevcut = oduncler.getBas();
        while (mevcut != null) {
            // Gecikme hesabını kendimiz yazmıyoruz; sorumluluk ayrımı gereği Faruk'un Odunc.gecikmisMi() metodunu çağırıyoruz
            if (mevcut.gecikmisMi(kontrolTarihi)) {
                sonuc.ekle(mevcut);
            }
            mevcut = mevcut.sonraki;
        }
        return sonuc;
    }
}
