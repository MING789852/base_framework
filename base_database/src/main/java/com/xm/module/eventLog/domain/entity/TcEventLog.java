package com.xm.module.eventLog.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
@TableName(value = "tc_event_log")
public class TcEventLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 事件分组
     */
    @TableField(value = "event_group")
    private String eventGroup;

    /**
     * 事件类型
     */
    @TableField(value = "event_type")
    private String eventType;

    /**
     * 事件消息
     */
    @TableField(value = "event_msg")
    private String eventMsg;

    /**
     * 事件时间
     */
    @TableField(value = "create_date")
    private Date createDate;
}