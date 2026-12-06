package kutuphane;

//bu kısımda eleman geldıkce kendılıgınden buyuyecek bır dınamık dizi oluşturuyoruz
public class DinamikDizi<T> {
    private static final int BASLANGIC_KAPASITESI = 8;

    private Object[] elemanlar;
    private int boyut;

    public DinamikDizi() {
        this.elemanlar = new Object[BASLANGIC_KAPASITESI];
        this.boyut = 0;
 }
public void ekle(T eleman) {
        if (boyut == elemanlar.length) {
            buyut();
        }
        elemanlar[boyut] = eleman;
        boyut++;
    }

    //burda  büyütme yaparken +1 degılde ıkı katına cıkartıyrouz 
    //amaç her buyutmede yapılan dızıyı kopyalam işleını mımumumdda tutmak 
    private void buyut() {
        Object[] yeniDizi = new Object[elemanlar.length * 2];
        for (int i = 0; i < boyut; i++) {
            yeniDizi[i] = elemanlar[i];
        }
        elemanlar = yeniDizi;
    }

    //bu metodun amacı dinamık dızı ıcındekı i numaralı elemanı 
    //alıp gercek türüne dönüştürererk dşarıya vermesi
    @SuppressWarnings("unchecked")
    public T get(int i) {
        if (i < 0 || i >= boyut) {
            throw new IndexOutOfBoundsException("Geçersiz dizi indeksi: " + i);
        }
        //burda dönüşüm yapıyorurz cunku yukarıda java kurlları geregı 
        // nesnelerı Object[] olarak tanımladık ama bızım dışarıya 
        //belirledigimiz tür olan kitap ı aktarmamzı lazım 
        //o yüzden aşagıdakı gıbı atıyoruz ve burda hata almamak ıcın hata baskılama kdunu yazıyoruz

        return (T) elemanlar[i];
    }

    public int getBoyut() {
        return boyut;
    }
}


