package com.ruoyi.test.service.impl;

import com.ruoyi.test.factory.PaymentServiceFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentManage {
    private PaymentServiceFactory factory;
    //
    @Autowired
    public void PaymentManager(PaymentServiceFactory factory) {
        this.factory = factory;
    }
    public void pay(){
        // factory.getService();
    }
}
