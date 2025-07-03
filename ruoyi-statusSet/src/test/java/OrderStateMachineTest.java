import com.ruoyi.status.domain.Order;
import com.ruoyi.status.domain.enums.OrderStates;
import com.ruoyi.status.service.OrderStateMachineService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class OrderStateMachineTest {
    @Autowired
    private OrderStateMachineService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Test
    public void testOrderFlow() {
        // 创建订单
        Order order = new Order();
        order.setOrderId("123456");
        order.setState(OrderStates.UNPAID);
        orderRepository.save(order);

        // 支付成功
        orderService.paySuccess("123456");

        // 发货
        order.setCanDeliver(true);
        orderRepository.save(order);
        orderService.deliver("123456");

        // 确认收货
        orderService.receive("123456");
    }
}
