package com.ekip.eticaret.pattern.state;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.OrderStatus;
import java.util.List;

/** STATE: izin verilen davranışları somut durum sınıfları uygular. */
public abstract class OrderState {
    public abstract OrderStatus status();
    public abstract List<OrderStatus> allowedTransitions();

    // Bu switch yalnızca komutu ilgili sanal metoda yönlendirir.
    // Geçişin geçerli olup olmadığı somut state davranışında belirlenir.
    public final OrderStatus transitionTo(OrderStatus target) {
        if (target == null) throw new BusinessException("Bir sipariş durumu seçiniz.");
        return switch (target) {
            case APPROVED -> approve();
            case PREPARING -> prepare();
            case SHIPPED -> ship();
            case DELIVERED -> deliver();
            case CANCELLED -> cancel();
            case CREATED -> reject(target);
        };
    }
    protected OrderStatus approve() { return reject(OrderStatus.APPROVED); }
    protected OrderStatus prepare() { return reject(OrderStatus.PREPARING); }
    protected OrderStatus ship() { return reject(OrderStatus.SHIPPED); }
    protected OrderStatus deliver() { return reject(OrderStatus.DELIVERED); }
    protected OrderStatus cancel() { return reject(OrderStatus.CANCELLED); }
    private OrderStatus reject(OrderStatus target) {
        throw new BusinessException(status().getLabel() + " durumundaki sipariş " + target.getLabel() + " durumuna geçirilemez.");
    }
}
