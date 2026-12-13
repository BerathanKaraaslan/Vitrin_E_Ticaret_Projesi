package com.ekip.eticaret;

import com.ekip.eticaret.config.DatabaseMigration;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseMigrationTest {
    @Test void legacySchemaUpgradesWithoutLosingRecordsAndCanRestart() {
        var source = new DriverManagerDataSource("jdbc:h2:mem:migration_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(source);
        new ResourceDatabasePopulator(new ClassPathResource("legacy-schema.sql")).execute(source);
        jdbc.update("INSERT INTO users(full_name,email,password_hash,role) VALUES('Eski Kullanıcı','eski@test.com','orijinal-hash','CUSTOMER')");
        jdbc.update("INSERT INTO categories(name) VALUES('Eski Kategori')");
        jdbc.update("INSERT INTO products(category_id,name,price,stock) VALUES(1,'Eski Ürün',123.45,7)");
        jdbc.update("INSERT INTO cart_items(user_id,product_id,quantity) VALUES(1,1,2)");
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(source);
        var migration = new DatabaseMigration(jdbc);
        migration.migrate();
        var firstDate = jdbc.queryForObject("SELECT applied_at FROM app_schema_versions WHERE version=2", java.sql.Timestamp.class);
        assertEquals("orijinal-hash", jdbc.queryForObject("SELECT password_hash FROM users WHERE id=1", String.class));
        assertTrue(jdbc.queryForObject("SELECT active FROM users WHERE id=1", Boolean.class));
        assertEquals(0, jdbc.queryForObject("SELECT auth_version FROM users WHERE id=1", Long.class));
        assertEquals(7, jdbc.queryForObject("SELECT stock FROM products WHERE id=1", Integer.class));
        assertEquals(2, jdbc.queryForObject("SELECT quantity FROM cart_items WHERE user_id=1", Integer.class));
        jdbc.update("INSERT INTO users(full_name,email,password_hash,role) VALUES('Süper','super@test.com','hash','SUPER_ADMIN')");
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("UPDATE users SET role='INVALID' WHERE id=1"));
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(source);
        migration.migrate();
        assertEquals(firstDate, jdbc.queryForObject("SELECT applied_at FROM app_schema_versions WHERE version=2", java.sql.Timestamp.class));
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM app_schema_versions", Integer.class));
        assertEquals(2, jdbc.queryForObject("SELECT COUNT(*) FROM users", Integer.class));
    }
}
