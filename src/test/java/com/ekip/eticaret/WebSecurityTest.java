package com.ekip.eticaret;

import com.ekip.eticaret.model.PaymentMethod;
import com.ekip.eticaret.model.ShippingMethod;
import com.ekip.eticaret.service.CartService;
import com.ekip.eticaret.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** HTTP katmanında yetki, CSRF ve gerçek Thymeleaf şablonlarının çalışması. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:web_test;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "app.seed-demo=true"
})
@AutoConfigureMockMvc
@Transactional
class WebSecurityTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired CartService cart;
    @Autowired OrderService orders;

    private long productId() { return jdbc.queryForObject("SELECT MIN(id) FROM products WHERE stock>0", Long.class); }

    @Test void publicCatalogueProductLoginAndRegistrationPagesRender() throws Exception {
        for (String path : new String[]{"/", "/products/" + productId(), "/login", "/register"})
            mvc.perform(get(path)).andExpect(status().isOk());
    }

    @Test void anonymousVisitorIsRedirectedToLoginForProtectedPages() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/orders")).andExpect(status().is3xxRedirection());
    }

    @Test void customerCannotOpenAdminPagesOrPerformAdminPost() throws Exception {
        mvc.perform(get("/admin/products").with(user("musteri@demo.com").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/categories/save").param("name", "Yetkisiz").param("description", "")
                .with(user("musteri@demo.com").roles("CUSTOMER")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test void csrfProtectsCartAndRegistrationMutations() throws Exception {
        mvc.perform(post("/cart/add").param("productId", "" + productId()).param("quantity", "1")
                .with(user("musteri@demo.com").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/register").param("email", "fake@test.com")).andExpect(status().isForbidden());
    }

    @Test void configuredEmailAndPasswordLoginWorksAndBadPasswordFails() throws Exception {
        mvc.perform(formLogin().userParameter("email").user("musteri@demo.com").password("Musteri123!"))
                .andExpect(authenticated().withUsername("musteri@demo.com"))
                .andExpect(redirectedUrl("/"));
        mvc.perform(formLogin().userParameter("email").user("musteri@demo.com").password("yanlis"))
                .andExpect(unauthenticated()).andExpect(redirectedUrl("/login?error"));
    }

    @Test void allCustomerAndAdminTemplatesRenderWithRealData() throws Exception {
        long customerId = jdbc.queryForObject("SELECT id FROM users WHERE email='musteri@demo.com'", Long.class);
        jdbc.update("INSERT INTO cart_items(user_id,product_id,quantity) VALUES(?,?,?)", customerId, productId(), 1);
        for (String path : new String[]{"/profile", "/cart", "/checkout", "/orders", "/notifications"})
            mvc.perform(get(path).with(user("musteri@demo.com").roles("CUSTOMER")))
                    .andExpect(status().isOk());
        for (String path : new String[]{"/admin", "/admin/products", "/admin/products/new",
                "/admin/products/" + productId() + "/edit", "/admin/categories", "/admin/orders"})
            mvc.perform(get(path).with(user("admin@demo.com").roles("ADMIN")))
                    .andExpect(status().isOk());
    }

    @Test void orderDetailsRenderForOwnerAndRefuseOtherCustomer() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "musteri@demo.com", "", AuthorityUtils.createAuthorityList("ROLE_CUSTOMER")));
        long id;
        try {
            cart.add(productId(), 1);
            id = orders.checkout("Kırklareli Merkez test adresi", PaymentMethod.CARD,
                    ShippingMethod.STANDARD, false, UUID.randomUUID().toString());
        } finally { SecurityContextHolder.clearContext(); }
        mvc.perform(get("/orders/" + id).with(user("musteri@demo.com").roles("CUSTOMER")))
                .andExpect(status().isOk());
        mvc.perform(get("/orders/" + id).with(user("ikinci@demo.com").roles("CUSTOMER")))
                .andExpect(status().isForbidden());
    }
}
