package com.deeplove.neighborhelp.paymentService.interfaces.IController;

import com.deeplove.neighborhelp.paymentService.interfaces.dto.notify.WxPayNotifyResponse;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.OrderRequest;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.response.JsapiResponse;
import com.ruoyi.common.core.domain.R;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/payment")
public interface IPaymentController {
    /**
     * JSAPI统一下单，获取微信支付的prepareid
     * POST /api/wxpay/jsapi
     */
    @PostMapping("/jsapi")
    R<JsapiResponse> jsapiPay(@RequestBody @Validated OrderRequest orderRequest) throws Exception;

    /**
     * 支付结果通知回调
     * POST /api/wxpay/notify
     */
    @PostMapping("/notify")
    R<WxPayNotifyResponse> payNotify(HttpServletRequest request) throws Exception;

    /**
     * 查询订单的支付状态
     * GET /payment/query/{orderId}
     */
    @GetMapping("/query/{orderId}")
    R<Object> queryOrder(@PathVariable String orderId) throws Exception;
}
