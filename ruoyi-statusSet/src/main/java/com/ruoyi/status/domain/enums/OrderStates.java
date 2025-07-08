package com.ruoyi.status.domain.enums;

public enum OrderStates {
    // 初始状态
    UNPAID,             // 待支付
    WAITING_FOR_RECEIVE,// 待收货
    DONE,               // 已完成
    CANCELLED,          // 已取消
    CLOSED,             // 已关闭
    PAY_FAILED,         // 支付失败

    // // 子状态
    // @WithParent
    PAID,               // 已支付（父状态）

    // @WithParent
    DELIVERY,           // 配送中（父状态）
    DELIVERED,          // 已送达
    RECEIVED            // 已收货
}
