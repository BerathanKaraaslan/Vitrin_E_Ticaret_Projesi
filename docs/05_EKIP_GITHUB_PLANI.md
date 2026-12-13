# Ekip, GitHub ve iki günlük çalışma planı

**Sunum tarihi:** 14 Aralık 2026, Pazartesi. Saat kullanıcı tarafından henüz belirtilmedi.  
**Ekip:** Berathan Karaaslan, Eyüp Nergizka, Alperen Çoban.

Bu belge önerilen iş bölümüdür; geçmişte yapılmış katkılar veya commit'ler olduğu iddiası değildir. Yönergeye göre her ekip üyesinin kendi GitHub hesabı olmalı, katkıları depoda görülebilmeli ve üç kişi de projenin genel yapısını açıklayabilmelidir (yönerge s.2, 4, 13).

## 1. Önerilen sorumluluklar

| Üye | Birincil inceleme ve geliştirme alanı | Açıklayacağı örnek akış | Somut katkı örneği |
|---|---|---|---|
| Berathan Karaaslan | Müşteri ekranları, giriş/profil, sepet ve rol yönetimi | Ürün → sepet → sipariş formu | Gerçek bir form iyileştirmesi, doğrulama düzeltmesi veya kullanıcı akışı testi |
| Eyüp Nergizka | Ürün/kategori/fotoğraf yönetimi, JDBC, şema ve yedek | Yönetici CRUD → SQL → kalıcı kayıt | Gerçek bir filtre geliştirmesi, DB kısıtı açıklaması veya test senaryosu |
| Alperen Çoban | Sipariş, ödeme/kargo desenleri, bildirim/geçmiş | Checkout → ödeme → stok → Observer; durum geçişleri | Gerçek bir durum testi, hata senaryosu veya kod açıklaması |

Bu dağılım değiştirilebilir. Herkes ayrıca altı desenin tamamını, transaction mantığını ve müşteri/yönetici/süper admin yetkilerini çalışır. Yalnızca isim yazmak veya aynı dosyayı gereksiz değiştirerek commit sayısını artırmak gerçek katkı değildir.

## 2. GitHub alanlarını doldurma

README'deki GitHub profil alanlarına gerçek bağlantıları yazın. Örnek biçim: `https://github.com/GERCEK_KULLANICI_ADI`. Bu metin bir kullanıcı adı değildir; kendi hesabınızla değiştirmeniz gereken şablondur. Öğrenci numaraları henüz verilmediğinden boş bırakılmıştır.

Bir ekip üyesi GitHub'da boş bir depo açar. Önerilen depo adı: `vitrin-eticaret`. Görünürlük tercihini dersin teslim koşuluna göre belirleyin; özel depo seçerseniz hocanın erişebildiğini kontrol edin. Diğer iki kişiyi depo ayarlarından collaborator olarak ekleyin ve davetlerin kabul edildiğinden emin olun.

## 3. İlk yükleme

Git kurulu olmalıdır. Aşağıdaki komutları `pom.xml` bulunan proje klasöründe çalıştırın. GitHub'da boş depo açarken ayrıca README veya `.gitignore` oluşturmazsanız ilk yükleme daha kolay olur.

```bash
git init
git branch -M main
git add .
git commit -m "Vitrin proje dosyalarını ve başlangıç belgelerini ekle"
git remote add origin https://github.com/DEPO_SAHIBI/vitrin-eticaret.git
git push -u origin main
```

`DEPO_SAHIBI` yerine gerçek hesap adını yazın. İlk commit, paketi depoya ekleyen kişinin işlemidir; projenin bütün satırlarını o kişinin tek başına yazdığı anlamına gelmez. Kullanılan başlangıç paketi/yardım ve ekipçe yapılan sonraki değişiklikler konusunda dürüst olun.

Git kimliği gerekiyorsa her öğrenci **kendi bilgisayarında, kendi gerçek GitHub hesabına uygun** bilgileri yapılandırır:

```bash
git config user.name "Kendi Adınız Soyadınız"
git config user.email "GitHub hesabınızda doğrulanmış e-posta veya GitHub noreply adresiniz"
```

Bir başkası adına commit üretmeyin. Şifre veya erişim token'ını README'ye, komut geçmişine veya kaynak koda yazmayın; GitHub'ın kendi oturum açma yönlendirmesini kullanın.

## 4. Üç kişi birlikte nasıl çalışacak?

Diğer üyeler depoyu klonlar:

```bash
git clone https://github.com/DEPO_SAHIBI/vitrin-eticaret.git
cd vitrin-eticaret
git switch -c feature/kendi-goreviniz
```

Bir görev seçin, kodu anlayın, gerçek bir değişiklik veya test ekleyin, uygulamayı deneyin ve commit edin:

```bash
git add .
git commit -m "Sepet adet doğrulamasını ve ilgili senaryoyu iyileştir"
git push -u origin feature/kendi-goreviniz
```

Commit mesajı gerçekten yapılan işi anlatmalıdır; örnek mesajı değişiklik yapmadan kullanmayın. GitHub'da Pull Request açın. Başka bir ekip üyesi değişikliği incelesin, neyi düzelttiğini açıklatıp uygun bulursa birleştirsin. Birleştirmeden sonra diğerleri güncel `main` dalını çeksin:

```bash
git switch main
git pull
```

Kendi dalınızda yarım kalmış değişiklik varken rastgele dal değiştirmeyin. IntelliJ veya VS Code'un Git arayüzü aynı işlemler için kullanılabilir.

## 5. Neleri GitHub'a koyacağız?

Kaynak kodları, `pom.xml`, Maven Wrapper dosyaları, `README.md`, SQL şeması, yapılandırma, test kaynakları ve `docs/` klasörü depoda bulunmalı. `data/` içindeki çalışma veritabanı, kişisel veri içeren indirilen yedekler ve `target/` içindeki derleme çıktıları `.gitignore` ile dışarıda tutulur. Bunun nedeni, her öğrencinin deneme verilerinin ve makinesine özgü çıktılarının kaynak koda karışmamasıdır. Örnek veri kodla yeniden oluşturulur.

Hazır JAR teslim paketinde bulunabilir; Git deposunun kaynaklardan tekrar üretilebilir olması esastır. GitHub'da bir Release hazırlamak isteğe bağlıdır. Gerçek hesap bilgileri ve özel veriler eklemeyin.

## 6. 12–14 Aralık çalışma programı

| Zaman | Çalışma | Somut çıktı |
|---|---|---|
| 12 Aralık Cumartesi — ilk oturum | Her bilgisayarda Java'yı ve uygulamayı açın; demo hesaplarını deneyin | Üç bilgisayarda giriş ve ürün sayfası |
| 12 Aralık — ikinci oturum | Görev paylaşımı, dosya gezintisi, müşteri/yönetici akışını deneme | Ortak kod okuma ve notlar |
| 12 Aralık — son oturum | GitHub deposu ve collaborator ayarı; herkes gerçek bir görev seçsin | Gerçek hesaplar, issue/branch'ler |
| 13 Aralık Pazar — ilk oturum | Kendi alanını çalış, değişikliğini/testini tamamla | İncelenebilir commit/PR |
| 13 Aralık — ikinci oturum | Altı desen + üç abstract class + dört UML türünü birlikte anlatın | Her üye 2–3 dakikalık açıklama yapabilsin |
| 13 Aralık — üçüncü oturum | Manuel kritik senaryolar; stok/iptal/erişim/kalıcılık | `06_TEST_SENARYOLARI.md` üzerinde gerçek sonuç notları |
| 13 Aralık — akşam | Zaman tutarak canlı sunum provası; sunumda kullanılacak çalışan paketi hazırla | Demo akışı ve yedek teslim paketi |
| 14 Aralık Pazartesi — sunum öncesi | Uygulamayı aç; portu, hesabı, demo verisini ve GitHub linkini kontrol et | Çalışır demo, üç hazır ekip üyesi |

Yönergede son dakika internet/bilgisayar sorunlarının mazeret sayılmayacağı özellikle vurgulanıyor (s.13–14). Bu nedenle derlenmiş JAR'ı, Java kurulumunu ve kaynak kodları sunumdan önce hazır tutun. İlk Maven derlemesini sunum anına bırakmayın.

## 7. Son teslim kontrolü

- [ ] Üç gerçek GitHub profil bağlantısı README'de.
- [ ] Öğrenci numaraları gerekiyorsa gerçek bilgilerle dolduruldu.
- [ ] Ekip üyeleri kendi katkılarını açıklayabiliyor.
- [ ] Depo linki hocanın erişebileceği şekilde paylaşılacak.
- [ ] Kaynak kod, SQL şeması, dört UML türü ve kurulum yönergeleri depoda.
- [ ] Uygulama sunum bilgisayarında açılıyor.
- [ ] Ödeme/iptal/stok, üç rol, fotoğraf, yedek ve kalıcılık testleri ekip tarafından tekrarlandı.
- [ ] Üç kişi de genel mimariyi ve altı deseni anlatabiliyor.

Bu kutular başlangıçta bilerek işaretlenmemiştir; yalnızca gerçekten tamamladığınız maddeleri işaretleyin.
