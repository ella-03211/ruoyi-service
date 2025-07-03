package com.ruoyi.status.config;

import com.ruoyi.status.domain.enums.OrderEvents;
import com.ruoyi.status.domain.enums.OrderStates;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.EnableStateMachine;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.guard.Guard;
import com.ruoyi.status.domain.Order;


@Configuration
@EnableStateMachine(name = "orderStateMachine")
public class OrderStateMachineConfig extends EnumStateMachineConfigurerAdapter<OrderStates, OrderEvents> {

    @Override
    public void configure(StateMachineStateConfigurer<OrderStates, OrderEvents> states) throws Exception {
        states
                .withStates()
                .initial(OrderStates.UNPAID)
                .state(OrderStates.PAID)
                .state(OrderStates.PAY_FAILED)
                .and()
                .withStates()
                .parent(OrderStates.PAID)
                .initial(OrderStates.WAITING_FOR_RECEIVE)
                .state(OrderStates.DELIVERY)
                .state(OrderStates.DELIVERED)
                .state(OrderStates.RECEIVED)
                .and()
                .withStates()
                .state(OrderStates.DONE)
                .state(OrderStates.CANCELLED)
                .state(OrderStates.CLOSED);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<OrderStates, OrderEvents> transitions) throws Exception {
        transitions
                // 支付相关转换
                .withExternal()
                .source(OrderStates.UNPAID).target(OrderStates.PAID)
                .event(OrderEvents.PAY_SUCCESS)
                .action(payAction())
                .and()
                .withExternal()
                .source(OrderStates.UNPAID).target(OrderStates.PAY_FAILED)
                .event(OrderEvents.PAY_FAIL)
                // .action(payFailAction())
                .and()
                // 发货相关转换
                .withExternal()
                .source(OrderStates.WAITING_FOR_RECEIVE).target(OrderStates.DELIVERY)
                .event(OrderEvents.DELIVER)
                .guard(deliverGuard())
                .and()
                // 收货相关转换
                .withExternal()
                .source(OrderStates.DELIVERY).target(OrderStates.DELIVERED)
                .event(OrderEvents.RECEIVE)
                // .action(receiveAction())
                .and()
                .withExternal()
                .source(OrderStates.DELIVERED).target(OrderStates.RECEIVED)
                .event(OrderEvents.COMPLETE)
                .and()
                // 取消订单
                .withExternal()
                .source(OrderStates.UNPAID).target(OrderStates.CANCELLED)
                .event(OrderEvents.CANCEL)
                .and()
                .withExternal()
                .source(OrderStates.PAY_FAILED).target(OrderStates.CLOSED)
                .event(OrderEvents.CANCEL)
                .and()
                // 自动收货
                .withInternal()
                .source(OrderStates.DELIVERED)
                .timerOnce(10000) // 10秒后自动确认收货
                // .action(autoReceiveAction())
                .event(OrderEvents.AUTO_RECEIVE);
    }

    // 守卫条件：只有特定条件的订单才能发货
    @Bean
    public Guard<OrderStates, OrderEvents> deliverGuard() {
        return context -> {
            Order order = context.getMessage().getHeaders().get("Order", Order.class);
            return order != null && order.isCanDeliver();
        };
    }

    // 支付成功后的动作
    @Bean
    public Action<OrderStates, OrderEvents> payAction() {
        return context -> {
            Order order = context.getMessage().getHeaders().get("Order", Order.class);
            System.out.println("支付成功，订单号：" + order.getOrderId());
            // 可以在这里调用支付成功后的业务逻辑
        };
    }

}
