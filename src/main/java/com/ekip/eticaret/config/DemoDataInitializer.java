package com.ekip.eticaret.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.DependsOn;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Vitrin örnek laptop kataloğu: ilk kurulumda veya katalog geçişinde idempotent çalışır. */
@Component
@DependsOn("databaseMigration")
@ConditionalOnProperty(name = "app.seed-demo", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements CommandLineRunner {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String CATALOG_MARKER = "demo.vitrin-laptop-catalog";
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    public DemoDataInitializer(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class) == 0) {
            addUser("Mağaza Yöneticisi", "admin@demo.com", "Admin123!", "ADMIN", "");
            addUser("Demo Müşteri", "musteri@demo.com", "Musteri123!", "CUSTOMER",
                    "Karakaş Mahallesi, Üniversite Caddesi No: 14, Merkez / Kırklareli");
            addUser("İkinci Müşteri", "ikinci@demo.com", "Musteri123!", "CUSTOMER",
                    "İstasyon Mahallesi, Örnek Sokak No: 7, Merkez / Kırklareli");
        }
        seedSuperAdminOnce();
        seedLaptopCatalogOnce();
    }

    /** Var olan kullanıcıların hesaplarını ve şifrelerini değiştirmeden yönetici hesabını hazırlar. */
    private void seedSuperAdminOnce() {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM app_metadata WHERE meta_key='demo.super-admin.v2'", Integer.class) > 0)
            return;
        String email = "existing-super-admin";
        if (jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role='SUPER_ADMIN'", Integer.class) == 0) {
            email = "superadmin@demo.com";
            int suffix = 2;
            while (jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email=?", Integer.class, email) > 0)
                email = "superadmin" + suffix++ + "@demo.com";
            addUser("Sistem Yöneticisi", email, "SuperAdmin123!", "SUPER_ADMIN", "");
        }
        jdbc.update("INSERT INTO app_metadata(meta_key,meta_value) VALUES('demo.super-admin.v2',?)", email);
    }

    /** Önceki demo ürünlerini sipariş geçmişini bozmadan pasifleştirip güncel laptop kataloğunu kurar. */
    private void seedLaptopCatalogOnce() {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM app_metadata WHERE meta_key=?", Integer.class, CATALOG_MARKER) > 0)
            return;
        String[] oldDemoNames = {
                "Kablosuz Kulaklık", "Mekanik Klavye", "Kablosuz Mouse", "Seramik Kupa",
                "Masa Lambası", "Noktalı Defter", "Kalem Seti", "Günlük Sırt Çantası",
                "Çelik Termos", "USB-C Çoklayıcı"
        };
        for (String oldName : oldDemoNames) {
            jdbc.update("UPDATE products SET active=FALSE WHERE name=? AND active=TRUE", oldName);
        }
        category("Oyun Laptopları", "Yüksek performans odaklı dizüstü oyun bilgisayarları.");
        category("İş ve Okul", "Ders, ofis, uzaktan çalışma ve günlük üretkenlik için dizüstü bilgisayarlar.");
        category("İnce ve Hafif", "Hareket halindeyken rahat kullanım sağlayan taşınabilir modeller.");

        // Marka ve aile adları tanıtım amaçlıdır. Fiyatlar, donanım varyantları ve stoklar temsilidir.
        product("Oyun Laptopları", "HP Victus 15 Gaming", "Örnek yapılandırma: Intel Core i5, 16 GB RAM, 512 GB SSD, 15,6 inç FHD 144 Hz ekran, GeForce RTX 4050. Oyun ve ders için dengeli seçenek.", "39999.90", 14, "laptop-01");
        product("Oyun Laptopları", "Monster Abra A5", "Örnek yapılandırma: Intel Core i7 sınıfı işlemci, 16 GB RAM, 512 GB SSD, 15,6 inç FHD ekran, bağımsız ekran kartı.", "42999.00", 11, "laptop-02");
        product("Oyun Laptopları", "ASUS TUF Gaming A15", "Örnek yapılandırma: AMD Ryzen 7, 16 GB RAM, 1 TB SSD, 15,6 inç yüksek yenileme hızlı ekran, RTX serisi grafik.", "57999.00", 8, "laptop-03");
        product("Oyun Laptopları", "Lenovo LOQ 15", "Örnek yapılandırma: Intel Core i5, 16 GB RAM, 512 GB NVMe SSD, 15,6 inç FHD ekran, NVIDIA grafik.", "44999.00", 12, "laptop-04");
        product("Oyun Laptopları", "Acer Nitro V 15", "Örnek yapılandırma: Intel Core i5, 16 GB RAM, 512 GB SSD, 15,6 inç yüksek yenileme hızlı ekran.", "38999.90", 15, "laptop-05");
        product("Oyun Laptopları", "MSI Katana 15", "Örnek yapılandırma: Intel Core i7, 16 GB RAM, 1 TB SSD, 15,6 inç FHD ekran ve RTX sınıfı grafik.", "62999.00", 5, "laptop-06");
        product("Oyun Laptopları", "Monster Tulpar T7", "Örnek yapılandırma: Intel Core Ultra 9 sınıfı işlemci, 16 GB RAM, 1 TB SSD, 17,3 inç QHD ekran.", "84999.00", 3, "laptop-07");
        product("Oyun Laptopları", "Casper Excalibur G870", "Örnek yapılandırma: Intel Core i7, 16 GB RAM, 1 TB SSD, 15,6 inç yüksek yenileme hızlı ekran.", "52999.00", 9, "laptop-08");
        product("İş ve Okul", "Lenovo IdeaPad Slim 5", "Örnek yapılandırma: AMD Ryzen 5, 16 GB RAM, 512 GB SSD, 14 inç ekran. Ders ve ofis işlerine uygun.", "32999.00", 20, "laptop-09");
        product("İş ve Okul", "HP Pavilion 15", "Örnek yapılandırma: Intel Core i5, 16 GB RAM, 512 GB SSD, 15,6 inç IPS ekran. Günlük üretkenlik için.", "34999.00", 16, "laptop-10");
        product("İş ve Okul", "ASUS Vivobook 16", "Örnek yapılandırma: Intel Core i5, 16 GB RAM, 512 GB SSD, 16 inç ekran. Çalışma ve eğitim için.", "29999.90", 18, "laptop-11");
        product("İnce ve Hafif", "Acer Swift Go 14", "Örnek yapılandırma: Intel Core Ultra 5, 16 GB RAM, 512 GB SSD, 14 inç ekran. İnce ve taşınabilir tasarım.", "47999.00", 7, "laptop-12");

        jdbc.update("INSERT INTO app_metadata(meta_key,meta_value) VALUES(?,?)", CATALOG_MARKER, "12 örnek dizüstü bilgisayar; fiyatlar temsilidir");
        log.info("Vitrin katalog kurulumu tamamlandı: 12 laptop. Kayıtlı siparişler korundu.");
    }

    private void addUser(String name, String email, String password, String role, String address) {
        jdbc.update("INSERT INTO users(full_name,email,phone,address,password_hash,role) VALUES(?,?,?,?,?,?)",
                name, email, "", address, encoder.encode(password), role);
    }

    private void category(String name, String description) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM categories WHERE name=?", Integer.class, name) == 0)
            jdbc.update("INSERT INTO categories(name,description) VALUES(?,?)", name, description);
    }

    private void product(String category, String name, String description, String price, int stock, String icon) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM products WHERE name=?", Integer.class, name) > 0)
            return;
        Long categoryId = jdbc.queryForObject("SELECT id FROM categories WHERE name=?", Long.class, category);
        jdbc.update("INSERT INTO products(category_id,name,description,price,stock,active,icon) VALUES(?,?,?,?,?,TRUE,?)",
                categoryId, name, description, new BigDecimal(price), stock, icon);
    }
}
