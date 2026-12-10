package kutuphane;
//bu sınıf üyeleri, kitapları, kopyaları, ödünçleri ve bekleme taleplerini beş ayrı metin dosyasına kaydediyor
//program açılınca da oradan okuyup kutuphane nesnesine yüklüyor
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public class DosyaIslemleri {
    //dosya adlarını private static final sabit olarak tanımladım tek yerden yönetilsin diye
    private static final String UYELER_DOSYA = "uyeler.txt";
    private static final String KITAPLAR_DOSYA= "kitaplar.txt";
    private static final String KOPYALAR_DOSYA = "kopyalar.txt";
    private static final String ODUNCLER_DOSYA = "oduncler.txt";
    private static final String TALEPLER_DOSYA = "talepler.txt";

    // dosyalarin yazilacagi klasor; bos ise programin calistigi klasor
    // test sinifi gecici bir klasor verir, boylece gercek verinin ustune yazilmaz
    private final String klasor;

    public DosyaIslemleri() {
        this("");
    }

    public DosyaIslemleri(String klasor) {
        this.klasor = (klasor == null) ? "" : klasor;
    }

    // dosya adini klasorle birlestirip File nesnesi dondurur
    private File dosya(String ad) {
        return klasor.isEmpty() ? new File(ad) : new File(klasor, ad);
    }
        
    public void kaydet(Kutuphane k){
        if(k==null){ //null kontrolü: kutuphane null ise hata vermesin diye metottan çıkıyorum
            return;
        }
        uyeleriKaydet(k.getUyeler());
        kitaplariVeKopyalariKaydet(k.getKitaplar());
        oduncleriKaydet(k.getOduncler());
        talepleriKaydet(k);
    }
    public void yukle(Kutuphane k){
        if(k==null){
            return;
        }
        //önce üyeler ve kitaplar yüklenir sonra kopyalar
        //çünkü kopya ekle metodu kopyayı hangi kitaba ekleyeceğini bilmek için kitabın önceden var olmasına ihtiyaç duyuyor
        //ödünç ve talepler en sonda yüklenir çünkü onlar üye kitap ve kopyalara referans veriyor
        uyeleriYukle(k.getUyeler());
        kitaplariYukle(k.getKitaplar());
        kopyalariYukle(k.getKitaplar());
        oduncleriYukle(k.getOduncServisi());
        talepleriYukle(k.getOduncServisi());
        //en son sorgu sisteminin indekslerini yeniliyor
        //çünkü veriler dosyadan yüklendikten sonra arama yapısının güncel veriye göre yeniden kurulması gerekiyor
        k.getSorgu().indeksleriYenile();
    }
    private void uyeleriKaydet(UyeListesi uyeler){
        //üye listesi bağlı liste olduğu için getBas ile başı alıyor
        //while döngüyle sonraki referansını takip ederek sona kadar gidiyor
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dosya(UYELER_DOSYA), StandardCharsets.UTF_8))){
            Uye mevcut = uyeler.getBas();
            while (mevcut != null){
                bw.write(mevcut.getUyeNo() + ";" + mevcut.getAdSoyad());
                bw.newLine();
                mevcut = mevcut.sonraki;
            }
        } catch (IOException e){
            System.err.println("Üyeler kaydedilemedi: " + e.getMessage());
        }
    }
    private void kitaplariVeKopyalariKaydet(KitapListesi kitaplar){
        try (BufferedWriter bwKitap = new BufferedWriter(new FileWriter(dosya(KITAPLAR_DOSYA),
                StandardCharsets.UTF_8));
            BufferedWriter bwKopya = new BufferedWriter(new FileWriter(dosya(KOPYALAR_DOSYA),
                StandardCharsets.UTF_8))) {
            // dış döngü kitapları iç döngü o kitabın kopyasını geziyor
            // kitap bilgisi kitap.txt e kopyası ise kopya.txt e gidiyor
            // kopya satırında kitapNo da yazılı böylece yüklerken hangi kitap olduğunu buluyor
            Kitap k = kitaplar.getBas();
            while (k != null){
                bwKitap.write(k.getKitapNo() + ";" + k.getAd() + ";" + k.getYazar() + ";" +
                     k.getYayinYili());
                     bwKitap.newLine();
                KitapKopyasi kopya = k.getIlkKopya();
                while (kopya != null) {
                    bwKopya.write(kopya.getKopyaNo() + ";" + kopya.getKitapNo() + ";"
                            + kopya.getDurum() + ";" + kopya.getAyrilanUyeNo());
                    bwKopya.newLine();
                    kopya = kopya.sonraki;
                }
                k = k.sonraki;
            }
        } catch (IOException e){
            System.err.println("Kitaplar ve kopyalar kaydedilemedi: " + e.getMessage());
        }
    }
    private void oduncleriKaydet(OduncListesi oduncler) {
        //beklenen iade tarihini yazıyorum
        //iade edilip edilmediği de true-false olarak kaydediliyor
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dosya(ODUNCLER_DOSYA),
                StandardCharsets.UTF_8))) {
            Odunc o = oduncler.getBas();
            while (o != null) {
                bw.write(o.getOduncId() + ";" + o.getKopyaNo() + ";" + o.getUyeNo() + ";"
                        + o.getKitapNo() + ";" + o.getBeklenenIade() + ";" + o.isIadeEdildi());
                bw.newLine();
                o = o.sonraki;
            }
        } catch (IOException e) {
            System.err.println("Ödünçler kaydedilemedi: " + e.getMessage());
        }
    }

    private void talepleriKaydet(Kutuphane k) {
        //bekleme talepleri her kopyanın kendi kuyruğunda tutuluyor
        //önce kitapları sonra kopyaları geziyor her kopya için kuyrukGetir ile kuyruğu alıyor
        //kuyruk varsa ilkiGoster ile baştaki talepten başlayıp sonraki ile ilerleyerek yazıyor
        //kuyruğu bozmadan sadece okuyor talepleri çıkarmıyor
        //kuyruk sırası dosyada da korunuyor
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(dosya(TALEPLER_DOSYA),
                StandardCharsets.UTF_8))) {
            Kitap kitap = k.getKitaplar().getBas();
            while (kitap != null) {
                KitapKopyasi kopya = kitap.getIlkKopya();
                while (kopya != null) {
                    Kuyruk kuyruk = k.getOduncServisi().kuyrukGetir(kopya.getKopyaNo());
                    if (kuyruk != null) {
                        BeklemeTalebi talep = kuyruk.ilkiGoster();
                        while (talep != null) {
                            bw.write(talep.getTalepId() + ";" + talep.getUyeNo() + ";"
                                    + talep.getKitapNo() + ";" + talep.getKopyaNo());
                            bw.newLine();
                            talep = talep.sonraki;
                        }
                    }
                    kopya = kopya.sonraki;
                }
                kitap = kitap.sonraki;
            }
        } catch (IOException e) {
            System.err.println("Talepler kaydedilemedi: " + e.getMessage());
        }
    }
    private void uyeleriYukle(UyeListesi uyeler){
        //uyeler.uyeKaydet ile üyeyi listeye ekliyor
        File dosya = dosya(UYELER_DOSYA);
        //dosya yoksa metottan çıkıyor hata vermiyor
        if(!dosya.exists()){
            return; 
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))){
            //dosyayı satır satır okuyor null gelince dosya bitmiş demektir
            String satir;
            while((satir=br.readLine()) != null){
                if(satir.trim().isEmpty()){
                    //satir.trim().isEmpty() ise atlıyorum boş satır hataya yol açmasın
                    continue;
                }
                try{
                String[] parca= satir.split(";");
                int uyeNo = Integer.parseInt(parca[0]);
                //dosyadan her şey yazı olarak gelir sayı alanlarını parseInt ile int e çeviriyor
                String adSoyad = parca[1];
                uyeler.uyeKaydet(uyeNo,adSoyad);
                } catch (RuntimeException hata) { // bozuk satir tum yuklemeyi durdurmasin
                    System.err.println("Bozuk satir atlandi: " + satir);
                }
                }
            
        } catch (IOException e){
            System.err.println("Üyeler yüklenmedi: "+e.getMessage());
        }
    }
    private void kitaplariYukle(KitapListesi kitaplar) {
        //kitapEkle ile kitabı listeye ekliyor
        File dosya = dosya(KITAPLAR_DOSYA);
        if(!dosya.exists()){
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))){
            String satir;
            while((satir=br.readLine())!=null){
                if(satir.trim().isEmpty()){
                    continue;
                }
                try{
                String[] parca = satir.split(";");
                int kitapNo = Integer.parseInt(parca[0]);
                String ad = parca[1];
                String yazar = parca[2];
                int yayinYili = Integer.parseInt(parca[3]);
                kitaplar.kitapEkle(kitapNo,ad,yazar,yayinYili);
                } catch (RuntimeException hata) { // bozuk satir tum yuklemeyi durdurmasin
                    System.err.println("Bozuk satir atlandi: " + satir);
                }
            }
        } catch (IOException e){
            System.err.println("Kitaplar yüklenmedi: "+e.getMessage());
        }
    }
    private void kopyalariYukle(KitapListesi kitaplar){
        //önce kopyaEkle ile kopyayı kitabına bağlıyor
        //sonra kopyaBul ile bulup setDurum ve setAyrilanUyeNo ile dosyadaki durumunu geri yüklüyor
        //kopya ödünçteyse yüklendikten sonra da ödünçte görünüyor
        //null kontrolü var bulunamazsa hata vermiyor
        File dosya = dosya(KOPYALAR_DOSYA);
        if(!dosya.exists()){
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))){
            String satir;
            while((satir = br.readLine())!=null){
                if(satir.trim().isEmpty()){
                    continue;
                }
                try{
                String[] parca = satir.split(";");
                int kopyaNo = Integer.parseInt(parca[0]);
                int kitapNo = Integer.parseInt(parca[1]);
                String durum = parca[2];
                int ayrilanUyeNo = Integer.parseInt(parca[3]);
                
                kitaplar.kopyaEkle(kitapNo, kopyaNo);
                KitapKopyasi kopya = kitaplar.kopyaBul(kopyaNo);
                if (kopya != null) {
                    kopya.setDurum(durum);
                    kopya.setAyrilanUyeNo(ayrilanUyeNo);
            }
                } catch (RuntimeException hata) { // bozuk satir tum yuklemeyi durdurmasin
                    System.err.println("Bozuk satir atlandi: " + satir);
                }
        }
    }catch(IOException e){
        System.err.println("Kopyalar yüklenmedi: "+e.getMessage());
    }
}
    private void oduncleriYukle(OduncServisi oduncServisi) {
        //LocalDate.parse ile tarih yazısını tekrar tarih nesnesine çeviriyor
        //Boolean.parseBoolean ile iade bilgisini alıyor
        //yeni odunc nesnesi oluşturup iade edilmişse iadeEt çağırıyor
        //dosyadanOduncEkle ile servise veriyor
        File dosya = dosya(ODUNCLER_DOSYA);
        if (!dosya.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                try{
                String[] parca = satir.split(";");
                int oduncId = Integer.parseInt(parca[0]);
                int kopyaNo = Integer.parseInt(parca[1]);
                int uyeNo = Integer.parseInt(parca[2]);
                int kitapNo = Integer.parseInt(parca[3]);
                LocalDate beklenenIade = LocalDate.parse(parca[4]);
                boolean iadeEdildi = Boolean.parseBoolean(parca[5]);

                Odunc o = new Odunc(oduncId, kopyaNo, uyeNo, kitapNo, beklenenIade);
                if (iadeEdildi) {
                    o.iadeEt();
                }
                oduncServisi.dosyadanOduncEkle(o);
                } catch (RuntimeException hata) { // bozuk satir tum yuklemeyi durdurmasin
                    System.err.println("Bozuk satir atlandi: " + satir);
                }
            }
        } catch (IOException e) {
            System.err.println("Ödünçler yüklenemedi: " + e.getMessage());
        }
    }

    private void talepleriYukle(OduncServisi oduncServisi) {
        //BeklemeTalebi nesnesi oluşturup dosyadanTalepEkle ile ilgili kuyruğa ekliyor
        //dosyada sıra korunduğu için kuyruk sırası da aynı kalıyor
        File dosya = dosya(TALEPLER_DOSYA);
        if (!dosya.exists()) {
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = br.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                try{
                String[] parca = satir.split(";");
                int talepId = Integer.parseInt(parca[0]);
                int uyeNo = Integer.parseInt(parca[1]);
                int kitapNo = Integer.parseInt(parca[2]);
                int kopyaNo = Integer.parseInt(parca[3]);

                BeklemeTalebi talep = new BeklemeTalebi(talepId, uyeNo, kitapNo, kopyaNo);
                oduncServisi.dosyadanTalepEkle(talep);
                } catch (RuntimeException hata) { // bozuk satir tum yuklemeyi durdurmasin
                    System.err.println("Bozuk satir atlandi: " + satir);
                }
            }
        } catch (IOException e) {
            System.err.println("Talepler yüklenemedi: " + e.getMessage());
        }
    }
}