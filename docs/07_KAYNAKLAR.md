# Kaynaklar ve belge sınırları

## 1. Proje gereksinimleri

**Kırklareli Üniversitesi Mühendislik Fakültesi Yazılım Mühendisliği Bölümü, “Yazılım Mimarisi ve Tasarımı — Dönem Projesi Yönergesi”**, kullanıcı tarafından sağlanan 14 sayfalık PDF.

- Sayfa 2–3: ortak işlevler, Java, kalıcı ilişkisel DB, yetkilendirme, desen ve abstract class şartları.
- Sayfa 3–4: UML, dokümantasyon, teknoloji, GitHub teslimi ve sunum.
- Sayfa 11: PRJ-5 E-Ticaret ve Sipariş Yönetim Sistemi.
- Sayfa 13: değerlendirme kriterleri.
- Sayfa 13–14: önemli notlar.

Yönergeden birebir uzun alıntı yapılmamış; bu proje için gereksinimler özetlenmiştir. Proje kararı olan iptal sınırı, kargo ücretleri, ürün silme davranışı ve teknoloji seçimi gereksinimden ayrı açıklanır.

## 2. Resmî teknik kaynaklar

Erişim tarihi: **12 Aralık 2026**. Bağımlılık sürümleri için bağlayıcı kaynak bu projedeki `pom.xml` dosyasıdır; aşağıdaki bağlantılar kavramları ve yapılandırma yaklaşımını açıklar.

1. [Spring Boot 3.5 — SQL Databases](https://docs.spring.io/spring-boot/3.5/reference/data/sql.html). DataSource, JDBC ve gömülü veritabanı desteği. Bellek içi DB'nin uygulama kapanınca kalıcı veri sağlamaması ile dosya tabanlı kullanımın ayrımını açıklamak için başvurulmuştur.
2. [Spring Framework — Using @Transactional](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/annotations.html). Servis metotlarında transaction sınırları ve Spring bean'leri üzerinden çağrılma mantığı.
3. [Spring Security — CSRF](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html). POST gibi durum değiştiren HTTP isteklerinde CSRF koruması ve Thymeleaf form entegrasyonu.
4. [H2 Database — Features](https://h2database.com/html/features.html). Dosya tabanlı/gömülü kullanım, JDBC, transaction ve foreign key desteği.

5. [Spring Boot 3.5 — System Requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html). Java taban sürümü ve Java 25 dahil desteklenen sürümler; IDE JDK seçiminin açıklaması.
6. [H2 Database — SCRIPT / RUNSCRIPT komutları](https://h2database.com/html/commands.html#script). Şema ve verinin SQL olarak dışa aktarılması/geri alınması. Projedeki yedek servisi SQL çıktısını ZIP içine yazar.
7. [Spring — Uploading Files](https://spring.io/guides/gs/uploading-files/). HTTP multipart dosya yükleme ve Spring Boot desteği. Bu projedeki boyut/görüntü doğrulaması ve BLOB saklama tercihleri proje kodunda ayrıca uygulanmıştır.

Bu belgelerdeki sürüm seçicisi zamanla değişebilir. Uygulamanın gerçek davranışı, burada açıklanan kaynak kod, kilitlenmiş proje bağımlılıkları ve çalıştırılan testlerle değerlendirilmelidir.

## 3. Bu projedeki tasarım açıklamalarının kaynağı

Desen ve iş akışı belgeleri, `src/main/java/com/ekip/eticaret/` altındaki somut uygulamanın açıklamasıdır. Sınıf, metot, tablo ve ekran adları projedeki adlara dayanır. Öğrenme rehberindeki örnekler, bu kodun okunmasını ve canlı sunumda açıklanmasını kolaylaştırmak için hazırlanmıştır.

Proje bir ders teslimi ve yerel demo kapsamındadır. Gerçek ödeme kuruluşu veya kargo hizmetiyle veri alışverişi yapmaz. H2 dosya veritabanı ayrı bir DB sunucusu kurmadan kalıcılık sağlar; gerçek bir mağazanın ölçek ve operasyon gereksinimleri bu teslimin kapsamı değildir.

## Örnek laptop model aileleri

- HP Victus model aileleri (üretici): https://www.hp.com/tr-tr/gaming-pc/laptops.html
- Monster Abra / Tulpar model aileleri (üretici): https://www.monsternotebook.com.tr/laptop/

**Not:** Uygulama bir ders projesidir. Laptopların fiyatları, donanım varyantları ve stok bilgileri gerçek satış verileri değildir; temsili başlangıç kayıtlarıdır. Görseller ekip için oluşturulan özgün illüstrasyonlardır.
