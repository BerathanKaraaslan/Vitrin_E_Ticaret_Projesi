# Vitrin veritabanı

Uygulama **H2 dosya veritabanı** kullanır. Normal çalıştırmada kayıtlar çalışma dizininin `data/vitrin.mv.db` dosyasında saklanır. Ürün fotoğrafları da bu dosyanın içindedir. Ayrı MySQL kurulumu veya elle veritabanı oluşturma gerekmez.

## Kurulum ve şema

Uygulama ilk başlatmada `src/main/resources/schema.sql` ile tabloları oluşturur. `DatabaseMigration` gerekli şema alanlarını ve kısıtlarını denetler, `DemoDataInitializer` örnek kayıtları ve ilk süper admini oluşturur. İkinci başlatmada veriler korunur.

- `kurulum.sql`: şemanın sunum ve inceleme için kopyası. Boş H2 veritabanına uygulanabilir; hesapları uygulamanın başlangıç bileşeni oluşturur. Tam kurulum için uygulamayı başlatın; başlangıç bileşenleri rol kısıtlarını denetler ve demo hesaplarını hazırlar.
- `ornek-sorgular.sql`: tablo ilişkilerini ve kayıtları inceleyen salt okunur sorgular.
- `../docs/uml/02_er.svg`: tüm tabloları ve alanları gösteren ER diyagramı.
- `../docs/09_KURULUM_VE_KULLANIM.md`: kurulum, kullanım ve geri yükleme rehberi.

10 iş tablosu ve 2 kurulum/şema kontrol tablosu vardır. İlişkiler birincil/yabancı anahtarlarla, miktar/fiyat/rol kuralları CHECK kısıtlarıyla korunur. İş akışları JDBC ve transaction kullanır.

## Ekrandan veritabanını inceleme

`superadmin@demo.com` / `SuperAdmin123!` ile giriş yapın; **Yönetim paneli → Veritabanı & yedek** sekmesini açın. Tablo kartları gerçek kayıt sayısını gösterir; sayfalı önizleme ve alan türleri incelenebilir. Şifre özetleri ve fotoğraf BLOB içeriği önizlemede gösterilmez. Ürün, sipariş ve hesap değişiklikleri ilgili iş ekranlarından yapılır.

## Yedekleme ve geri yükleme

**Tam yedek indir** düğmesi `schema-data.sql` ve `README.txt` içeren bir ZIP indirir. Hesaplar, siparişler ve fotoğraflar birlikte yedeklenir.

Önce uygulamayı durdurun. Mevcut `data` klasörünü koruyun. Proje kökünde terminal açarak:

```bat
database\geri-yukle.bat "C:\yedekler\vitrin-yedek.zip" ".\data-geri-yuklenen\vitrin"
```

Linux/macOS:

```sh
./database/geri-yukle.sh "/yedekler/vitrin-yedek.zip" "./data-geri-yuklenen/vitrin"
```

Girdi ZIP veya SQL olabilir; açılmış SQL içeriği en fazla **1 GiB (1.073.741.824 bayt)** olabilir. Uygulamanızdan aldığınız yedeği kullanın.

Hedef yol `.mv.db` uzantısı olmadan yazılır; araç dosyayı kendisi oluşturur. Mevcut hedef dosya varsa işlem reddedilir. Başarısız bir denemeden kalan hedef de otomatik silinmez; sonraki denemede yeni bir hedef kullanın.

Geri yüklenen dosyayı uygulama kapalıyken, eski dosyanın bir kopyasını saklayarak `data/vitrin.mv.db` konumuna alın; veya `VITRIN_DATA_DIR` ortam değişkenini yeni veri klasörüne ayarlayın. Uygulamayı yeniden başlatıp kayıtları kontrol edin.

Varsayılan H2 kullanıcısı `sa`; `DB_PASSWORD` tanımlı değilse veritabanı parolası boştur. Bu parola, web sitesindeki kullanıcı şifrelerinden ayrıdır. Web hesabı şifreleri BCrypt özeti olarak saklanır.

## Çalışma klasörü

`baslat.bat` ve `baslat.sh` proje kökünden çalışır. IntelliJ'de **Run → Edit Configurations → Working directory** alanı, `pom.xml` dosyasının bulunduğu klasör olmalıdır. Farklı çalışma dizini farklı `data` klasörü oluşturabilir. Gerçekte kullanılan tam dosya yolu süper adminin Veritabanı ekranında gösterilir.
