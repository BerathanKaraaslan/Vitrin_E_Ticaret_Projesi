package com.ekip.eticaret.pattern.observer;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** OBSERVER: servis gözlemcilerin ayrıntısını bilmeden olayı yayınlar. */
@Component
public class OrderEventPublisher {
    private final List<OrderObserver> observers=new CopyOnWriteArrayList<>();
    public OrderEventPublisher(List<OrderObserver> observers) { this.observers.addAll(observers); }
    public void subscribe(OrderObserver observer) { if(!observers.contains(observer)) observers.add(observer); }
    public void unsubscribe(OrderObserver observer) { observers.remove(observer); }

    // Senkron çağrılar aynı Spring transaction'ını paylaşır. Hata gizlenmez:
    // bildirim/geçmiş yazılamazsa sipariş ve stok da rollback olur.
    @Transactional(propagation=Propagation.MANDATORY)
    public void publish(OrderEvent event) {
        for(OrderObserver observer:observers) observer.onOrderEvent(event);
    }
}
