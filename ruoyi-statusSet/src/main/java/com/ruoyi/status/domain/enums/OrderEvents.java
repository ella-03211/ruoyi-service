package com.ruoyi.status.domain.enums;

public enum OrderEvents {
    PAY,                // 支付
    PAY_SUCCESS,        // 支付成功
    PAY_FAIL,           // 支付失败
    DELIVER,            // 发货
    RECEIVE,            // 确认收货
    CANCEL,             // 取消订单
    COMPLETE,           // 完成订单
    AUTO_RECEIVE        // 自动确认收货
}
