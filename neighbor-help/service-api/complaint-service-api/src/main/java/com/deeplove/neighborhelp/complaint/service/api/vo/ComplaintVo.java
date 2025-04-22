package com.deeplove.neighborhelp.complaint.service.api.vo;

import com.deeplove.neighborhelp.complaint.service.api.domain.Complaint;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Data
@Getter
@Setter
public class ComplaintVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 投诉ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 投诉用户ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;

    /** 被投诉邻工ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long workerId;

    /** 关联订单ID */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    /** 投诉描述 */
    private String description;

    /** 投诉附件1(图片URL) */
    private String attachment1;

    /** 投诉附件2 */
    private String attachment2;

    /** 投诉附件3 */
    private String attachment3;

    /** 投诉附件4 */
    private String attachment4;

    /** 投诉附件5 */
    private String attachment5;

    /** 投诉附件6 */
    private String attachment6;

    public static ComplaintVo toVo(Complaint complaint) {
        if (complaint == null) return null;
        ComplaintVo vo = new ComplaintVo();
        vo.setId(complaint.getId());
        vo.setUserId(complaint.getUserId());
        vo.setWorkerId(complaint.getWorkerId());
        vo.setOrderId(complaint.getOrderId());
        vo.setDescription(complaint.getDescription());
        vo.setAttachment1(complaint.getAttachment1());
        vo.setAttachment2(complaint.getAttachment2());
        vo.setAttachment3(complaint.getAttachment3());
        vo.setAttachment4(complaint.getAttachment4());
        vo.setAttachment5(complaint.getAttachment5());
        vo.setAttachment6(complaint.getAttachment6());
        return vo;
    }

    public static Complaint toEntity(ComplaintVo vo) {
        if (vo == null) return null;
        Complaint complaint = new Complaint();
        complaint.setId(vo.getId());
        complaint.setUserId(vo.getUserId());
        complaint.setWorkerId(vo.getWorkerId());
        complaint.setOrderId(vo.getOrderId());
        complaint.setDescription(vo.getDescription());
        complaint.setAttachment1(vo.getAttachment1());
        complaint.setAttachment2(vo.getAttachment2());
        complaint.setAttachment3(vo.getAttachment3());
        complaint.setAttachment4(vo.getAttachment4());
        complaint.setAttachment5(vo.getAttachment5());
        complaint.setAttachment6(vo.getAttachment6());
        return complaint;
    }

}
