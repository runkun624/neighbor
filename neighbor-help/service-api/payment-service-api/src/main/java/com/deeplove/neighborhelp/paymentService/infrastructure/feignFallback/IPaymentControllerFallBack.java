package com.deeplove.neighborhelp.paymentService.infrastructure.feignFallback;

import com.deeplove.neighborhelp.paymentService.infrastructure.feignClient.IPaymentClient;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.ruoyi.common.core.domain.R;

import java.io.IOException;
import java.util.Map;

public class IPaymentControllerFallBack implements IPaymentClient {

    @Override
    public Map<String, String> jsapiPay(WeChatPayDTO payDTO) throws IOException {
        return Map.of();
    }

    @Override
    public String payNotify(String signature, String timestamp, String nonce, String serial, String body) throws IOException {
        return "";
    }

    @Override
    public R<Object> queryOrder(String orderId) throws Exception {
        return null;
    }
}
