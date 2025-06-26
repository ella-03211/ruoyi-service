package com.ruoyi.test.factory;

import com.ruoyi.test.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PaymentServiceFactory {
    private final Map<String, PaymentService> paymentServiceMap;

    /**
     * 自动注入所有PaymentService实现类，并按平台标识存储
     */
    @Autowired
    public PaymentServiceFactory(List<PaymentService> paymentServices) {
        this.paymentServiceMap = paymentServices.stream()
                .collect(Collectors.toMap(PaymentService::getPlatform, Function.identity()));
    }

    /**
     * 根据支付平台获取对应的支付服务
     */
    public PaymentService getService(String platform) {
        return Optional.ofNullable(paymentServiceMap.get(platform))
                .orElseThrow(() -> new IllegalArgumentException("不支持的支付平台: " + platform));
    }
}
