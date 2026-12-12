# VY-007 | Kütüphane Ödünç ve İade Takip Sistemi

## Proje Tanımı
Bu proje, kitapların, kütüphane üyelerinin ve ödünç işlemlerinin yönetildiği kapsamlı bir takip sistemidir. Sistem; kullanımda olan kitaplara gelen talepleri beklemeye alır, iadeleri ve geciken kitapları takip eder. Bir kitap iade edildiğinde kuyruktaki ilk üyeye ayrılır ve bekleme süreci adil bir şekilde yönetilir. Tüm veriler harici bir veritabanı kullanılmadan, RAM üzerinde yapılandırılmış dinamik veri yapılarıyla tutulmaktadır.

## Kullanılacak Teknolojiler
- **Programlama Dili:** Java
- **Kullanıcı Arayüzü (GUI):** Java FX / Swing (İlerleyen aşamalarda eklenecektir)

---

## Ekip Üyeleri, İş Bölümü ve Veri Yapısı Tercihleri

### 1. Sorgulama Modülü (Arama İşlemleri)
**Geliştirici:** Yusuf Şahin  
**Numarası:** 02250201089  
**Seçilen Veri Yapısı:** Karma Tablosu (kendi yazdığımız `KendiHashMap`, zincirleme yöntemiyle) ve Dinamik Dizi (`DinamikDizi`)  
**Sınıflar:** `KendiHashMap`, `HashDugumu`, `DinamikDizi`, `SorguSistemi`, `SorguPanel`, `SorguTest`

**1. Temel İşlevler ve Çalışma Mantığı**
- **Altı Arama Türü:** Kitap adına göre, yazara göre, üye numarasına göre, bir üyenin bütün ödünçleri, ödünç durumuna göre (üyede / iade edilmiş) ve iade tarihi geçmiş (geciken) ödünçler.
- **İndeksli Arama:** Kitap adı, yazar ve üye numarası için üç hash tablosu (indeks) tutulur. Bir yazarın birden fazla kitabı olabileceği için ad ve yazar tablolarının değeri `DinamikDizi<Kitap>`'tir; üye numarası tek olduğu için üye tablosunun değeri doğrudan `Uye`'dir.
- **Türkçe Harf Desteği:** Anahtarlar aramadan önce tek biçime getirilir: büyük/küçük harf ve fazla boşluk fark etmez, I/İ/ı/i harfleri aynı sayılır. Dönüşüm harf harf kendimiz yazdığımız `normalle` metoduyla yapılır; `toLowerCase()` bilgisayarın diline göre farklı sonuç verdiği için kullanılmaz. Böylece "ince memed" yazınca "İnce Memed", "SABAHATTIN ALI" yazınca "Sabahattin Ali" bulunur.
- **Güncel Kalma:** Kitap veya üye eklenip silindiğinde paneller `indeksleriYenile()` metodunu çağırır; tablolar listelerden yeniden kurulur, silinen kayıt aramada çıkmaz. Sorgulama sekmesine geçildiğinde de tablolar yenilenir ve son arama tekrarlanır.
- **Güvenli Sonuç:** Arama sonucu indeksteki dizinin kendisi değil kopyasıdır; sonucu kullanan kod diziyi değiştirse bile arama tablosu bozulmaz. Sonuç bulunamazsa `null` yerine boş dizi döner.

**2. Neden Bu Veri Yapıları Tercih Edildi?**
- **Karma Tablosu (HashMap) ile O(1) Arama:** Kütüphanede en sık yapılan işlem aramadır. Bütün listeyi baştan sona gezmek (O(n)) yerine anahtarın `hashCode` değerinden kutu numarası hesaplanır ve doğrudan o kutuya gidilir. Aynı kutuya düşen anahtarlar `HashDugumu` düğümleriyle zincir (bağlı liste) halinde tutulur. Kayıt sayısı kutu sayısının %75'ini geçince kutu sayısı ikiye katlanır ve düğümler yeniden dağıtılır (rehash); böylece zincirler kısa kalır ve arama ortalama O(1) olur. Aynı tablo, Faruk'un modülünde her kopyanın bekleme kuyruğunu kopya numarasıyla bulmak için de kullanılır (`KendiHashMap<Integer, Kuyruk>`).
- **Dinamik Dizi ile Çoklu Sonuç:** Arama sonuçlarının sayısı önceden bilinmez. `DinamikDizi` 8 kapasiteyle başlar, dolunca kapasitesini ikiye katlar; ekleme ortalama O(1), indeksle erişim O(1)'dir. Hazır `ArrayList` kullanılmamıştır.
- **Ödünç Aramalarında Liste Taraması:** Ödünç durumu ve gecikme her gün değiştiği için bunlar için indeks tutulmaz; ödünç listesi gezilerek her seferinde en güncel sonuç verilir (O(n)).

---

### 2. Kitap Yönetimi ve Üye Yönetimi
**Geliştirici:** Muhammed Yusuf Karataş  
**Numarası:** 02250201028  
**Seçilen Veri Yapısı:** Çift Yönlü Bağlı Liste (Doubly Linked List) — üyeler ve kitaplar için; her kitabın kopyaları için kitabın içinde tek yönlü kopya listesi  
**Sınıflar:** `Uye`, `UyeListesi`, `Kitap`, `KitapKopyasi`, `KitapListesi`, `UyePanel`, `KitapPanel`, `UyeKitapTest`

**1. Temel İşlevler ve Çalışma Mantığı**
- **Üye Kaydetme:** Yeni üye listenin sonuna eklenir. Üye numarası 0'dan büyük olmalı ve sistemde tek olmalıdır; ad soyad boş olamaz ve `;` karakteri içeremez (`;` kayıt dosyasında alan ayırıcıdır).
- **Kitap ve Kopya Ekleme:** Kitap numarası sistemde tektir; kitap adı ve yazar boş olamaz, `;` içeremez. Her kitabın fiziksel kopyaları kitabın içindeki kopya listesinde tutulur. Kopya numarası bütün sistemde tektir ve yeni kopya RAFTA durumunda başlar.
- **Silme Kuralları:** Elinde iade edilmemiş kitap olan üye silinemez. Kopyalarının hepsi rafta olmayan (ödünçte veya bir üyeye ayrılmış kopyası bulunan) kitap silinemez. Rafta olmayan kopya silinemez. Silinen düğümün önceki ve sonraki düğümleri birbirine bağlanır, ardından düğümün kendi bağlantıları temizlenir.
- **Üye Silmede Modüller Arası Temizlik:** Üye arayüzden silinirken ödünç modülünün `OduncServisi.uyeSil()` metodu kullanılır; böylece üyenin bekleme talepleri de silinir ve ona ayrılmış bir kopya varsa sıradaki üyeye geçer.
- **Diğer Modüllere Hizmet:** Ödünç modülü `uyeBul`, `kitapBul` ve `kopyaBul` ile kayıtları doğrular; sorgu ve dosya modülleri listeleri `getBas()` ile gezer; sıralama modülü `diziyeCevir()` ile listenin dizi kopyasını alır, böylece asıl liste bozulmaz.
- **Hata Yönetimi:** Kurala aykırı her işlemde Türkçe mesajlı `IllegalArgumentException` fırlatılır; Üyeler ve Kitaplar sekmeleri bu mesajı kullanıcıya pencere ile gösterir.

**2. Neden Çift Yönlü Bağlı Liste Tercih Edildi?**
- **Dinamik Bellek:** Harici bir veritabanı kullanılmadığı ve tüm veriler RAM'de tutulduğu için ekleme ve silme sıktır. Bağlı liste sabit boyutlu dizilerin aksine büyüyüp küçülebilir; silmede elemanları kaydırmak gerekmez.
- **Sona O(1) Ekleme:** Listenin `son` işaretçisi tutulduğu için yeni kayıt, listeyi baştan sona gezmeden doğrudan sona eklenir.
- **Kolay ve Güvenli Düğüm Kaldırma:** Silinecek düğüm bulunduktan sonra `onceki` bağı sayesinde önceki düğüm yeniden aranmadan düğüm O(1) sürede listeden koparılır (düğümü bulmak O(n)'dir). Baştaki, ortadaki ve sondaki düğüm silme durumları ayrı ayrı ele alınır.
- **İki Yönlü Gezinme:** Liste hem baştan sona hem sondan başa gezilebilir (`tersListele`).
- **Kopyalar İçin Tek Yönlü Liste:** Bir kitabın kopya sayısı azdır ve kopyalar yalnızca baştan gezilir; bu yüzden kopya listesi için tek yönlü bağ yeterlidir.
---

### 3. Ödünç Alma, İade İşlemleri ve Bekleme Sırası Yönetimi
**Geliştirici:** Muhammed Faruk Akkösem  
**Numarası:** 02250201080  
**Seçilen Veri Yapısı:** Kuyruk (Queue / FIFO) ve Ödünç Listesi (bağlı liste)  
**Sınıflar:** `Odunc`, `BeklemeTalebi`, `Kuyruk`, `OduncListesi`, `OduncServisi`, `OduncPanel`, `OduncTest`

**1. Temel İşlevler ve Çalışma Mantığı**
- **Ödünç Verme:** Üye ve kopya bulunur. Kopya ödünçteyse verilmez. Kopya iade sonrası sıradaki bir üyeye ayrılmışsa (AYRILDI) yalnızca o üyeye verilir; başka bir üye isterse hata mesajı gösterilir. İade tarihi bugünden önce olamaz. Ödünç kaydı oluşturulur, kopya ÖDÜNÇTE olur ve üyenin açık ödünç sayısı artar.
- **Bekleme Sırası:** Kopya raftaysa sıraya girilmez, doğrudan ödünç alınır. Ödünçte veya başkasına ayrılmış bir kopya için üye sıraya girer. Aynı üye aynı kopya için iki kez sıraya giremez; kopya zaten kendisindeyse veya kendisine ayrılmışsa da sıraya giremez. Üye sıradan vazgeçerse talebi kuyruğun ortasından da silinebilir.
- **İade Alma ve Hak Koruması:** İade edilen ödünç kaydı silinmez, "iade edildi" olarak listede kalır. Ardından kopyanın kuyruğuna bakılır: bekleyen üye varsa kopya ilk sıradaki üyeye ayrılır (AYRILDI), kuyruk boşsa kopya rafa döner. Kuyruktan çıkan üye bu arada silinmişse atlanır ve sıradakine geçilir.
- **Ayırma İptali:** Kopyanın ayrıldığı üye vazgeçerse kopya kuyruktaki bir sonraki üyeye geçer, kimse yoksa rafa döner.
- **Üye Silme Güvencesi:** Elinde iade edilmemiş kitap olan üye silinemez. Silinen üyenin bütün bekleme talepleri kuyruklardan temizlenir; ona ayrılmış bir kopya varsa sıradaki üyeye geçer. Böylece hiçbir kopya kilitli kalmaz.
- **Gecikme Takibi:** Kitap hâlâ üyedeyse ve son tarih geçtiyse ödünç gecikmiş sayılır.
- **Dosyadan Yükleme:** Program açılırken ödünç kayıtları ve bekleme talepleri dosyadan geri yüklenir; ödünç ve talep numaraları kaldığı yerden devam eder, kuyruk sırası korunur.

**2. Neden Bu Veri Yapıları Tercih Edildi?**
- **Kuyruk (FIFO) ile Adil Sıralama:** Proje şartnamesindeki *"İadede ilk bekleyen üyeye ayrılan kitap, başka üyeye verilmez"* kuralını en doğru sağlayan yapı kuyruktur. İlk başvuran üye her zaman ilk sırada çıkar. Kuyruk, hazır `Queue` sınıfı kullanılmadan `BeklemeTalebi` düğümleri birbirine bağlanarak yazılmıştır; sıraya ekleme ve sıradan çıkarma O(1)'dir.
- **Ödünç Listesi:** Bütün ödünç kayıtları (iade edilenler dahil) `OduncListesi` bağlı listesinde tutulur; yeni kayıt listenin sonuna O(1) sürede eklenir. Sıralama modülü için `diziyeCevir()` metodu kayıtları diziye kopyalar, asıl liste bozulmaz.
- **Kuyrukların Hash Tablosunda Tutulması:** Her kitap kopyasının ayrı bir bekleme kuyruğu vardır. Bu kuyruklar, Yusuf Şahin'in yazdığı `KendiHashMap<Integer, Kuyruk>` içinde **kopya numarasına** göre tutulur. Böylece kopya numarası verildiği anda o kopyanın kuyruğuna bütün listeyi gezmeden, ortalama tek adımda (O(1)) ulaşılır.

---

### 4. Sıralama, Dosya Kaydetme ve Sistemi Birleştirme
**Geliştirici:** Ömer Faruk Afşar  
**Numarası:** 02250201083  
**Seçilen Yöntem:** Dizi üzerinde üç farklı sıralama algoritması (Bubble Sort, Selection Sort, Insertion Sort)  
**Sınıflar:** `KutuphaneSiralama`, `DosyaIslemleri`, `Kutuphane`, `Main`, `AnaPencere`, `SiralamaPanel`, `SiralamaTest`

**1. Temel İşlevler ve Çalışma Mantığı**
- **Kitapları Ada Göre Sıralama (Bubble Sort):** Yan yana iki kitap karşılaştırılır, yanlış sıradaysa yer değiştirir. Hazır `compareTo` yerine kendi yazdığımız `metinKarsilastir` metodu kullanılır; Türkçe alfabe sırası (ç, ğ, ı, ö, ş, ü) korunur ve büyük/küçük harf fark etmez. Bir turda hiç yer değişmezse sıralama erken biter.
- **Kitapları Yayın Yılına Göre Sıralama (Selection Sort):** Her turda sıralanmamış kısımdaki en eski kitap bulunur ve o kısmın başına konur.
- **Ödünçleri İade Tarihine Göre Sıralama (Insertion Sort):** Dizinin sol tarafı sıralı kabul edilir, her yeni ödünç kaydı tarihine göre doğru yere yerleştirilir. Böylece iadesi en yakın (veya geciken) kayıtlar en üstte görünür.
- **Asıl Liste Bozulmaz:** Sıralama bağlı listenin kendisinde yapılmaz. `KitapListesi.diziyeCevir()` ve `OduncListesi.diziyeCevir()` ile listenin dizi kopyası alınır, sıralama bu dizide yapılır.
- **Dosyaya Kaydetme / Yükleme:** Program kapanırken bütün veriler beş metin dosyasına yazılır (`uyeler.txt`, `kitaplar.txt`, `kopyalar.txt`, `oduncler.txt`, `talepler.txt`); her satır bir kayıttır, alanlar `;` ile ayrılır. Program açılırken önce üyeler ve kitaplar, sonra kopyalar, en son ödünçler ve bekleme talepleri yüklenir; kopya durumu, kuyruk sırası ve numaralar kaldığı yerden devam eder. Bozuk bir satır yüklemeyi durdurmaz, atlanır.
- **Sistemi Birleştirme:** `Kutuphane` sınıfı bütün listeleri ve servisleri tek yerde oluşturur; `Main` sistemi kurar, dosyadan yükler ve `AnaPencere`'yi açar. Her modülün paneli aynı `Kutuphane` nesnesini alır, böylece bütün sekmeler aynı veri üzerinde çalışır.

**2. Neden Bu Yöntemler Tercih Edildi?**
- **Dizi Üzerinde Sıralama:** Sıralama algoritmaları indeksle erişime (`d[j]`, `d[j+1]`) dayanır; dizide bu O(1)'dir, bağlı listede ise her erişim O(n) olurdu. Ayrıca dizi kopyası sıralandığı için diğer modüllerin kullandığı asıl liste değişmez.
- **Üç Farklı Algoritma:** Bubble, Selection ve Insertion Sort'un üçü de O(n²)'dir ama farklı davranır: Bubble Sort zaten sıralı dizide erken çıkışla O(n)'e iner, Selection Sort en az yer değiştirmeyi yapar, Insertion Sort neredeyse sıralı veride (ödünçler genelde tarih sırasıyla eklenir) çok hızlıdır. Hepsi ek bellek kullanmadan yerinde (in-place) sıralar.
- **Metin Dosyası:** Harici veritabanı kullanılmaması şartına uygundur; dosyalar herhangi bir metin editörüyle açılıp kontrol edilebilir.

---

## Temel Sınıf ve Düğüm Yapıları (Taslak)

Veri yapılarımızın kod iskeleti ve temel sınıfların yapısı, her üyenin kendi kod katkısında (commit) detaylı olarak yer almaktadır.
