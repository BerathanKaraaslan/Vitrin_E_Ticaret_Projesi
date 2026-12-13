package com.ekip.eticaret.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Locale;

/** H2 şemasını, kullanıcılar ve siparişler korunarak uygulamayla uyumlu tutar. */
@Component("databaseMigration")
@DependsOnDatabaseInitialization
public class DatabaseMigration implements InitializingBean {
    private final JdbcTemplate jdbc;

    public DatabaseMigration(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public void afterPropertiesSet() { migrate(); }

    public void migrate() {
        // CHECK adı H2 tarafından üretilebildiğinden adı bilgi şemasından okunur.
        // Önce genişletilmiş kısıt eklenir; ancak sonra eski dar kısıt kaldırılır.
        jdbc.execute("ALTER TABLE users ADD CONSTRAINT IF NOT EXISTS ck_users_role "
                + "CHECK (role IN ('CUSTOMER','ADMIN','SUPER_ADMIN'))");
        var constraints = jdbc.queryForList("""
                SELECT tc.CONSTRAINT_NAME, cc.CHECK_CLAUSE
                FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS tc
                JOIN INFORMATION_SCHEMA.CHECK_CONSTRAINTS cc
                  ON cc.CONSTRAINT_SCHEMA=tc.CONSTRAINT_SCHEMA
                 AND cc.CONSTRAINT_NAME=tc.CONSTRAINT_NAME
                WHERE tc.TABLE_SCHEMA='PUBLIC' AND tc.TABLE_NAME='USERS'
                  AND tc.CONSTRAINT_TYPE='CHECK'
                """);
        for (var constraint : constraints) {
            String clause = constraint.get("CHECK_CLAUSE").toString().toUpperCase(Locale.ROOT);
            String name = constraint.get("CONSTRAINT_NAME").toString();
            if (clause.contains("\"ROLE\"") && clause.contains("CUSTOMER") && clause.contains("ADMIN")
                    && !clause.contains("SUPER_ADMIN")) {
                // Yalnızca veritabanının döndürdüğü tanımlayıcı; çift tırnak SQL tanımlayıcı kaçışıdır.
                jdbc.execute("ALTER TABLE users DROP CONSTRAINT \"" + name.replace("\"", "\"\"") + "\"");
            }
        }
        // Eski kısıta elle aynı ad verilmişse döngü onu da kaldırmış olabilir.
        jdbc.execute("ALTER TABLE users ADD CONSTRAINT IF NOT EXISTS ck_users_role "
                + "CHECK (role IN ('CUSTOMER','ADMIN','SUPER_ADMIN'))");
        recordVersion(1, "Temel e-ticaret, sipariş ve stok tabloları");
        recordVersion(2, "Süper admin, hesap durumu, ürün fotoğrafı ve yönetim kayıtları");
    }

    private void recordVersion(int version, String description) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM app_schema_versions WHERE version=?", Long.class, version) == 0) {
            jdbc.update("INSERT INTO app_schema_versions(version,description) VALUES(?,?)", version, description);
        }
    }
}
