package com.deeplove.neighborhelp.paymentService.interfaces.IController;

import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.ruoyi.common.core.domain.R;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;


@RestController
@RequestMapping("/payment")
public interface IPaymentController {

    @PostMapping("/jsapi")
    Map<String, String> jsapiPay(@RequestBody WeChatPayDTO payDTO) throws IOException;


    @PostMapping("/notify")
    String payNotify(@RequestBody String requestBody, HttpServletRequest request);

    /**
     * 查询订单的支付状态
     * GET /payment/query/{orderId}
     */
    @GetMapping("/query/{orderId}")
    R<Object> queryOrder(@PathVariable String orderId) throws Exception;
}
