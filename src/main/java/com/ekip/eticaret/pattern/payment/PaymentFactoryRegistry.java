package com.ekip.eticaret.pattern.payment;

import com.ekip.eticaret.exception.BusinessException;
import com.ekip.eticaret.model.PaymentMethod;
import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PaymentFactoryRegistry {
    private final Map<PaymentMethod,PaymentFactory> factories=new EnumMap<>(PaymentMethod.class);
    public PaymentFactoryRegistry(List<PaymentFactory> factories) {
        for(PaymentFactory factory:factories) this.factories.put(factory.method(),factory);
    }
    public PaymentFactory forMethod(PaymentMethod method) {
        PaymentFactory factory=factories.get(method);
        if(factory==null) throw new BusinessException("Geçerli bir ödeme yöntemi seçiniz.");
        return factory;
    }
}
