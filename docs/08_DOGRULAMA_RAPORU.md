# Doğrulama raporu

**Proje:** Vitrin — E-Ticaret ve Sipariş Yönetim Sistemi (PRJ-5)  
**Tarih:** 12 Aralık 2026  
**Kapsam:** Kaynak kod derlemesi, gerçek servis/veritabanı testleri, HTTP güvenliği, tarayıcı kullanımı, kalıcı kayıtlar, şema uyumluluğu ve yedek geri yükleme.

## 1. Çalıştırılan otomatik testler

| Test grubu | Sayı | Sonuç |
|---|---:|---|
| `BusinessFlowTest` — gerçek JDBC/H2 ile iş kuralları | 21 | Başarılı |
| `WebSecurityTest` — MockMvc, Spring Security ve gerçek Thymeleaf | 7 | Başarılı |
| `SuperAdminTest` — roller, oturumlar ve hesap işlemleri | 10 | Başarılı |
| `ProductImageTest` — gerçek görüntü verisi, yetki ve transaction | 7 | Başarılı |
| `DatabaseManagementTest` — tablo görünümü, yedek ve geri yükleme | 4 | Başarılı |
| `DatabaseMigrationTest` — şema uyumluluğu ve kayıtların korunması | 1 | Başarılı |
| **Toplam** | **50** | **0 başarısız, 0 hata, 0 atlanan** |

Bu testler `src/test/java/com/ekip/eticaret` altında bulunur. Test veritabanları bellekte, geri yükleme hedefi ise testin geçici klasöründe oluşturulur; kullanıcının normal `data/vitrin.mv.db` dosyasına dokunulmaz. Normal uygulama **dosya modunda** H2 kullanır. Bellek içi test kullanılması, uygulamanın verileri bellekte tuttuğu anlamına gelmez.

Doğrulama derleyicisi OpenJDK 21.0.2; Java kaynak/bytecode hedefi **17**. Maven 3.9.9 ile `clean verify`, 50 test ve yürütülebilir JAR üretimi başarılıdır. Java 17 için proje derleme hedefi ve CI tanımı bulunur; yerel çalışma denemeleri Java 21 üzerinde yapılmıştır. Otomatik test sonuçları Linux ortamına aittir; Windows başlatıcısı ayrıca kaynak kod üzerinden incelenmiştir.

### İş kuralı testlerinin kapsadığı riskler

- Kayıtta BCrypt parola özeti, müşteri rolü ve tekrarlanan e-posta kontrolü.
- Profil değişikliğinin oturumdaki kullanıcıyla sınırlı olması.
- Ürün adı, kategori ve fiyat aralığının birlikte filtrelenmesi; pasif ürün koruması.
- Sepete ekleme, miktar güncelleme, çıkarma, geçersiz adetler ve sunucuda toplam hesabı.
- Sipariş, sipariş satırları, stok, sepet, geçmiş ve bildirimin birlikte değişmesi.
- Çok ürünlü siparişte yetersiz stok nedeniyle bütün işlemin geri alınması.
- Başarısız kart simülasyonunda stok ve sepetin korunması.
- Observer hata verdiğinde sipariş/geçmiş/bildirim/stok/sepet değişikliklerinin geri alınması.
- İptalin stoğu yalnızca bir kez iade etmesi.
- Durum atlamalarının ve son durumdan geri dönüşlerin engellenmesi.
- Başka müşterinin sipariş, detay, geçmiş, iptal ve bildirim işlemlerinin reddedilmesi.
- Yönetici servislerinin müşteri tarafından doğrudan çağrılmasının engellenmesi.
- Eski siparişte ürün adı, fiyatı ve teslimat adresi anlık görüntülerinin korunması.
- Sepetteyken pasifleştirilmiş ürünün satın alınamaması.
- Ürün/kategori CRUD ve ilişkili geçmiş kayıtlarının silinmeye karşı korunması.
- Singleton örneği ve standart/ekspres kargo stratejilerinin ücret kuralları.
- Boş sepet, boş adres ve tekrarlanan checkout token'ı.
- **İki eşzamanlı müşterinin son bir ürünü satın almaya çalışması:** yalnız biri başarılı; stok sıfırın altına düşmüyor.
- Yönetici sipariş filtreleri ve ters tarih aralığı doğrulaması.
- Kapıda ödemenin teslimattan önce ödenmiş sayılmaması.

### HTTP ve şablon testleri

Anonim giriş kısıtları, müşteri/yönetici/süper admin ayrımı, CSRF'siz POST reddi, doğru/yanlış parola, müşteri/yönetici/süper admin ekranlarının gerçek şablonlarla oluşturulması ve sipariş sahipliği denetlenmiştir.

### Hesap, fotoğraf ve veritabanı testleri

- Normal yönetici ve müşteri, kullanıcı yönetimine veya veritabanı yedeklerine erişemiyor; servisler HTTP dışındaki çağrılarda da yetki denetliyor.
- Kayıt isteğine rol alanı eklenmesi hesabı süper admin yapmıyor.
- Rol değiştirme, devre dışı bırakma ve şifre yenileme açık oturumu sonraki istekte geçersiz kılıyor.
- Kendi yetkisini/durumunu değiştirme reddediliyor. Eşzamanlı karşılıklı rol düşürmede aktif süper admin korunuyor.
- Fotoğrafın gerçekten JPEG/PNG olması, dosya ve piksel sınırları, sahte SVG ve bozuk dosya kontrolleri uygulanıyor.
- Yükleme, mevcut fotoğrafı koruma, değiştirme, kaldırma ve ürün silinince bağlı fotoğrafın silinmesi doğrulandı.
- Fotoğraf kaydında hata olduğunda ürün alanlarının güncellemesi geri alınıyor.
- Veritabanı önizlemesi yalnız izin listesindeki tabloları kabul ediyor; SQL eklenmiş tablo parametresi reddediliyor ve parola özetleri gösterilmiyor.
- Tam ZIP yedeği yeni bir H2 dosyasına geri yüklendi; kullanıcılar, ürünler, parola özetleri ve 12.500 baytlık BLOB örneği aynı kaldı.
- Geri yükleme mevcut hedef dosyanın üzerine yazmayı reddetti.
- Eksik hesap alanları ve dar rol kısıtı içeren test şeması uygulamayla uyumlu hale getirildi; kullanıcı, parola özeti, stok ve sepet korundu. Şema denetiminin tekrar çalışması kayıtları çoğaltmadı.

## 2. Gerçek tarayıcı doğrulaması

Yerel yürütülebilir JAR, Java 21 ile başlatıldı. Chromium **151.0.7922.34** üzerinde **42 alışveriş ve sipariş kontrolü** ile **73 hesap, fotoğraf ve veritabanı kontrolü**, toplam **115 tarayıcı kontrol noktası** başarıyla tamamlandı. Bu sayılar tarayıcı akışındaki kontrol noktalarıdır; 50 Java testinden ayrı değerlendirilir.

| Akış | Gözlenen sonuç |
|---|---|
| İlk açılış | 3 kategori ve 12 laptop görünür; ürün stokları ve kategori filtreleri çalışır |
| Kayıt → giriş → profil | Yeni hesap oluşturuldu, giriş yapıldı, profil güncellendi |
| Ürün filtreleri ve detay | Ad/kategori/fiyat birlikte çalıştı; doğru stok gösterildi |
| Sepet ve ödeme | Ürün eklendi; başarısız kart denemesinde sepet korundu; başarılı denemede sipariş oluştu |
| İptal | Müşteri uygun siparişi iptal etti; ürün stoğu önceki değerine döndü |
| Kargo ve kapıda ödeme | Ekspres seçiminde gösterilen toplam değişti; kapıda ödeme teslimat öncesi tahsil edilmiş gösterilmedi |
| Sahiplik | İkinci müşteri başka hesaba ait siparişte HTTP 403 aldı |
| Yönetici CRUD | Kategori ve ürün oluşturuldu; ürün düzenlendi/pasifleştirildi; kullanılmayan ürün ve boş kategori silindi |
| Mevcut ürün düzenleme | Başlangıç verisindeki ürün simgesi kaybolmadan korundu |
| Yönetici filtreleri | Müşteri, tarih ve durum birlikte kullanıldı |
| Durum geçişleri | Oluşturuldu → Onaylandı → Hazırlanıyor → Kargoya Verildi → Teslim Edildi akışı tamamlandı |
| Son durum koruması | Teslim edilmiş siparişte yeni durum seçenekleri ve müşteri iptal düğmesi yok |
| Observer bildirimi | Teslim durumuna ilişkin uygulama içi bildirim müşteride göründü |
| Masaüstü görünüm | 1440 px genişlikte katalog yatay taşma oluşturmadı |
| Dar ekran görünümü | 390 px genişlikte katalog, sepet, sipariş detayı ve yönetici ürün ekranında sayfa yatay taşması yok |
| Tarayıcı hataları | JavaScript hatası ve HTTP 500 gözlenmedi |

### Süper admin, fotoğraf ve veritabanı ekranları

| Akış | Gözlenen sonuç |
|---|---|
| Fotoğraf seçme | Yerel PNG seçildi; kaydetmeden önce gerçek dosya önizlendi |
| Fotoğraf kaydı | Multipart form ve CSRF ile kayıt; yönetici listesi, mağaza, detay ve sepette görüntü |
| Fotoğraf değişiklikleri | Dosya seçmeden koruma, JPEG ile değiştirme, kaldırma ve simgeye dönüş |
| Hesap oluşturma | Süper admin formundan yönetici oluşturuldu; yeni hesapla giriş yapıldı |
| Yetki güncelleme | Yönetici müşteriye dönüştürüldü; açık oturum kapandı; tekrar girişte yetkiler doğru |
| Hesap durumu | Devre dışı hesapla giriş reddedildi; etkinleştirildikten sonra giriş yapılabildi |
| Şifre yenileme | Eski şifre ve oturum geçersiz; yeni şifre çalışıyor |
| Rol sınırı | Normal yönetici kullanıcı ve veritabanı ekranlarında HTTP 403 aldı |
| Veritabanı | 12 tablo görünümü, gerçek sayılar, fotoğraf bilgileri ve gizlenmiş şifre özetleri |
| Yedek | Tarayıcıdan SQL ve README içeren tam ZIP indirildi |
| Dar ekran | 390 px mağaza, ürün, sepet, fotoğraf formu, kullanıcılar ve veritabanında sayfa yatay taşması yok |
| Yeniden başlatma | Yeni hesap, değişen rol/şifre, sepet ve fotoğraf bytes verisi korundu |

## 3. Kalıcı veri doğrulaması

Bu bölüm yalnız veritabanı URL'sine bakılarak kabul edilmemiş, **uygulama süreci durdurulup yeniden başlatılarak** denenmiştir:

1. Yeni müşteri kaydı açıldı ve profili güncellendi.
2. Bir sipariş iptal edildi, başka bir sipariş teslim edildi; sepete yeniden ürün eklendi.
3. Uygulama kapatıldı. `data/vitrin.mv.db` dosyasının oluştuğu doğrulandı.
4. Aynı çalışma dizininde uygulama tekrar başlatıldı.
5. Yeni müşteri hesabıyla yeniden giriş yapılabildi.
6. Güncel profil, iki siparişin son durumları, sepetteki ürün ve son stok miktarı değişmeden kaldı.

## 4. Veri bütünlüğü ve gerçek geri yükleme

Test veritabanında HTTP üzerinden müşteri profili değiştirildi, sipariş oluşturuldu ve sepete başka ürün eklendi. Uygulama kapatılıp H2 dosyasının bir kopyası saklandı. Şema uyumluluk işlemleri ve yeniden başlatma sırasında bu veri dosyasındaki kayıtların korunduğu doğrulandı.

**25 kontrol noktası başarılı:** Müşteri şifresi, profil, sipariş kalemleri, teslimat adresi ve sepet korundu; süper admin bir kez oluşturuldu. Kayıtlı ürüne fotoğraf yüklendi; süper admin şifresi değiştirildi. Süreç yeniden başlatıldığında değiştirilen şifre ve fotoğraf korundu.

Gerçek HTTP yedeği, teslim paketindeki `database/geri-yukle.sh` ve hazır JAR aracılığıyla **ayrı bir dosya veritabanına** geri yüklendi. Bu geri yüklenen dosyayla uygulama tekrar çalıştırıldı. Kayıtlı sipariş ve profil görüntülendi; güncel süper admin şifresiyle giriş yapıldı; fotoğraf SHA-256 özeti yükleme öncesiyle aynı bulundu. Aynı hedefe ikinci geri yükleme reddedildi ve mevcut dosyanın SHA-256 özeti değişmedi. Dört uygulama çalıştırmasının günlüklerinde ERROR bulunmadı.

## 5. Doğrulamanın sınırları

Bu sonuçlar yerel Linux test ortamına aittir. Ekip bilgisayarlarında IDE çalışma dizini ve 8080 portu için ilk çalıştırma kontrolü yapılmalıdır. Windows başlatıcısının Java 11'i eleme ve IntelliJ `.jdks` klasöründe Java 17–25 arama mantığı kaynak üzerinden incelendi; Windows üzerinde çalıştırıldığı iddia edilmemektedir. Linux/macOS betiklerinin shell sözdizimi kontrol edildi ve Linux geri yükleme betiği fiilen çalıştırıldı.

Gerçek ödeme sağlayıcısı, kargo firması veya e-posta servisi bağlanmamıştır. Ödeme ve tahsilat durumları simülasyon; bildirimler uygulama içidir. İnternete yayınlama ve GitHub hesabına yükleme bu doğrulamanın parçası değildir.

`06_TEST_SENARYOLARI.md` içindeki **80 manuel senaryo** ekip için kontrol listesidir; oradaki tüm maddelerin ayrıca elle çalıştırıldığı iddia edilmez. Yukarıda gerçekleştirilen kontroller ve Java test kaynakları fiilen doğrulanan kapsamı tanımlar.

## 6. Ekipte tekrar çalıştırma

Proje kökünde Windows PowerShell için:

```powershell
.\mvnw.cmd clean verify
```

Linux/macOS için:

```bash
./mvnw clean verify
```

Testler tamamlandığında `BUILD SUCCESS` ve test toplamlarını kontrol edin. Tarayıcı demosu için README ve sunum rehberindeki sırayı izleyin.


## Vitrin markası ve laptop kataloğu doğrulaması (14 Aralık 2026)

Yeni sürüm Java 17 hedefiyle `javac -parameters` kullanılarak derlenmiş, Spring Boot çalıştırılabilir JAR güncellenmiş ve H2 file mode üzerinde çalıştırılmıştır. Yerel HTTP kontrolünde ana sayfada 12 model görülmüştür; müşteri girişi, sepete ekleme, checkout, sipariş iptali, admin ve süper admin erişimi doğrulanmıştır. Bu doğrulama paketinin hazırlanabildiği ortamda Maven bağımlılık indirmesi kısıtlı olduğundan, 50 adet JUnit testinin tamamı bu değişiklikten sonra yeniden çalıştırılamamıştır. Sunumdan önce ekip `./mvnw clean verify` veya Windows'ta `.\mvnw.cmd clean verify` komutunu çalıştırıp sonucu kontrol etmelidir. Önceki test sonuçları eski örnek katalog üzerinden alınmıştır; yeni katalog doğrulaması bunların yerine otomatik test başarısı iddiası olarak sunulmamalıdır.
