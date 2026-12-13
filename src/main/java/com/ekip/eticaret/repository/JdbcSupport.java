package com.ekip.eticaret.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import java.sql.PreparedStatement;

/** INSERT sonucunda H2 tarafından verilen kimliği alır. SQL'e kullanıcı metni eklenmez. */
final class JdbcSupport {
    private JdbcSupport() { }
    static long insert(JdbcTemplate jdbc, String sql, Object... arguments) {
        GeneratedKeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(sql, new String[]{"id"});
            for (int i = 0; i < arguments.length; i++) statement.setObject(i + 1, arguments[i]);
            return statement;
        }, keys);
        Number key = keys.getKey();
        if (key == null) throw new IllegalStateException("Veritabanı kayıt kimliği üretmedi.");
        return key.longValue();
    }
}
