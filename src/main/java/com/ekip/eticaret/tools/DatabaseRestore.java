package com.ekip.eticaret.tools;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.DriverManager;
import java.util.Locale;
import java.util.zip.ZipFile;

/** Çevrimdışı geri yükleme: var olan veritabanının üzerine hiçbir zaman yazmaz. */
public final class DatabaseRestore {
    private static final long MAX_SQL_BYTES = 1024L * 1024 * 1024;
    private DatabaseRestore() { }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Kullanim: geri-yukle <yedek.zip veya schema-data.sql> <yeni/veritabani/yolu/vitrin>");
            System.err.println("Hedef .mv.db uzantisi olmadan yazilir. Mevcut veritabaninin uzerine yazilmaz.");
            System.exit(2);
        }
        try {
            Path result = restore(Path.of(args[0]), Path.of(args[1]), System.getenv().getOrDefault("DB_PASSWORD", ""));
            System.out.println("Geri yukleme tamamlandi: " + result);
            System.out.println("Eski veritabani korunmustur. Uygulamayi bu veri klasoruyle baslatarak kayitlari kontrol edin.");
        } catch (Exception exception) {
            System.err.println("Geri yukleme yapilamadi: " + exception.getMessage());
            System.err.println("Mevcut data klasorunu silmeyin. Hatayi giderip YENI bir hedef yol secin.");
            System.exit(1);
        }
    }

    public static Path restore(Path source, Path target, String password) throws Exception {
        source = source.toAbsolutePath().normalize();
        target = target.toAbsolutePath().normalize();
        if (!Files.isRegularFile(source)) throw new IllegalArgumentException("Yedek dosyasi bulunamadi: " + source);
        if (target.toString().contains(";") || target.toString().contains("\n") || target.toString().contains("\r"))
            throw new IllegalArgumentException("Hedef dosya yolu gecersiz.");
        if (target.getFileName() == null || target.toString().toLowerCase(Locale.ROOT).endsWith(".mv.db"))
            throw new IllegalArgumentException("Hedef yolu .mv.db uzantisi olmadan yazin; ornek: data-geri-yuklenen/vitrin");
        Path databaseFile = Path.of(target + ".mv.db");
        for (String suffix : new String[]{".mv.db", ".lock.db", ".trace.db"}) {
            if (Files.exists(Path.of(target + suffix)))
                throw new IllegalArgumentException("Hedefte dosya var; uzerine yazilmadi: " + target + suffix);
        }
        Files.createDirectories(target.getParent());
        // İki geri yükleme aynı hedefi seçerse yalnızca biri devam eder.
        Path guard = Path.of(target + ".restore.lock");
        Files.createFile(guard);
        Path extracted = null;
        try {
            if (Files.exists(databaseFile)) throw new IllegalArgumentException("Hedef veritabani zaten var; uzerine yazilmadi.");
            Path sql = source;
            if (source.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".zip")) {
                extracted = Files.createTempFile("vitrin-restore-", ".sql");
                try (ZipFile zip = new ZipFile(source.toFile())) {
                    var entry = zip.getEntry("schema-data.sql");
                    if (entry == null || entry.isDirectory()) throw new IllegalArgumentException("ZIP icinde schema-data.sql bulunamadi.");
                    try (InputStream input = zip.getInputStream(entry);
                         var output = Files.newOutputStream(extracted, StandardOpenOption.TRUNCATE_EXISTING)) {
                        byte[] buffer = new byte[8192];
                        long total = 0;
                        int read;
                        while ((read = input.read(buffer)) != -1) {
                            total += read;
                            if (total > MAX_SQL_BYTES) throw new IOException("Yedek SQL dosyasi 1 GB sinirini asiyor.");
                            output.write(buffer, 0, read);
                        }
                    }
                }
                sql = extracted;
            } else if (!source.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".sql")) {
                throw new IllegalArgumentException("Yedek .zip veya .sql biciminde olmalidir.");
            }
            if (Files.size(sql) > MAX_SQL_BYTES) throw new IllegalArgumentException("Yedek SQL dosyasi 1 GB sinirini asiyor.");
            // H2 sürücüsü hazır Spring Boot JAR'ındaki bağımlılıklardan yüklenir.
            Class.forName("org.h2.Driver");
            try (var connection = DriverManager.getConnection("jdbc:h2:file:" + target + ";DB_CLOSE_ON_EXIT=FALSE", "sa", password);
                 var statement = connection.createStatement()) {
                String quotedPath = sql.toString().replace("'", "''");
                statement.execute("RUNSCRIPT FROM '" + quotedPath + "' CHARSET 'UTF-8'");
                // Yanlış dosyanın boş/ilgisiz bir veritabanı oluşturduğunu sessizce kabul etmeyelim.
                try (var result = statement.executeQuery("SELECT COUNT(*) FROM users")) { result.next(); }
                try (var result = statement.executeQuery("SELECT COUNT(*) FROM products")) { result.next(); }
                try (var result = statement.executeQuery("SELECT COUNT(*) FROM orders")) { result.next(); }
                statement.execute("CHECKPOINT SYNC");
            }
            return databaseFile;
        } finally {
            if (extracted != null) Files.deleteIfExists(extracted);
            Files.deleteIfExists(guard);
        }
    }
}
