package com.ekip.eticaret.repository;

import com.ekip.eticaret.model.Role;
import com.ekip.eticaret.model.UserAccount;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbc;
    private static final RowMapper<UserAccount> MAPPER = (rs, row) -> new UserAccount(
        rs.getLong("id"), rs.getString("full_name"), rs.getString("email"),
        rs.getString("phone"), rs.getString("address"), rs.getString("password_hash"),
        Role.valueOf(rs.getString("role")), rs.getBoolean("active"), rs.getLong("auth_version"));

    public UserRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Optional<UserAccount> findByEmail(String email) {
        return jdbc.query("SELECT * FROM users WHERE email = ?", MAPPER, email).stream().findFirst();
    }
    public Optional<UserAccount> findById(long id) {
        return jdbc.query("SELECT * FROM users WHERE id=?", MAPPER, id).stream().findFirst();
    }
    public List<UserAccount> search(String query, Role role, Boolean active) {
        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE 1=1");
        List<Object> parameters = new ArrayList<>();
        if (query != null && !query.isBlank()) {
            String pattern = "%" + query.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
            sql.append(" AND (LOWER(full_name) LIKE LOWER(?) ESCAPE '!' OR LOWER(email) LIKE LOWER(?) ESCAPE '!')");
            parameters.add(pattern); parameters.add(pattern);
        }
        if (role != null) { sql.append(" AND role=?"); parameters.add(role.name()); }
        if (active != null) { sql.append(" AND active=?"); parameters.add(active); }
        sql.append(" ORDER BY id DESC");
        return jdbc.query(sql.toString(), MAPPER, parameters.toArray());
    }
    public void create(String name, String email, String phone, String address, String passwordHash) {
        jdbc.update("INSERT INTO users(full_name,email,phone,address,password_hash,role) VALUES (?,?,?,?,?,'CUSTOMER')",
            name, email, phone, address, passwordHash);
    }
    public long createManaged(String name, String email, String phone, String address,
                              String passwordHash, Role role, boolean active) {
        return JdbcSupport.insert(jdbc,
                "INSERT INTO users(full_name,email,phone,address,password_hash,role,active) VALUES(?,?,?,?,?,?,?)",
                name, email, phone, address, passwordHash, role.name(), active);
    }
    /** Rol değişiklikleri aynı sıralı kilit kümesini kullanarak son süper admini korur. */
    public void lockSuperAdmins() {
        jdbc.queryForList("SELECT id FROM users WHERE role='SUPER_ADMIN' ORDER BY id FOR UPDATE", Long.class);
    }
    public int activeSuperAdminCount() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role='SUPER_ADMIN' AND active=TRUE", Integer.class);
        return count == null ? 0 : count;
    }
    public void updateRole(long id, Role role) {
        jdbc.update("UPDATE users SET role=?,auth_version=auth_version+1 WHERE id=?", role.name(), id);
    }
    public void updateActive(long id, boolean active) {
        jdbc.update("UPDATE users SET active=?,auth_version=auth_version+1 WHERE id=?", active, id);
    }
    public void updatePassword(long id, String passwordHash) {
        jdbc.update("UPDATE users SET password_hash=?,auth_version=auth_version+1 WHERE id=?", passwordHash, id);
    }
    public void audit(long actor, long target, String action, String details) {
        jdbc.update("INSERT INTO user_management_log(actor_id,target_id,action,details) VALUES(?,?,?,?)",
                actor, target, action, details);
    }
    public void updateProfile(long id, String name, String phone, String address) {
        jdbc.update("UPDATE users SET full_name=?,phone=?,address=? WHERE id=?", name, phone, address, id);
    }
    /** Aynı müşterinin sepet/checkout işlemleri aynı satır kilidini kullanır. */
    public void lock(long id) {
        jdbc.queryForList("SELECT id FROM users WHERE id=? FOR UPDATE", Long.class, id);
    }
}
