# Manuel doğrulama ve sunum testleri

Bu belge **uygulanacak senaryoları ve beklenen sonuçları** içerir. Aşağıdaki satırlar otomatik olarak “geçti” sayılmamalıdır. Ekip kendi bilgisayarında denedikten sonra tarih, kişi ve gerçek sonucu not etmelidir. Otomatik testler `src/test/java` altında, Maven sonuçları `target/surefire-reports` altında bulunur.

## Gerçek test sonuçlarının kaydı

Projede gerçekten çalıştırılan otomatik testler, tarayıcı kontrolleri, kalıcılık ve veritabanı uyumluluk sonuçları [08_DOGRULAMA_RAPORU.md](08_DOGRULAMA_RAPORU.md) dosyasında belirtilir. Aşağıdaki **80 manuel senaryo**, ekip tarafından kendi bilgisayarında uygulanacak kontrol listesidir; tamamının ayrı ayrı elle çalıştırıldığı iddiası değildir.

MockMvc, HTTP güvenliği ve gerçek Thymeleaf şablonlarını doğrulayabilir; görsel tarayıcı kontrolüyle aynı şey değildir. Bellek veritabanındaki transaction testi de dosya veritabanını kapatıp yeniden açma testinin yerine geçmez. Farklı doğrulama türlerinin sonuçlarını ayrı kaydedin.

## Hazırlık

Uygulamayı açın. Bir normal tarayıcı penceresinde müşteri, bir gizli pencere veya başka tarayıcıda yönetici hesabını kullanın. Kullanacağınız ürünün başlangıç stoğunu not edin. Silme testleri için yeni deneme kayıtları oluşturun; ders demosundaki sipariş geçmişini rastgele silmeye çalışmayın.

## 1. Müşteri ve katalog

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T01 | Yeni, geçerli e-posta ile kayıt | CUSTOMER hesabı oluşur; giriş yapılabilir |
| T02 | Aynı e-posta ile tekrar kayıt | Açıklayıcı mesaj; ikinci kullanıcı yok |
| T03 | Hatalı şifreyle giriş | Oturum açılmaz; genel giriş hatası |
| T04 | Profilde ad/telefon/adres değiştir, sayfayı yeniden aç | Değişiklik kalıcı; rol ve e-posta değişmez |
| T05 | Adın bir bölümüyle ürün ara | Uygun ürünler listelenir |
| T06 | Kategori ve fiyat aralığını birlikte uygula | Bütün seçilen koşullara uyan ürünler |
| T07 | Alt fiyatı üst fiyattan büyük yap | İşlem reddedilir, bilgi mesajı |
| T08 | Ürün detayı aç | Ad, açıklama, kategori, fiyat ve stok görünür |
| T09 | Yönetici ürünü pasif yapsın; müşteri kataloğu yenilesin | Ürün satın almaya açık değildir |

## 2. Sepet ve ödeme

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T10 | Aynı ürünü önce 1, sonra 2 adet ekle | Tek sepet satırında 3 adet; doğru toplam |
| T11 | Adedi değiştir ve bir ürünü çıkar | Sepet ve ara toplam güncellenir |
| T12 | Stoktan fazla veya 0 adet gönder | Reddedilir; negatif/uygunsuz kayıt yok |
| T13 | Sepet doluyken çıkış yap/giriş yap | Aynı müşterinin sepeti korunur |
| T14 | Boş sepetle siparişe ilerle | Sipariş oluşmaz |
| T15 | Adresi boş veya yetersiz uzunlukta bırak | Sipariş oluşmaz; adres mesajı |
| T16 | Standart/hızlı kargo seçimini karşılaştır | 49,90 TL veya eşik üstünde 0 TL; hızlı 99,90 TL |
| T17 | Kart simülasyonuyla geçerli sipariş | Sipariş/kalem oluşur, stok azalır, sepet boşalır |
| T18 | Kart için başarısız simülasyonu işaretle | Sipariş oluşmaz; stok ve sepet önceki gibi kalır |
| T19 | Kapıda ödeme seç | Sipariş “Teslimatta ödenecek” açıklamasıyla oluşur |
| T20 | Aynı checkout gönderimini tekrar gönder | Aynı işlem için ikinci sipariş/stok düşümü yok |
| T21 | Sepetteki ürünün stoğunu yönetici yetersiz hale getirsin; checkout dene | Tüm sipariş reddedilir; diğer ürünlerin stoğu da değişmez |
| T22 | Sepete eklenmiş ürünü yönetici pasif yapsın; checkout dene | Pasif ürün uyarısı; sipariş oluşmaz |

T20'nin otomatik senaryoda aynı token ile tekrarlanan servis isteği olarak doğrulanması daha pratiktir. Kullanıcı arayüzünde düğmeye çift basmayı tek güvence olarak kabul etmeyin.

## 3. Sipariş ve durumlar

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T23 | Sipariş detayını aç | Ürün satırları, eski fiyatlar, adres, tutar ve durum görünür |
| T24 | Oluşturuldu → Onaylandı | Yeni durum, geçmiş satırı ve bildirim |
| T25 | Onaylandı → Hazırlanıyor → Kargoya Verildi → Teslim Edildi | Her adım sıralı ve tutarlı |
| T26 | Oluşturuldu → Kargoya Verildi geçişini dene | Reddedilir |
| T27 | Yeni siparişi müşteri iptal etsin | Stok tam olarak sipariş adedi kadar geri gelir |
| T28 | İptal edilmiş siparişi tekrar iptal etmeye çalış | Stok ikinci kez artmaz |
| T29 | Hazırlanıyor/Kargoya Verildi/Teslim Edildi siparişini iptal etmeyi dene | Reddedilir |
| T30 | İptal veya teslim durumundan eski duruma dönmeyi dene | Reddedilir; terminal durum korunur |
| T31 | Siparişten sonra ürün adı/fiyatını değiştir | Eski siparişin ürün adı/fiyatı ve toplamı korunur |
| T32 | Kapıda ödemeli siparişi teslim edildi yap | Tahsil edildi simülasyon açıklaması |
| T33 | Kartla oluşturulmuş uygun siparişi iptal et | İade edildi simülasyon açıklaması |

## 4. Yönetici CRUD ve filtreler

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T34 | Deneme kategorisi ekle, yeniden adlandır, listele | Create/read/update görünür |
| T35 | Bu kategoriye deneme ürünü ekle; fiyat/stoğunu güncelle | Ürün CRUD ve doğrulama çalışır |
| T36 | İçinde ürün bulunan kategoriyi silmeye çalış | İlişkiyi açıklayan mesajla reddedilir |
| T37 | Siparişte hiç kullanılmamış deneme ürünü sil; sonra boş kategoriyi sil | İki kayıt fiziksel olarak silinir |
| T38 | Sipariş kaleminde kullanılan ürünü silmeye çalış | Silinmez; pasifleştirme önerilir |
| T39 | Negatif stok, sıfır/negatif fiyat veya aynı kategori adını gönder | Reddedilir |
| T40 | Ürün ad/kategori filtreleri | Uygun yönetici listesi |
| T41 | Müşteri, tarih, durumla sipariş filtrele | Sadece eşleşen siparişler |
| T42 | Ters tarih aralığı gir | Açıklayıcı mesaj; geçersiz aralıkla sorgu yok |

## 5. Yetkilendirme, Observer ve kalıcılık

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T43 | Müşteri hesabıyla `/admin` aç | Erişim reddi |
| T44 | İkinci müşteri hesabıyla ilk müşterinin `/orders/{id}` adresini aç | Sipariş bilgisi görünmez; erişim reddi |
| T45 | İkinci müşteri başka siparişi iptal etmeyi denesin | İptal yok, stok değişmez |
| T46 | Bildirim ekranında bir bildirimi okundu yap | Yalnız ilgili kullanıcının kaydı değişir |
| T47 | Sipariş oluştur/onayla/iptal et | Her başarılı olay için geçmiş ve bildirim oluşur |
| T48 | Uygulamayı normal durdur, aynı klasörden yeniden başlat | Kullanıcı, ürün, sepet ve siparişler korunur |
| T49 | Çıkıştan sonra korumalı sayfa aç | Giriş gerektirir |
| T50 | Oturumu olmayan veya CSRF'siz POST dene (otomatik test) | Durum değiştiren işlem reddedilir |

## 6. Süper admin ve hesap yönetimi

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T51 | Süper adminle kullanıcı ve veritabanı ekranlarını aç | İki yönetim alanı da görünür |
| T52 | Normal yöneticiyle `/superadmin/users` ve `/superadmin/database` aç | Erişim reddi |
| T53 | Müşteriyle süper admin POST uçlarına istek gönder | Yetki reddi; hiçbir hesap değişmez |
| T54 | Süper admin yeni yönetici hesabı oluştursun | Kayıt kalıcı, yönetici giriş yapabilir |
| T55 | Kayıt formuna ilave `role=SUPER_ADMIN` gönder | Yeni kayıt yalnız CUSTOMER olur |
| T56 | Açık yönetici hesabının rolünü müşteri yap | Eski oturum sonraki istekte yönetici erişimi sağlayamaz |
| T57 | Açık müşteri hesabını devre dışı bırak | Mevcut oturum geçersizleşir; yeni giriş reddedilir |
| T58 | Şifreyi yeniden belirle | Yeni şifreyle giriş olur; eski şifre/oturum geçersizdir; açık şifre DB'de yoktur |
| T59 | Kendi rol/aktifliğini veya son aktif süper admini değiştirmeyi dene | İşlem reddedilir; en az bir aktif süper admin korunur |
| T60 | Geçerli ve reddedilen hesap yönetimi işlemlerini karşılaştır | Başarılı değişiklik denetim kaydına girer; hata yarım güncelleme bırakmaz |

## 7. Ürün fotoğrafları

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T61 | Geçerli JPG ve PNG dosyasıyla ürün kaydet | Önizleme, katalog ve detay fotoğrafı görünür |
| T62 | Fotoğraf seçmeden yeni ürün kaydet | Mevcut simge gösterilir; dosya zorunlu değildir |
| T63 | Fotoğrafı değiştir, mağazayı yenile | Yeni fotoğraf gelir; eski görsel takılı kalmaz |
| T64 | Fotoğrafı kaldır seçeneğiyle kaydet | Ürün korunur; fotoğraf kalkar ve simge görünür |
| T65 | SVG, metin veya sahte `.jpg` gönder | Dosya reddedilir; açıklayıcı mesaj |
| T66 | 5 MiB sınırını aşan dosya gönder | Boyut uyarısı; uygulama kullanılabilir kalır |
| T67 | Boyut veya 16 milyon piksel sınırını aşan fotoğraf gönder | Görüntü reddedilir |
| T68 | Geçersiz fotoğrafla ürün fiyatını da değiştirmeyi dene | Fotoğraf hatası ürün kaydında yarım değişiklik bırakmaz |
| T69 | Pasif ürünün fotoğraf URL'sini ziyaretçi olarak aç | Görüntüye erişim yok; yönetici ürünü düzenleyebilir |

## 8. Veritabanı, kalıcılık ve yedekleme

| No | İşlem | Beklenen sonuç |
|---|---|---|
| T70 | Süper admin tablo ve sayfa seçsin | Kayıt sayısı ve ilgili sayfanın verileri görünür |
| T71 | Kullanıcı/fotoğraf tablolarını önizle | Şifre özeti ve ham fotoğraf baytları açık gösterilmez |
| T72 | Tablo parametresine izin listesi dışında ad/SQL metni gönder | Geçersiz seçim reddedilir; SQL çalışmaz |
| T73 | CSRF'siz veya yetkisiz yedek isteği gönder | ZIP indirmesine izin verilmez |
| T74 | Süper admin yedek indirsin | ZIP içinde `schema-data.sql` ve `README.txt`; fotoğraflar yedeğe dahildir |
| T75 | Yedeği yeni boş hedefe geri yükle | Kullanıcı, katalog, sipariş ve fotoğraflar geri gelir |
| T76 | Var olan `.mv.db` hedefinin üzerine geri yüklemeyi dene | Araç işlemi reddeder; mevcut dosya korunur |
| T77 | Kayıt içeren veritabanında başlangıç şema kontrolünü çalıştır | Mevcut hesaplar/ürünler/siparişler korunur; gerekli alan ve tablolar hazırdır |
| T78 | Fotoğraf ve hesap değişikliğinden sonra uygulamayı kapatıp aç | Fotoğraf, rol, aktiflik ve diğer kayıtlar korunur |
| T79 | Aynı veritabanıyla uygulamayı tekrar başlat | Şema güvenle tekrar kontrol edilir; demo verileri/şifreler sıfırlanmaz |
| T80 | Süper adminle ürün, fotoğraf ve sipariş yönetimini dene | Normal yöneticinin bütün mağaza yetkileri çalışır |

## 9. Gerçek test kaydı şablonu

| Tarih/saat | Test no | Deneyen | Gerçek sonuç | Gerekirse hata ve düzeltme |
|---|---|---|---|---|
| Doldurulacak | Doldurulacak | Doldurulacak | Henüz ekipçe uygulanmadı | — |

Başarı sonucu yalnızca testte çalıştırılan kod ve ortama ilişkindir. Kod değişikliğinden sonra doğrudan etkilenen senaryoları tekrar uygulayın. Bir test başarısızsa sonucu gizlemek yerine hatayı, düzeltmeyi ve tekrar sonucunu kaydedin.
