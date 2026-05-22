package com.xm.flowable.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 正在审批业务
 */
@Data
public class TcBusinessApproving implements Serializable {
    /**
    * 主键
    */
    @Size(max = 32,message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
    * 业务id
    */
    @Size(max = 32,message = "业务id最大长度要小于 32")
    @NotBlank(message = "业务id不能为空")
    private String businessId;

    /**
    * 业务类型
    */
    @Size(max = 50,message = "业务类型最大长度要小于 50")
    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    /**
    * 关联tc_user
    */
    @Size(max = 32,message = "关联tc_user最大长度要小于 32")
    @NotBlank(message = "关联tc_user不能为空")
    private String userId;

    /**
    * 关联tc_user
    */
    @Size(max = 32,message = "关联tc_user最大长度要小于 32")
    @NotBlank(message = "关联tc_user不能为空")
    private String userName;

    /**
    * 创建日期
    */
    private Date createDate;

    @Serial
    private static final long serialVersionUID = 1L;
}