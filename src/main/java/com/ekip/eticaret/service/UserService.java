package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.Role;
import com.ekip.eticaret.model.UserAccount;
import com.ekip.eticaret.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository users,PasswordEncoder passwordEncoder) {
        this.users=users; this.passwordEncoder=passwordEncoder;
    }
    public UserAccount current() {
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null||!authentication.isAuthenticated()||authentication instanceof AnonymousAuthenticationToken)
            throw new AccessDeniedException("Bu işlem için giriş yapmalısınız.");
        UserAccount account = findByEmail(authentication.getName())
                .orElseThrow(()->new AccessDeniedException("Kullanıcı oturumu bulunamadı."));
        if (!account.active()) throw new AccessDeniedException("Bu hesap devre dışı bırakılmış.");
        return account;
    }
    public Optional<UserAccount> findByEmail(String email) {
        if(email==null) return Optional.empty();
        return users.findByEmail(email.strip().toLowerCase(Locale.ROOT));
    }
    public boolean isAdmin() {
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null||!authentication.isAuthenticated()||authentication instanceof AnonymousAuthenticationToken) return false;
        return findByEmail(authentication.getName()).map(user->user.active() && user.role().isManagement()).orElse(false);
    }
    public boolean isSuperAdmin() {
        Authentication authentication=SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null||!authentication.isAuthenticated()||authentication instanceof AnonymousAuthenticationToken) return false;
        return findByEmail(authentication.getName()).map(user->user.active() && user.role()==Role.SUPER_ADMIN).orElse(false);
    }
    public UserAccount requireAdmin() {
        UserAccount user=current();
        if(!user.role().isManagement()) throw new AccessDeniedException("Bu işlem yalnızca yöneticiler içindir.");
        return user;
    }
    public UserAccount requireSuperAdmin() {
        UserAccount user=current();
        if(user.role()!=Role.SUPER_ADMIN) throw new AccessDeniedException("Bu işlem yalnızca süper admin içindir.");
        return user;
    }
    public UserAccount requireCustomer() {
        UserAccount user=current();
        if(user.role()!=Role.CUSTOMER) throw new AccessDeniedException("Bu işlem için müşteri hesabı kullanınız.");
        return user;
    }
    @Transactional
    public void register(String fullName,String email,String phone,String address,String password) {
        String name=Checks.text(fullName,2,120,"Ad soyad");
        String normalizedEmail=Checks.text(email,3,254,"E-posta").toLowerCase(Locale.ROOT);
        if(!normalizedEmail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw new BusinessException("Geçerli bir e-posta adresi giriniz.");
        String cleanPhone=Checks.phone(phone);
        String cleanAddress=Checks.text(address,0,1000,"Adres");
        if(password==null||password.length()<8||password.getBytes(StandardCharsets.UTF_8).length>72)
            throw new BusinessException("Şifre en az 8 karakter, UTF-8 olarak en fazla 72 bayt olmalıdır.");
        if(findByEmail(normalizedEmail).isPresent()) throw new BusinessException("Bu e-posta adresi zaten kayıtlı.");
        try { users.create(name,normalizedEmail,cleanPhone,cleanAddress,passwordEncoder.encode(password)); }
        catch(DataIntegrityViolationException ex) { throw new BusinessException("Bu e-posta adresi zaten kayıtlı."); }
    }
    @Transactional
    public void updateProfile(String fullName,String phone,String address) {
        UserAccount current=current();
        users.updateProfile(current.id(),Checks.text(fullName,2,120,"Ad soyad"),Checks.phone(phone),Checks.text(address,0,1000,"Adres"));
    }
}
