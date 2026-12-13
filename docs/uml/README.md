# UML diyagramları

Yönergede istenen dört tür UML diyagramı aşağıdadır. Kaynak dosyalar **PlantUML (`.puml`)**, hazır görseller **SVG** ve **PNG** biçimindedir. SVG tarayıcıda yakınlaştırıldığında net kalır; PNG rapor/sunuya kolayca eklenebilir. Gerçek sınıf ve tablo adları kaynak kodla eşleştirilmiştir.

| Tür | Görsel | Düzenlenebilir kaynak | İçerik |
|---|---|---|---|
| Use-Case — müşteri | [SVG](01_use_case.svg) · [PNG](01_use_case.png) | [PlantUML](01_use_case.puml) | Ziyaretçi ve müşteri işlemleri |
| Use-Case — yönetici | [SVG](01b_use_case_admin.svg) · [PNG](01b_use_case_admin.png) | [PlantUML](01b_use_case_admin.puml) | Yönetici CRUD, stok, filtre ve durum işlemleri |
| Use-Case — süper admin | [SVG](01c_use_case_superadmin.svg) · [PNG](01c_use_case_superadmin.png) | [PlantUML](01c_use_case_superadmin.puml) | Hesap/rol yönetimi, tablo inceleme ve yedek |
| ER | [SVG](02_er.svg) · [PNG](02_er.png) | [PlantUML](02_er.puml) | On iki tablo, bütün alanlar, türler, PK/FK ve çokluklar |
| ER — yönetim ve fotoğraf alanları | [SVG](02b_er_yonetim.svg) · [PNG](02b_er_yonetim.png) | [PlantUML](02b_er_yonetim.puml) | Fotoğraf, hesap aktifliği/sürümü, denetim ve kurulum kayıtları |
| Class — ödeme | [SVG](03_class.svg) · [PNG](03_class.png) | [PlantUML](03_class.puml) | İki abstract class; Factory Method ve Template Method |
| Class — State | [SVG](03b_class_state.svg) · [PNG](03b_class_state.png) | [PlantUML](03b_class_state.puml) | Üçüncü abstract class ve altı somut durum |
| Class — diğer desenler | [SVG](03c_class_collaboration.svg) · [PNG](03c_class_collaboration.png) | [PlantUML](03c_class_collaboration.puml) | Observer, Strategy ve Singleton ilişkileri |
| Class — hesap ve yetki | [SVG](03d_class_management.svg) · [PNG](03d_class_management.png) | [PlantUML](03d_class_management.puml) | Üç rol, hesap servisi, oturum denetimi ve süper admin yetkisi |
| Class — fotoğraf | [SVG](03e_class_photos.svg) · [PNG](03e_class_photos.png) | [PlantUML](03e_class_photos.puml) | Görüntü doğrulama, ürünle ortak transaction ve BLOB erişimi |
| Sequence | [SVG](04_sequence_checkout.svg) · [PNG](04_sequence_checkout.png) | [PlantUML](04_sequence_checkout.puml) | Müşteri checkout, kilitler, stok, ödeme, kayıtlar ve olay |
| Sequence — ödeme ayrıntısı | [SVG](04b_sequence_payment.svg) · [PNG](04b_sequence_payment.png) | [PlantUML](04b_sequence_payment.puml) | Kargo Strategy, ödeme Factory ve Template Method etkileşimi |
| Sequence — Observer ayrıntısı | [SVG](04c_sequence_observer.svg) · [PNG](04c_sequence_observer.png) | [PlantUML](04c_sequence_observer.puml) | Gerçek gözlemciler ve repository'ler |
| State Machine — ek | [SVG](05_state.svg) · [PNG](05_state.png) | [PlantUML](05_state.puml) | İzin verilen sipariş durum geçişleri |

## Use-Case Diagram

![Vitrin kullanım senaryoları](01_use_case.svg)

![Vitrin yönetici kullanım senaryoları](01b_use_case_admin.svg)

![Vitrin süper admin kullanım senaryoları](01c_use_case_superadmin.svg)

Üç görünüm aynı uygulamanın rollerini tamamlar. Süper admin bütün yönetici işlemlerine ek olarak hesap ve veritabanı yönetimini kullanır. Müşteri iptali yalnız Oluşturuldu/Onaylandı durumunda mümkündür. Checkout boş sepet, yetersiz stok veya pasif ürünle tamamlanmaz. Yönetici de tanımlı durum geçişlerine tabidir.

## ER Diagram

![Vitrin ilişkisel veritabanı](02_er.svg)

![Vitrin yönetim ve fotoğraf veri modeli ayrıntısı](02b_er_yonetim.svg)

ER'de `*` zorunlu alanı, PK birincil anahtarı, FK yabancı anahtarı gösterir. Siparişin en az bir kalem ve oluşturma geçmişi içermesi servis/transaction kuralıdır; foreign key tek başına ebeveynin çocuk sayısını zorlamaz. Bileşik benzersiz kısıtlar diyagram notlarında belirtilir.

## Class Diagram — abstract class'lar

![Ödeme sınıfları ve iki abstract class](03_class.svg)

![Sipariş State sınıfları](03b_class_state.svg)

![Observer, Strategy ve Singleton sınıfları](03c_class_collaboration.svg)

![Hesap yetkisi ve oturum doğrulama](03d_class_management.svg)

![Ürün fotoğrafı sınıfları](03e_class_photos.svg)

Hesap ve fotoğraf diyagramları bu işlevlerin sınıf ilişkilerini gösterir. Record'larda ilgili akış açısından önemli alanlar gösterilir; bütün veritabanı alanları ER diyagramındadır.

## Sequence Diagram

![Sipariş oluşturma nesne etkileşimleri](04_sequence_checkout.svg)

Sequence diyagramları okunabilirlik için ana checkout, ödeme/kargo ve Observer ayrıntısı olarak üç parçaya ayrılmıştır. Ana akıştaki `ref` kutuları ayrıntı diyagramlarına gönderme yapar. Lifeline'larda gerçek sınıf/tip adları kullanılır. Ana diyagramda ayrı lifeline verilmeyen kullanıcı/sepet yardımcılarının çağrıları açıklama notlarında belirtilmiştir.

![Kargo ve ödeme nesne etkileşimleri](04b_sequence_payment.svg)

![Observer nesne etkileşimleri](04c_sequence_observer.svg)

## Sipariş durumları

![Sipariş yaşam döngüsü](05_state.svg)

## Diyagram kaynaklarını düzenleme

Kodda tablo, alan, sınıf adı veya durum kuralı değiştirilirse ilgili `.puml` dosyasını da güncelleyin. PlantUML kurulu bir geliştirme aracında render edebilir veya PlantUML JAR'ı ile şu komutları çalıştırabilirsiniz:

```bash
java -jar /PLANTUML_DOSYANIZIN_YOLU/plantuml.jar -charset UTF-8 -tsvg docs/uml/*.puml
java -jar /PLANTUML_DOSYANIZIN_YOLU/plantuml.jar -charset UTF-8 -tpng docs/uml/*.puml
```

Yol bir örnektir; kendi PlantUML kurulum yolunuzu yazın. Diyagramları görüntülemek için PlantUML kurmanız gerekmez; hazır görseller yeterlidir. Uygulamayı çalıştırmak için de PlantUML bağımlılığı yoktur.
