# Gereksinimler ve yönerge izlenebilirliği

**Proje:** Vitrin — E-Ticaret ve Sipariş Yönetim Sistemi (PRJ-5)  
**Ders:** Kırklareli Üniversitesi, Yazılım Mimarisi ve Tasarımı  
**Ekip:** Berathan Karaaslan, Eyüp Nergizka, Alperen Çoban  
**Yönerge kaynağı:** `Yazilim_Mimarisi_ve_Tasarimi_Donem_Projesi_Yonergesi.pdf`, 14 sayfa. Sayfa numaraları PDF'nin basılı sayfa numaralarıdır.

Bu belge, yönergedeki zorunlulukların uygulamada nerede karşılandığını gösterir. “Karşılık” sütunu tasarım/kod bağlantısıdır; testlerin başarıyla geçtiği iddiası değildir. Çalıştırılan kontroller ayrıca test raporunda belirtilir.

## 1. Kapsam ve öncelikler

Müşteri ürünleri arar, ürün detayını inceler, kalıcı sepetini düzenler, adres ve ödeme/kargo yöntemi seçerek sipariş verir. Yönetici ürünleri, kategorileri, stokları ve sipariş süreçlerini yönetir. Süper admin kullanıcı yetkilerini ve hesap durumlarını yönetir; ürün fotoğrafları yüklenebilir, veritabanı tabloları incelenebilir ve tam yedek alınabilir. Uygulama Java tabanlı web uygulamasıdır. Ödeme bir ders projesi simülasyonudur; gerçek kart numarası, CVV veya banka hesabı alınmaz.

Yorum/değerlendirme yönergede opsiyoneldir ve projenin kapsamına alınmamıştır. Gerçek kargo entegrasyonu, gerçek ödeme kuruluşu, kupon kampanyaları ve çok satıcılı pazar yeri yapısı zorunlu değildir. Öncelik çalışan iş akışları, doğru tasarım desenleri, kalıcı veriler ve açıklanabilir koddur.

## 2. Ortak gereksinimler

| Kod | Yönerge gereksinimi | Sayfa | Uygulamadaki karşılık / inceleme noktası |
|---|---|---:|---|
| G01 | Java kullanımı | 2, 4 | Java 17 hedefi, `pom.xml`, `src/main/java` |
| G02 | Kullanıcı arayüzü | 2, 4 | Spring MVC + Thymeleaf; ürün, sepet, profil ve yönetim ekranları |
| G03 | CRUD | 2 | `CatalogService`; yönetici ürün/kategori formları |
| G04 | Kullanıcı rolleri ve yetkilendirme | 2–3 | `Role`, `SecurityConfig`, servislerde rol ve sahiplik kontrolleri |
| G05 | İlişkisel veritabanı | 2 | H2, `schema.sql`, JDBC repository katmanı |
| G06 | Yeniden başlatmada veri korunması | 3 | Bellek yerine dosya tabanlı H2; `data/` dizini |
| G07 | Geçersiz kayıtların engellenmesi | 2–3 | `BusinessException`, servis doğrulamaları, DB kısıtları |
| G08 | Hata/doğrulama/bilgi mesajları | 3 | Form ve işlem sonuçlarında Türkçe mesajlar |
| G09 | Singleton | 3 | `ShopSettings.getInstance()` ve kargo stratejilerindeki kullanımı |
| G10 | Factory veya Abstract Factory | 3 | `PaymentFactory`, `CardPaymentFactory`, `CashOnDeliveryPaymentFactory` |
| G11 | Observer | 3 | `OrderEventPublisher`, `HistoryObserver`, `NotificationObserver` |
| G12 | State | 3 | `OrderState` ve altı somut sipariş durumu |
| G13 | İki ek tasarım deseni | 3 | Strategy: kargo; Template Method: ödeme algoritması |
| G14 | En az iki abstract class | 3 | `PaymentFactory`, `PaymentProcessor`, `OrderState` olmak üzere üç anlamlı abstract class |
| G15 | Abstract class'ların somut alt sınıfları | 3 | Ödeme fabrikaları, ödeme işlemcileri, sipariş durumları |
| G16 | Use-Case Diagram | 3–4 | `uml/01_use_case.puml`, `uml/01b_use_case_admin.puml`, `uml/01c_use_case_superadmin.puml` ve görselleri |
| G17 | Alan/PK/FK/ilişkiler içeren ER Diagram | 3–4 | `uml/02_er.puml` ve görselleri; `schema.sql` ile karşılaştırılabilir |
| G18 | Abstract class ilişkilerini gösteren Class Diagram | 3–4 | `uml/03_class.puml` ve görselleri |
| G19 | Önemli bir akış için Sequence Diagram | 3–4 | `uml/04_sequence_checkout.puml` ve görselleri |
| G20 | Desen amacı, sınıfları ve ilişkileri | 3–4 | `03_TASARIM_DESENLERI.md` |
| G21 | Diyagram/kod tutarlılığı | 3, 13 | Diyagramlarda uygulamadaki sınıf ve tablo adları kullanılır |

## 3. Müşteri gereksinimleri

Bu bölümün tamamının kaynağı yönergenin **11. sayfası, PRJ-5/A** bölümüdür.

| Kod | Gereksinim | Ekran / kod karşılığı | Sunumda gösterim |
|---|---|---|---|
| M01 | Kayıt olma | `/register`, `UserService.register` | Yeni müşteri oluştur |
| M02 | Giriş yapma | `/login`, Spring Security | Müşteri hesabıyla oturum aç |
| M03 | Kendi profilini görüntüleme | `/profile`, `UserService.current` | İsim, telefon, adres, e-posta |
| M04 | Profil güncelleme | `/profile`, `UserService.updateProfile` | Telefon/adres değiştir ve yeniden aç |
| M05 | Ad ile ürün arama | `/`, `CatalogService.products` | Bir ürün adının bir kısmını ara |
| M06 | Kategoriyle arama | `/`, `CatalogService.products` | Kategori filtresi seç |
| M07 | Fiyat aralığıyla arama | `/`, `CatalogService.products` | Alt/üst fiyat sınırı gir |
| M08 | Açıklama/fiyat/stok/kategori detayları | `/products/{id}` | Ürün detayını aç |
| M09 | Sepete ürün ekleme | `/cart/add`, `CartService.add` | Bir ürünü iki adet ekle |
| M10 | Sepetten çıkarma | `/cart/remove`, `CartService.remove` | Bir satırı kaldır |
| M11 | Adet güncelleme | `/cart/update`, `CartService.update` | Adedi değiştir, toplamı gözle |
| M12 | Otomatik sepet toplamı | `CartService.subtotal`, `CartItem.lineTotal` | Fiyat × adet ve ara toplam |
| M13 | Sepetten sipariş oluşturma | `/checkout`, `OrderService.checkout` | Sipariş oluştur ve numarayı aç |
| M14 | Teslimat adresi | Checkout formu ve sipariş adres kopyası | Boş adresi reddet; geçerli adresle ilerle |
| M15 | Ödeme/simülasyon | Kart simülasyonu / kapıda ödeme | Başarılı ve başarısız simülasyonu göster |
| M16 | Kendi siparişlerini listeleme | `/orders`, `OrderService.myOrders` | Sipariş listesi |
| M17 | Kendi sipariş detayını görüntüleme | `/orders/{id}` | Satırlar, tutar, adres ve durum geçmişi |
| M18 | Uygun siparişi iptal etme | `/orders/{id}/cancel` | Oluşturuldu durumunda iptal ve stok iadesi |
| M19 | Sipariş durumunu takip | Sipariş detayındaki durum/geçmiş | Yönetici onayından sonra yenile |
| M20 | Ürün yorumu/değerlendirmesi | **Opsiyonel; kapsam dışı** | Zorunlu puanlama kalemi değildir |

## 4. Yönetici gereksinimleri

Bu bölümün kaynağı **11. sayfa, PRJ-5/B** bölümüdür.

| Kod | Gereksinim | Ekran / kod karşılığı |
|---|---|---|
| Y01 | Yönetici girişi | `/login`; ADMIN veya SUPER_ADMIN rolü |
| Y02 | Ürün oluşturma | `/admin/products/new`, `CatalogService.saveProduct` |
| Y03 | Ürün listeleme | `/admin/products` |
| Y04 | Ürün güncelleme | `/admin/products/{id}/edit` |
| Y05 | Ürün silme | `/admin/products/{id}/delete`, `CatalogService.deleteProduct` |
| Y06 | Kategori oluşturma/listeleme/güncelleme/silme | `/admin/categories` |
| Y07 | Üründe ad, açıklama, kategori, fiyat, stok | Ürün formu, `Product`, `products` tablosu |
| Y08 | Ürünü ad/kategoriyle arama | Yönetici ürün listesi filtreleri |
| Y09 | Aktif/pasif ürün | Ürün formundaki aktiflik alanı |
| Y10 | Siparişleri listeleme | `/admin/orders` |
| Y11 | Müşteriyle sipariş filtreleme | `OrderService.adminOrders` müşteri araması |
| Y12 | Tarihle sipariş filtreleme | Başlangıç/bitiş tarihleri |
| Y13 | Durumla sipariş filtreleme | Sipariş durum filtresi |
| Y14 | Durum güncelleme | `/admin/orders/{id}/status` |
| Y15 | Zorunlu altı sipariş durumu | CREATED, APPROVED, PREPARING, SHIPPED, DELIVERED, CANCELLED |
| Y16 | Stok görüntüleme/güncelleme | Ürün listesi ve düzenleme formu |
| Y17 | Siparişte stok düşmesi | `OrderService.checkout`, koşullu stok güncellemesi |
| Y18 | Yetersiz stokta siparişin engellenmesi | Checkout doğrulaması ve transaction rollback |

## 5. Güvenlik ve iş kuralları

Kaynak: **11. sayfa, PRJ-5/C**, ayrıca **2–3. sayfa** ortak kurallar.

| Kod | Kural | Uygulama kararı |
|---|---|---|
| K01 | Müşteri/yönetici rolleri | Kayıt ekranı yalnız CUSTOMER oluşturur; rol alanı kullanıcıdan alınmaz |
| K02 | Müşteri yalnız kendi profiline erişir | Kimlik oturumdaki e-postadan çözümlenir; profil için istemciden kullanıcı ID alınmaz |
| K03 | Müşteri yalnız kendi siparişlerine erişir | `OrderService.get/items/history/cancel` sahiplik kontrolü |
| K04 | Yönetim ekranları yalnız yöneticiye açık | `/admin/**` yol koruması ve servis rol kontrolü |
| K05 | İptalde stok geri yüklenir | İptal, durum değişimi ve stok iadesi tek transaction |
| K06 | Durum geçişleri tutarlı | State sınıflarının izin verdiği geçişler |
| K07 | Teslim/iptal terminaldir | Bu durumlar için izin verilen sonraki durum listesi boştur |
| K08 | Negatif fiyat/stok ve uygunsuz adet yok | Fiyat > 0; stok ≥ 0; adet 1–99 |
| K09 | Adres zorunludur | Sipariş oluştururken doğrulanır ve sipariş üzerinde kopyalanır |
| K10 | Sipariş tutarı güvenilirdir | Toplam istemciden kabul edilmez; veritabanı fiyatlarından hesaplanır |
| K11 | Geçmiş sipariş tutarı korunur | Ürün adı/birim fiyatı sipariş kalemine, adres siparişe kopyalanır |
| K12 | Tekrarlanan gönderim çift sipariş oluşturmaz | Müşteri + checkout token benzersizliği ve işlem içi kontrol |
| K13 | Siparişin bir kısmı başarısızsa tamamı geri alınır | Stok, sipariş, kalem, sepet, bildirim ve geçmiş aynı transaction'dadır |
| K14 | Silme ilişkileri bozmaz | Siparişe bağlı ürün silinmez; pasifleştirilebilir. Ürün içeren kategori silinmez |
| K15 | Başarısız ödeme sipariş oluşturmamalı | Simüle başarısızlık exception üretir; işlem geri alınır |

K08–K15, yönergede her biri ayrı bir madde olarak yazılmayan fakat geçersiz/çelişkili kayıtları engelleme ve veri tutarlılığı şartlarını somutlaştıran proje kararlarıdır.

## 6. Hesap, fotoğraf ve veritabanı yönetimi

Aşağıdaki proje gereksinimleri, hesap yönetimi, ürün fotoğrafları ve veritabanının işletilmesini tanımlar. Bu bölümdeki kapsam kararları, yönergenin zorunlu PRJ-5 maddelerinden ayrı gösterilmiştir.

| Kod | Proje gereksinimi | Uygulamadaki karşılık |
|---|---|---|
| E01 | Yönetici yanında süper admin | `Role.SUPER_ADMIN`, `/superadmin/**`; bütün yönetici yetkileri de korunur |
| E02 | Hesap ve yetki yönetimi | `/superadmin/users`; hesap oluşturma, rol/aktiflik değiştirme, şifre belirleme |
| E03 | Eski oturumların yetkisiz devam etmemesi | Güncel hesap aktifliği ve `auth_version` kontrolü |
| E04 | Yönetimin kilitlenmesini önleme | Kendi rol/aktiflik değişimine ve son aktif süper adminin kaldırılmasına izin verilmez |
| E05 | Yönetim işlemi kaydı | `user_management_log`; aktör, hedef, eylem ve zaman |
| E06 | Bilgisayardan fotoğraf yükleme | Ürün formunda dosya seçimi, önizleme; JPG/PNG doğrulama |
| E07 | Fotoğraf değiştirme ve kaldırma | Ürün bilgileriyle aynı transaction; fotoğrafsız üründe simge |
| E08 | Fotoğrafın kalıcı olması | `product_images.image_data` BLOB; fotoğraflar DB yedeğine dahildir |
| E09 | Veritabanını uygulamada inceleme | `/superadmin/database`; tablo sayıları ve sayfalı önizleme |
| E10 | Veritabanı yedekleme ve geri yükleme | SQL içeren ZIP; mevcut DB'nin üstüne yazmayan ayrı geri yükleme aracı |
| E11 | Kayıtların bütünlüğünü koruma | Başlangıç şema kontrolü; kullanıcı, katalog, sepet ve siparişler korunur |

### Veritabanı seçimi yönergeyi nasıl karşılıyor?

Yönergenin **2–3. sayfaları** ilişkisel veritabanı ve yeniden başlatmada kalıcılık ister; MySQL veya PostgreSQL zorunlu tutulmaz. **4. sayfa** kurulum bilgisini ister. Dosya modundaki H2, PK/FK ilişkileri, SQL, transaction ve diskte kalıcı kayıtlarıyla bu şartları karşılar. Kullanıcının mevcut çalışma ortamında ek sunucu kurulumu gerektirmediği için H2 korunmuştur. Şema SQL dosyası, otomatik kurulum kontrolü, yönetim ekranı ve yedekleme/geri yükleme rehberi teslim paketindedir.

## 7. Teslim koşulları

Kaynak: **4. sayfa**, “Dönem Projesinin Teslimi” ve “Sunumları”.

| Koşul | Hazırlanan karşılık | Ekip tarafından tamamlanacak |
|---|---|---|
| GitHub kaynak kod deposu | Git'e uygun proje dizini ve `.gitignore` | Depoyu açma, gerçek hesaplarla katkı ve teslim linki |
| Her öğrencinin GitHub hesabı | README ekip tablosu | Üç gerçek profil URL'sini doldurma |
| Katkıların izlenebilmesi | Dürüst görev/branch/PR planı | Her öğrencinin yaptığı işi kendi hesabıyla commit etmesi |
| README | Amaç, özellikler, teknoloji, kurulum/çalıştırma, ekip | Eksik öğrenci numarası/profil bağlantıları |
| DB kurulum bilgileri | `schema.sql`, otomatik başlangıç, mimari belgesi | Kendi bilgisayarında ilk açılışı doğrulama |
| Çalışan sunum | Demo akışı ve soru-cevap rehberi | Üç kişinin prova yapması ve zamanında hazır olması |
| Herkesin genel yapıyı bilmesi | Ortak kod okuma sırası ve bireysel çalışma soruları | Her öğrencinin gerçekten çalışıp açıklayabilmesi |

## 8. Değerlendirme ağırlıkları

Kaynak: **13. sayfa**, 100 puanlık tablo.

| Kriter | Puan |
|---|---:|
| Ekip sunum saatinde hazır | 5 |
| GitHub deposu ve README | 5 |
| CRUD | 10 |
| Arayüz | 10 |
| Veritabanı ve kalıcılık | 5 |
| UML ve dokümantasyon | 5 |
| Sunum sorularını yanıtlama | 5 |
| Projeye hâkimiyet | 5 |
| Abstract class | 5 |
| Singleton | 5 |
| Factory/Abstract Factory | 10 |
| Observer | 10 |
| State | 10 |
| Ek desen 1 | 5 |
| Ek desen 2 | 5 |
| **Toplam** | **100** |

Desenler ve abstract class birlikte 50 puandır. Bu, yalnızca alışveriş ekranlarını çalıştırmanın yeterli olmadığını gösterir. Diğer yandan doğru desenler bulunması da canlı sunum, GitHub katkısı ve ekip hâkimiyetinin yerine geçmez.
