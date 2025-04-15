package com.deeplove.neighborhelp.complaintService.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deeplove.neighborhelp.complaint.service.api.domain.Complaint;
import com.deeplove.neighborhelp.complaint.service.api.vo.ComplaintVo;


public interface IComplaintService {

    void addComplaint(ComplaintVo complaintVo);

    Page<Complaint> getComplaintListByUserId(int pageNum, int pageSize);

    Complaint getComplaintById(int id);

    Page<Complaint> getAllComplaintList(int pageNum, int pageSize);

    void deleteComplaint(Integer orderId);
}
