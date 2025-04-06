package com.deeplove.neighborhelp.paymentService.controller;

import com.deeplove.neighborhelp.paymentService.interfaces.IController.IPaymentController;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.notify.WxPayNotifyResponse;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.PrepareBean;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.response.WxPayJsapiResponse;
import com.deeplove.neighborhelp.paymentService.service.WxPayService;
import com.ruoyi.common.core.domain.R;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


/**
 * 微信支付
 */
@RestController
@RequestMapping("/pay")
public class WechatPayController implements IPaymentController {

    @Autowired
    private WxPayService wxPayService;

    /**
     * JSAPI统一下单
     * POST /api/wxpay/jsapi
     */
    @PostMapping("/jsapi")
    public R<WxPayJsapiResponse> jsapiPay(@RequestBody @Validated PrepareBean prepareBean) throws Exception {
        return R.ok(wxPayService.createJsapiOrder(prepareBean));
    }

    /**
     * 支付结果通知回调
     * POST /api/wxpay/notify
     */
    @PostMapping("/notify")
    public R<WxPayNotifyResponse> payNotify(HttpServletRequest request) throws Exception {
        return R.ok(wxPayService.processNotify(request));
    }

    /**
     * 查询订单
     * GET /api/wxpay/query/{outTradeNo}
     */
    @GetMapping("/query/{outTradeNo}")
    public R<Object> queryOrder(@PathVariable String outTradeNo) throws Exception {
        return R.ok(wxPayService.queryOrder(outTradeNo));
    }
}
