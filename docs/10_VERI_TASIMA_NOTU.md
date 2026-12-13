# Mevcut veritabanı kayıtlarını koruyarak Vitrin'i açma

**Yeni kurulum:** Mevcut kullanıcı veya sipariş verisi taşımayacaksanız ZIP'i çıkarıp `baslat.bat` ile açın. İlk çalıştırmada `data/vitrin.mv.db` dosyası kendiliğinden oluşur; 12 örnek dizüstü bilgisayar tanımlanır.

**Eski projenizdeki kayıtları korumak için:**

1. IntelliJ ve `baslat.bat` ile açık olan uygulamayı tamamen durdurun. Veritabanı kullanılırken `.mv.db` dosyasını yeniden adlandırmayın.
2. Eski proje klasöründeki `data` klasörünün bir **yedek kopyasını** başka konuma alın. Yeni proje klasöründeki olası `data` klasörünü de ayrı yedekleyin.
3. Eski projenin `data` klasöründeki **mevcut `.mv.db` dosyasını** yeni projenin (içinde `pom.xml` bulunan) `data` klasörüne kopyalayın; kopyanın adını **`vitrin.mv.db`** yapın. Kaynak dosyayı silmeyin; yalnız kopya üzerinde çalışın.
4. Yeni projeyi `baslat.bat` veya IntelliJ'deki `EticaretApplication.java` ile açın. IntelliJ'in **Working directory** değeri `pom.xml` bulunan proje klasörünü göstermelidir.
5. Kullanıcı hesabınızla giriş yapıp geçmiş siparişleri kontrol edin. Eski örnek ürünler stok/sipariş geçmişi için veritabanında kalır, fakat mağazadan satışa kapatılır; 12 dizüstü bilgisayar örneği eklenir. Sizin oluşturduğunuz ürünler ve kayıtlar korunur. Mağaza filtresinde aktif ürünü olmayan kategoriler gösterilmez.
6. Son olarak süper admin hesabından **Veritabanı & yedek** ekranına girip bir yedek indirin.

> **Dikkat:** Mevcut yeni `data/vitrin.mv.db` dosyasının üzerine yazarsanız, onun içindeki verileri kaybedebilirsiniz. Önce iki klasörü ayrı ayrı yedekleyin. Veri taşıma işlemi ilk açılışta uygulamanın tablo/şema hazırlama kodu tarafından tamamlanır.

Bu işlem gerekmiyorsa dosya taşımanız şart değildir. Uygulama kendi kalıcı veritabanını otomatik oluşturur.
