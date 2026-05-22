package com.xm.module.dict.domain.entity;

import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 字典组子项
 */
@Data
@ToString
public class TcDict implements Serializable {
    /**
     * 主键
     */
    @Size(max = 32, message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
     * 分组
     */
    @Size(max = 32, message = "分组最大长度要小于 32")
    @NotBlank(message = "分组不能为空")
    private String groupKey;

    /**
     * 编码
     */
    @Size(max = 100, message = "编码最大长度要小于 100")
    @NotBlank(message = "编码不能为空")
    private String dictCode;

    /**
     * 编码描述
     */
    @Size(max = 255, message = "编码描述最大长度要小于 255")
    @NotBlank(message = "编码描述不能为空")
    private String dictLabel;

    /**
     * 是否可用
     */
    @NotNull(message = "是否可用不能为null")
    private Integer judgeEnable;

    /**
     * 创建人员
     */
    @Size(max = 50, message = "创建人员最大长度要小于 50")
    private String createUser;

    /**
     * 创建日期
     */
    private Date createDate;

    /**
     * 修改人员
     */
    @Size(max = 50, message = "修改人员最大长度要小于 50")
    private String updateUser;

    /**
     * 修改日期
     */
    private Date updateDate;

    /**
     * 层级
     */
    @NotNull(message = "层级不能为null")
    private Integer level;

    /**
     * 父id
     */
    @Size(max = 50, message = "父id最大长度要小于 50")
    private String parentId;
}