package com.ruoyi.status.service;

import com.ruoyi.status.domain.enums.OrderEvents;
import com.ruoyi.status.domain.enums.OrderStates;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.stereotype.Service;

@Service
public class OrderStateMachineService {

    @Autowired
    private StateMachineFactory<OrderStates, OrderEvents> stateMachineFactory;

    @Autowired
    // private OrderRepository orderRepository;

    public boolean paySuccess(String orderId) {
        StateMachine<OrderStates, OrderEvents> stateMachine = build(orderId);
        return sendEvent(orderId, stateMachine, OrderEvents.PAY_SUCCESS);
    }

    public boolean deliver(String orderId) {
        StateMachine<OrderStates, OrderEvents> stateMachine = build(orderId);
        Message<OrderEvents> message = MessageBuilder
                .withPayload(OrderEvents.DELIVER)
                // .setHeader("order", orderRepository.findById(orderId))
                .build();
        return stateMachine.sendEvent(message);
    }

    private StateMachine<OrderStates, OrderEvents> build(String orderId) {
        StateMachine<OrderStates, OrderEvents> stateMachine = stateMachineFactory.getStateMachine(orderId);
        stateMachine.start();
        return stateMachine;
    }

    private boolean sendEvent(String orderId, StateMachine<OrderStates, OrderEvents> stateMachine, OrderEvents event) {
        Message<OrderEvents> message = MessageBuilder
                .withPayload(event)
                // .setHeader("order", orderRepository.findById(orderId))
                .build();
        return stateMachine.sendEvent(message);
    }
}
