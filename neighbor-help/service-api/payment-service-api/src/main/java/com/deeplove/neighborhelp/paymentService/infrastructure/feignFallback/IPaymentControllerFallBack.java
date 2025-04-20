package com.deeplove.neighborhelp.paymentService.infrastructure.feignFallback;

import com.deeplove.community.common.core.response.ApiResponse;
import com.deeplove.neighborhelp.paymentService.infrastructure.feignClient.IPaymentClient;
import com.deeplove.neighborhelp.paymentService.interfaces.dto.request.WeChatPayDTO;
import com.deeplove.neighborhelp.paymentService.interfaces.paymentEnum.PayStatusEnum;
import com.ruoyi.common.core.domain.R;

import java.io.IOException;
import java.util.Map;

public class IPaymentControllerFallBack implements IPaymentClient {

    @Override
    public R<Map<String, String>> jsapiPay(WeChatPayDTO payDTO) throws IOException {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }

    @Override
    public String payNotify(String signature, String timestamp, String nonce, String serial, String body) throws IOException {
        return "";
    }

    @Override
    public R<PayStatusEnum> queryOrder(String orderId) throws Exception {
        return R.fail(ApiResponse.SYSTEM_ERROR.getCode(),ApiResponse.SYSTEM_ERROR.getMsg());
    }
}
