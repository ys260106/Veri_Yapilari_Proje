package kutuphane;

public class KendiHashMap<K, V>  {
    // <K, V > yapısına gectım cunku bu sayede tek bır deger uzerınden 
    //degılde 3 farklı deger uzerıdne arama yapabılıcem artık
    private static final int VARSAYILAN_KAPASITE = 16;

    private HashDugumu<K, V>[] kutular;
    private int boyut;

    //bu ifadenın yazılma sebebı javanın eksın kuralı olan 
    //new HashDugumu<K, V>[16] gıbı bır ıfadeye ızın vermemesı 
    //derlenırken bu hatayı ekrana yazdırmamak ıcın bu komutu kullanıyrouz
    @SuppressWarnings("unchecked")
    public KendiHashMap() {
        this.kutular = (HashDugumu<K, V>[]) new HashDugumu[VARSAYILAN_KAPASITE];
        this.boyut = 0;
}
        //bu kısımda kalsık baglı liste taraması yapıyrouz
        //deger bulununca return ıle döner ancak yoksa while bıtımınde
        //yenı bır dugum eklerız
public void put(K anahtar, V deger) {
        int index = indexBul(anahtar);
        HashDugumu<K, V> mevcut = kutular[index];

       
        while (mevcut != null) {
            if (mevcut.anahtar.equals(anahtar)) {
                mevcut.deger = deger;
                return;
            }
            mevcut = mevcut.sonraki;
        }

        HashDugumu<K, V> yeni = new HashDugumu<>(anahtar, deger);
        yeni.sonraki = kutular[index];
        kutular[index] = yeni;
        boyut++;
    }

    //burda ise arama yapıyrouz index numarasına gore sıralama syesınde
    //dırek ılgıleı olan 16 kutudan bırsıne atlarız 
    //bu sayede en kötü durumda 1o bin değil 625 bağlı liste aramsı yaparız

    public V get(K anahtar) {
        if (anahtar == null) {
            return null;
        }
        int index = indexBul(anahtar);
        HashDugumu<K, V> mevcut = kutular[index];

        while (mevcut != null) {
            if (mevcut.anahtar.equals(anahtar)) {
                return mevcut.deger;
            }
            mevcut = mevcut.sonraki;
        }
        return null;
    }

    //bu kısımda zincirden düğüm kopartıyoruz
    //bızım HashDugumu tek yönlü bir bağlı listedir bu yüzden 
    //bir düğümü aradan kopartmak ıcın bir önceki dugumun sonrakı okunu
    //silinen düğümün sonrakı okuna bağlamamız gerekır
    public V remove(K anahtar) {
        if (anahtar == null) {
            return null;
        }
        int index = indexBul(anahtar);
        HashDugumu<K, V> mevcut = kutular[index];
        HashDugumu<K, V> onceki = null;

        while (mevcut != null) {
            if (mevcut.anahtar.equals(anahtar)) {
                if (onceki == null) {
                    kutular[index] = mevcut.sonraki;
                } else {
                    onceki.sonraki = mevcut.sonraki;
                }
                boyut--;
                return mevcut.deger;
            }
            onceki = mevcut;
            mevcut = mevcut.sonraki;
        }
        return null;
    }
    //get ıle nerdeyse tamamen aynı ancak get aranan degerı bulunca v yi dondurur
    // bu ise sadece true yanı var der o kadar
    public boolean containsKey(K anahtar) {
        if (anahtar == null) {
            return false;
        }
        int index = indexBul(anahtar);
        HashDugumu<K, V> mevcut = kutular[index];

        while (mevcut != null) {
            if (mevcut.anahtar.equals(anahtar)) {
                return true;
            }
            mevcut = mevcut.sonraki;
        }
        return false;
    }

    public int getBoyut() {
        return boyut;
    }
    //bu metod girilen anahtarın indexini bulur
    private int indexBul(K anahtar) {
        if (anahtar == null) {
            throw new IllegalArgumentException("Hash anahtarı null olamaz.");
        }
        return (anahtar.hashCode() & 0x7fffffff) % kutular.length;
    }

    @SuppressWarnings("unchecked")
    public void temizle() {
        this.kutular = (HashDugumu<K, V>[]) new HashDugumu[VARSAYILAN_KAPASITE];
        this.boyut = 0;
    }
}

