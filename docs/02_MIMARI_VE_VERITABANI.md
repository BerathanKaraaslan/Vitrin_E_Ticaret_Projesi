# Mimari, veritabanı ve iş kuralları

## 1. Amaç ve uygulama sınırı

Vitrin, müşteri alışverişi, yönetici mağaza yönetimi ve süper admin hesap/veritabanı yönetimini aynı Java web uygulamasında birleştirir. Kullanıcı tarayıcıyla yerel Spring Boot sunucusuna bağlanır. Sunucu HTML sayfalarını Thymeleaf ile üretir; iş kurallarını Java servisleri yürütür. İlişkisel veriler H2'nin dosya modunda saklanır.

Tek uygulama içinde katmanlar kullanılmıştır. Üç kişilik ders projesi için ayrı mikroservis, mesaj kuyruğu veya ayrı JavaScript uygulaması kurulmamıştır. Amaç, nesnelerin sorumluluklarını ve SQL ilişkilerini kod üzerinde açık biçimde gösterebilmektir. Teknoloji seçimi yönergenin Java tabanlı web ve ilişkisel veritabanı seçenekleriyle uyumludur (yönerge s.2–4).

## 2. Katmanlar ve sorumluluklar

| Katman / paket | Sorumluluk | Yapmaması gereken iş |
|---|---|---|
| `config` | Güvenlik, ilk örnek veriler, ortak mağaza kuralları | Sayfa içeriği oluşturmak |
| `controller` | HTTP isteğini alma, parametreleri modele aktarma, sayfa/yönlendirme seçme | Doğrudan SQL yazmak veya sipariş stok hesabını yönetmek |
| `service` | Kimlik/yetki, iş kuralları, transaction ve desenleri birlikte çalıştırma | HTML oluşturmak |
| `repository` | Parametreli SQL, ResultSet → model eşleme | Kullanıcının ekranına karar vermek |
| `model` | Veriyi taşıyan record'lar ve enum'lar | Veritabanı bağlantısı açmak |
| `pattern` | Ödeme, kargo, sipariş durumu ve olaylara özgü değişken davranışlar | Bütün uygulamayı tek sınıfta yönetmek |
| `templates` / `static` | Türkçe arayüz ve kullanıcı etkileşimi | Güvenilir fiyat veya kullanıcı rolü üretmek |

Bağımlılıklar constructor ile alınır. Örneğin `OrderService`, `OrderRepository` ve diğer servis/desen bileşenlerini constructor parametreleriyle edinir. Bu, sınıfın hangi nesnelere ihtiyaç duyduğunu görünür kılar. Spring bu bağımlılıkları bağlar.

`JdbcTemplate` kullanılması nedeniyle SQL sorguları repository'lerde açıkça okunabilir. Hibernate/JPA entity yaşam döngüsü bu projede yoktur. `UserAccount`, `Product` ve `OrderRecord` gibi Java record'ları veri taşıyan değişmez yapılardır; ORM entity'si olarak değerlendirilmemelidir.

## 3. İstek örneği: sepete ekleme

1. Müşteri ürün detayında adet seçip “Sepete ekle” formunu gönderir.
2. Spring Security oturum/rol ve CSRF kontrolünü yapar.
3. `CartController`, `CartService.add(productId, quantity)` çağırır.
4. Servis gerçek kullanıcıyı oturumdan bulur, müşteri rolünü doğrular ve kullanıcı/ürün satırlarını kilitler.
5. İstenen toplam adet, stok ve ürün aktifliği kontrol edilir.
6. `CartRepository`, o kullanıcı-ürün çiftinin miktarını ekler veya günceller.
7. Transaction tamamlanır; kullanıcıya sonuç mesajı ve sepet gösterilir.

Kullanıcı ID'si formdan alınmadığı için müşteri başka kullanıcı adına sepet yazamaz. Ürün fiyatı formdan kabul edilmediği için tarayıcıda değeri değiştirmek sunucudaki tutarı değiştirmez.

## 4. Veritabanı tabloları

Şemanın kaynak dosyası: `src/main/resources/schema.sql`; başlangıç bileşenleri gerekli tabloları ve alanları denetler. `database/kurulum.sql` şemanın incelenebilir kopyasıdır. Tam alan, tip, PK/FK ve ilişkiler [ER diyagramında](uml/02_er.svg) gösterilir.

| Tablo | Anahtar ve önemli kısıtlar | Görevi |
|---|---|---|
| `users` | PK `id`; UNIQUE `email`; role CUSTOMER/ADMIN/SUPER_ADMIN | İsim, iletişim, adres, BCrypt şifre özeti, rol, `active`, `auth_version` |
| `categories` | PK `id`; UNIQUE `name` | Kategori adı/açıklaması |
| `products` | PK `id`; FK `category_id`; price > 0, stock ≥ 0 | Ürün adı/açıklaması, fiyat, stok, aktiflik, simge |
| `product_images` | PK/FK `product_id`; ON DELETE CASCADE | Bir ürünün doğrulanmış JPG/PNG fotoğrafı, MIME türü, ad, boyutlar ve güncellenme zamanı |
| `cart_items` | Bileşik PK `(user_id, product_id)`; iki FK; adet 1–99 | Her müşterinin kalıcı sepeti |
| `orders` | PK `id`; FK `customer_id`; UNIQUE `(customer_id, checkout_token)` | Sipariş başlığı, adres, tutarlar, durum, ödeme/kargo bilgileri |
| `order_items` | PK `id`; FK `order_id`, `product_id`; UNIQUE `(order_id, product_id)` | Siparişte satın alınan ürün adı/fiyatı/adetinin anlık kopyası |
| `order_history` | PK `id`; FK `order_id`, `actor_id` | Önceki/yeni durum, işlemi yapan kişi ve zaman |
| `notifications` | PK `id`; FK `user_id`, `order_id` | Müşteriye olay mesajı, zaman ve okunma durumu |
| `user_management_log` | PK `id`; FK `actor_id`, `target_id` | Kullanıcı oluşturma, rol, aktiflik ve şifre işlemlerinin denetim kaydı |
| `app_schema_versions` | PK `version` | Şema hazırlama işleminin açıklaması ve zamanı |
| `app_metadata` | PK `meta_key` | Bir defalık demo geçişi gibi uygulama kurulum işaretleri |

Ödeme bilgisi tek siparişe ait olduğundan bu basit modelde `orders` üzerinde tutulur; ayrı ödeme tablosu yoktur. Gerçek tahsilat geçmişi/iade hareketleri gibi daha kapsamlı bir model bu teslimin kapsamında değildir. Aynı şekilde adres, sipariş üzerindeki metin kopyasıdır; ayrı adres defteri modülü bulunmaz.

### İlişkiler

- Bir kategori çok sayıda ürüne sahiptir; her ürün bir kategoriye bağlıdır.
- Bir ürünün sıfır veya bir fotoğrafı vardır; `product_images.product_id` hem PK hem FK olduğu için aynı ürüne ikinci fotoğraf satırı eklenemez.
- Kullanıcı yönetim kaydı işlemi yapan kullanıcıya ve değiştirilen hedef kullanıcıya ayrı FK ile bağlıdır.
- Kullanıcı ile ürün arasında sepet için çoktan çoğa ilişki vardır; `cart_items` bunu çözer.
- Bir müşteri çok sayıda sipariş verir; her sipariş tek müşteriye aittir.
- Bir sipariş birden fazla sipariş kalemi içerir; her kalem bir ürüne referans verir.
- Bir siparişin çok sayıda durum geçmişi ve bildirimi olabilir.
- Her geçmiş kaydı işlemi yapan kullanıcıya, her bildirim alıcı kullanıcıya bağlıdır.

### Sipariş anındaki değerlerin saklanması

`order_items.product_name` ve `unit_price` bilinçli kopyalardır. Örneğin müşteri 39.999,90 TL'ye HP Victus aldıktan sonra ürün 42.999,90 TL yapılırsa eski sipariş 39.999,90 TL olarak kalır. Bu kayıtlar güncel katalog bilgisinin yerine geçmez; gerçekleşmiş ticari işlemin anlık değerini saklar. Teslimat adresi de sipariş üzerinde kopyalanır; profil adresi sonradan değişse bile eski siparişin adresi değişmez.

Müşteri adı/e-posta görüntülemede `users` tablosundan okunur; ödeme tutarı/adres/ürün adı-fiyatı için yapılan tarihsel kopyalama müşteri adının da kopyalandığı anlamına gelmez.

## 5. Kalıcılık ve ilk açılış

H2 dosya yolu varsayılan olarak çalışma dizinine göre `data/vitrin.mv.db` olur; `VITRIN_DATA_DIR` ile başka bir veri klasörü seçilebilir. `schema.sql`, veritabanının tablolarını oluşturur. `DatabaseMigration`, gerekli alan ve rol kısıtlarını denetleyerek şemayı uygulamanın beklediği yapıya getirir. `app_schema_versions` şema hazırlama işlemini kaydeder. Mevcut kayıtlar yeniden oluşturulmaz veya silinmez.

`DemoDataInitializer`, boş veritabanında dört hesap, üç kategori ve on iki örnek laptop oluşturur. Süper admin kurulumu bir defa yapılır; `app_metadata` tablosundaki kurulum işareti bu işlemin her açılışta tekrarlanmasını engeller. Kullanıcıların değiştirdiği şifreler ve roller korunur.

Normal durdurma/yeniden başlatma veriyi silmez. Farklı klasörden çalıştırmak farklı `data/` yolu oluşturabilir; sunum sırasında çalışma dizininin proje kökü olduğuna dikkat edilmelidir. DB dosyasını yedeklerken uygulamayı kapatın. Çalışan DB dosyasını elle düzenlemeyin.

H2, JDBC ve ilişkisel kısıtları destekleyen bir veritabanıdır; bellek modu ile dosya modu farklı seçeneklerdir. Burada dosya modu seçilmiştir. Kaynak: [H2 Features](https://h2database.com/html/features.html), [Spring Boot SQL Databases](https://docs.spring.io/spring-boot/3.5/reference/data/sql.html).

## 6. Checkout: neden tek transaction?

Bir sipariş aynı anda stok, sipariş başlığı, sipariş kalemleri, sepet, geçmiş ve bildirimi etkiler. Bunların yalnız bir kısmının yazılması tutarsızlık yaratır. `OrderService.checkout` üzerindeki `@Transactional` bu değişiklikleri tek işleme bağlar.

Gerçek çalışma sırası:

1. Oturumdaki kullanıcının CUSTOMER olduğu doğrulanır; işlem anahtarı doğrulanır.
2. Müşteri satırı `FOR UPDATE` ile kilitlenir. Aynı müşterinin checkout ve sepet yazma işlemleri sıraya girer.
3. Aynı müşteri/checkout token ile daha önce sipariş oluşmuşsa onun numarası döner.
4. Adres ve ödeme/kargo seçimleri doğrulanır; boş sepet reddedilir.
5. Sepetteki ürünler ürün ID sırasıyla kilitlenir; sepet güncel fiyat/aktiflik/stoğuyla tekrar okunur.
6. Her satırın miktarı kontrol edilir. Koşullu SQL stok düşürür; ürün aktif değilse veya stok yetersizse işlem reddedilir.
7. Ara toplam ve seçilen kargo stratejisinin ücreti hesaplanır.
8. Seçilen fabrika ödeme işlemcisini üretir; Template Method ödeme simülasyonunu çalıştırır.
9. `orders` ve `order_items` yazılır; sepet temizlenir.
10. Oluşturuldu olayı yayınlanır; iki gözlemci geçmiş ve bildirimi yazar.
11. Hata yoksa transaction commit olur; sipariş numarası ekrana yönlendirilir.

Kart simülasyonu 8. adımda reddedilse bile 6. adımda azaltılan stoklar geri alınır. Observer'ın SQL yazımı başarısız olursa sipariş “başarılı” bırakılmaz. Projede dış ödeme/ağ çağrısı olmadığı için bütün yan etkiler aynı veritabanı transaction'ına katılır. Gerçek banka tahsilatı bu modele doğrudan eklenip rollback ile geri alınabilirmiş gibi varsayılamaz.

Spring'in annotation tabanlı transaction yönetimi servis bean'i üzerinden çağrıyla uygulanır. Kaynak: [Spring Framework — Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html). Bu projede `checkout`, `cancel` ve `changeStatus` controller'ın enjekte edilen servis nesnesine yaptığı çağrılardır.

## 7. Stok, yarışan istekler ve tekrar gönderim

`CatalogRepository.decreaseStock`, ürün stokunu yalnız ürün aktif ve `stock >= quantity` olduğunda düşürür. Güncellenen satır sayısı 1 değilse işlem başarısız sayılır. Bu kontrol ekranda gösterilen stok bilgisine güvenmekten daha sağlamdır; müşteri ekranı açıkken başka sipariş stok tüketmiş olabilir.

Ürün kilitlerinin ID sırasıyla alınması, iki farklı sepet aynı ürünleri farklı sıralarda içerdiğinde kilit çakışması riskini azaltır. Sipariş iptali ise sipariş satırını kilitler. Aynı sipariş iki kez iptal edilmek istenirse ikinci işlem iptal durumunu görür ve State tarafından reddedilir.

Checkout token, ödeme formundaki bir gönderimin kimliğidir. `orders` tablosundaki müşteri/token benzersizliği ve servis kontrolü, aynı formun tekrarlanmasını mevcut siparişe bağlar. Bu token **CSRF token'ı değildir**: CSRF isteğin oturuma aitliğini korur; checkout token aynı iş isteğinin ikinci kez işlenmesini önler.

## 8. İptal ve durum kuralları

| Durum | Yönetici eylemi | Müşteri eylemi |
|---|---|---|
| Oluşturuldu | Onayla veya iptal et | Kendi siparişini iptal et |
| Onaylandı | Hazırlamaya başla veya iptal et | Kendi siparişini iptal et |
| Hazırlanıyor | Kargoya ver | Görüntüle |
| Kargoya Verildi | Teslim edildi yap | Görüntüle |
| Teslim Edildi | Yeni geçiş yok | Görüntüle |
| İptal Edildi | Yeni geçiş yok | Görüntüle |

State nesnesi geçişe karar verir; servis DB yazımını, stok iadesini ve olay yayınlamayı yürütür. Kartla ödenmiş sipariş iptalinde ödeme açıklaması “İade edildi (simülasyon)” olur. Kapıda ödemede “Ödeme iptal edildi” olur. Kapıda ödemeli sipariş teslim edildiğinde “Tahsil edildi (simülasyon)” bilgisi yazılır. Gerçek para transferi gerçekleşmez.

## 9. Silme ve veri bütünlüğü

**Ürün:** Henüz sipariş kaleminde kullanılmayan ürün fiziksel olarak silinebilir; bağlı sepet satırları da temizlenir, varsa fotoğrafı FK üzerindeki ON DELETE CASCADE ile kaldırılır. Sipariş geçmişinde kullanılan ürünü silme isteği açıklayıcı mesajla reddedilir. Yönetici ürünü pasif yapabilir; eski sipariş korunur.

**Kategori:** Ürün içermeyen kategori silinebilir. Ürün içeriyorsa önce ürünlerin başka kategoriye taşınması veya uygun ürünlerin silinmesi gerekir. Foreign key kısıtı ayrıca ilişkisel bütünlüğü korur.

Bu nedenle “silme var” demek bütün kayıtları koşulsuz silmek demek değildir. Sunumda CRUD göstermek için yeni bir deneme kategorisi ve henüz siparişte kullanılmamış deneme ürünü oluşturup silin.

## 10. Güvenlik ve doğrulama

`SecurityConfig`, `/admin/**` yollarını ADMIN veya SUPER_ADMIN rolüne, `/superadmin/**` yollarını yalnız SUPER_ADMIN rolüne, sepet/checkout/profil gibi yolları CUSTOMER rolüne sınırlar. Servislerde `requireAdmin`, `requireSuperAdmin`, `requireCustomer` ve sipariş sahipliği kontrolleri yeniden yapılır. Yönetim menüsünün görünmemesi yalnızca arayüz kolaylığıdır; yetkilendirmenin asıl sınırı sunucudur.

Kayıt işlemi rol alanı kabul etmez; `users` tablosuna CUSTOMER yazılır. Profil güncellemesi kullanıcının rolünü, ID'sini veya giriş e-postasını değiştirmez. Giriş e-postası sabittir; isim, telefon ve adres düzenlenebilir.

Şifreler BCrypt ile özetlenir. Kullanıcı kayıt formunda en az 8 karakter ve BCrypt sınırına uygun en fazla 72 UTF-8 baytı kabul edilir. E-posta normalize edilir ve benzersizliği veritabanıyla da korunur. SQL değerleri sorguya birleştirilmez; parametre olarak verilir. Ekranda metinler Thymeleaf'in normal metin çıktısıyla gösterilir.

CSRF koruması kapatılmamıştır. POST formları koruma token'ını taşır; çıkış da POST işlemidir. Kaynak: [Spring Security CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html). Oturum süresi varsayılan 30 dakikadır; cookie HttpOnly ve SameSite=Lax ayarları kullanır.

### Hesap durumları ve oturumlar

`users.active=false` olan hesap yeni giriş yapamaz. Hesap rolü, aktifliği veya şifresi değiştirilince oturum yetkisinin eski haliyle devam etmesi engellenir. `auth_version` alanı, oturumdaki sürüm ile güncel kullanıcı kaydını karşılaştırmak için kullanılır; değişiklik sonraki istekte etkili olur. Başlangıçta bir kere okunmuş role sürekli güvenilmez.

Süper admin kendi rolünü veya aktifliğini değiştiremez. Son aktif süper admini devre dışı bırakma ya da alt role taşıma reddedilir; kontrol ve güncelleme aynı transaction/kilit sırası içinde yapılır. Hesaplar fiziksel silinmez, devre dışı bırakılabilir; sipariş ve denetim geçmişindeki kullanıcı bağlantıları korunur. `user_management_log` işlem türünü, aktörü, hedefi ve zamanını saklar; açık şifre kaydetmez.

## 11. Ürün fotoğraflarının akışı

1. Yönetici veya süper admin ürün formunda JPG/PNG dosyası seçer. Tarayıcı önizlemesi kullanıcıya seçimi gösterir.
2. Multipart form, normal ürün alanları ve fotoğrafı birlikte gönderir; CSRF ve yönetici yetkisi kontrol edilir.
3. Sunucu dosya boyutunu, gerçekten çözülebilen görüntü biçimini ve piksel sınırlarını doğrular. Yalnız dosya adına veya tarayıcının bildirdiği MIME türüne güvenmez.
4. JPEG/PNG görüntü yeniden kodlanır; fotoğraf baytları ve bilgileri `product_images` tablosuna yazılır.
5. Ürün bilgileri ve fotoğraf değişikliği aynı transaction içinde tamamlanır. Geçersiz fotoğraf kaydın yarım güncellenmesine yol açmaz.
6. Mağaza, detay ve yönetim görünümü fotoğrafı `/product-images/{productId}` üzerinden okur. Fotoğraf yoksa simge gösterilir.

`Product.hasImage` ve `CartItem.hasImage`, ilgili ürün için fotoğraf satırı bulunup bulunmadığını gösteren hesaplanan alanlardır. Repository sorgusundaki `EXISTS` sonucundan gelirler; `products` tablosunda ayrıca bir `has_image` sütunu tutulmaz.

Her üründe en fazla bir fotoğraf vardır. Sınırlar: dosya en fazla **5 MiB (5.242.880 bayt)**, genişlik/yükseklik ayrı ayrı en fazla **6.000 piksel**, toplam en fazla **16.000.000 piksel**. PNG ve JPEG desteklenir; SVG/HEIC/WebP kabul edilmez. Bir ürünün fotoğrafını kaldırmak ürünün kendisini silmez. Yeni dosya seçmeden ürün bilgilerini güncellemek mevcut fotoğrafı korur.

Bu boyuttaki yerel ders projesinde BLOB seçimi, fotoğraf ile ürün kaydını tek transaction ve tek yedekte tutmayı kolaylaştırır. Çok büyük kataloglarda ayrı nesne depolama ve dosya yaşam döngüsü yönetimi tercih edilebilir; bu proje böyle bir hizmete bağlı değildir.

## 12. Veritabanı yönetimi ve yedek

Süper admin `/superadmin/database` ekranından uygulamanın tablolarını, kayıt sayılarını ve sayfalı veri önizlemesini görür. Tablo adları sunucunun sabit izin listesinden seçilir; kullanıcı tarafından gönderilen tablo/SQL metni doğrudan çalıştırılmaz. Önizleme şifre özetlerini ve ham fotoğraf verisini göstermez.

CSRF korumalı yedek isteği bütün şema/veriyi içeren `schema-data.sql` ile açıklama dosyasını ZIP içinde indirir. SQL yedeğinde kullanıcılar, siparişler, fotoğraflar ve şema sürümleri bulunur. Yedek dosyası kimlik bilgileri ve şifre özetleri taşıdığı için erişimi yetkili ekiple sınırlı tutulmalıdır. Bu, veritabanı ekranındaki maskelenmiş gösterimden ayrı bir işlemdir.

Geri yükleme aracı en fazla 1 GiB SQL içeriğini **yeni ve boş bir hedefe** uygular; mevcut `.mv.db` dosyasının üzerine yazmayı reddeder. Uygulama durdurulur, geri yüklenen veritabanı doğrulanır ve mevcut veriler yedeklenerek kullanıma alınır. Kullanım adımları [09_KURULUM_VE_KULLANIM.md](09_KURULUM_VE_KULLANIM.md) dosyasındadır.

## 13. Sınırlar ve kapsam dışı işler

Bu proje yerel ders demosu için paketlenmiştir. Gerçek ödeme, SMS/e-posta gönderimi, gerçek kargo takibi, şifre sıfırlama e-postası, kupon, iade talebi yönetimi ve müşteri yorumları yoktur. Bildirimler uygulama içindedir; sayfa yenilendiğinde güncel kayıtlar görünür. H2 konsolu kapalıdır. Bu sınırlamalar zorunlu PRJ-5 gereksinimlerini ortadan kaldırmaz; yapılan kapsam kararlarını açıklar.
