package com.ruoyi.test.service.impl;

import com.ruoyi.test.service.PaymentService;
import org.springframework.stereotype.Service;

/**
 * 用户 业务层处理
 * 
 * @author ruoyi
 */
@Service
public class AlipayPaymentService implements PaymentService
{

    /**
     * 获取支付平台类型（唯一标识）
     */
    @Override
    public String getPlatform() {
        return "Alipay";
    }
}
