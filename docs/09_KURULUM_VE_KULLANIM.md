# Kurulum ve kullanım rehberi

Bu rehber Vitrin'in kurulumu, kullanıcı rolleri, ürün fotoğrafları ve kalıcı veritabanının kullanımı içindir. Kullanıcı, ürün, sepet, sipariş ve fotoğraflar aynı veritabanında saklanır.

## 1. Projenin özellikleri ve demo hesapları

| Özellik | Nereden kullanılır? |
|---|---|
| Müşteri alışverişi | Mağaza, sepet, sipariş ve profil sayfaları |
| Ürün, kategori, stok ve sipariş yönetimi | Yönetim paneli |
| Kullanıcı hesabı ve rol yönetimi | Yönetim paneli → **Kullanıcılar & yetkiler** |
| Ürün fotoğrafı yükleme/değiştirme/kaldırma | Yönetim paneli → **Ürünler & stok** → ürün düzenleme |
| Veritabanı tabloları ve kayıt sayıları | Yönetim paneli → **Veritabanı & yedek** |
| Bütün verileri fotoğraflarla yedekleme | Veritabanı ekranındaki **Tam yedek indir** düğmesi |

| Rol | E-posta | Başlangıç şifresi |
|---|---|---|
| Süper admin | `superadmin@demo.com` | `SuperAdmin123!` |
| Yönetici | `admin@demo.com` | `Admin123!` |
| Müşteri | `musteri@demo.com` | `Musteri123!` |
| İkinci müşteri | `ikinci@demo.com` | `Musteri123!` |

Bu hesaplar boş veritabanında örnek verilerle birlikte hazırlanır. Bir şifre kullanıcı yönetiminden değiştirildiyse girişte değiştirilen şifre kullanılır; başlangıç işlemi şifreleri yeniden örnek değerlere döndürmez. Demo süper admin e-postası başka bir hesap tarafından kullanılıyorsa kurulum boş bir adres seçer ve kullanılacak adresi başlangıç terminalinde gösterir.

## 2. Kurulum ve çalıştırma

1. Proje ZIP'ini bir klasöre tamamen çıkarın.
2. `pom.xml` dosyasının bulunduğu proje kökünü belirleyin. İç içe klasörler varsa `pom.xml` içeren klasörü kullanın.
3. IntelliJ'de **☰ → File → Open** yolunu kullanın; **`pom.xml` dosyasını** seçip **Open as Project** ile açın.
4. **Project Structure → Project SDK** bölümünde bilgisayarınızdaki JDK 17, 21 veya 25 kurulumunu seçin. Maven'ın bağımlılıkları yüklemesini bekleyin.
5. `src/main/java/com/ekip/eticaret/EticaretApplication.java` dosyasını açın; `main` yanındaki **yeşil ▶ → Run** ile başlatın.
6. `Started EticaretApplication` mesajından sonra **http://localhost:8080** adresini açın. Siteyi kullanırken uygulama çalışmaya devam etmelidir.

İlk açılışta şema ve örnek veriler hazırlanır. Sonraki açılışlarda kayıtlar korunur. Çalışma dizini varsayılan olarak `pom.xml` dosyasının bulunduğu klasördür; `data/vitrin.mv.db` bu dizinde oluşur.

**Veriler boş görünüyorsa:** Aynı `data/` klasörünün kullanıldığını kontrol edin. IntelliJ'de **Run → Edit Configurations → Working directory** alanı proje kökü olmalıdır. Farklı çalışma dizini başka bir veri dosyası oluşturabilir. Verileri başka bilgisayara taşımadan önce uygulama içinden yedek alın veya uygulamayı durdurup `data/` klasörünü kopyalayın.

### Hazır JAR ile çalıştırma

Paketteki `baslat.bat`, Java 17–25 arasındaki uygun kurulumu otomatik arar. Windows'ta `JAVA_HOME`, PATH ve kullanıcı klasöründeki `.jdks` dizinini kontrol eder. Terminalde seçilen Java yolu görünür. Linux/macOS için `bash baslat.sh` kullanılır.

Gerekirse Windows PowerShell'de JDK yolunu yalnız o terminal için seçebilirsiniz. Aşağıdaki örnek yolu bilgisayarınızdaki gerçek JDK klasörüyle değiştirin:

```powershell
$env:VITRIN_JAVA_HOME = "C:\Java\jdk-21"
.\baslat.bat
```

Bu yöntem hazır JAR'ı çalıştırır. Kaynak kodunu değiştirdiğinizde IntelliJ'den çalıştırın veya JAR'ı yeniden derleyin; `calistir/vitrin.jar` kaynak düzenlenince kendiliğinden yenilenmez.

## 3. Süper admin nasıl kullanılır?

Giriş yaptıktan sonra **Yönetim paneli → Kullanıcılar & yetkiler** bölümünü açın.

- Yeni hesap oluştururken ad, e-posta, şifre ve rol bilgilerini belirleyin.
- Kullanıcıyı ad/e-posta, rol veya aktiflik durumuna göre filtreleyin.
- Kullanıcı detayından rolünü veya hesap durumunu değiştirin.
- Gerekirse yeni şifre belirleyin. Şifre değişikliği eski oturumları geçersizleştirir; yeni girişte yeni şifre kullanılır.
- Devre dışı bırakılan kullanıcı giriş yapamaz. Hesap fiziksel silinmediği için sipariş geçmişi korunur.

Süper admin normal yöneticinin ürün, fotoğraf, kategori, stok ve sipariş işlemlerini de kullanabilir. Normal yönetici kullanıcı/rol yönetimine ve veritabanı yedeğine erişemez. Müşteri bu iki yönetim alanına da giremez.

Kendi hesabınızın rolünü veya aktiflik durumunu değiştirme işlemi engellenir. Son aktif süper adminin kaybedilmesine yol açan değişiklik de reddedilir. Kendi şifrenizi değiştirebilirsiniz; işlemden sonra yeniden giriş yapmanız gerekir.

## 4. Bilgisayardan fotoğraf ekleme

1. Yönetici veya süper admin hesabıyla giriş yapın.
2. **Yönetim paneli → Ürünler & stok** bölümünü açın.
3. Mevcut üründe **Düzenle** seçin veya yeni ürün formunu açın.
4. Fotoğraf alanındaki **dosya seçme düğmesine** basıp bilgisayarınızdan JPG/JPEG veya PNG dosyası seçin.
5. Önizlemeyi kontrol edip ürün formunu kaydedin.
6. Mağaza ve ürün detayında fotoğrafı kontrol edin.

| Kural | Sınır |
|---|---|
| Dosya biçimi | Gerçek JPEG veya PNG |
| Dosya boyutu | En fazla 5 MiB, yani 5.242.880 bayt |
| Genişlik ve yükseklik | Her biri en fazla 6.000 piksel |
| Toplam piksel | En fazla 16.000.000 piksel |
| Bir üründeki fotoğraf | Bir tane; yenisi eskisinin yerini alır |

Fotoğraf zorunlu değildir; yüklenmeyen üründe mevcut simge gösterilir. Fotoğrafı kaldırma seçeneği ürünü silmez. Yeni fotoğraf seçmeden ürünün fiyatını veya stokunu güncellemek mevcut fotoğrafı korur. Geçersiz dosya seçilirse formdaki açıklamayı okuyup desteklenen bir fotoğraf seçin; tarayıcı güvenliği nedeniyle dosyanın yeniden seçilmesi gerekebilir.

Telefon fotoğrafınız HEIC/WebP biçimindeyse önce PNG veya JPEG olarak dışa aktarın. Çok büyük fotoğrafları boyutlandırıp tekrar seçin. Dosyanın uzantısını yalnızca yeniden adlandırmak biçimini dönüştürmez.

Fotoğraflar bilgisayarınızdaki seçilen dosyaya bağlantı olarak bırakılmaz. Veritabanına kopyalanır; özgün fotoğrafı başka yere taşımanız uygulamadaki fotoğrafı bozmaz. Başka bilgisayara geçerken yalnız kaynak kodu taşımak yüklediğiniz fotoğrafları taşımaz; veritabanı/yedek de aktarılmalıdır.

## 5. Veritabanı neden H2?

Proje yönergesinin **2–3. sayfaları** ilişkisel veritabanı kullanılmasını ve verilerin yeniden başlatmada korunmasını ister. **4. sayfa** veritabanı kurulum bilgisini teslim kapsamında ister. MySQL veya PostgreSQL kullanılması şart koşulmaz.

H2 bu uygulamada dosya modunda çalışan gerçek bir ilişkisel veritabanıdır. SQL tabloları, birincil/yabancı anahtarlar ve transaction'lar kullanılır. Ayrı bir sunucu kurulması gerekmez. Uygulama açıldığında şema hazırlanır; kayıtlar diske yazılır.

| Öğe | Konum / görev |
|---|---|
| Çalışan veritabanı | Proje çalışma dizininde `data/vitrin.mv.db` |
| Şema kaynağı | `src/main/resources/schema.sql` |
| İncelenebilir SQL kopyası | `database/kurulum.sql` |
| Bağlantı ayarları | `src/main/resources/application.properties` |
| Veri klasörünü seçme | İsteğe bağlı `VITRIN_DATA_DIR` ortam değişkeni; varsayılan `./data` |
| Başlangıç şema kontrolü | `config/DatabaseMigration.java` |
| Fotoğraflar | `product_images.image_data` BLOB alanı |
| Kullanıcı yönetim geçmişi | `user_management_log` |
| Şema kontrolü / kurulum işaretleri | `app_schema_versions` / `app_metadata` |

H2 web konsolu kapalıdır. Verileri göstermek için süper adminin **Veritabanı & yedek** ekranını kullanın. Burada tablolar, kayıt sayıları ve sayfalı önizlemeler bulunur. Şifre özetleri ve fotoğrafın ham baytları önizlemede gösterilmez. Rastgele SQL çalıştırma kutusu bulunmaz.

## 6. Veritabanını yedekleme

1. Süper adminle giriş yapın.
2. **Yönetim paneli → Veritabanı & yedek** bölümünü açın.
3. **Tam yedek indir** düğmesine basın ve ZIP dosyasını güvenli bir klasöre kaydedin.
4. ZIP içinde **`schema-data.sql`** ve **`README.txt`** bulunduğunu kontrol edin.

SQL yedeği tablo yapıları ve verilerle birlikte ürün fotoğraflarını da içerir. Ayrı bir fotoğraf klasörü yedeklemeniz gerekmez. Şifreler açık metin değildir, ancak yedek hesap bilgileri ve şifre özetlerini içerdiği için herkese açık GitHub deposuna yüklenmemelidir.

Alternatif tam dosya yedeği için uygulamayı normal biçimde durdurduktan sonra `data/` klasörünü kopyalayın. Çalışan veritabanı dosyasını kopyalamak yerine uygulama içi yedekleme kullanılmalıdır.

## 7. Yedeği geri yükleme

Geri yükleme, web ekranından çalışan veritabanının üzerine yapılmaz. Paketle gelen araç **yeni ve boş bir veritabanı hedefi** oluşturur. Böylece eski dosyanız korunur.

1. Uygulamayı durdurun.
2. Proje kökünde terminal açın. Yedek dosyanızın gerçek konumunu aşağıdaki örneğe yazın.
3. Windows PowerShell'de çalıştırın:

```powershell
.\database\geri-yukle.bat "C:\Yedekler\vitrin-yedek.zip" ".\data-geri-yuklenen\vitrin"
```

Linux/macOS için:

```bash
bash database/geri-yukle.sh "/tam/yol/vitrin-yedek.zip" "./data-geri-yuklenen/vitrin"
```

İkinci parametre veritabanının **temel yoludur**; sonuna `.mv.db` eklemeyin. Araç bu uzantıyı veritabanı motoruyla oluşturur. Örnekte sonuç `data-geri-yuklenen/vitrin.mv.db` dosyasıdır. Hedef dosya zaten varsa işlem durur; başka, yeni bir hedef adı seçin.

4. Araç başarılı sonuç verdikten sonra mevcut `data/` klasörünü `data-onceki` gibi başka bir adla koruyun.
5. Yeni bir `data/` klasörü oluşturun; geri yüklenen `vitrin.mv.db` dosyasını buraya kopyalayın.
6. Uygulamayı açın. Beklenen hesapların, siparişlerin ve fotoğrafların geldiğini kontrol edin. Doğrulamadan eski yedeği kaldırmayın.

Araç ZIP veya SQL girdi dosyası kabul eder; uygulamadan indirilen kendi ZIP yedeğinizi kullanın. ZIP içindeki açılmış SQL içeriği veya doğrudan SQL dosyası en fazla **1 GiB (1.073.741.824 bayt)** olabilir. Başarısız bir denemeden kalan hedef dosya otomatik silinmez; tekrar denemede yeni bir hedef yol seçilir. Veritabanı bağlantısında `DB_PASSWORD` ayarladıysanız geri yükleme ve sonraki uygulama çalıştırmasında bu değeri tutarlı kullanın. Varsayılan yerel proje ayarında veritabanı parolası boştur; bu, uygulama kullanıcılarının giriş şifrelerinden farklıdır.

## 8. Sunumda veritabanını gösterme sırası

1. Müşteri hesabıyla bir sipariş oluşturun.
2. Süper adminle veritabanı ekranını açın; `orders` ve `order_items` kayıtlarını gösterin.
3. Bir ürüne fotoğraf yükleyin; `product_images` kaydını ve ürün sayfasındaki görüntüyü gösterin.
4. Kullanıcı yönetiminde deneme hesabının rolünü değiştirin; yönetim kaydını gösterin.
5. Yedek ZIP'ini indirin.
6. Uygulamayı kapatıp yeniden açın; sipariş ve fotoğrafın korunduğunu gösterin.

Bu akış, ilişkisel veritabanı, kalıcılık, fotoğraf saklama ve rol ayrımını görünür biçimde anlatır. Yedeği geri yükleme denemesini sunumdan önce ayrı bir hedefte tamamlayın; sunum sırasında mevcut verileri değiştirmek gerekli değildir.
