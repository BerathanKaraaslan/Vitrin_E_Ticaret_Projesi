package com.ekip.eticaret.config;

import com.ekip.eticaret.service.UserService;
import com.ekip.eticaret.repository.UserRepository;
import com.ekip.eticaret.security.AccountAccessFilter;
import com.ekip.eticaret.security.AccountPrincipal;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

/** Oturum tabanlı giriş, rol denetimi ve varsayılan CSRF koruması. */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService userDetailsService(UserService users) {
        return email -> {
            var account = users.findByEmail(email.trim().toLowerCase(java.util.Locale.ROOT))
                    .orElseThrow(() -> new UsernameNotFoundException("E-posta veya şifre hatalı."));
            return new AccountPrincipal(account);
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserRepository users) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico", "/error").permitAll()
                    .requestMatchers("/login", "/register").permitAll()
                    .requestMatchers(HttpMethod.GET, "/", "/products/**", "/product-images/**").permitAll()
                    .requestMatchers("/superadmin/**").hasRole("SUPER_ADMIN")
                    .requestMatchers("/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                    .requestMatchers("/cart/**", "/checkout", "/orders", "/profile").hasRole("CUSTOMER")
                    .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").usernameParameter("email")
                    .defaultSuccessUrl("/", true).failureUrl("/login?error").permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout").invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID"))
                .addFilterBefore(new AccountAccessFilter(users), AuthorizationFilter.class)
                .build();
    }
}
