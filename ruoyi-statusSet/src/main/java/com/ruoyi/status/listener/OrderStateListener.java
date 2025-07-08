package com.ruoyi.status.listener;

import com.ruoyi.status.domain.enums.OrderEvents;
import com.ruoyi.status.domain.enums.OrderStates;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateContext;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.transition.Transition;

public class OrderStateListener implements StateMachineListener<OrderStates, OrderEvents> {

    @Override
    public void stateChanged(State<OrderStates, OrderEvents> from, State<OrderStates, OrderEvents> to) {
        System.out.println("订单状态从 " + (from == null ? "无" : from.getId()) + " 变更为 " + to.getId());
    }

    @Override
    public void stateEntered(State<OrderStates, OrderEvents> state) {

    }

    @Override
    public void stateExited(State<OrderStates, OrderEvents> state) {

    }

    @Override
    public void eventNotAccepted(Message<OrderEvents> event) {
        System.err.println("事件不被接受: " + event.getPayload());
    }

    @Override
    public void transition(Transition<OrderStates, OrderEvents> transition) {

    }

    @Override
    public void transitionStarted(Transition<OrderStates, OrderEvents> transition) {

    }

    @Override
    public void transitionEnded(Transition<OrderStates, OrderEvents> transition) {

    }

    @Override
    public void stateMachineStarted(StateMachine<OrderStates, OrderEvents> stateMachine) {

    }

    @Override
    public void stateMachineStopped(StateMachine<OrderStates, OrderEvents> stateMachine) {

    }

    @Override
    public void stateMachineError(StateMachine<OrderStates, OrderEvents> stateMachine, Exception e) {

    }

    @Override
    public void extendedStateChanged(Object o, Object o1) {

    }

    @Override
    public void stateContext(StateContext<OrderStates, OrderEvents> stateContext) {

    }
}
