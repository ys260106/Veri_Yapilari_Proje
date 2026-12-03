package kutuphane;
public class Kutuphane {
    //ilk üçü verileri tutan listeler sonraki üçü işlem yapan sınıflar
    private UyeListesi uyeler;
    private KitapListesi kitaplar;
    private OduncListesi oduncler;
    private OduncServisi oduncServisi;
    private SorguSistemi sorgu;
    private KutuphaneSiralama siralama;
    
    public Kutuphane(){
        //bunları ilk oluşturmanın sebebi servislerin bu listelere ihtiyaç duyması
        this.uyeler=new UyeListesi();
        this.kitaplar=new KitapListesi();
        this.oduncler=new OduncListesi();
        
        //OduncServisi ve SorguSistemi nesnelerini oluştururken az önce yaptığım listeleri parametre olarak verdim
        //böylece iki servis de aynı listeler üzerinde çalışıyor
        this.oduncServisi = new OduncServisi(this.uyeler, this.kitaplar, this.oduncler);
        this.sorgu = new SorguSistemi(this.kitaplar, this.uyeler, this.oduncler);
        //en son KutuphaneSiralama nesnesini oluşturdum bu sınıf kendi içinde veri tutmadığı için ona parametre vermem gerekmedi
        this.siralama = new KutuphaneSiralama();
        
    }
    //alanlar private olduğu için dışarıdan erişim için her alana bir getter yazdım
    public UyeListesi getUyeler(){
        return uyeler;
    }
    public KitapListesi getKitaplar(){
        return kitaplar;
    }
    public OduncListesi getOduncler(){
        return oduncler;
    }
    public OduncServisi getOduncServisi(){
        return oduncServisi;
    }

    public SorguSistemi getSorgu(){
        return sorgu;
    }

    public KutuphaneSiralama getSiralama(){
        return siralama;
    }
}
