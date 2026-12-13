# Vitrin

## E-Ticaret ve Sipariş Yönetim Sistemi — PRJ-5

Kırklareli Üniversitesi, Yazılım Mühendisliği 3. sınıf **Yazılım Mimarisi ve Tasarımı** dersi dönem projesi. Java ile geliştirilmiş, tarayıcıdan kullanılan, dizüstü bilgisayar odaklı bir mağaza ve sipariş yönetim uygulamasıdır.

Müşteri ürün arar, sepetini düzenler ve sipariş oluşturur. Yönetici ürün/kategori/stok işlemlerini ve sipariş durumlarını yönetir. Süper admin bunlara ek olarak kullanıcı hesaplarını, yetkileri ve veritabanı yedeklerini yönetir. Ürünlere bilgisayardan JPG/PNG fotoğraf yüklenebilir. İş kuralları servis katmanında uygulanır; veriler dosya tabanlı ilişkisel H2 veritabanında saklanır. Projede **Singleton, Factory Method, Observer, State, Strategy ve Template Method** desenleri ile **üç abstract class** bulunur.

**Sunum:** 14 Aralık 2026. Sunum saati ve GitHub depo bağlantısı ekip tarafından tamamlanacaktır.

## 1. Ekip

| Ad soyad | Öğrenci numarası | GitHub profili |
|---|---|---|
| Berathan Karaaslan | Ekip tarafından doldurulacak | Gerçek profil bağlantısı eklenecek |
| Eyüp Nergizka | Ekip tarafından doldurulacak | Gerçek profil bağlantısı eklenecek |
| Alperen Çoban | Ekip tarafından doldurulacak | Gerçek profil bağlantısı eklenecek |

**Teslimden önce bu alanları tamamlayın.** Yönerge, her öğrencinin GitHub hesabını ve izlenebilir katkısını istiyor. Önerilen iş bölümü gerçek katkı kaydı değildir; ekip çalışma ve GitHub adımları [ekip planında](docs/05_EKIP_GITHUB_PLANI.md) açıklanmıştır.

## 2. Özellikler

### Müşteri

- Kayıt, oturum açma, profil görüntüleme; ad, telefon ve adres güncelleme.
- Ürünleri ad, kategori, alt ve üst fiyat sınırına göre arama.
- Açıklama, fiyat, stok ve kategori bilgilerini içeren ürün detayı.
- Kalıcı sepete ekleme, adet değiştirme ve ürün çıkarma.
- Teslimat adresi, kart ödeme simülasyonu/kapıda ödeme ve kargo seçimi.
- Sipariş listesi, sipariş detayları, durum geçmişi ve uygulama içi bildirimler.
- **Oluşturuldu** veya **Onaylandı** durumundaki kendi siparişini iptal etme.

### Yönetici

- Ürün ve kategori oluşturma, listeleme, güncelleme, uygun kayıtları silme.
- Ürün ad/kategori filtresi, stok yönetimi, aktif/pasif ürün.
- Her ürüne bilgisayardan bir JPG/PNG fotoğraf yükleme, önizleme, değiştirme veya kaldırma. Fotoğraf eklenmeyen laptoplarda özgün, temsilî laptop görselleri; diğer ürünlerde simge gösterilir.
- Siparişleri müşteri adı/e-posta, tarih aralığı ve durumla filtreleme.
- İzin verilen durum geçişleriyle sipariş sürecini yönetme.
- Sipariş kalemlerini, ödeme bilgisini, teslimat adresini ve durum geçmişini inceleme.

### Süper admin

- Yöneticiye açık bütün ürün, kategori, stok ve sipariş işlemleri.
- Kullanıcıları listeleme/filtreleme, yeni hesap oluşturma, rol değiştirme, hesabı etkinleştirme veya devre dışı bırakma.
- Hesap şifresini yönetim ekranından yeniden belirleme; değişiklikten sonra eski oturumları geçersiz kılma.
- Kendi rolünü/aktifliğini değiştirme ve son aktif süper admini kaybetme girişimlerini engelleme.
- Kullanıcı yönetimi işlemlerinin kaydını tutma.
- Veritabanı tablolarını ve kayıt sayılarını inceleme; tüm verileri ve fotoğrafları içeren SQL yedeğini ZIP olarak indirme.

| İşlem | Müşteri | Yönetici | Süper admin |
|---|:---:|:---:|:---:|
| Mağaza / ürün detayını görüntüleme | ✓ | ✓ | ✓ |
| Kendi sepeti, siparişi ve profili | ✓ | — | — |
| Ürün, fotoğraf, kategori ve stok yönetimi | — | ✓ | ✓ |
| Bütün siparişleri yönetme | — | ✓ | ✓ |
| Kullanıcı rolü, hesap durumu ve şifre yönetimi | — | — | ✓ |
| Veritabanı tabloları ve yedek indirme | — | — | ✓ |

### Veri ve iş kuralları

- Siparişte stok düşer; yetersiz stok, pasif ürün ve boş sepet siparişi engeller.
- İptalde stok bir defa geri yüklenir. Teslim/iptal edilmiş sipariş tekrar işleme alınamaz.
- Fiyat ve toplamlar sunucuda `BigDecimal` ile hesaplanır.
- Sipariş kaleminde o andaki ürün adı ve birim fiyatı korunur. Sonraki ürün değişiklikleri eski sipariş bedelini değiştirmez.
- Checkout işlemi tek transaction'dır. Bir adım başarısızsa sipariş, stok, sepet, bildirim ve geçmiş değişiklikleri birlikte geri alınır.
- Tekrarlanan checkout gönderimi aynı müşteriye ikinci bir sipariş üretmez.
- Müşteri başka bir müşterinin siparişine veya yönetim işlemlerine erişemez.
- Şifreler BCrypt ile özetlenir; oturum ve CSRF koruması Spring Security tarafından uygulanır.

Ödeme ders projesi simülasyonudur. Gerçek kart bilgileri alınmaz ve gerçek tahsilat yapılmaz. Yorum/değerlendirme özelliği yönergede opsiyonel olduğundan kapsam dışındadır.

## 3. Kullanılan teknolojiler

| Bileşen | Seçim | Projedeki görevi |
|---|---|---|
| Dil | Java 17 derleme hedefi; JDK 17, 21 veya 25 | Backend ve nesne yönelimli tasarım |
| Uygulama çatısı | Spring Boot 3.5.16 | Yapılandırma, gömülü web sunucusu ve bileşen yönetimi |
| Web | Spring MVC + Thymeleaf | Controller'lar ve sunucuda oluşturulan HTML |
| Arayüz | HTML, CSS, küçük JavaScript yardımcıları | Türkçe, farklı ekran genişliklerine uyumlu arayüz |
| Güvenlik | Spring Security | Giriş/çıkış, rol kontrolü, BCrypt, CSRF |
| Veri erişimi | Spring JDBC / `JdbcTemplate` | Açık SQL sorguları ve parametreli veri erişimi |
| Veritabanı | H2, dosya modu | Ayrı veritabanı sunucusu kurmadan ilişkisel kalıcılık |
| Derleme | Maven Wrapper | Makinede ayrıca Maven kurmadan derleme |
| Doğrulama | Spring Boot Test, JUnit, Spring Security Test | İş kuralları ve erişim senaryoları |
| Diyagram | PlantUML; hazır SVG/PNG | Use-case, ER, class, sequence ve durum diyagramları |

Kesin bağımlılık listesi [pom.xml](pom.xml) içindedir. Node.js, npm, Docker veya MySQL kurulumu gerekmez. Teknolojiye ilişkin resmî kaynaklar [kaynakçada](docs/07_KAYNAKLAR.md) yer alır.

## 4. Hızlı çalıştırma — hazır paket

1. ZIP'i tamamen çıkarın. ZIP'in içinden çalıştırmayın.
2. Proje klasöründeki **`baslat.bat`** dosyasını Windows'ta açın. Linux/macOS için `bash baslat.sh` kullanın.
3. Başlatıcı Java 17–25 arasındaki uygun kurulumu arar; `JAVA_HOME`, PATH ve IntelliJ'in kullanıcı klasöründeki `.jdks` kurulumlarını kontrol eder. Sistem terminalindeki `java` hâlâ Java 11 olsa da uygun IntelliJ JDK'sı bulunursa onu kullanır. Seçilen Java yolu terminalde yazdırılır.
4. `Started EticaretApplication` mesajından sonra tarayıcıda **http://localhost:8080** adresini açın.

Uygun Java otomatik bulunamazsa `VITRIN_JAVA_HOME` ortam değişkeniyle mevcut JDK klasörünü seçebilirsiniz; ayrıntılar kurulum ve kullanım rehberindedir. Başlatıcı yalnız kendi çalıştırması için Java seçer, sistemdeki `JAVA_HOME` veya PATH değerini değiştirmez.

Alternatif olarak, terminaldeki `java -version` uygun sürümü gösteriyorsa proje kökünde doğrudan:

```bash
java -jar calistir/vitrin.jar
```

Hazır JAR uygulamanın bağımlılıklarını içerir. Java kuruluysa bu yöntemle ilk Maven indirmesine gerek kalmaz. **Kaynak kodu değiştirirseniz hazır JAR kendiliğinden güncellenmez**; aşağıdaki derleme adımıyla yeni `target/vitrin.jar` üretip onu çalıştırın.

Terminal açık kalmalıdır; pencereyi kapatırsanız sunucu durur. Durdurmak için terminalde `Ctrl+C` kullanın. Aynı veritabanı klasörünü kullanan uygulamayı aynı anda iki ayrı süreçte açmayın.

## 5. Kaynaktan çalıştırma

İlk derlemede Maven ve bağımlılıklar indirileceği için internet bağlantısı gerekir. Sonraki çalıştırmalar yerel önbelleği kullanabilir. Sunumdan önce ilk derlemeyi tamamlayın. Kaynaktan derlemede IntelliJ/Maven'ın kullandığı JDK da Java 17–25 olmalıdır; hazır paket başlatıcısının JDK seçimi terminaldeki Maven ayarını değiştirmez.

### Windows PowerShell

`pom.xml` bulunan klasörü açın:

```powershell
java -version
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
java -version
chmod +x mvnw
./mvnw spring-boot:run
```

Tarayıcı adresi yine **http://localhost:8080**.

### Test ve JAR üretimi

Windows:

```powershell
.\mvnw.cmd clean verify
java -jar target/vitrin.jar
```

Linux/macOS:

```bash
./mvnw clean verify
java -jar target/vitrin.jar
```

Yalnız testleri çalıştırmak için `clean verify` yerine `test` kullanın. Maven çıktısındaki test sonuçlarını kontrol edin. Test kaynakları `src/test/java` altındadır; manuel demo kontrolleri [test senaryolarında](docs/06_TEST_SENARYOLARI.md) listelenir.

Projede gerçekten çalıştırılan Java testleri, tarayıcı kontrolleri, kalıcılık ve veri bütünlüğü kontrolleri [doğrulama raporunda](docs/08_DOGRULAMA_RAPORU.md) belirtilir. Ortam ve sonuçları rapordaki kayıtla birlikte değerlendirin.

## 6. IntelliJ IDEA / VS Code

### IntelliJ IDEA

1. Sol üstteki **☰ → File → Open** ile doğrudan projenin **`pom.xml`** dosyasını seçin; **Open as Project** ile açın ve Maven yüklemesini bekleyin. ZIP klasörünün içinde aynı isimli ikinci klasör varsa `pom.xml` içteki klasördedir.
2. **Project Structure → Project SDK** alanında bilgisayarınızdaki JDK 17, 21 veya 25 kurulumunu seçin. Maven Runner JRE ayarı da bu JDK'yı kullanmalıdır.
3. `src/main/java/com/ekip/eticaret/EticaretApplication.java` dosyasını açın.
4. `main` metodunun yanındaki çalıştır düğmesine basın.
5. Çalışma dizininin proje kökü olduğuna dikkat edin; `data/` bu dizinin altında oluşur.

### VS Code

Klasörü açın. Java geliştirme eklentileri kuruluysa `EticaretApplication` sınıfını doğrudan çalıştırabilirsiniz. Eklentiden bağımsız olarak VS Code terminalinde Maven Wrapper komutlarını kullanmak da yeterlidir.

IDE ve terminali aynı anda uygulamayı başlatacak biçimde kullanmayın; 8080 portu meşgul olabilir.

## 7. Demo hesapları

Bu hesaplar **ilk boş veritabanı kurulurken** oluşturulur. Başlangıç verileri bir defa hazırlanır; uygulama yeniden başlatıldığında mevcut hesapların şifreleri ve mağaza verileri sıfırlanmaz:

| Rol | E-posta | Şifre |
|---|---|---|
| Süper admin | `superadmin@demo.com` | `SuperAdmin123!` |
| Yönetici | `admin@demo.com` | `Admin123!` |
| Müşteri | `musteri@demo.com` | `Musteri123!` |
| İkinci müşteri | `ikinci@demo.com` | `Musteri123!` |

İkinci müşteri, sipariş sahipliği kontrolünü göstermek içindir. Örnek katalogda üç kategori ve 12 dizüstü bilgisayar bulunur. HP Victus, Monster Abra/Tulpar, ASUS, Lenovo, Acer, MSI ve Casper ailelerinden temsilî modeller kullanılır; fiyat, stok ve varyantlar eğitim amaçlıdır. Önceden sipariş eklenmez; sunumda kendiniz oluşturabilirsiniz.

Müşteri, yönetici ve süper admini göstermek için ayrı tarayıcı profilleri/pencereleri kullanın; aynı profildeki iki normal sekme aynı oturumu paylaşır. Aynı tarayıcı oturumunda hesap değiştirirken önce çıkış yapın.

## 8. Veritabanı ve yapılandırma

Şema: [src/main/resources/schema.sql](src/main/resources/schema.sql). Yapılandırma: [src/main/resources/application.properties](src/main/resources/application.properties).

Varsayılan bağlantı:

```properties
spring.datasource.url=jdbc:h2:file:./data/vitrin;DB_CLOSE_ON_EXIT=FALSE;LOCK_TIMEOUT=10000
```

Veri dosyası varsayılan olarak uygulamanın çalıştırıldığı dizindeki **`data/vitrin.mv.db`** olur. `VITRIN_DATA_DIR` ortam değişkeni verilirse veri klasörü bu değerle seçilir. H2 gerçek bir ilişkisel veritabanıdır; kayıtlar bu dosyada kalıcı tutulur. Uygulamanın kapanıp açılması kayıtları silmez. Ürün fotoğrafları da `product_images.image_data` alanında BLOB olarak aynı veritabanına yazılır; ayrı fotoğraf klasörü yoktur.

Başlangıç bileşenleri veritabanı şemasını hazırlar ve gerekli alan/kısıtların bulunduğunu denetler. Hesaplarda rol, aktiflik ve oturum denetimi; ürünlerde kalıcı fotoğraf; kullanıcı yönetiminde denetim kayıtları bulunur. Şema kontrol kayıtları `app_schema_versions`, bir defalık demo kurulumu işaretleri `app_metadata` tablolarındadır. Uygulamanın yeniden başlatılması ürün, sepet ve siparişleri silmez.

**Yönetim paneli → Veritabanı & yedek** ekranı (`/superadmin/database`) tablo seçimi, kayıt sayıları, sayfalı kayıt önizlemesi ve yedek indirmeyi sağlar. Şifre özetleri ve fotoğraf baytları tablo önizlemesinde açık gösterilmez. SQL çalıştırma alanı yoktur; tablo seçimi sunucuda izin verilen listeyle sınırlıdır. H2 web konsolu kapalıdır.

Yeni bilgisayarda ayrı MySQL veya PostgreSQL kurulumu gerekmez. Şema uygulama tarafından otomatik hazırlanır; ayrıca okunabilir SQL kopyası `database/kurulum.sql` içindedir.

Sunucu yalnız yerel makineye (`127.0.0.1`) bağlanır. Bu paket yerel çalışma/sunum içindir. Port 8080 doluysa önce eski uygulamayı durdurun veya şu komutla farklı port kullanın:

```bash
java -jar calistir/vitrin.jar --server.port=8081
```

Bu durumda tarayıcı adresi `http://localhost:8081` olur.

**Veri yedeği:** Süper adminin Veritabanı ekranındaki yedek düğmesi, `schema-data.sql` ve `README.txt` içeren bir ZIP indirir. SQL yedeği fotoğrafları da içerir. Tam yedek hesapları ve şifre özetlerini de taşıdığından yalnız ekipte yetkili kişilerle paylaşın. Alternatif olarak uygulamayı durdurduktan sonra `data/` klasörünü kopyalayabilirsiniz.

**Kurulum, kullanım ve geri yükleme:** Adım adım anlatım [kurulum ve kullanım rehberindedir](docs/09_KURULUM_VE_KULLANIM.md). Verileri taşımadan veya geri yüklemeden önce `data/` klasörünü yedekleyin. Geri yükleme aracı mevcut veritabanının üstüne yazmaz; yeni bir hedef oluşturur.

## 9. Mimari ve desenler

İstekler güvenlik filtresinden geçer; controller formu alır, service yetki/iş kuralını uygular, repository SQL çalıştırır. Model kayıtları veriyi taşır, Thymeleaf sonucu gösterir. Ödeme, kargo, sipariş durumu ve olay yan etkileri ayrı desen sınıflarında tutulur.

| Desen | Gerçek sınıflar | Çözdüğü problem |
|---|---|---|
| Singleton | `ShopSettings` | Ortak mağaza kurallarının tek değişmez örneği |
| Factory Method | `PaymentFactory` → `CardPaymentFactory`, `CashOnDeliveryPaymentFactory` | Ödeme işlemcisi üretimini sipariş servisinden ayırma |
| Observer | `OrderEventPublisher`, `OrderObserver`, `HistoryObserver`, `NotificationObserver` | Sipariş olayından geçmiş ve müşteri bildirimi üretme |
| State | `OrderState` → altı durum sınıfı | Duruma göre yasal işlem ve geçişleri yönetme |
| Strategy | `ShippingCostStrategy` → `StandardShippingStrategy`, `ExpressShippingStrategy` | Kargo ücret algoritmasını değiştirebilme |
| Template Method | `PaymentProcessor` → `SimulatedCardPayment`, `CashOnDeliveryPayment` | Ortak ödeme adımlarını sabitleyip yönteme özgü adımı değiştirme |

Abstract class'lar: **`PaymentFactory`, `PaymentProcessor`, `OrderState`**. Her birinin gerçek somut alt sınıfları vardır. Ayrıntı ve sunum cümleleri [tasarım desenleri belgesindedir](docs/03_TASARIM_DESENLERI.md).

### Sipariş durumları

| Mevcut durum | İzin verilen sonraki durumlar |
|---|---|
| Oluşturuldu | Onaylandı, İptal Edildi |
| Onaylandı | Hazırlanıyor, İptal Edildi |
| Hazırlanıyor | Kargoya Verildi |
| Kargoya Verildi | Teslim Edildi |
| Teslim Edildi | Yok |
| İptal Edildi | Yok |

Müşteri sadece iptal işlemini, kendi uygun siparişinde yapabilir. Yönetici de aynı geçiş kurallarına tabidir. Hazırlanıyor ve sonrasındaki iptal yasağı bu projenin açık iş kuralıdır.

### Kargo

Standart kargo **49,90 TL**, ürün ara toplamı **50.000,00 TL ve üzerindeyse ücretsizdir**. Hızlı kargo ara toplamdan bağımsız **99,90 TL**'dir. Bunlar gerçek bir firmanın tarifesi değil, proje içi örnek iş kurallarıdır; `ShopSettings` içinden yönetilir.

## 10. Dosya düzeni

| Yol | İçerik |
|---|---|
| `src/main/java/com/ekip/eticaret/config` | Güvenlik, ilk demo verisi, Singleton |
| `controller` | Sayfa ve form uçları |
| `service` | Yetkilendirme, iş kuralları, transaction sınırları |
| `repository` | Parametreli SQL ve veri eşleme |
| `model` | Kullanıcı/ürün/sipariş kayıtları ve enum'lar |
| `pattern/payment` | Factory Method ve Template Method |
| `pattern/state` | Sipariş State deseni |
| `pattern/observer` | Olay yayınlama ve gözlemciler |
| `pattern/shipping` | Strategy deseni |
| `src/main/resources/templates` | Thymeleaf sayfaları |
| `src/main/resources/static` | CSS, JavaScript ve yerel görseller |
| `src/main/resources/schema.sql` | İlişkisel DB şeması |
| `src/test/java` | Otomatik doğrulama senaryoları |
| `docs/uml` | Düzenlenebilir PlantUML ve hazır diyagramlar |

## 11. Belgeler ve sunum

- [Proje raporu (PDF)](docs/Vitrin_Proje_Raporu.pdf)
- [PowerPoint sunumu (PPTX)](docs/Vitrin_Sunum.pptx)
- [Sunumun PDF sürümü](docs/Vitrin_Sunum.pdf)
- [Sunum ve kod rehberi (PDF)](docs/Vitrin_Sunum_ve_Kod_Rehberi.pdf)

- [Gereksinim matrisi — PDF sayfalarıyla](docs/01_GEREKSINIMLER.md)
- [Mimari, veritabanı ve iş kuralları](docs/02_MIMARI_VE_VERITABANI.md)
- [Altı desen ve üç abstract class](docs/03_TASARIM_DESENLERI.md)
- [Kod okuma, canlı sunum ve soru-cevap rehberi](docs/04_SUNUM_VE_KOD_REHBERI.md)
- [Üç kişilik iş bölümü, GitHub ve iki günlük plan](docs/05_EKIP_GITHUB_PLANI.md)
- [Manuel test senaryoları](docs/06_TEST_SENARYOLARI.md)
- [Kaynakça](docs/07_KAYNAKLAR.md)
- [Gerçek test sonuçları ve doğrulama raporu](docs/08_DOGRULAMA_RAPORU.md)
- [Kurulum, kullanım, fotoğraf ve veritabanı rehberi](docs/09_KURULUM_VE_KULLANIM.md)
- [UML diyagram dizini](docs/uml/README.md)

Yeni örnek ürünleri ekleyen katalog kurulumunun tekrar çalıştırılması kayıtları sıfırlamaz. Önceden kaydedilmiş siparişler korunurken önceki eğitim amaçlı demo ürünleri mağazada pasife alınır. Kullanıcının kendi eklediği ürünler değiştirilmez.

Yönerge uygulamanın canlı çalıştırılmasını ve bütün ekip üyelerinin projeyi açıklayabilmesini istiyor. PowerPoint zorunlu değil. Hazır kodun bulunması, bireysel kod okuma ve provanın yerine geçmez.

## 12. Sık karşılaşılan kurulum sorunları

| Sorun | Kontrol / çözüm |
|---|---|
| `java` komutu bulunamadı veya Java 11 görünüyor | Hazır paket için yeni `baslat.bat` uygun JDK'yı otomatik arar; kaynak derlemede IDE JDK'sını veya `JAVA_HOME`/PATH değerini kontrol edin |
| `UnsupportedClassVersionError` | Eski Java seçilmiş olabilir; yeni başlatıcının yazdırdığı Java yolunu veya IntelliJ SDK/Runner ayarını kontrol edin |
| `mvnw` izin hatası | Linux/macOS'ta `chmod +x mvnw` |
| Maven ilk indirmede hata | İnternet/proxy ayarını kontrol edin; hazır JAR ile sunumu açabilirsiniz |
| 8080 kullanımda | Önceki uygulamayı kapatın veya `--server.port=8081` kullanın |
| H2 dosyası kilitli | Aynı projeyi iki süreçte açmayın; eski Java sürecini normal biçimde durdurun |
| Değişiklik görünmüyor | Kaynağı düzenledikten sonra eski hazır JAR'ı değil yeni derlemeyi çalıştırın |
| Veriler yok gibi | Uygulamanın çalışma dizini değişmiş olabilir; aynı `data/` klasörünü kullandığınızı kontrol edin |
| Formdan sonra 403 | Oturum süresi dolmuş olabilir; yeniden giriş yapıp sayfayı yenileyin. CSRF korumasını kapatmayın |

## 13. Teslimde kalan ekip bilgileri

Üç GitHub profil URL'si, varsa istenen öğrenci numaraları, depo URL'si ve sunum saati ekip tarafından eklenmelidir. Proje bu bilgiler uydurulmadan hazırlanmıştır. GitHub'a yükleme ve ekip üyelerinin gerçek katkıları ayrıca tamamlanmalıdır.

## Mevcut verileri koruma

Eski proje klasöründeki ilişkisel veritabanı kayıtlarını yeni Vitrin adıyla çalıştırmak için [veri taşıma notuna](docs/10_VERI_TASIMA_NOTU.md) bakın. Kaynak dosyayı silmeden, yalnızca yedeklenmiş bir kopyayla çalışın.
