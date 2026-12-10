package kutuphane;

public class HashDugumu<K, V> {
    public K anahtar;
    public V deger;
    public HashDugumu<K, V> sonraki;

    public HashDugumu(K anahtar, V deger) {
        this.anahtar = anahtar;
        this.deger = deger;
        this.sonraki = null;
    }
    
}
