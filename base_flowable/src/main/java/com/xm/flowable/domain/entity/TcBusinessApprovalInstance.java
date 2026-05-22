package com.xm.flowable.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
@TableName(value = "tc_business_approval_instance")
public class TcBusinessApprovalInstance implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 业务id
     */
    @TableField(value = "business_id")
    private String businessId;

    /**
     * 业务类型
     */
    @TableField(value = "business_type")
    private String businessType;

    /**
     * 标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 流程ID
     */
    @TableField(value = "process_id")
    private String processId;

    /**
     * 流程定义ID
     */
    @TableField(value = "process_define_id")
    private String processDefineId;

    /**
     * 流程定义KEY
     */
    @TableField(value = "process_define_key")
    private String processDefineKey;

    /**
     * 流程状态
     */
    @TableField(value = "process_status")
    private String processStatus;

    /**
     * 是否完结
     */
    @TableField(value = "finish")
    private Boolean finish;

    /**
     * 创建日期
     */
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 创建用户
     */
    @TableField(value = "create_user")
    private String createUser;

    /**
     * 创建用户ID
     */
    @TableField(value = "create_user_id")
    private String createUserId;

    /**
     * 修改日期
     */
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * 修改用户
     */
    @TableField(value = "update_user")
    private String updateUser;

    /**
     * 修改用户ID
     */
    @TableField(value = "update_user_id")
    private String updateUserId;
}