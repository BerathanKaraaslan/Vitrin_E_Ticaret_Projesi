package com.ekip.eticaret.pattern.observer;

public interface OrderObserver {
    void onOrderEvent(OrderEvent event);
}
