package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** Süper admin için izinli tabloların salt okunur görünümü ve tam veritabanı yedeği. */
@Service
public class DatabaseService {
    private static final int PAGE_SIZE = 20;
    private static final List<TableDefinition> TABLES = List.of(
        new TableDefinition("users", "Kullanıcılar", "Hesap bilgileri ve yetkiler. Şifre özetleri ekranda gösterilmez.",
            "SELECT id,full_name,email,role,active,phone,address FROM users", "id"),
        new TableDefinition("categories", "Kategoriler", "Ürün kategorileri ve açıklamaları.",
            "SELECT id,name,description FROM categories", "id"),
        new TableDefinition("products", "Ürünler", "Katalog, fiyat, stok ve satış durumu.",
            "SELECT id,category_id,name,price,stock,active,icon,description FROM products", "id"),
        new TableDefinition("product_images", "Ürün fotoğrafları", "Fotoğraflar ikili veri olarak saklanır; burada dosya bilgileri gösterilir.",
            "SELECT product_id,file_name,content_type,width,height,OCTET_LENGTH(image_data) AS bytes,updated_at FROM product_images", "product_id"),
        new TableDefinition("cart_items", "Sepetler", "Müşterilerin henüz siparişe dönüşmemiş sepetleri.",
            "SELECT user_id,product_id,quantity FROM cart_items", "user_id,product_id"),
        new TableDefinition("orders", "Siparişler", "Teslimat, tutar, ödeme ve sipariş durumu.",
            "SELECT id,customer_id,status,created_at,delivery_address,subtotal,shipping_fee,total,payment_method,payment_status,shipping_method FROM orders", "id DESC"),
        new TableDefinition("order_items", "Sipariş kalemleri", "Sipariş anındaki ürün adı, fiyat ve miktar korunur.",
            "SELECT id,order_id,product_id,product_name,unit_price,quantity FROM order_items", "id DESC"),
        new TableDefinition("order_history", "Sipariş geçmişi", "Durum değişiklikleri ve işlemi yapan kullanıcı.",
            "SELECT id,order_id,previous_status,new_status,actor_id,created_at FROM order_history", "id DESC"),
        new TableDefinition("notifications", "Bildirimler", "Müşteriye iletilen sipariş bildirimleri.",
            "SELECT id,user_id,order_id,message,created_at,is_read FROM notifications", "id DESC"),
        new TableDefinition("user_management_log", "Yetki işlem geçmişi", "Hesap oluşturma, yetki, durum ve şifre değiştirme işlemleri.",
            "SELECT id,actor_id,target_id,action,details,created_at FROM user_management_log", "id DESC"),
        new TableDefinition("app_schema_versions", "Kurulum kayıtları", "Veritabanı şemasını hazırlayan işlemlerin kayıtları.",
            "SELECT version,description,applied_at FROM app_schema_versions", "version"),
        new TableDefinition("app_metadata", "Kurulum bilgileri", "Bir defa uygulanacak başlangıç işlemlerinin kayıtları.",
            "SELECT meta_key,meta_value FROM app_metadata", "meta_key")
    );

    private final JdbcTemplate jdbc;
    private final UserService users;

    public DatabaseService(JdbcTemplate jdbc, UserService users) {
        this.jdbc = jdbc;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public DatabaseInfo info() {
        users.requireSuperAdmin();
        String path = jdbc.queryForObject("CALL DATABASE_PATH()", String.class);
        String version = jdbc.queryForObject("CALL H2VERSION()", String.class);
        var tables = new ArrayList<TableSummary>();
        for (var definition : TABLES) {
            tables.add(new TableSummary(definition.key(), definition.label(), count(definition)));
        }
        return new DatabaseInfo("H2", version, path == null ? "Bellek veritabanı (test)" : path + ".mv.db",
            path != null, jdbc.queryForObject("SELECT MAX(version) FROM app_schema_versions", Integer.class), tables);
    }

    @Transactional(readOnly = true)
    public TablePreview preview(String key, int requestedPage) {
        users.requireSuperAdmin();
        var definition = definition(key);
        long total = count(definition);
        int pageCount = (int) Math.max(1, Math.min(Integer.MAX_VALUE, (total + PAGE_SIZE - 1) / PAGE_SIZE));
        int page = Math.max(1, Math.min(requestedPage, pageCount));
        long offset = (long) (page - 1) * PAGE_SIZE;
        String sql = definition.select() + " ORDER BY " + definition.orderBy() + " LIMIT ? OFFSET ?";
        return jdbc.query(sql, rs -> {
            var headers = new ArrayList<String>();
            var rows = new ArrayList<List<String>>();
            int columns = rs.getMetaData().getColumnCount();
            for (int i = 1; i <= columns; i++) headers.add(rs.getMetaData().getColumnLabel(i).toLowerCase(java.util.Locale.ROOT));
            while (rs.next()) {
                var row = new ArrayList<String>();
                for (int i = 1; i <= columns; i++) {
                    Object value = rs.getObject(i);
                    String text = value == null ? "—" : value.toString();
                    row.add(text.length() > 220 ? text.substring(0, 220) + "…" : text);
                }
                rows.add(row);
            }
            return new TablePreview(definition.key(), definition.label(), definition.description(), headers, rows,
                total, page, pageCount, PAGE_SIZE);
        }, PAGE_SIZE, offset);
    }

    @Transactional(readOnly = true)
    public List<ColumnInfo> columns(String key) {
        users.requireSuperAdmin();
        var definition = definition(key);
        return jdbc.query("""
            SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE, CHARACTER_MAXIMUM_LENGTH
            FROM INFORMATION_SCHEMA.COLUMNS
            WHERE TABLE_SCHEMA='PUBLIC' AND TABLE_NAME=? ORDER BY ORDINAL_POSITION
            """, (rs, row) -> new ColumnInfo(rs.getString("COLUMN_NAME").toLowerCase(java.util.Locale.ROOT),
                rs.getString("DATA_TYPE"), "YES".equals(rs.getString("IS_NULLABLE"))),
            definition.key().toUpperCase(java.util.Locale.ROOT));
    }

    /** Sabit SCRIPT komutu tüm tabloları ve fotoğraf BLOB'larını birlikte dışa aktarır. */
    public void writeBackup(OutputStream output) throws IOException {
        users.requireSuperAdmin();
        try (var zip = new ZipOutputStream(output, StandardCharsets.UTF_8)) {
            zip.putNextEntry(new ZipEntry("schema-data.sql"));
            try {
                jdbc.query("SCRIPT SIMPLE COLUMNS NOSETTINGS BLOCKSIZE 4096", rs -> {
                    try {
                        zip.write(rs.getString(1).getBytes(StandardCharsets.UTF_8));
                        zip.write('\n');
                    } catch (IOException exception) { throw new UncheckedIOException(exception); }
                });
            } catch (UncheckedIOException exception) { throw exception.getCause(); }
            zip.closeEntry();
            zip.putNextEntry(new ZipEntry("README.txt"));
            String readme = """
                VİTRİN — TAM VERİTABANI YEDEĞİ

                schema-data.sql: tablolar, kayıtlar, ilişkiler, kullanıcı şifre özetleri ve ürün fotoğrafları.
                Fotoğraflar ayrıca bir klasörde değildir; product_images tablosunun BLOB alanında bulunur.

                GERİ YÜKLEME
                1. Vitrin uygulamasını durdurun. Mevcut data klasörünü koruyun.
                2. Proje klasöründe terminal açın.
                3. Windows: database\\geri-yukle.bat "YEDEK_DOSYASININ_TAM_YOLU.zip" ".\\data-geri-yuklenen\\vitrin"
                   Linux/macOS: ./database/geri-yukle.sh "/yedek/dosyasi.zip" "./data-geri-yuklenen/vitrin"
                4. Hedefte daha önce veritabanı varsa araç üzerine yazmayı reddeder. Yeni bir hedef seçin.
                5. Uygulamayı VITRIN_DATA_DIR=data-geri-yuklenen ile başlatıp kayıtları kontrol edin.
                   Kontrol ettikten sonra, uygulama kapalıyken geri yüklenen vitrin.mv.db dosyasını
                   eski dosyanın bir kopyasını saklayarak proje içindeki data klasörüne alabilirsiniz.

                Varsayılan veritabanı kullanıcısı sa; DB_PASSWORD belirtilmemişse parola boştur.
                Yeni veritabanına uygulanacak parola DB_PASSWORD ortam değişkeninden alınır.
                Yalnızca kendi uygulamanızdan aldığınız yedeği geri yükleyin.
                """;
            zip.write((readme + "\nYedek zamanı (UTC): " + Instant.now() + "\n").getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
            zip.finish();
        }
    }

    private TableDefinition definition(String key) {
        return TABLES.stream().filter(table -> table.key().equals(key)).findFirst()
            .orElseThrow(() -> new BusinessException("Bu tablo görüntülenemiyor. Listeden bir tablo seçiniz."));
    }
    private long count(TableDefinition table) {
        // Tablo adı HTTP girdisinden değil yukarıdaki sabit izin listesinden gelir.
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table.key(), Long.class);
    }

    private record TableDefinition(String key, String label, String description, String select, String orderBy) { }
    public record TableSummary(String key, String label, long count) { }
    public record DatabaseInfo(String engine, String engineVersion, String file, boolean persistent,
                               int schemaVersion, List<TableSummary> tables) { }
    public record ColumnInfo(String name, String type, boolean nullable) { }
    public record TablePreview(String key, String label, String description, List<String> headers,
                               List<List<String>> rows, long total, int page, int pageCount, int pageSize) { }
}
