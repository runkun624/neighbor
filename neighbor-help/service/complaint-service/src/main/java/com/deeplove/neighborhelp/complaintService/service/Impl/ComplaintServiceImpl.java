package com.deeplove.neighborhelp.complaintService.service.Impl;


import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.complaint.service.api.domain.Complaint;
import com.deeplove.neighborhelp.complaint.service.api.vo.ComplaintVo;
import com.deeplove.neighborhelp.complaintService.mapper.ComplaintMapper;
import com.deeplove.neighborhelp.complaintService.service.IComplaintService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class ComplaintServiceImpl implements IComplaintService {
    @Resource
    private ComplaintMapper complaintMapper;

    @Override
    public void addComplaint(ComplaintVo complaintVo) {
        Long userId=  StpUtil.getLoginIdAsLong();
        Snowflake snowflake = IdUtil.getSnowflake();

        // 将 Vo 转为实体类
        Complaint complaint = ComplaintVo.toEntity(complaintVo);
        complaint.setId(snowflake.nextId());
        complaint.setUserId(userId);
        Long count = complaintMapper.selectCount(new LambdaQueryWrapper<Complaint>()
                .eq(Complaint::getOrderId, complaint.getOrderId()));
        if(count>0){
            throw new RuntimeException("该订单已被投诉过");
        }
        try {
            // 插入数据库
            complaintMapper.insert(complaint);
        } catch (Exception e) {
            throw new RuntimeException("插入评价失败", e);
        }
    }


    @Override
    public Page<Complaint> getComplaintListByUserId(int pageNum, int pageSize) {
        Long userId =  StpUtil.getLoginIdAsLong();
        // 设置分页参数（使用 MyBatis-Plus 自带分页）
        Page<Complaint> page = new Page<>(pageNum, pageSize);

        // 查询条件
        LambdaQueryWrapper<Complaint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Complaint::getUserId, userId)
                .orderByDesc(Complaint::getCreateTime);

        // 执行分页查询
        Page<Complaint> complaintPage = complaintMapper.selectPage(page, queryWrapper);
        return complaintPage;
    }

    @Override
    public Complaint getComplaintById(int id) {
        return complaintMapper.selectById(id);
    }

    @Override
    public Page<Complaint> getAllComplaintList(int pageNum, int pageSize) {
        Page<Complaint> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Complaint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Complaint::getCreateTime); // 可选：按时间倒序

        return complaintMapper.selectPage(page, queryWrapper);
    }

    @Override
    public void deleteComplaint(Integer orderId) {
        LambdaQueryWrapper<Complaint> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Complaint::getOrderId, orderId);
        int num = complaintMapper.delete(queryWrapper);
        if (num <= 0) {
            throw new RuntimeException("删除评价失败");
        }
    }

}
