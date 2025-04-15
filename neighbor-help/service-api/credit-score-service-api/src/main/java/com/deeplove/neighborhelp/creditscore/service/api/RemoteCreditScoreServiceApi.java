package com.deeplove.neighborhelp.creditscore.service.api;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreRequestVo;
import com.deeplove.neighborhelp.creditscore.service.api.Vo.CreditScoreResponseVo;
import com.deeplove.neighborhelp.creditscore.service.api.model.CreditTransaction;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(contextId = "remoteChatroomService", value = ServiceNameConstants.CHATROOM_SERVICE)
@RequestMapping("/credit")
public interface RemoteCreditScoreServiceApi {

    /**
     * 通过 HTTP GET 请求获取信用评分信息
     *
     * @return 封装了 CreditScoreResponseVo 对象的 R 类型对象，包含信用评分的相关信息
     */
    @GetMapping("")
    R<CreditScoreResponseVo> getCreditScore();

    /**
     * 通过 HTTP PUT 请求更新信用评分
     *
     * @param creditScoreRequestVo 包含信用评分变更信息的 CreditScoreRequestVo 对象
     * @return 封装了 Integer 类型对象的 R 类型对象，包含更新操作的结果
     */

    @PutMapping("")
    R<Integer> updateCreditScore(CreditScoreRequestVo creditScoreRequestVo);

     /**
     * 通过 HTTP POST 请求根据工人 ID 获取信用交易记录列表
     *
     * @param workerId 工人的 ID，用于指定要查询的工人
     * @param page     当前页码，用于分页查询
     * @param size     每页显示的记录数，用于分页查询
     * @return 封装了 Page<CreditTransaction> 对象的 R 对象，包含分页后的信用交易记录
     */
    @PostMapping("/list")
    R<Page<CreditTransaction>> getTransactionsByWorkerId(Long workerId, int page, int size);
}
