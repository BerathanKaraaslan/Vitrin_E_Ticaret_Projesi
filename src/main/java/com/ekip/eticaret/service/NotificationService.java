package com.ekip.eticaret.service;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.Notification;
import com.ekip.eticaret.model.UserAccount;
import com.ekip.eticaret.repository.NotificationRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final UserService users;
    public NotificationService(NotificationRepository notifications,UserService users) { this.notifications=notifications; this.users=users; }
    public List<Notification> mine() { return notifications.mine(users.current().id()); }
    @Transactional
    public void markRead(long id) {
        UserAccount user=users.current();
        long owner=notifications.owner(id).orElseThrow(()->new BusinessException("Bildirim bulunamadı."));
        if(owner!=user.id()) throw new AccessDeniedException("Yalnızca kendi bildirimlerinizi değiştirebilirsiniz.");
        notifications.markRead(id,user.id());
    }
}
