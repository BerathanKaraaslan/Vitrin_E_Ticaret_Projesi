package com.ekip.eticaret;

import com.ekip.eticaret.service.DatabaseService;
import com.ekip.eticaret.tools.DatabaseRestore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

@SpringBootTest(properties = {"spring.datasource.url=jdbc:h2:mem:database_test;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000", "app.seed-demo=true"})
@AutoConfigureMockMvc
@Transactional
class DatabaseManagementTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired DatabaseService database;
    @TempDir Path temp;

    @Test void ordinaryAdminAndCustomerCannotViewOrExportDatabase() throws Exception {
        for (String[] account : new String[][]{{"admin@demo.com", "ADMIN"}, {"musteri@demo.com", "CUSTOMER"}}) {
            mvc.perform(get("/superadmin/database").with(user(account[0]).roles(account[1]))).andExpect(status().isForbidden());
            mvc.perform(post("/superadmin/database/backup").with(user(account[0]).roles(account[1])).with(csrf())).andExpect(status().isForbidden());
        }
        mvc.perform(get("/superadmin/database")).andExpect(status().is3xxRedirection());
        mvc.perform(post("/superadmin/database/backup").with(user("superadmin@demo.com").roles("SUPER_ADMIN")))
            .andExpect(status().isForbidden());
    }

    @Test void allowedTablesRenderWithoutExposingPasswordHashesAndRejectSqlInjection() throws Exception {
        for (String table : new String[]{"users", "categories", "products", "product_images", "cart_items", "orders", "order_items", "order_history", "notifications", "user_management_log", "app_metadata", "app_schema_versions"}) {
            mvc.perform(get("/superadmin/database").param("table", table).with(user("superadmin@demo.com").roles("SUPER_ADMIN")))
                .andExpect(status().isOk()).andExpect(content().string(not(containsString("$2a$"))));
        }
        mvc.perform(get("/superadmin/database").param("table", "users; DROP TABLE users").with(user("superadmin@demo.com").roles("SUPER_ADMIN")))
            .andExpect(status().isBadRequest());
        assertTrue(jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class) >= 4);
    }

    @Test void backupContainsAllDataAndImageBytesAndRestoresToANewDatabaseOnly() throws Exception {
        long product = jdbc.queryForObject("SELECT MIN(id) FROM products", Long.class);
        byte[] image = new byte[12500];
        new java.util.Random(42).nextBytes(image);
        jdbc.update("INSERT INTO product_images(product_id,content_type,file_name,image_data,width,height) VALUES(?,'image/png','test.png',?,10,10)", product, image);
        byte[] archive = mvc.perform(post("/superadmin/database/backup").with(user("superadmin@demo.com").roles("SUPER_ADMIN")).with(csrf()))
            .andExpect(status().isOk()).andExpect(content().contentType("application/zip"))
            .andExpect(header().string("Content-Disposition", containsString("attachment")))
            .andReturn().getResponse().getContentAsByteArray();
        Path zip = temp.resolve("yedek.zip");
        Files.write(zip, archive);
        try (var file = new ZipFile(zip.toFile())) {
            assertNotNull(file.getEntry("schema-data.sql"));
            assertNotNull(file.getEntry("README.txt"));
        }
        Path target = temp.resolve("restored/vitrin");
        Path restored = DatabaseRestore.restore(zip, target, "");
        assertTrue(Files.isRegularFile(restored));
        var copy = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:file:" + target + ";DB_CLOSE_ON_EXIT=FALSE", "sa", ""));
        assertEquals(jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class), copy.queryForObject("SELECT COUNT(*) FROM users", Long.class));
        assertEquals(jdbc.queryForObject("SELECT COUNT(*) FROM products", Long.class), copy.queryForObject("SELECT COUNT(*) FROM products", Long.class));
        assertArrayEquals(image, copy.queryForObject("SELECT image_data FROM product_images WHERE product_id=?", byte[].class, product));
        assertEquals(jdbc.queryForObject("SELECT password_hash FROM users WHERE email='admin@demo.com'", String.class),
            copy.queryForObject("SELECT password_hash FROM users WHERE email='admin@demo.com'", String.class));
        byte[] before = Files.readAllBytes(restored);
        assertThrows(IllegalArgumentException.class, () -> DatabaseRestore.restore(zip, target, ""));
        assertArrayEquals(before, Files.readAllBytes(restored));
    }

    @Test void databaseServiceEnforcesSuperAdminEvenWithoutHttpLayer() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
            "admin@demo.com", "", AuthorityUtils.createAuthorityList("ROLE_ADMIN")));
        try {
            assertThrows(AccessDeniedException.class, () -> database.info());
            assertThrows(AccessDeniedException.class, () -> database.preview("users", 1));
            assertThrows(AccessDeniedException.class, () -> database.writeBackup(new ByteArrayOutputStream()));
        } finally { SecurityContextHolder.clearContext(); }
    }
}
