package com.ruoyi.status.domain;

import com.ruoyi.status.domain.enums.OrderStates;
import lombok.Data;

@Data
public class Order {
    private String orderId;
    private OrderStates state;
    private boolean canDeliver;
}
