package com.ekip.eticaret.pattern.observer;

import com.ekip.eticaret.repository.NotificationRepository;
import org.springframework.stereotype.Component;

@Component
public class NotificationObserver implements OrderObserver {
    private final NotificationRepository notifications;
    public NotificationObserver(NotificationRepository notifications) { this.notifications=notifications; }
    @Override public void onOrderEvent(OrderEvent event) {
        notifications.create(event.customerId(),event.orderId(),"#"+event.orderId()+" numaralı siparişinizin durumu: "+event.newStatus().getLabel()+".");
    }
}
