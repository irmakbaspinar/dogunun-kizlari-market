# Doğunun Kızları Market

**Mistisizm, Güzellik & Kampüs Butiği — Java + MySQL Tabanlı E-Ticaret ve Yönetim Otomasyonu**

![Java](https://img.shields.io/badge/Java-11%2B-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-mysql--connector--j%208.4.0-007396?style=flat-square)
![Frontend](https://img.shields.io/badge/Aray%C3%BCz-HTML5%20%2F%20CSS3%20%2F%20JS-E34F26?style=flat-square&logo=html5&logoColor=white)

---

## Proje Özeti

**Doğunun Kızları Market**, Bolu / kampüs temalı 50 özel ürünü (tılsımlar, iksirler, haplar, güzellik ve bakım ürünleri) barındıran, **Java gömülü HTTP sunucusu (`127.0.0.1:8766`)** ve **MySQL 8.0** veritabanı ile çalışan tam kapsamlı bir e-ticaret ve mağaza yönetim uygulamasıdır.

Harici bir web sunucusu veya karmaşık framework kurulumu gerektirmeden tek tıkla açılır; veriler güvenli biçimde **7 ilişkisel MySQL tablosunda** saklanır. MySQL yapılandırılmamışsa uygulama kesintisiz olarak yerel JSON yedek modunda da çalışmaya devam eder.

---

## Ekran Görüntüleri

### 1. Ana Sayfa & Günün Kombin Kampanyaları
Duyuru & flaş fırsat bandı, ürün kataloğuna hızlı erişim, Günün Şans Çarkı, DivaPass VIP girişi ve koşul ürünleri eklendiğinde otomatik %50 indirim uygulayan kombin kampanyaları.

![Ana Sayfa ve Kombin Kampanyaları](docs/screenshots/01-anasayfa-ve-kampanyalar.jpg)

### 2. DivaPass VIP Abonelik Paketleri
Ücretsiz kargo, ekstra sepet indirimi ve katlanan sadakat puanı sunan **DivaPass İnci**, **DivaPass Altın** ve **DivaPass Kraliyet** paketleri.

![DivaPass VIP Ayrıcalıklar Dünyası](docs/screenshots/02-divapass-vip.jpg)

### 3. Ürün Detay, Koleksiyon & Yarım Kalp Puanlama
Her ürün için detaylı açıklama, favorilere/koleksiyona ekleme, **yarım kalp hassasiyetli** değerlendirme sistemi ve canlı yorumlar.

![Ürün Detay ve Yorumlar](docs/screenshots/03-urun-detay-ve-yorumlar.jpg)

### 4. DivaBot Canlı Asistan
Kullanıcının ihtiyacına veya bütçesine göre (ör. *"Final ve vize haftası için ne önerirsin?"*, *"150 TL altı"*) anında ürün öneren, sepete ekleme kısayolları ve hızlı konu butonları sunan akıllı asistan.

![DivaBot Canlı Asistan](docs/screenshots/04-divabot-canli-asistan.jpg)

### 5. Yetkili Personel Paneli (Yönetim, Raporlama & POS)
Sipariş, kampanya, kupon, duyuru/flaş sayaç, iade talebi ve 50 ürünlük stok yönetiminin yanı sıra **Excel/CSV rapor indirme**, **saatlik yoğunluk ısı haritası**, yorum moderasyonu ve **Hızlı Kasa (POS)**.

![Yetkili Personel Paneli](docs/screenshots/05-yonetim-ve-pos-paneli.jpg)

---

## Öne Çıkan Özellikler

### Müşteri Arayüzü
- **50 Özel Ürünlük Katalog:** Kategori filtreleme, arama, ürün rozetleri, stok durumu ve puan gösterimi.
- **Kombin Kampanyaları & Kuponlar:** Koşul ürünleri sepete eklendiğinde otomatik %50 indirim, flaş indirim kuponları (ör. `BOLUKIS20`) ve hediye paketi/notu seçeneği.
- **DivaPass VIP Üyelik:** Aylık abonelik seviyeleri ile ücretsiz kargo, %10–%20 ek indirim ve 1.5×–3× sadakat puanı.
- **Oyunlaştırma & Etkileşim:** Günün Şans Çarkı, görev ödülleri, favoriler, özel koleksiyonlar ve yarım kalp hassasiyetli yorum/puanlama.
- **DivaBot Canlı Asistan:** Soru ve bütçe bazlı ürün önerileri, sipariş durumu ve kampanya rehberi.
- **Aydınlık / Karanlık Tema:** Tek tıkla tema geçişi ve tercihin kalıcı saklanması.

### Yetkili Personel Paneli
- **Sipariş & İade Yönetimi:** Sipariş durumlarını güncelleme ve iade taleplerini takip etme.
- **Kampanya, Kupon & Duyuru Yönetimi:** Flaş fırsat sayacı, kupon limitleri ve kombin kampanyalarını düzenleme.
- **Stok & Ürün Kontrolü:** 50 ürünlük envanter üzerinde fiyat/stok takibi ve güncelleme.
- **Üye & Yorum Moderasyonu:** Kayıtlı üyeler, DivaPass durumları, puan/cüzdan bakiyeleri ve ürün yorumları yönetimi.
- **Raporlama & Analitik:** Sipariş ve stok raporlarını **Excel/CSV** olarak dışa aktarma ve **Saatlik Yoğunluk Isı Haritası**.
- **Hızlı Kasa (POS):** Mağaza içi hızlı satış ekranı.

### Backend & Veritabanı
- **Gömülü Java HTTP Sunucusu:** JDK'nın yerleşik `com.sun.net.httpserver.HttpServer` sınıfı ile yalnızca `127.0.0.1:8766` üzerinde güvenli yayın.
- **MySQL 8.0 Entegrasyonu:** JDBC transaction güvenliği ile hem tam uygulama durumu (`uygulama_verisi`) hem de ilişkisel tablolar anlık senkronize tutulur.
- **Otomatik Yerel Yedek Modu:** MySQL bağlantısı yoksa veya geçici olarak kesilirse `~/DogununKizlariMarket/veri.json` üzerinden çalışmaya devam eder; MySQL açıldığında mevcut verileri otomatik aktarır.
- **Sağlık Kontrolü:** `http://127.0.0.1:8766/api/health` uç noktası aktif depolama modunu ve tablo satır sayılarını JSON olarak döner.

---

## Kullanılan Teknolojiler

| Katman | Teknoloji |
| --- | --- |
| Backend | Java 11+ (`HttpServer`, `java.sql` / JDBC) |
| Veritabanı | MySQL 8.0 (`utf8mb4_unicode_ci`) |
| JDBC Sürücüsü | `mysql-connector-j 8.4.0` (`lib/` altında hazır) |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Derleme / Çalıştırma | `BASLAT.bat`, `KAPAT.bat`, `baslat.sh`, Maven (`pom.xml`) |

---

## Proje Klasör Yapısı

```text
dogunun-kizlari-market/
├── src/
│   └── main/
│       ├── java/com/dogununkizlari/
│       │   ├── Main.java              # Gömülü HTTP sunucusu ve API uç noktaları
│       │   ├── DatabaseConfig.java    # MySQL ayarlarını dış dosyadan / env'den okur
│       │   ├── DatabaseManager.java   # JDBC bağlantısı, şema kurulumu ve CRUD işlemleri
│       │   └── SimpleJson.java        # Harici bağımlılıksız JSON çözümleyici
│       └── resources/
│           └── index.html             # Tek sayfa web arayüzü
├── database/
│   └── schema.sql                     # MySQL veritabanı ve tablo şeması
├── docs/
│   └── screenshots/                   # README ekran görüntüleri
├── lib/
│   └── mysql-connector-j-8.4.0.jar    # MySQL JDBC sürücüsü
├── config.properties.example          # Örnek MySQL ayar dosyası
├── pom.xml                            # Maven yapılandırması
├── BASLAT.bat                         # Windows derleme + başlatma scripti
├── KAPAT.bat                          # Windows kapatma scripti
├── baslat.sh                          # macOS / Linux başlatma scripti
├── .gitignore
└── README.md
```

---

## MySQL Veritabanı Şeması

`database/schema.sql` dosyası `dogunun_kizlari` veritabanını (`utf8mb4`) ve aşağıdaki **7 tabloyu** oluşturur:

| Tablo | Açıklama |
| --- | --- |
| `uygulama_verisi` | Uygulama durumunu anahtar-değer (JSON) olarak saklar |
| `urunler` | Ürün adı, kategori, fiyat, stok, puan, satış sayısı, rozet ve açıklama |
| `kullanicilar` | Kullanıcı profili, puan, cüzdan ve iletişim bilgileri *(düz metin şifre tutulmaz)* |
| `siparisler` | Sipariş özeti, ödeme yöntemi, kupon, toplam tutar, durum ve teslimat bilgisi |
| `siparis_kalemleri` | Siparişteki ürün satırları (`siparisler` tablosuna `FOREIGN KEY` ile bağlı) |
| `kuponlar` | Kupon kodu, indirim türü/değeri, minimum sepet ve kullanım sayacı |
| `kampanyalar` | Kampanya başlığı, indirim yüzdesi, ödül ürün ve aktiflik durumu |

---

## Kurulum ve Çalıştırma (Adım Adım)

### Gereksinimler
- **JDK 11 veya üstü** (`java` ve `javac` komutları PATH üzerinde tanımlı olmalı — [Adoptium JDK](https://adoptium.net))
- **MySQL Server 8.0** *(isteğe bağlı; kurulmazsa yerel JSON modunda çalışır)*

### 1. Projeyi İndirin
- **Git ile:**
  ```bash
  git clone https://github.com/KULLANICI_ADINIZ/dogunun-kizlari-market.git
  cd dogunun-kizlari-market
  ```
- **ZIP olarak:** GitHub sayfasında **`<> Code` → `Download ZIP`** seçeneğiyle indirip bir klasöre çıkartın.

### 2. MySQL Veritabanını Oluşturun
**MySQL Workbench** üzerinden `database/schema.sql` dosyasını açıp çalıştırın ya da terminalden:

```sql
SOURCE database/schema.sql;
```

### 3. Veritabanı Şifrenizi Ayarlayın
Proje klasöründeki `config.properties.example` dosyasını **`config.properties`** adıyla kopyalayın (veya aynı dosyayı `C:\Users\<KullaniciAdiniz>\DogununKizlariMarket\config.properties` konumuna kaydedin) ve kendi MySQL şifrenizi girin:

```properties
db.url=jdbc:mysql://localhost:3306/dogunun_kizlari?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Istanbul&characterEncoding=UTF-8
db.user=root
db.password=KENDI_MYSQL_SIFRENIZ
```

> **Alternatif:** Dosya oluşturmak yerine `DB_URL`, `DB_USER` ve `DB_PASSWORD` ortam değişkenlerini de kullanabilirsiniz.

### 4. Uygulamayı Başlatın ve Kapatın
- **Windows:**
  - Başlatmak için **`BASLAT.bat`** dosyasına çift tıklayın (otomatik derler, sunucuyu başlatır ve tarayıcıyı açar).
  - Kapatmak için **`KAPAT.bat`** dosyasına çift tıklayın veya konsol penceresinde `Ctrl + C` tuşlarına basın.
- **macOS / Linux:**
  ```bash
  sh baslat.sh
  ```
- **Maven ile (opsiyonel):**
  ```bash
  mvn clean package
  ```

Uygulama otomatik olarak **`http://127.0.0.1:8766`** adresinde açılır.

### 5. Çalışma Durumunu Kontrol Edin
Tarayıcıda şu adresi açarak MySQL bağlantısını ve tablo satır sayılarını doğrulayabilirsiniz:

```text
http://127.0.0.1:8766/api/health
```

---

## Sık Karşılaşılan Sorunlar

| Sorun | Çözüm |
| --- | --- |
| `javac bulunamadi` hatası | JRE yerine **JDK 11+** kurulu olduğundan ve `PATH` ortam değişkeninde `bin` klasörünün bulunduğundan emin olun. |
| `MySQL baglantisi kurulamadi` uyarısı | MySQL servisinin (`MySQL80`) çalıştığını ve `config.properties` içindeki kullanıcı/şifre bilgisinin doğru olduğunu kontrol edin. Uygulama bu durumda yerel JSON modunda çalışmaya devam eder. |
| `8766 numarali baglanti noktasi kullaniliyor` | Daha önce açık kalan bir kopyayı kapatmak için **`KAPAT.bat`** dosyasını çalıştırın. |
| Türkçe karakterler bozuk görünüyor | MySQL'de `database/schema.sql` dosyasının `utf8mb4` ile çalıştırıldığından emin olun. `BASLAT.bat` zaten `-encoding UTF-8` kullanır. |

---

## Güvenlik Notu

- Gerçek MySQL şifrenizi içeren **`config.properties`** ve kişisel veri barındırabilen **`veri.json` / `veri.yedek.json`** dosyaları `.gitignore` içindedir; **asla GitHub'a yüklemeyin**.
- Kaynak kodda sabitlenmiş (hardcoded) veritabanı şifresi bulunmaz.

---

## Geliştirici / Ders Bilgileri

## Geliştiriciler / Ders Bilgileri

- **Öğrenciler:**
  - Irmak ... (`Öğrenci No`) — [@mirmaaak](https://github.com/mirmaak)
  - Arkadaşının Adı Soyadı (`Öğrenci No`) — [@eylemkabakk](https://github.com/eylemkabakk)
