import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.deeplove.neighborhelp.order.service.api.model.CommunityOrder;
import com.deeplove.community.common.core.type.Gender;
import com.deeplove.neighborhelp.order.service.api.model.OrderDetail;
import com.deeplove.neighborhelp.order.service.api.model.OrderSelect;
import com.deeplove.neighborhelp.orderservice.OrderServiceApplication;
import com.deeplove.neighborhelp.orderservice.mapper.OrderMapper;
import com.deeplove.neighborhelp.orderservice.mapper.OrderSelectMapper;
import com.deeplove.neighborhelp.orderservice.service.IOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.List;

@SpringBootTest(classes = OrderServiceApplication.class)
class OrderTableMapperTest {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private IOrderService orderService;
    @Autowired
    private OrderSelectMapper orderSelectMapper;

    @Test
    void insert() {

        // 准备测试数据
        CommunityOrder order = buildSampleOrder();

        // 执行插入
        int insertResult = orderMapper.insert(order);
        System.out.println(order.getId());
    }

    @Test
    void insertOrderSelect() {

        // 准备测试数据
        OrderSelect orderSelect1 = OrderSelect.builder()
                .orderId(1L)
                .workerId(1L)
                .accepted(9)
                .build();

        // 执行插入
        int insertResult = orderSelectMapper.insert(orderSelect1);
        System.out.println(orderSelect1.getId());
    }

    @Test
    void selectById() {
        LambdaQueryWrapper<CommunityOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityOrder::getBroadcast, false)
                .eq(CommunityOrder::getWorkerId, 200);
        System.out.println(orderMapper.selectList(wrapper));

    }

    @Test
    void selectListByGeo() {
        List<OrderDetail> orders = orderService.getNearbyOrderList("123456789012", 3);
        System.out.println(orders);

    }


    // 构建测试订单对象
    public CommunityOrder buildSampleOrder() {
        CommunityOrder order = new CommunityOrder();
        // 基本信息
        order.setOrderSn("TEST_ORDER_002");
        order.setUserId(100L);
        order.setWorkerId(200L);
        order.setOrderStatus(1);
        order.setDescription("测试订单描述");

        // 地址信息
        order.setUserAddress("完整地址信息");
        order.setAddressName("测试小区");
        order.setAddress("详细地址");
        order.setProvinceCode("110000");
        order.setCityCode("110100");
        order.setDistrictCode("110101");
        order.setStreetCode("测试街道");
        order.setLatLon("39.9,116.3");

        // 偏好设置
        order.setPreferGender(Gender.male);
        order.setPreferMinAge(18);
        order.setPreferMaxAge(60);
        order.setPreferMaxDist(5);
        order.setPreferMinRate(4);

        // 订单参数
        order.setExpectStartTime(LocalDateTime.now().plusHours(1));
        order.setExpectDuration(120); // 单位可能是分钟
        order.setPrice(100);
        order.setCommented(true);
        order.setVoluntary(false);
        order.setPenalty(false);
        order.setBroadcast(false);

        // 时间信息
        LocalDateTime now = LocalDateTime.now();
        order.setStartTime(now);
        order.setEndTime(now.plusHours(2));
        order.setCanceledTime(now);
        order.setFinishedTime(now);
        order.setAcceptedTime(now);

        // 其他
        order.setEditing(true);

        return order;
    }
}