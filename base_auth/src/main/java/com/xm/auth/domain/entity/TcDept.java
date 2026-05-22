package com.xm.auth.domain.entity;

import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 部门表
 */
@Data
public class TcDept implements Serializable {
    /**
     * 部门id
     */
    @Size(max = 100, message = "部门id最大长度要小于 100")
    @NotBlank(message = "部门id不能为空")
    private String id;

    /**
     * 所属工厂
     */
    @Size(max = 100, message = "所属工厂最大长度要小于 100")
    private String factory;

    /**
     * 部门名称
     */
    @Size(max = 50, message = "部门名称最大长度要小于 50")
    private String name;

    /**
     * 当前部门包含子部门人数
     */
    private Integer nowNum;

    /**
     * 当前部门人数
     */
    private Integer nowNumBase;

    /**
     * 预计人数
     */
    private Integer expectNum;

    /**
     * 待离职人数
     */
    private Integer dimissionNum;

    /**
     * 上级部门id
     */
    @Size(max = 100, message = "上级部门id最大长度要小于 100")
    private String parentId;

    /**
     * 层级
     */
    private Integer level;

    private Long orders;

    /**
     * 修改时间
     */
    private Date updateTime;

    /**
     * 是否可用
     */
    @NotNull(message = "是否可用不能为null")
    private Integer judgeEnable;
}