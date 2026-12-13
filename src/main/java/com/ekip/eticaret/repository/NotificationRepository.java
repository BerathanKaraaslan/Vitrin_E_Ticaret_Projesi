package com.ekip.eticaret.repository;

import com.ekip.eticaret.model.Notification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class NotificationRepository {
    private final JdbcTemplate jdbc;
    public NotificationRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public List<Notification> mine(long userId) {
        return jdbc.query("SELECT * FROM notifications WHERE user_id=? ORDER BY created_at DESC,id DESC",
            (rs, row) -> new Notification(rs.getLong("id"),rs.getLong("user_id"),rs.getLong("order_id"),
                rs.getString("message"),rs.getObject("created_at", LocalDateTime.class),rs.getBoolean("is_read")), userId);
    }
    public Optional<Long> owner(long id) {
        return jdbc.query("SELECT user_id FROM notifications WHERE id=?", (rs,row) -> rs.getLong(1), id).stream().findFirst();
    }
    public void create(long userId, long orderId, String message) {
        jdbc.update("INSERT INTO notifications(user_id,order_id,message) VALUES (?,?,?)", userId, orderId, message);
    }
    public void markRead(long id, long userId) {
        jdbc.update("UPDATE notifications SET is_read=TRUE WHERE id=? AND user_id=?", id, userId);
    }
}
