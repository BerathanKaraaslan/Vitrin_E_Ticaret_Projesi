package com.ekip.eticaret.pattern.state;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.OrderStatus;
import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class OrderStateRegistry {
    private final Map<OrderStatus,OrderState> states=new EnumMap<>(OrderStatus.class);
    public OrderStateRegistry(List<OrderState> states) {
        for (OrderState state:states) this.states.put(state.status(),state);
    }
    public OrderState forStatus(OrderStatus status) {
        OrderState state=states.get(status);
        if (state==null) throw new BusinessException("Geçersiz sipariş durumu.");
        return state;
    }
}
