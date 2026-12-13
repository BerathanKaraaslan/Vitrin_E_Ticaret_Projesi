# Kod okuma, canlı sunum ve soru-cevap rehberi

Bu rehber, kodu ezberletmek yerine hangi sınıfın hangi işi yaptığını açıklayabilmeniz için hazırlandı. Üç öğrencinin de projenin genelini bilmesi yönergenin açık şartıdır (s.2, 4, 13). Aşağıdaki görev dağılımı öneridir; bir kişinin diğer alanları hiç öğrenmemesi anlamına gelmez.

## 1. Projeyi 30 saniyede anlatma

“Vitrin, müşterinin HP Victus ve Monster gibi dizüstü bilgisayarları arayıp sepete eklediği ve sipariş verdiği; yöneticinin ürün, fotoğraf, kategori, stok ve sipariş durumlarını yönettiği Java web uygulamasıdır. Süper admin kullanıcı yetkilerini ve veritabanı yedeklerini yönetir. Spring Boot, Thymeleaf, Spring Security ve JDBC kullandık. Verileri H2'nin dosya modunda saklıyoruz. Altı tasarım deseni; Singleton, Factory Method, Observer, State, Strategy ve Template Method. Sipariş ve stok işlemlerini transaction içinde yürütüyoruz.”

Bu açıklamayı sözcüğü sözcüğüne ezberlemek yerine, her cümlesinin karşılığını kodda gösterebilin.

## 2. İlk kod okuma sırası

| Sıra | Açılacak dosya/paket | Cevaplanacak soru |
|---|---|---|
| 1 | `EticaretApplication.java` | Uygulama nereden başlıyor? |
| 2 | `application.properties` | Port, çalışma adresi, veritabanı nerede? |
| 3 | `schema.sql` | İş tabloları ve şema geçişi tabloları nasıl bağlı? |
| 4 | `model/Product.java`, `CartItem.java`, `OrderRecord.java` | Bir ürün/sepet/sipariş hangi alanları taşır? |
| 5 | `controller/StoreController.java` ve `service/CatalogService.java` | Bir ürün filtresi hangi katmanlardan geçiyor? |
| 6 | `repository/CatalogRepository.java` | Parametreli SQL ve RowMapper ne yapıyor? |
| 7 | `controller/CartController.java` ve `service/CartService.java` | Ekleme/güncelleme ve checkout nasıl başlıyor? |
| 8 | `service/OrderService.java` | Siparişin bütün adımları hangi sırada? |
| 9 | `pattern/payment`, `shipping`, `observer`, `state` | Değişen davranışlar hangi sınıflara ayrılmış? |
| 10 | `config/SecurityConfig.java`, `service/UserService.java` | Üç rol, hesap aktifliği ve sahiplik nerede kontrol ediliyor? |
| 11 | `service/SuperAdminService.java` | Rol/şifre değişimi ve son süper admin koruması nasıl çalışıyor? |
| 12 | `service/ProductImageService.java`, `repository/ProductImageRepository.java` | Fotoğraf gerçek bir görüntü olarak nasıl doğrulanıp BLOB olarak saklanıyor? |
| 13 | `config/DatabaseMigration.java`, `service/DatabaseService.java` | Veritabanı nasıl hazırlanıyor, kayıtlar nasıl yedekleniyor? |

Bir dosyaya baktığınızda üç soruyu sorun: “Girdisi ne?”, “Hangi kuralları uyguluyor?”, “Sonuç veya yan etkisi ne?”. Bu sorular kodun mantığını kurmayı kolaylaştırır.

## 3. Bir ürün aramasını adım adım açıklama

Müşteri ürün adı yazıp filtreler. Controller istekteki arama/kategori/fiyat değerlerini alır ve `CatalogService.products` çağırır. Servis alt fiyatın üst fiyattan büyük olmadığını ve negatif fiyat olmadığını doğrular. Yönetici olmayan kullanıcı pasif ürünleri dahil etmek isterse yetki kontrolü yapılır.

`CatalogRepository.products`, seçilen filtrelere göre SQL koşullarını ekler. Kullanıcının yazdığı arama metni SQL'ye doğrudan yapıştırılmaz; `?` parametresiyle gönderilir. `RowMapper`, sonuç satırını `Product` record'una dönüştürür. Controller bu listeyi modele koyar; Thymeleaf her ürün için kart üretir.

Buradaki görev ayrımı önemlidir: HTML SQL yazmaz; repository “hangi sayfayı göstereyim?” kararını vermez; servis ürün filtresinin geçerli olup olmadığına karar verir.

## 4. Sepet hesabını anlamak

`CartItem` bir ürünün adı, birim fiyatı, miktarı ve stok bilgisi gibi alanları taşır. `lineTotal()` birim fiyat × miktar hesaplar. `CartService.subtotal()` bütün satır toplamlarını toplar. Bu aşamadaki sonuç **ürün ara toplamıdır**; kargo daha sonra hesaplanır.

Örnek: 1 adet 39.999,90 TL'lik HP Victus 15:

- Ürünler ara toplamı: 39.999,90 TL.
- Standart kargo ücretsiz eşiği 50.000 TL olduğundan bu siparişte kargo ücreti oluşur.
- Standart kargo: 49,90 TL; sipariş toplamı: 40.049,80 TL.
- Hızlı kargo: 99,90 TL; sipariş toplamı: 40.099,80 TL.

Sepetin fiyatı güncel katalogdan gelir. Sipariş verildiğinde fiyat sipariş kalemine kopyalanır; bundan sonra geçmiş sipariş fiyatı sabittir.

## 5. Checkout metodunu sözlü açıklama

`OrderService.checkout` projenin merkez akışıdır. Metodu aşağıdaki bölümler halinde okuyun:

**Kimlik ve tekrar kontrolü:** Kullanıcı CUSTOMER olmalı. Kullanıcı satırı kilitlenir. Aynı checkout token için sipariş varsa yeniden stok düşmek yerine o sipariş numarası döner.

**Girdi ve veri kontrolü:** Adres geçerli olmalı, ödeme/kargo seçilmeli ve sepet boş olmamalı. Ürün satırları aynı ID sırasıyla kilitlenir. Sepet tekrar okunarak fiyat, stok ve aktiflik güncel hale getirilir.

**Stok ve fiyat hesabı:** Her satırda adet kontrol edilir. `decreaseStock` yalnız stok yeterliyse bir satırı günceller. Sonuç 1 değilse `BusinessException` fırlatılır. Satır tutarları `BigDecimal` ile toplanır.

**Desenlerin çalışması:** Kargo için Strategy seçilir; ortak ücretler Singleton'dan okunur. Ödeme için Factory Method işlemci üretir. İşlemci Template Method'un ortak adımlarını yürütür.

**Kalıcı sonuç:** Sipariş başlığı ve kalemler yazılır, sepet temizlenir. Observer olayı geçmiş ve bildirimi üretir. Metot hata vermeden tamamlanırsa transaction commit edilir.

Bir hata oluştuğunda değişikliklerin birlikte geri alınmasını anlatırken “sadece siparişi sileriz” demeyin. Transaction, henüz tamamlanmamış bütün ilgili DB değişikliklerini geri alır.

## 6. 12–15 dakikalık canlı sunum önerisi

Sunum süresi öğretim üyesince farklı verilirse süreleri ayarlayın. Önceden müşteri, yönetici ve süper admin için ayrı tarayıcı oturumları hazırlayın ve IDE'de gösterilecek dosyaları sekmelerde hazır tutun.

| Süre | Gösterim | Konuşmacı önerisi |
|---|---|---|
| 0:00–1:00 | Proje amacı, üç rol, teknoloji ve katmanlar | Berathan |
| 1:00–3:00 | Ürün arama → detay → sepet → adres/kargo/ödeme → sipariş | Berathan |
| 3:00–5:00 | Yönetici ürün/kategori CRUD, fotoğraf yükleme, stok ve filtreler | Eyüp |
| 5:00–6:30 | Onaylama, geçmiş/bildirim, başka siparişte iptal ve stok iadesi | Alperen |
| 6:30–8:00 | Süper admin kullanıcı yönetimi, veritabanı tabloları ve yedek | Berathan/Eyüp |
| 8:00–9:30 | ER, PK/FK, sipariş fiyatı kopyası ve transaction | Eyüp |
| 9:30–13:00 | Altı desenin gerçek kod noktaları ve üç abstract class | Üç kişi paylaşır |
| 13:00–15:00 | Yetki/ödeme hatası örneği, gerçek testler, GitHub katkıları ve sorular | Üç kişi |

### Demo sırası için pratik notlar

Başarılı alışveriş için stoklu ürün seçin. İptali göstereceğiniz siparişi Hazırlanıyor durumuna geçirmeyin; aksi halde iptal yasağı doğru biçimde devreye girer. Tam yaşam döngüsü ve iptal için iki ayrı sipariş kullanın. Gerçek silme için sunumda yeni bir deneme ürünü ve boş deneme kategorisi oluşturun; geçmiş siparişteki ürünü silmeye çalışmayın.

Bir ürünün stoğunu siparişten önce not edin. İki adet sipariş verin; stokun iki azaldığını gösterin. Siparişi iptal edin; stok başlangıç değerine dönsün. Bu tek akış iş kuralları, transaction, State ve Observer'ı birlikte anlatmaya uygundur.

## 7. Öğretim üyesinin sorabileceği sorular

### “Java nerede? Ekran HTML olduğu için Java projesi sayılır mı?”

Backend Java'dır. Controller, service, repository, güvenlik ve bütün desenler Java sınıflarıdır. Thymeleaf Java backend'in ürettiği veriyi HTML olarak sunar. Yönerge Java tabanlı web uygulamasını açıkça seçenek olarak veriyor (s.4).

### “H2 kalıcı mı? Uygulama kapanınca veriler gider mi?”

H2'nin bellek ve dosya seçenekleri var. Bu projede bağlantı `jdbc:h2:file:./data/vitrin` ile başlıyor; kayıtlar `data/vitrin.mv.db` dosyasına yazılıyor. Aynı çalışma diziniyle yeniden açınca korunuyor. Otomatik testlerin ayrı veritabanı kullanması normal uygulamanın bellek modunda olduğu anlamına gelmez.

### “Neden bütün işlemleri controller'a yazmadınız?”

Controller HTTP ile ilgileniyor. İş kuralları service'te olduğu için aynı kurallar ekran dışından çağrıda da uygulanıyor ve test edilebiliyor. Repository SQL ayrıntısını ayırıyor. Böylece bir alanın değişmesi diğer katmanları gereksiz büyütmüyor.

### “Bir müşteri URL'deki sipariş numarasını değiştirirse?”

`OrderService.get` oturumdaki kullanıcıyı bulur ve siparişin `customerId` değeriyle karşılaştırır. Yönetici değilse ve sahibi değilse `AccessDeniedException` oluşur. Sipariş kalemleri/geçmişi de önce bu kontrolü çağırır.

### “Yönetici menüsünü gizlemek yeterli mi?”

Hayır. `/admin/**` Spring Security ile korunuyor ve yönetici servis işlemleri `requireAdmin()` çağırıyor. Buton gizlemek yalnız ekran düzenidir; sunucu izni ayrıca doğruluyor.

### “Transaction'ı kaldırırsak ne olabilir?”

İlk ürünün stoğu düşüp ikinci ürün yetersiz çıkarsa yarım işlem kalabilir. Ödeme reddedildiğinde stoklar boşa azalabilir. Transaction bütün ilgili yazımları birlikte tamamlıyor veya geri alıyor.

### “Stok ekranda yeterliyken sonradan başka biri alırsa?”

Checkout sırasında güncel veriler tekrar okunuyor, ürün satırları kilitleniyor ve `UPDATE ... WHERE stock >= ? AND active=TRUE` kullanılıyor. Yetersizse etkilenen satır sayısı 0 olur ve sipariş reddedilir. Önceden görüntülenen stok tek başına esas alınmaz.

### “İptal düğmesine iki kere basınca stok iki kere artar mı?”

Sipariş satırı kilitlenir. İlk işlem durumu CANCELLED yapıp stoğu iade eder. İkinci işlem terminal durumla karşılaşır; State iptali reddeder. İkinci stok iadesine geçilmez.

### “State deseniniz nerede?”

`OrderState` abstract sınıfını ve altı somut sınıfı gösterin. Örneğin `CreatedState.approve()` onaylamayı kabul eder; `DeliveredState` böyle bir override yapmadığı için temel reddetme davranışı çalışır. Registry yalnız mevcut enum'a karşılık gelen nesneyi bulur.

### “State içinde switch var; bu desen taklidi değil mi?”

Switch hedef isteği sanal metoda yönlendiriyor. İzin kararı mevcut State nesnesinin override ettiği davranışta. `PreparingState.ship()` kabul ederken `CreatedState.ship()` reddedilir. Kararlar tek switch'te mevcut/sonraki durum çiftleriyle yazılmamış. Gerçek farkı iki sınıfı açıp gösterin.

### “Observer somut olarak ne yapıyor?”

Sipariş olayını iki gözlemci dinliyor. Biri `order_history` satırı, diğeri `notifications` satırı yazıyor. Sipariş servisi bu iki SQL'yi doğrudan çalıştırmıyor; `OrderEventPublisher.publish` çağırıyor.

### “Observer çalışmazsa sipariş ne olur?”

Bu uygulamada iki gözlemci aynı transaction içinde senkron çalışıyor. Exception gizlenmediği için başarısız gözlemci işlemin geri alınmasına neden olur. Gerçek e-posta gibi dış yan etkiler eklenirse farklı teslim/yeniden deneme tasarımı gerekir; burada sadece DB kaydı var.

### “Factory Method ile Template Method aynı şey mi?”

Hayır. `PaymentFactory.createProcessor()` doğru somut işlemciyi üretir. `PaymentProcessor.pay()` o işlemcinin ortak çalışma sırasını sabitler. Birincisi nesne oluşturma, ikincisi algoritma iskeleti problemidir.

### “Strategy ile State'in farkı ne?”

Müşteri standart/hızlı kargo algoritmasını seçiyor: Strategy. Siparişin mevcut durumu hangi eyleme izin verildiğini belirliyor: State. Biri algoritma seçimi, diğeri nesnenin yaşam döngüsüne bağlı davranış.

### “Singleton neden gerekli? Nereden tek örnek olduğunu biliyoruz?”

`ShopSettings` constructor'ı private, sınıf final ve `getInstance` aynı holder nesnesini döndürüyor. Kargo stratejileri ve adet doğrulaması ortak kuralları buradan okuyor. `new ShopSettings()` dışarıdan yazılamaz.

### “En az iki abstract class hangileri?”

Üç tane var: `PaymentFactory`, `PaymentProcessor`, `OrderState`. Her birinin ortak davranışı ve somut alt sınıfları var. `OrderObserver` ve `ShippingCostStrategy` interface olduğu için bu sayıya dahil edilmiyor.

### “Neden interface yerine bazı yerlerde abstract class?”

Ödeme işlemcisinde ortak `pay` kodu ve değiştirilmemesi gereken sıra var; bu nedenle abstract class uygun. Gözlemcilerde yalnız `onOrderEvent` sözleşmesi gerekli; interface yeterli. Seçim ortak kod/durum ihtiyacına göre yapılmış.

### “Ürün fiyatı değişince eski sipariş niye değişmiyor?”

Sipariş oluşurken ürün adı ve birim fiyatı `order_items` içine kopyalanıyor. Sipariş detayı bu kopyayı kullanıyor. `products.price` güncel satış fiyatı, `order_items.unit_price` gerçekleşmiş sipariş fiyatı.

### “Neden ürün silme bazen engelleniyor?”

Sipariş geçmişindeki ürün referansını ve geçmiş tutarlılığını koruyoruz. Hiç siparişte kullanılmamış ürün silinebiliyor. Geçmişte kullanılmışsa pasif yapılarak yeni satışa kapanıyor. Bu bir CRUD eksikliği değil, ilişkili kayıtlar için iş kuralı.

### “BigDecimal neden kullanılıyor?”

Para hesaplarının ondalık basamakları açık biçimde yönetiliyor. İkili kayan noktalı `double` bazı ondalık değerleri yaklaşık temsil eder. Burada fiyatlar iki ondalık basamakla doğrulanıyor ve DB'de `DECIMAL(14,2)` olarak saklanıyor.

### “Checkout token ile CSRF token arasındaki fark?”

CSRF, oturuma ait olmayan istenmeyen durum değiştirme isteklerini engellemeye yardım eder. Checkout token aynı satın alma isteğinin yeniden gönderilmesini mevcut siparişe bağlar. Biri istek koruması, diğeri tekrar işleme engelidir.

### “Gerçek ödeme yapıyor musunuz?”

Hayır. Yönerge simülasyona izin veriyor (s.11). Gerçek kart bilgisi alınmıyor. Kart seçeneği başarılı/başarısız senaryosunu; kapıda ödeme de bekleyen/tahsil edildi durumlarını simüle ediyor.

### “Kodun ne kadarını kim yaptı?”

Gerçek süreci anlatın. Başlangıç paketi, yararlanılan yardım ve sizin yaptığınız inceleme, düzeltme, geliştirme, test ve belge katkıları ayrı ayrı açıklanabilir. GitHub'daki gerçek commit/PR'leri gösterin. Başkasının işini kendinize mal etmeyin; önerilen görev tablosunu gerçekleşmiş katkı gibi sunmayın.

### “Süper admin ile yöneticinin farkı ne?”

Yönetici mağazanın ürün, fotoğraf, kategori, stok ve siparişlerini yönetir. Süper admin aynı işlemleri yapar; ayrıca kullanıcı oluşturabilir, rol/aktiflik/şifre değiştirebilir ve veritabanı yedeği indirebilir. `/superadmin/**` hem HTTP hem servis katmanında ayrı korunur. Yetkiler yalnız düğme gizleyerek uygulanmaz.

### “Kullanıcı açık oturumdayken yetkisi kaldırılırsa?”

Girişte oluşan oturum süresiz bir yetki kaynağı değildir. Hesabın güncel aktifliği ve `auth_version` değeri kontrol edilir. Rol veya şifre değişince önceki oturum sonraki istekte geçersiz olur. Böylece eski yönetici oturumu yönetim işlemlerine devam edemez.

### “Fotoğraf nereye gidiyor; yalnız HTML içinde mi?”

Dosya multipart istekle Java sunucusuna gelir. Gerçek JPEG/PNG içeriği ve boyut sınırları denetlenir, görüntü yeniden kodlanır ve `product_images` tablosuna BLOB yazılır. HTML yalnız görüntünün servis adresini kullanır. Fotoğraf uygulama yeniden açıldığında da kalır ve SQL yedeğine dahildir. Her ürünün fotoğrafı opsiyoneldir; yoksa mevcut simge görünür.

### “Dosyanın adı .jpg ise kabul etmek yeterli mi?”

Hayır. Dosya adı veya MIME beyanı değiştirilebilir. Sunucu görüntüyü çözümleyerek gerçekten desteklenen biçimde olduğunu, dosya boyutu ile genişlik/yükseklik sınırlarını kontrol eder. Bir HTML/SVG dosyasını .jpg diye adlandırmak onu fotoğraf yapmaz.

### “Niye MySQL yerine H2?”

Yönerge ilişkisel ve kalıcı veritabanı ister, belirli bir veritabanı markasını zorunlu tutmaz. H2 dosya modunda SQL, PK/FK, transaction ve diskte kalıcılık sağlar. Üç kişinin yerel sunumu için ayrı veritabanı sunucusu kurulmadan aynı proje çalışır. Şema dosyası, kayıt görüntüleme, yedekleme ve geri yükleme de pakettedir.

### “Uygulama başlangıcında veritabanı nasıl hazırlanıyor?”

`schema.sql` tabloları oluşturur, `DatabaseMigration` gerekli alan ve kısıtları denetler. `app_schema_versions` şema kontrolünü, `app_metadata` bir defalık demo kurulumunu izler. Mevcut kullanıcı ve sipariş kayıtları korunur. Örnek hesap şifreleri her başlangıçta yeniden yazılmaz.

## 8. Kendinizi sınayacağınız kısa sorular

Önce aşağıdaki soruları dosyaya bakmadan cevaplayın; sonra kontrol edin.

1. `CartItem.lineTotal()` ile `OrderRecord.total()` arasındaki fark ne?
2. `PaymentProcessor.pay` neden final?
3. `orders.changeStatus` güncellenen satır sayısını neden kontrol ediyor?
4. Müşterinin ID'si neden formda gönderilmiyor?
5. `order_history.actor_id` ile `orders.customer_id` her zaman aynı kişi mi?
6. Sepet hangi tabloya yazılıyor, bir ürünün aynı müşteri için iki satır olmaması nasıl sağlanıyor?
7. Ücretsiz kargo eşiği hangi sınıfta? Eşik algoritmasını hangi sınıf uygular?
8. Observer'ın iki somut alt türü ne yazıyor?

### Cevap kontrolü

1. İlki bir ürün satırının fiyat × adedi; ikincisi bütün siparişin ara toplam + kargo tutarı.
2. Alt sınıf ortak doğrulama/sonuç sırasını değiştiremesin; yalnız yönteme özgü adımı değiştirsin diye.
3. Beklenen önceki durum değişmişse sessizce üzerine yazmayı önlemek için.
4. Kullanıcı kendi oturumundan belirlenir; başkası adına işlem yapılması önlenir.
5. Hayır. Siparişi müşteri oluşturabilir; sonraki onayı yönetici yapar.
6. `cart_items`; bileşik primary key `(user_id, product_id)` aynı çifti benzersiz yapar.
7. Değer `ShopSettings`; eşikle karşılaştırma `StandardShippingStrategy.calculate`.
8. `HistoryObserver` durum geçmişi, `NotificationObserver` müşteri bildirimi.

## 9. Sunumdan önce herkesin yapacağı son prova

Her kişi kendi bilgisayarında bir müşteri hesabıyla sipariş versin, yönetici hesabıyla onaylasın, uygun başka bir siparişi iptal etsin. Bir ürüne fotoğraf ekleyip yeniden başlatmada korunduğunu ve süper admin ekranından yedek indirilebildiğini de kontrol etsin. Ardından hiçbir yardım almadan `OrderService.checkout` akışını iki dakika anlatmayı denesin. Takıldığı yerde dosyayı açıp “bu satır neden var?” sorusunu cevaplasın. Son olarak diğer iki kişi sırayla yukarıdaki sorulardan beş tane sorsun. Amaç bütün metotları ezberlemek değil, akışın neden doğru çalıştığını açıklayabilmektir.
