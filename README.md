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
**Seçilen Veri Yapısı:** Karma Tablosu (HashMap) ve Dinamik Dizi (ArrayList)  

**1. Temel İşlevler ve Çalışma Mantığı**
- **Hızlı Sorgulama:** Kitap adı, yazar veya üye numarası girilerek sistemdeki ilgili kayıtların anında ekrana getirilmesi.
- **Çoklu Sonuç ve Durum Sorgulama:** Yazar aramalarında o yazara ait tüm kitapların, ayrıca ödünç durumu ve iade tarihi geçmiş (geciken) işlemlerin gruplanarak listelenmesi.

**2. Neden Karma Tablosu (HashMap) ve ArrayList Tercih Edildi?**
- **O(1) Arama Performansı:** Kütüphane sisteminde en sık başvurulan işlem aramadır. Binlerce kayıt arasında lineer arama döngüsü kurup O(N) sürede aramak yerine, Anahtar-Değer (Key-Value) yapısıyla çalışan HashMap tercih edilmiştir. Bu sayede arama karmaşıklığı kayıt sayısından bağımsız olarak O(1) (sabit zaman) seviyesine inmiştir. 
- **Çoklu Sonuç Yönetimi:** Bir yazarın birden fazla kitabı olabileceği için HashMap değerleri `ArrayList` olarak tutulmuş, böylece arama motorunun esnek ve dinamik bir şekilde birden fazla sonuç döndürmesi sağlanmıştır.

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

### 4. Sıralama Modülü (Kitap ve Ödünç Sıralama İşlemleri)
**Geliştirici:** Ömer Faruk Afşar  
**Numarası:** 02250201083  
**Seçilen Yöntem ve Veri Yapısı:** Çift Yönlü Bağlı Liste Üzerinde Sıralama Algoritmaları (Bubble Sort / Karşılaştırma Mantığı)  

**1. Temel İşlevler ve Çalışma Mantığı**
- **Kitapları Ada Göre Sıralama:** Sistemdeki kitap koleksiyonunun başlıkları (String değerler), alfabetik sıraya göre (`compareTo` metodu yardımıyla) karşılaştırılarak yeniden düzenlenir.
- **Kitapları Yayın Yılına Göre Sıralama:** Kitapların yayın yılı verileri (int değerler) sayısal büyüklüklerine göre kıyaslanarak kronolojik düzene sokulur.
- **Ödünçleri İade Tarihine Göre Sıralama:** Ödünç işlemlerine ait iade tarihleri taranarak sıralama yapılır; böylece yaklaşan veya geciken iadelerin takibi optimize edilir.

**2. Neden Bu Yöntem Tercih Edildi?**
- **Bellek Üzerinde Dinamik Uyum:** Harici bir SQL veritabanı olmaksızın RAM üzerinde çalışan Çift Yönlü Bağlı Liste (Doubly Linked List) yapısıyla tam uyumlu çalışacak şekilde tasarlanmıştır. İleri ve geri yönlü işaretçiler (`next` ve `prev`) sayesinde veri düğümleri arasında gezinmek ve sıralama algoritmalarını (yer değiştirme) uygulamak son derece pratiktir.

---

## Temel Sınıf ve Düğüm Yapıları (Taslak)

Veri yapılarımızın kod iskeleti ve temel sınıfların yapısı, her üyenin kendi kod katkısında (commit) detaylı olarak yer almaktadır.
