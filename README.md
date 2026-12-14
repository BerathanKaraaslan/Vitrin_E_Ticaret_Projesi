# Vitrin
**E-Ticaret ve Sipariş Yönetim Sistemi | PRJ-5**

Kırklareli Üniversitesi · Yazılım Mühendisliği 3. sınıf  
**Yazılım Mimarisi ve Tasarımı — Dönem Projesi**

Vitrin, dizüstü bilgisayar satışına odaklanan, **Java ve Spring Boot** ile geliştirilmiş bir web uygulamasıdır. Müşteriler ürünleri inceleyip sipariş verebilir; yöneticiler ürün, stok ve siparişleri yönetebilir. Süper admin ise kullanıcı yetkilerini ve veritabanı işlemlerini kontrol eder.

**[GitHub deposu](https://github.com/BerathanKaraaslan/Vitrin_E_Ticaret_Projesi)** · **Sunum tarihi:** 14 Aralık 2026

---

## Ekip

| Ad soyad | Öğrenci numarası | GitHub |
| :--- | :---: | :--- |
| **Berathan Karaaslan** | 1240505076 | [@BerathanKaraaslan](https://github.com/BerathanKaraaslan) |
| **Eyüp Nergizka** | 1240505025 | [@EyupNergizka](https://github.com/EyupNergizka) |
| **Alperen Çoban** | 1240505058 | [@alperencbn05](https://github.com/alperencbn05) |


### Ekip içi sorumluluk dağılımı

| Ekip üyesi | Ana çalışma alanı | Sorumluluklar |
| :--- | :--- | :--- |
| **Berathan Karaaslan** | Müşteri işlemleri ve web arayüzü | Giriş/profil, ürün listeleme ve filtreleme, sepet ve müşteri ekranları; responsive tasarım ve kullanıcı akışı kontrolleri |
| **Eyüp Nergizka** | Ürün yönetimi ve veritabanı | Ürün/kategori CRUD, stok ve ürün fotoğrafları; H2 tabloları, JDBC sorguları, veritabanı ilişkileri ve ER diyagramı |
| **Alperen Çoban** | Sipariş ve yazılım tasarımı | Sipariş/ödeme/kargo akışları, durum geçişleri, tasarım desenlerinin iş kurallarına entegrasyonu, test senaryoları ve Sequence diyagramı |

**Ortak çalışmalar:** Gereksinim analizi, yazılım mimarisinin gözden geçirilmesi, UML diyagramları, altı tasarım deseninin açıklanması, hata testleri, rapor ve sunum hazırlığı.

> Bu tablo **ekip içi görev paylaşımını** gösterir; tamamlanmış bireysel çalışmaları tek başına kanıtlamaz. Her üyenin gerçekten yaptığı değişiklikler kendi GitHub hesabıyla commit edilmelidir.

## Proje özellikleri

| Rol | Yetkiler |
| :--- | :--- |
| **Müşteri** | Kayıt/giriş, profil güncelleme, ürün arama ve filtreleme, sepet, sipariş oluşturma, takip ve uygun durumlarda iptal |
| **Yönetici** | Ürün/kategori ekleme, güncelleme, listeleme ve silme; stok/fiyat yönetimi; ürün fotoğrafı yükleme; siparişleri filtreleme ve durum güncelleme |
| **Süper admin** | Yönetici yetkilerinin tamamı; kullanıcı/rol yönetimi, hesap etkinleştirme, veritabanı tablolarını inceleme ve yedek indirme |

**Örnek ürünler:** HP Victus, Monster Abra/Tulpar, ASUS TUF, Lenovo LOQ, Acer Nitro, MSI Katana ve diğer modellerden oluşan **12 dizüstü bilgisayar**. Fiyatlar, özellikler ve stoklar eğitim amaçlı örnektir. Yönetici panelinden JPG/PNG ürün fotoğrafı eklenebilir.

**Sipariş iş kuralları:**
- Stok yetersizse sipariş oluşturulmaz; başarılı siparişte stok düşülür.
- İptal edilen uygun siparişin stoğu yalnızca bir kez geri yüklenir.
- Sipariş durumları: **Oluşturuldu → Onaylandı → Hazırlanıyor → Kargoya Verildi → Teslim Edildi**; uygun aşamalarda **İptal Edildi**.
- Müşteriler yalnızca kendi sipariş ve profil bilgilerine erişir.
- Ödeme işlemleri **simülasyondur**; gerçek kart bilgisi alınmaz ve gerçek tahsilat yapılmaz.

## Kullanılan teknolojiler

| Teknoloji | Kullanım amacı |
| :--- | :--- |
| **Java 17+ / Spring Boot 3.5** | Sunucu tarafı uygulama ve iş mantığı |
| **Spring MVC + Thymeleaf** | Web sayfaları ve form işlemleri |
| **HTML, CSS, JavaScript** | Duyarlı (responsive) kullanıcı arayüzü |
| **Spring Security** | Kimlik doğrulama, rol kontrolü ve CSRF koruması |
| **Spring JDBC + H2** | SQL sorguları ve kalıcı ilişkisel veritabanı |
| **Maven, JUnit** | Derleme ve otomatik testler |
| **PlantUML** | UML diyagramları |

## Kurulum ve çalıştırma

**Gereksinim:** JDK 17 veya üzeri (17, 21 ve 25 ile kullanılabilir). Hazır JAR için ayrıca Maven, MySQL veya Docker kurulumu gerekmez.

### Windows — en kolay yöntem

1. Projeyi indirip ZIP arşivini tamamen çıkarın.
2. Proje klasöründeki **`baslat.bat`** dosyasına çift tıklayın.
3. Konsolda **`Started EticaretApplication`** mesajı görüldüğünde tarayıcıdan **http://localhost:8080** adresini açın.
4. Sunucuyu durdurmak için terminalde **Ctrl+C** kullanın.

Hazır uygulamayı uygun Java sürümüyle doğrudan çalıştırmak için:

```powershell
java -jar calistir/vitrin.jar
```

### IntelliJ IDEA ile kaynaktan çalıştırma

1. IntelliJ'de `pom.xml` dosyasını **Open as Project** seçeneğiyle açın.
2. **Project SDK** olarak JDK 17, 21 veya 25 seçin; Maven bağımlılıklarının yüklenmesini sağlayın.
3. `src/main/java/com/ekip/eticaret/EticaretApplication.java` dosyasındaki `main()` metodunu çalıştırın.

Alternatif olarak, proje kökünde PowerShell ile:

```powershell
.\mvnw.cmd spring-boot:run
```

Otomatik testleri çalıştırıp JAR oluşturmak için:

```powershell
.\mvnw.cmd clean verify
```

**Not:** Aynı anda iki uygulama örneğini aynı H2 veritabanıyla başlatmayın. Kaynak kodda yaptığınız değişiklikler, hazır `calistir/vitrin.jar` dosyasına otomatik yansımaz.

## Örnek giriş hesapları

| Rol | E-posta | Şifre |
| :--- | :--- | :--- |
| Süper admin | `superadmin@demo.com` | `SuperAdmin123!` |
| Yönetici | `admin@demo.com` | `Admin123!` |
| Müşteri | `musteri@demo.com` | `Musteri123!` |
| İkinci müşteri | `ikinci@demo.com` | `Musteri123!` |

Bu hesaplar yalnızca **yerel ders demosu** içindir ve ilk boş veritabanında oluşturulur. Gerçek kullanıma açılmadan önce demo hesapları ve şifreleri değiştirilmelidir.

## Veritabanı

Proje, ayrı sunucu gerektirmeyen **dosya tabanlı H2 ilişkisel veritabanı** kullanır.

| Dosya / ekran | Açıklama |
| :--- | :--- |
| `data/vitrin.mv.db` | Uygulama ilk çalıştığında oluşan kalıcı veritabanı |
| [schema.sql](src/main/resources/schema.sql) | Tablolar ve ilişkisel kısıtlar |
| [database/kurulum.sql](database/kurulum.sql) | Okunabilir SQL şeması |
| [database/ornek-sorgular.sql](database/ornek-sorgular.sql) | Örnek sorgular |
| `/superadmin/database` | Süper admin için veritabanı inceleme ve yedek ekranı |

Ürün fotoğrafları veritabanında BLOB olarak saklanır. Sipariş ve stok güncellemelerinde transaction kullanılır. **`data/` klasörü GitHub'a yüklenmez**; kurulumda veritabanı otomatik oluşturulur.

## Kullanılan tasarım desenleri

Yönergenin istediği **6 farklı tasarım deseni** uygulamada yer alır:

| Desen | İlgili sınıf(lar) | Görevi |
| :--- | :--- | :--- |
| **Singleton** | `ShopSettings` | Ortak mağaza ayarlarını tek örnekten yönetir |
| **Factory Method** | `PaymentFactory` ve alt sınıfları | Ödeme işlemcilerini oluşturur |
| **Observer** | `OrderEventPublisher`, `HistoryObserver`, `NotificationObserver` | Sipariş olaylarını geçmiş ve bildirimlere yansıtır |
| **State** | `OrderState` ve durum sınıfları | Geçerli sipariş durum geçişlerini yönetir |
| **Strategy** | `ShippingCostStrategy` ve alt sınıfları | Standart/hızlı kargo ücretini hesaplar |
| **Template Method** | `PaymentProcessor` ve alt sınıfları | Ödeme işleminin ortak adımlarını tanımlar |

**Abstract class'lar:** `PaymentFactory`, `PaymentProcessor` ve `OrderState`. Her biri somut alt sınıflarla kullanılır. Açıklamalar: [Tasarım desenleri belgesi](docs/03_TASARIM_DESENLERI.md).

## UML diyagramları ve proje belgeleri

| Belge | Bağlantı |
| :--- | :--- |
| **Use-Case Diagram** | [Görüntüle](docs/uml/01_use_case.png) |
| **ER Diagram** | [Görüntüle](docs/uml/02_er.png) |
| **Class Diagram** | [Görüntüle](docs/uml/03_class.png) |
| **Sequence Diagram** | [Görüntüle](docs/uml/04_sequence_checkout.png) |
| **Tüm UML kaynakları** | [PlantUML / PNG / SVG](docs/uml/) |
| **Proje raporu (PDF)** | [Vitrin_Proje_Raporu.pdf](docs/Vitrin_Proje_Raporu.pdf) |
| **Sunum (PowerPoint)** | [Vitrin_Sunum.pptx](docs/Vitrin_Sunum.pptx) |
| **Sunum (PDF)** | [Vitrin_Sunum.pdf](docs/Vitrin_Sunum.pdf) |
| **Sunum ve kod rehberi** | [PDF](docs/Vitrin_Sunum_ve_Kod_Rehberi.pdf) |

Daha kapsamlı açıklamalar için [gereksinimler](docs/01_GEREKSINIMLER.md), [mimari/veritabanı](docs/02_MIMARI_VE_VERITABANI.md), [test senaryoları](docs/06_TEST_SENARYOLARI.md) ve [kurulum rehberi](docs/09_KURULUM_VE_KULLANIM.md) dosyalarına bakın.

---

**Proje ekibi:** Berathan Karaaslan · Eyüp Nergizka · Alperen Çoban  
**Ders:** Yazılım Mimarisi ve Tasarımı · **Konu:** PRJ-5 E-Ticaret ve Sipariş Yönetim Sistemi
