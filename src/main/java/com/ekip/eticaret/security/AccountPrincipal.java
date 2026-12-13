package com.ekip.eticaret.security;

import com.ekip.eticaret.model.UserAccount;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;

/** Oturum açıldığı andaki güvenlik sürümünü tutar; şifre kimlik doğrulamadan sonra silinir. */
public final class AccountPrincipal implements UserDetails, CredentialsContainer {
    private static final long serialVersionUID = 1L;
    private final String email;
    private String password;
    private final boolean active;
    private final long authVersion;
    private final Collection<? extends GrantedAuthority> authorities;

    public AccountPrincipal(UserAccount account) {
        email = account.email(); password = account.passwordHash(); active = account.active();
        authVersion = account.authVersion();
        authorities = AuthorityUtils.createAuthorityList("ROLE_" + account.role().name());
    }
    public long authVersion() { return authVersion; }
    @Override public String getUsername() { return email; }
    @Override public String getPassword() { return password; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public boolean isEnabled() { return active; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public void eraseCredentials() { password = null; }
    @Override public String toString() { return email; }
}
