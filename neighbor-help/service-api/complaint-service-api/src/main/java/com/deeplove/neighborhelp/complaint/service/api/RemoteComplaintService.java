package com.deeplove.neighborhelp.complaint.service.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.community.common.core.constant.ServiceNameConstants;
import com.deeplove.neighborhelp.complaint.service.api.domain.Complaint;


import com.deeplove.neighborhelp.complaint.service.api.vo.ComplaintVo;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(contextId = "remoteComplaintService", value = ServiceNameConstants.COMPLAINT_SERVICE)
public interface RemoteComplaintService {

    /**
     * 对某订单进行投诉
     * @param complaintVo 投诉信息
     * @return 返回一个通用响应对象
     */
    @PostMapping("/complaint")
    R<Void> complaint(@RequestBody ComplaintVo complaintVo);

    /**
     * 获取用户的投诉记录
     * @param pageNum 当前页码，用于指定要获取的投诉列表所在的页码
     * @param pageSize 每页显示的记录数量，用于指定每页显示的投诉记录数量
     * @return 返回一个包含投诉列表的通用响应对象 R，其中列表元素为 Complaint 类型
     */
    @GetMapping("/complaint/list")
    R<Page<Complaint>> getComplaintList(@RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize);

    /**
     * 获取投诉详情
     * @param id 投诉的唯一标识符
     * @return 返回一个包含单个投诉信息的通用响应对象 R
     */
    @GetMapping("/complaint")
    R<Complaint> getComplaintById(@RequestParam("id") int id);

    /**
     * 管理员获取所有投诉记录
     * @param pageNum 当前页码，用于指定要获取的投诉列表所在的页码
     * @param pageSize 每页显示的记录数量，用于指定每页显示的投诉记录数量
     * @return 返回一个包含所有投诉记录的通用响应对象 R
     */
    @GetMapping("/complaint/admin")
    R<Page<Complaint>> getAllComplaintList(@RequestParam("pageNum") int pageNum, @RequestParam("pageSize") int pageSize);

    /**
     * 根据订单id删除投诉
     */
    @PostMapping("/complaint/delete")
    public R<Void> deleteComplaint(Integer orderId);

}
