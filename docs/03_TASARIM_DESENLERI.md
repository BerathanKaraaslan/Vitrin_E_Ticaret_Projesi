# Altı tasarım deseni ve abstract class açıklamaları

Bu projede yönergenin zorunlu tuttuğu **Singleton, Factory/Abstract Factory, Observer, State** için sırasıyla Singleton, Factory Method, Observer ve State uygulanmıştır. Başlangıç tasarımında seçilen iki ek desen **Strategy** ve **Template Method**'dur. Bunlar kargo algoritmasının değişmesi ve ödeme adımlarının ortaklaşması problemlerini çözmek için seçilmiştir. Kaynak: yönerge s.3; puanlar s.13.

Projede altı tasarım deseni ve üç abstract class bulunur. Hesap, fotoğraf ve veritabanı yönetimi controller, service ve repository katmanlarının sorumlulukları doğrultusunda düzenlenmiştir.

Bir desenin kanıtı dosya adı değildir. Aşağıda her desen için problem, gerçek sınıflar, çalışan akış, genişletme noktası ve desen olmasaydı ortaya çıkacak sorun açıklanır.

## 1. Singleton — mağaza kuralları

**Sınıf:** `config/ShopSettings.java`.

**Problem:** Standart/hızlı kargo bedeli, ücretsiz kargo eşiği ve sepet adet sınırı farklı yerlere kopyalanırsa bir değer değiştiğinde kodun bir kısmı eski kuralı kullanabilir. Bu kurallar uygulama boyunca ortak olmalıdır.

`ShopSettings` dışarıdan oluşturulamaz; constructor'ı `private`'tır. `getInstance()` içteki `Holder.INSTANCE` nesnesini döndürür. Sınıf `final` olduğu için başka bir sınıf onu genişletip ikinci bir davranış üretmez. Nesne değişmezdir; kullanıcıya ayar değiştirme ekranı sunulmaz.

`StandardShippingStrategy` ve `ExpressShippingStrategy`, ücretleri bu nesneden okur. `CartService`, maksimum satır adedi için aynı ayarı kullanır. Yani Singleton yalnızca tanımlanmış değil, gerçek alışveriş akışına bağlıdır.

**Sunumda göster:** `ShopSettings` içindeki private constructor ve holder; sonra `StandardShippingStrategy.calculate` içindeki `ShopSettings.getInstance()` çağrısı.

**Desen olmasaydı:** Aynı iş kuralı farklı sabitlerle kopyalanabilir, bir ekranda 49,90 TL diğer yerde farklı ücret oluşabilirdi. Singleton tek başına her nesne için önerilmez; burada ortak, değişmez ayar nesnesiyle sınırlıdır. Spring bean'lerinin varsayılan tek örnek davranışını ayrıca altıncı/yedinci bir desen olarak saymıyoruz.

## 2. Factory Method — ödeme işlemcisi oluşturma

**Paket:** `pattern/payment`.

| Rol | Sınıf / metot |
|---|---|
| Soyut üretici | `PaymentFactory` |
| Factory metodu | `protected abstract PaymentProcessor createProcessor()` |
| Somut üretici 1 | `CardPaymentFactory` |
| Somut üretici 2 | `CashOnDeliveryPaymentFactory` |
| Ürün ortak tipi | `PaymentProcessor` |
| Somut ürünler | `SimulatedCardPayment`, `CashOnDeliveryPayment` |
| Seçilen fabrikayı bulan yardımcı | `PaymentFactoryRegistry.forMethod` |

**Problem:** Sipariş servisinin her ödeme türünün somut sınıfını bilip `new` ile oluşturması, yeni ödeme tipi eklendikçe servis kodunu büyütür.

`OrderService`, seçilen `PaymentMethod` için registry'den bir `PaymentFactory` alır. Ortak `process(request)` metodu, alt sınıfın `createProcessor()` metodunu çağırır ve üretilen işlemciyle ödemeyi yürütür. Kart fabrikası kart işlemcisi, kapıda ödeme fabrikası kapıda ödeme işlemcisi üretir.

Factory Method'un asıl kısmı registry'deki harita değildir; **hangi somut ürünün yaratılacağına alt fabrika sınıfının karar vermesidir**. Registry yalnızca doğru üreticiyi bulur.

**Sunumda göster:** `PaymentFactory.process`, iki `createProcessor()` implementasyonu ve `OrderService` içindeki fabrika çağrısı. UI'da iki ödeme seçeneğiyle ayrı sipariş oluşturun.

**Desen olmasaydı:** `OrderService` kart, kapıda ödeme ve gelecekte eklenen her sınıfın oluşturulma ayrıntısını taşırdı. Yeni yöntem için yeni işlemci/fabrika eklenebilir; ödeme işinin ayrıntısı sipariş servisinden uzak kalır. Elbette yeni türün enum, form ve veritabanı kısıtına da eklenmesi gerekir; “hiçbir başka satır değişmez” iddiası doğru olmaz.

## 3. Observer — sipariş geçmişi ve bildirim

**Paket:** `pattern/observer`.

| Rol | Sınıf |
|---|---|
| Olay verisi | `OrderEvent` |
| Yayıncı | `OrderEventPublisher` |
| Gözlemci arayüzü | `OrderObserver` |
| Geçmiş gözlemcisi | `HistoryObserver` |
| Bildirim gözlemcisi | `NotificationObserver` |

**Problem:** Sipariş oluşturma veya durum değişimi, hem geçmiş kaydı hem müşteri bildirimi gerektirir. Sipariş servisi bu yan etkilerin her birinin SQL ayrıntısını bilmemelidir.

Servis `OrderEvent(orderId, customerId, actorId, previousStatus, newStatus)` üretir ve `publish(event)` çağırır. Yayıncı kayıtlı her `OrderObserver` için `onOrderEvent(event)` çağırır. `HistoryObserver`, `OrderRepository.addHistory` ile `order_history` kaydı ekler. `NotificationObserver`, `NotificationRepository.create` ile müşteriye `notifications` kaydı üretir. Yayıncı `subscribe` ve `unsubscribe` ile gözlemci listesine erişim de sağlar.

**Transaction kararı:** Gözlemciler bu projede senkron çalışır ve mevcut Spring transaction'ına katılır. `publish` üzerindeki `Propagation.MANDATORY`, işlemin transaction içinde çağrılmasını şart koşar. Gözlemcilerden biri hata verirse hata gizlenmez; sipariş, stok, geçmiş ve bildirim birlikte geri alınır. Kullanıcı ancak commit sonrası kalıcı sonucu görür. Bu yaklaşım gerçek e-posta gönderimi değildir; bütün yan etkiler aynı veritabanındadır.

**Sunumda göster:** Sipariş oluştur → detayda geçmiş satırı → bildirim ekranı. Yönetici onaylasın; müşterinin yeni bildirimini ve ikinci geçmiş satırını açın. Sonra yayıncının döngüsünü ve iki gözlemciyi gösterin.

**Desen olmasaydı:** Geçmiş/bildirim yazma kodları sipariş oluşturma, onaylama, kargolama ve iptal metotlarına kopyalanabilirdi. Yeni gözlemci `OrderObserver` uygulayarak eklenebilir; temel sipariş servisinin ilgili SQL'yi öğrenmesi gerekmez.

## 4. State — siparişin durumuna göre davranış

**Paket:** `pattern/state`.

**Soyut sınıf:** `OrderState`. **Somut sınıflar:** `CreatedState`, `ApprovedState`, `PreparingState`, `ShippedState`, `DeliveredState`, `CancelledState`.

**Problem:** Her ekran ve servis kendi `if (durum == ...)` zincirini yazarsa aynı sipariş için farklı izinler oluşabilir. Örneğin müşteri iptal edebilirken yönetici ekranı onu tekrar onaylayabilir. Duruma bağlı davranışı tek bir modelde tutmak gerekir.

`OrderStateRegistry.forStatus` mevcut durumun nesnesini bulur. `OrderService`, geçişi bu nesneye delege eder. Alt sınıflar hangi eylemi kabul ettiklerini `approve`, `prepare`, `ship`, `deliver`, `cancel` metotlarını override ederek belirler. Temel sınıfın varsayılan davranışı geçişi reddetmektir.

| State sınıfı | Kabul ettiği davranış | Ekran etiketi |
|---|---|---|
| `CreatedState` | `approve`, `cancel` | Oluşturuldu |
| `ApprovedState` | `prepare`, `cancel` | Onaylandı |
| `PreparingState` | `ship` | Hazırlanıyor |
| `ShippedState` | `deliver` | Kargoya Verildi |
| `DeliveredState` | Hiçbiri | Teslim Edildi |
| `CancelledState` | Hiçbiri | İptal Edildi |

`allowedTransitions()` UI'daki seçenekleri üretir. Fakat güvenlik bununla sınırlı değildir: sunucu `transitionTo(target)` üzerinden kuralı yeniden uygular. Kullanıcı formu değiştirip başka bir değer gönderse bile geçiş reddedilir.

**Kodda neden switch var?** `OrderState.transitionTo` içindeki switch, hedef enum değerini ilgili sanal metoda yönlendirir. “Hangi mevcut durumdan hangi geçiş yasal?” kararını switch vermez; bunu somut State sınıfının davranışı verir. Örneğin `CreatedState.ship()` temel reddetme davranışını kullanırken `PreparingState.ship()` kabul eder. Bu fark polimorfizmle uygulanır. Böylece yönergedeki yalnızca switch ile State taklidi yapmama şartı karşılanır.

Sipariş satırı veritabanında kilitlenir; geçerli yeni durum DB'ye yazılır. İptal ise ayrıca stok iadesi ve ödeme açıklaması güncellemesi yapar; bunlar aynı transaction'dadır.

**Sunumda göster:** Bir siparişi sırayla onayla/hazırla/kargola/teslim et. Terminal durumun geçiş listesi boş kalır. Ayrı bir siparişte iptal ve stok iadesini göster. `CreatedState` ile `DeliveredState`'i yan yana açın.

**Desen olmasaydı:** Mevcut durum kontrolleri servis metotlarına yayılır ve yeni bir durum eklemek riskli olurdu. State nesneleri duruma bağlı davranışları toplar; veri kaydı ve stok işlemlerinin sorumluluğu yine servistedir.

## 5. Strategy — kargo ücreti hesaplama

**Paket:** `pattern/shipping`.

`ShippingCostStrategy` arayüzü `method()` ve `calculate(BigDecimal subtotal)` metotlarını tanımlar. `StandardShippingStrategy` ücretsiz kargo eşiğini uygular. `ExpressShippingStrategy` sabit hızlı kargo ücretini döndürür. Seçilen strateji `OrderService.shippingCost` tarafından kullanılır.

**Problem:** Sipariş oluşturma, hangi kargo yönteminin hangi hesaplama algoritmasını kullandığını ayrıntılı biçimde bilmemelidir. Müşteri aynı sepet için farklı yöntem seçebilir.

Standart kargoda ara toplam ≥ 50.000 TL ise 0 TL, aksi durumda 49,90 TL alınır. Hızlı kargo her tutarda 99,90 TL'dir. İki strateji ortak ücretlerini Singleton'dan okur. Bunlar proje içi örnek kurallardır.

**Sunumda göster:** Aynı sepette standart ve hızlı kargoyu seç; toplamın farkını açıkla. Standart ücretsiz sınırını 49.999,99 TL ile 50.000,00 TL düşünce örneğiyle anlat. `calculate` metotlarını göster.

**Desen olmasaydı:** Her kargo değişikliği sipariş servisine yeni hesaplama dalları eklerdi. Strategy, değişen algoritmayı ortak sözleşmenin arkasına taşır.

**State'ten farkı:** Strategy'de müşteri birbirinin yerine kullanılabilen bir algoritma seçer. State'te izin verilen davranış, siparişin yaşam döngüsündeki mevcut durumdan kaynaklanır. İki desenin de polimorfizm kullanması onları aynı desen yapmaz.

## 6. Template Method — ödeme işleminin ortak iskeleti

**Soyut sınıf:** `PaymentProcessor`. **Somut alt sınıflar:** `SimulatedCardPayment`, `CashOnDeliveryPayment`.

`PaymentProcessor.pay(request)` **final**'dır. İşlem sırası sabittir:

1. İsteğin ve tutarın geçerli, tutarın sıfırdan büyük olduğunu doğrula.
2. `executePayment(request)` ile yönteme özgü adımı çağır.
3. Sonucu ortak `PaymentResult` biçiminde ve `DEMO-...` referansıyla döndür.

Alt sınıf ortak `pay` sırasını değiştiremez; yalnızca `executePayment` adımını uygular. Kart simülasyonu başarısızlık seçilmişse exception üretir, başarılıysa ödendi açıklaması döner. Kapıda ödeme teslimatta ödenecek açıklaması döner.

**Problem:** Her ödeme türünün tutar kontrolünü, referans üretimini ve sonuç biçimini tekrar etmesi tutarsızlık yaratır.

**Sunumda göster:** `final pay` metodu ve soyut `executePayment`; ardından iki somut implementasyon. Kart reddi seçiliyken sipariş oluşmadığını ve sepetin korunduğunu göster.

**Factory'den farkı:** Factory Method, **hangi ödeme işlemcisi nesnesinin oluşturulacağını** belirler. Template Method, **oluşturulan işlemcinin hangi ortak adımlarla çalışacağını** belirler. Aynı iş akışında farklı problemleri çözdükleri için iki ayrı desendir.

## 7. Abstract class şartı nasıl karşılanıyor?

| Abstract class | Ortak davranış | Değişken/soyut davranış | Somut alt sınıflar |
|---|---|---|---|
| `PaymentFactory` | `process` akışı | `createProcessor`, `method` | `CardPaymentFactory`, `CashOnDeliveryPaymentFactory` |
| `PaymentProcessor` | `final pay`: doğrulama ve sonuç oluşturma | `executePayment` | `SimulatedCardPayment`, `CashOnDeliveryPayment` |
| `OrderState` | `transitionTo`, varsayılan geçiş reddi | `status`, `allowedTransitions`; ilgili eylem override'ları | Altı State sınıfı |

Yönerge en az iki istiyor; üçü de gerçek ortak davranış içerir. Sadece birer isimden ibaret değillerdir. `ShippingCostStrategy` ve `OrderObserver` ise **interface**'tir; abstract class sayısına dahil edilmezler. `UserAccount` gibi Java `record` tipleri de abstract class değildir.

## 8. Desenleri kodda bulma sırası

Önce `OrderService.checkout` metodunu açın; fabrika, kargo stratejisi ve olay yayıncısının birlikte çalıştığını görün. Ardından `changeStatus/cancel` akışını açın; State ve Observer ilişkisini inceleyin. Sonra her desenin sınıfına geçin. Bu sıra, dosya isimlerini ezberlemek yerine sınıfların neden var olduğunu anlamayı sağlar.

İlgili görseller: [Class Diagram](uml/03_class.svg), [checkout Sequence Diagram](uml/04_sequence_checkout.svg), [durum diyagramı](uml/05_state.svg). Diyagram kaynakları aynı klasörde `.puml` olarak düzenlenebilir.
