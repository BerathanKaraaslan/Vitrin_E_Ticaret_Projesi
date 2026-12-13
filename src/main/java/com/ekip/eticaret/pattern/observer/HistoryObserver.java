package com.ekip.eticaret.pattern.observer;

import com.ekip.eticaret.repository.OrderRepository;
import org.springframework.stereotype.Component;

@Component
public class HistoryObserver implements OrderObserver {
    private final OrderRepository orders;
    public HistoryObserver(OrderRepository orders) { this.orders=orders; }
    @Override public void onOrderEvent(OrderEvent event) {
        orders.addHistory(event.orderId(),event.previousStatus(),event.newStatus(),event.actorId());
    }
}
