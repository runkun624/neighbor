package com.deeplove.neighborhelp.paymentService.interfaces.IController;

import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.deeplove.neighborhelp.paymentService.interfaces.paymentEnum.PayStatusEnum;
import com.ruoyi.common.core.domain.R;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;


@RestController
public interface IPaymentController {

    @PostMapping("/payment/jsapi")
    R<Map<String, String>> jsapiPay(@RequestBody WeChatPayDTO payDTO) throws IOException;

    @PostMapping("/payment/notify")
    String payNotify(@RequestHeader("Wechatpay-Signature") String signature,
                     @RequestHeader("Wechatpay-Timestamp") String timestamp,
                     @RequestHeader("Wechatpay-Nonce") String nonce,
                     @RequestHeader("Wechatpay-Serial") String serial,
                     @RequestBody String body) throws IOException;

    /**
     * 查询订单的支付状态
     * GET /payment/query/{orderId}
     */
    @GetMapping("/payment/query/{orderId}")
    R<PayStatusEnum> queryOrder(@PathVariable String orderId) throws Exception;
}
