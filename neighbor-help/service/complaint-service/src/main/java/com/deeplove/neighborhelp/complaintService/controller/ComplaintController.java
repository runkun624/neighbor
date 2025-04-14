package com.deeplove.neighborhelp.complaintService.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.complaint.service.api.domain.Complaint;
import com.deeplove.neighborhelp.complaint.service.api.vo.ComplaintVo;
import com.deeplove.neighborhelp.complaintService.service.IComplaintService;
import com.ruoyi.common.core.domain.R;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/complaint")
public class ComplaintController {

    @Resource
    private IComplaintService complaintService;

    /**
     * 获取投诉详情
     *
     * @param id 投诉的唯一标识符
     * @return 包含单个投诉信息的通用响应对象 R，其中响应数据为 ComplaintVo 类型
     */
    @GetMapping("")
    public R<Complaint> getComplaintById(Integer id) {
        return R.ok(complaintService.getComplaintById(id));
    }

    /**
     * 对某订单进行投诉
     * @return 返回一个包含投诉列表的通用响应对象 R
     */
    @PostMapping("")
    public R<Void> complaint(ComplaintVo complaintVo) {
        complaintService.addComplaint(complaintVo);
        return R.ok();
    }


    /**
     * 获取用户的投诉记录
     * @param pageNum 当前页码，用于指定要获取的投诉列表所在的页码
     * @param pageSize 每页显示的记录数量，用于指定每页显示的投诉记录数量
     * @return 返回一个包含投诉列表的通用响应对象 R，其中列表元素为 ComplaintVo 类型
     */
    @GetMapping("/list")
    public R<Page<Complaint>> getComplaintList(Integer pageNum, Integer pageSize) {
        return R.ok(complaintService.getComplaintListByUserId(pageNum, pageSize));
    }


    /**
     * 管理员获取用户的投诉记录
     * @param pageNum 当前页码，用于指定要获取的投诉列表所在的页码
     * @param pageSize 每页显示的记录数量，用于指定每页显示的投诉记录数量
     * @return 返回一个包含投诉列表的通用响应对象 R，其中列表元素为 ComplaintVo 类型
     */
    @GetMapping("/admin")
    public R<Page<Complaint>> getAllComplaintList(Integer pageNum, Integer pageSize) {
        return R.ok(complaintService.getAllComplaintList(pageNum, pageSize));
    }
    /**
     * 根据订单id删除投诉
     */
    @PostMapping("/delete")
    public R<Void> deleteComplaint(Integer orderId) {
        complaintService.deleteComplaint(orderId);
        return R.ok();
    }


}
