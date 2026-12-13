package com.ekip.eticaret;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.Role;
import com.ekip.eticaret.service.SuperAdminService;
import com.ekip.eticaret.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Gerçek JDBC kayıtlarıyla rol sınırı, mevcut oturumlar ve yönetim işlemleri. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:super_admin_test;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "app.seed-demo=true"
})
@AutoConfigureMockMvc
@Transactional
class SuperAdminTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired SuperAdminService management;
    @Autowired UserService users;
    @Autowired PasswordEncoder encoder;

    @AfterEach void clear() { SecurityContextHolder.clearContext(); }
    private void asSuper() { as("superadmin@demo.com", "SUPER_ADMIN"); }
    private void as(String email, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                email, "", AuthorityUtils.createAuthorityList("ROLE_" + role)));
    }
    private long id(String email) { return jdbc.queryForObject("SELECT id FROM users WHERE email=?", Long.class, email); }
    private MockHttpSession login(String email, String password) throws Exception {
        var result = mvc.perform(formLogin().userParameter("email").user(email).password(password))
                .andExpect(authenticated().withUsername(email)).andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    @Test void superAdminHasManagementPagesWhileOrdinaryAdminCannotManageAccounts() throws Exception {
        for (String path : new String[]{"/admin", "/admin/products", "/superadmin/users", "/superadmin/users/new",
                "/superadmin/users/" + id("admin@demo.com")})
            mvc.perform(get(path).with(user("superadmin@demo.com").roles("SUPER_ADMIN"))).andExpect(status().isOk());
        for (String email : new String[]{"admin@demo.com", "musteri@demo.com"})
            mvc.perform(get("/superadmin/users").with(user(email)))
                    .andExpect(status().isForbidden());
        mvc.perform(post("/superadmin/users/" + id("musteri@demo.com") + "/role")
                .param("role", "ADMIN").with(user("admin@demo.com").roles("ADMIN")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test void serviceAlsoRejectsOrdinaryAdminAndDisabledAccount() {
        as("admin@demo.com", "ADMIN");
        assertThrows(AccessDeniedException.class, () -> management.list("", null, null));
        assertThrows(AccessDeniedException.class, () -> management.changeRole(id("musteri@demo.com"), Role.ADMIN));
        jdbc.update("UPDATE users SET active=FALSE WHERE email='admin@demo.com'");
        assertThrows(AccessDeniedException.class, users::requireAdmin);
    }

    @Test void creationRoleStatusAndPasswordChangesPersistAndAreAuditedWithoutPlainPassword() {
        asSuper();
        long created = management.create("Yeni Yönetici", " YENI@demo.com ", "", "", "Guclu123!", Role.ADMIN, true);
        var account = management.account(created);
        assertEquals("yeni@demo.com", account.email());
        assertEquals(Role.ADMIN, account.role());
        assertTrue(account.active());
        assertTrue(encoder.matches("Guclu123!", account.passwordHash()));
        assertEquals(1, management.list("yeni@", Role.ADMIN, true).size());
        management.changeRole(created, Role.CUSTOMER);
        management.changeActive(created, false);
        management.resetPassword(created, "Yenilenmis123!");
        account = management.account(created);
        assertEquals(Role.CUSTOMER, account.role());
        assertFalse(account.active());
        assertEquals(3, account.authVersion());
        assertTrue(encoder.matches("Yenilenmis123!", account.passwordHash()));
        assertEquals(4, jdbc.queryForObject("SELECT COUNT(*) FROM user_management_log WHERE target_id=?", Integer.class, created));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM user_management_log WHERE details LIKE '%123!%'", Integer.class));
        assertThrows(BusinessException.class, () -> management.create("Aynı Kişi", "yeni@demo.com", "", "", "Guclu123!", Role.ADMIN, true));
    }

    @Test void ownRoleAndActiveStatusAndLastSuperAdminAreProtected() {
        asSuper();
        long self = id("superadmin@demo.com");
        assertThrows(BusinessException.class, () -> management.changeRole(self, Role.ADMIN));
        assertThrows(BusinessException.class, () -> management.changeActive(self, false));
        assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role='SUPER_ADMIN' AND active=TRUE", Integer.class));
    }

    @Test void accountManagementPostsRequireCsrfAndMissingUserIsHandled() throws Exception {
        mvc.perform(post("/superadmin/users/" + id("musteri@demo.com") + "/status")
                .param("active", "false").with(user("superadmin@demo.com").roles("SUPER_ADMIN")))
                .andExpect(status().isForbidden());
        asSuper();
        assertThrows(BusinessException.class, () -> management.changeRole(Long.MAX_VALUE, Role.ADMIN));
        assertThrows(BusinessException.class, () -> management.changeActive(Long.MAX_VALUE, false));
    }

    @Test void disabledLoginFailsAndPreviouslyActiveSessionIsRevokedOnNextRequest() throws Exception {
        MockHttpSession customerSession = login("musteri@demo.com", "Musteri123!");
        asSuper();
        management.changeActive(id("musteri@demo.com"), false);
        SecurityContextHolder.clearContext();
        mvc.perform(get("/orders").session(customerSession)).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?accountChanged"));
        assertTrue(customerSession.isInvalid());
        mvc.perform(formLogin().userParameter("email").user("musteri@demo.com").password("Musteri123!"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    @Test void roleChangesRevokeExistingSessionAndNewLoginUsesNewRole() throws Exception {
        MockHttpSession adminSession = login("admin@demo.com", "Admin123!");
        asSuper();
        management.changeRole(id("admin@demo.com"), Role.CUSTOMER);
        SecurityContextHolder.clearContext();
        mvc.perform(get("/admin").session(adminSession)).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?accountChanged"));
        MockHttpSession newSession = login("admin@demo.com", "Admin123!");
        mvc.perform(get("/admin").session(newSession)).andExpect(status().isForbidden());
        mvc.perform(get("/orders").session(newSession)).andExpect(status().isOk());
    }

    @Test void passwordResetInvalidatesPreviousSessionAndOnlyNewPasswordWorks() throws Exception {
        MockHttpSession oldSession = login("admin@demo.com", "Admin123!");
        asSuper();
        management.resetPassword(id("admin@demo.com"), "YeniAdmin123!");
        SecurityContextHolder.clearContext();
        mvc.perform(get("/admin").session(oldSession)).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?accountChanged"));
        mvc.perform(formLogin().userParameter("email").user("admin@demo.com").password("Admin123!"))
                .andExpect(unauthenticated());
        login("admin@demo.com", "YeniAdmin123!");
    }

    @Test void accountCreationFormDoesNotEchoPasswordAndRegistrationCannotAssignAdminRole() throws Exception {
        mvc.perform(post("/superadmin/users/create").with(user("superadmin@demo.com").roles("SUPER_ADMIN")).with(csrf())
                .param("fullName", "Yeni Kullanıcı").param("email", "musteri@demo.com")
                .param("password", "GizliTekrar123!").param("role", "ADMIN").param("active", "true"))
                .andExpect(status().isOk()).andExpect(content().string(not(containsString("GizliTekrar123!"))));
        mvc.perform(post("/register").with(csrf()).param("fullName", "Dışarıdan Kullanıcı")
                .param("email", "register-role@demo.com").param("phone", "05551234567")
                .param("address", "Kırklareli Merkez adres")
                .param("password", "Musteri123!").param("confirmPassword", "Musteri123!").param("role", "SUPER_ADMIN"))
                .andExpect(status().is3xxRedirection());
        assertEquals("CUSTOMER", jdbc.queryForObject("SELECT role FROM users WHERE email='register-role@demo.com'", String.class));
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void concurrentMutualDemotionsLeaveAnActiveSuperAdmin() throws Exception {
        asSuper();
        long first = id("superadmin@demo.com");
        long second = management.create("İkinci Süper Admin", "concurrent-super@demo.com", "", "", "Test12345!", Role.SUPER_ADMIN, true);
        var executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2), start = new CountDownLatch(1);
        try {
            var one = executor.submit(() -> attemptDemotion("superadmin@demo.com", second, ready, start));
            var two = executor.submit(() -> attemptDemotion("concurrent-super@demo.com", first, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS)); start.countDown();
            int successful = (one.get(15, TimeUnit.SECONDS) ? 1 : 0) + (two.get(15, TimeUnit.SECONDS) ? 1 : 0);
            assertEquals(1, successful);
            assertEquals(1, jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role='SUPER_ADMIN' AND active=TRUE", Integer.class));
        } finally {
            start.countDown(); executor.shutdownNow(); executor.awaitTermination(5, TimeUnit.SECONDS);
            jdbc.update("UPDATE users SET role='SUPER_ADMIN',active=TRUE,auth_version=0 WHERE id=?", first);
            jdbc.update("DELETE FROM user_management_log WHERE actor_id=? OR target_id=?", second, second);
            jdbc.update("DELETE FROM users WHERE id=?", second);
        }
    }
    private boolean attemptDemotion(String actor, long target, CountDownLatch ready, CountDownLatch start) throws Exception {
        as(actor, "SUPER_ADMIN"); ready.countDown();
        try {
            if (!start.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test eşzamanlı başlatılamadı.");
            management.changeRole(target, Role.ADMIN);
            return true;
        } catch (AccessDeniedException | BusinessException expected) {
            return false;
        } finally { SecurityContextHolder.clearContext(); }
    }
}
