package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.Role;
import com.ekip.eticaret.model.UserAccount;
import com.ekip.eticaret.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/** Yönetici ile süper admin arasındaki ayrıcalık sınırını servis katmanında da uygular. */
@Service
public class SuperAdminService {
    private final UserRepository accounts;
    private final UserService users;
    private final PasswordEncoder encoder;
    public SuperAdminService(UserRepository accounts, UserService users, PasswordEncoder encoder) {
        this.accounts = accounts; this.users = users; this.encoder = encoder;
    }

    public List<UserAccount> list(String query, Role role, Boolean active) {
        users.requireSuperAdmin();
        return accounts.search(Checks.text(query, 0, 150, "Arama"), role, active);
    }
    public UserAccount account(long id) {
        users.requireSuperAdmin();
        return find(id);
    }

    @Transactional
    public long create(String fullName, String email, String phone, String address,
                       String password, Role role, boolean active) {
        users.requireSuperAdmin();
        accounts.lockSuperAdmins();
        UserAccount actor = users.requireSuperAdmin();
        String name = Checks.text(fullName, 2, 120, "Ad soyad");
        String cleanEmail = Checks.text(email, 3, 254, "E-posta").toLowerCase(Locale.ROOT);
        if (!cleanEmail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new BusinessException("Geçerli bir e-posta adresi giriniz.");
        if (role == null) throw new BusinessException("Bir kullanıcı rolü seçiniz.");
        validatePassword(password);
        if (accounts.findByEmail(cleanEmail).isPresent()) throw new BusinessException("Bu e-posta adresi zaten kayıtlı.");
        try {
            long id = accounts.createManaged(name, cleanEmail, Checks.phone(phone),
                    Checks.text(address, 0, 1000, "Adres"), encoder.encode(password), role, active);
            accounts.audit(actor.id(), id, "CREATE_USER", "Hesap oluşturuldu. Rol: " + role.getLabel()
                    + "; durum: " + (active ? "Aktif" : "Devre dışı"));
            return id;
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException("Bu e-posta adresi zaten kayıtlı.");
        }
    }

    @Transactional
    public void changeRole(long targetId, Role role) {
        users.requireSuperAdmin();
        accounts.lockSuperAdmins();
        UserAccount actor = users.requireSuperAdmin();
        accounts.lock(targetId);
        UserAccount target = find(targetId);
        if (role == null) throw new BusinessException("Bir kullanıcı rolü seçiniz.");
        if (actor.id() == targetId) throw new BusinessException("Kendi hesabınızın rolünü değiştiremezsiniz.");
        if (target.role() == role) return;
        protectLastSuperAdmin(target, role, target.active());
        accounts.updateRole(targetId, role);
        accounts.audit(actor.id(), targetId, "CHANGE_ROLE", target.role().getLabel() + " → " + role.getLabel());
    }

    @Transactional
    public void changeActive(long targetId, boolean active) {
        users.requireSuperAdmin();
        accounts.lockSuperAdmins();
        UserAccount actor = users.requireSuperAdmin();
        accounts.lock(targetId);
        UserAccount target = find(targetId);
        if (actor.id() == targetId) throw new BusinessException("Kendi hesabınızın durumunu değiştiremezsiniz.");
        if (target.active() == active) return;
        protectLastSuperAdmin(target, target.role(), active);
        accounts.updateActive(targetId, active);
        accounts.audit(actor.id(), targetId, active ? "ENABLE_USER" : "DISABLE_USER",
                active ? "Hesap yeniden etkinleştirildi." : "Hesap devre dışı bırakıldı.");
    }

    @Transactional
    public void resetPassword(long targetId, String password) {
        users.requireSuperAdmin();
        accounts.lockSuperAdmins();
        UserAccount actor = users.requireSuperAdmin();
        accounts.lock(targetId);
        find(targetId);
        validatePassword(password);
        accounts.updatePassword(targetId, encoder.encode(password));
        accounts.audit(actor.id(), targetId, "RESET_PASSWORD", "Şifre yenilendi; önceki oturumlar geçersiz kılındı.");
    }

    private UserAccount find(long id) {
        return accounts.findById(id).orElseThrow(() -> new BusinessException("Kullanıcı bulunamadı."));
    }
    private void protectLastSuperAdmin(UserAccount target, Role nextRole, boolean nextActive) {
        if (target.role() == Role.SUPER_ADMIN && target.active()
                && (nextRole != Role.SUPER_ADMIN || !nextActive) && accounts.activeSuperAdminCount() <= 1)
            throw new BusinessException("Son aktif süper admin hesabı devre dışı bırakılamaz veya yetkisi düşürülemez.");
    }
    private void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new BusinessException("Şifre en az 8 karakter, UTF-8 olarak en fazla 72 bayt olmalıdır.");
    }
}
