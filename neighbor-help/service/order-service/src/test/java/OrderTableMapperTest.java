import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.neighborhelp.orderservice.OrderServiceApplication;
import com.deeplove.neighborhelp.orderservice.mapper.OrderMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

@SpringBootTest(classes = OrderServiceApplication.class)
@TestPropertySource(locations = "classpath:../resources/application.yml")
class OrderTableMapperTest {
    @Autowired
    private OrderMapper orderMapper;
    @Test
    void insert() {

        // 准备测试数据
        CommunityOrder order = buildSampleOrder();

        // 执行插入
        int insertResult = orderMapper.insert(order);
    }

    @Test
    void selectById() {
    }

    @Test
    void update() {
    }

    @Test
    void deleteById() {
    }

    @Test
    void selectAll() {
    }

    // 构建测试订单对象
    private CommunityOrder buildSampleOrder() {
        CommunityOrder order = new CommunityOrder();
        order.setOrderSn("TEST_ORDER_123");
        order.setUserId(1001L);
        order.setOrderStatus((int) 1);
        order.setDescription("Test Order Description");
        order.setProvinceCode("PROV_001");
        order.setCityCode("CITY_001");
        order.setDistrictCode("DIST_001");
        order.setStreet("Main Street");
        order.setPreferGender(CommunityOrder.PreferGender.male);
        order.setPreferMinAge(20);
        order.setPreferMaxAge(50);
        order.setPreferMaxDist(1000);
        order.setPreferMinRate(4);
        order.setExpectStartTime(LocalDateTime.now().plusHours(1));
        order.setExpectDuration(60);
        order.setPrice(5000.00); // 50元（单位为分）
        return order;
    }
}