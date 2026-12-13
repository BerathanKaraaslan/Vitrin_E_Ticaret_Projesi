package com.ekip.eticaret.security;

import com.ekip.eticaret.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/** Eski oturumların kaldırılmış yetkilerle işlem yapmasını önler. */
public final class AccountAccessFilter extends OncePerRequestFilter {
    private final UserRepository users;
    public AccountAccessFilter(UserRepository users) { this.users = users; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            var account = users.findByEmail(auth.getName()).orElse(null);
            boolean outdated = account != null && auth.getPrincipal() instanceof AccountPrincipal principal
                    && principal.authVersion() != account.authVersion();
            if (account == null || !account.active() || outdated) {
                new SecurityContextLogoutHandler().logout(request, response, auth);
                response.sendRedirect(request.getContextPath() + "/login?accountChanged");
                return;
            }
            // Başka bir Authentication sağlayıcısı olsa bile yetkiyi güncel veritabanı belirler.
            var freshAuthorities = AuthorityUtils.createAuthorityList("ROLE_" + account.role().name());
            if (!AuthorityUtils.authorityListToSet(auth.getAuthorities()).equals(
                    AuthorityUtils.authorityListToSet(freshAuthorities))) {
                var replacement = new UsernamePasswordAuthenticationToken(auth.getPrincipal(), auth.getCredentials(), freshAuthorities);
                replacement.setDetails(auth.getDetails());
                var context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(replacement);
                SecurityContextHolder.setContext(context);
            }
        }
        chain.doFilter(request, response);
    }
}
