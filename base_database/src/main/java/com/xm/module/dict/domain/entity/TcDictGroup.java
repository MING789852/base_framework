package com.xm.module.dict.domain.entity;

import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 字典组
 */
@Data
public class TcDictGroup {
    /**
    * 主键
    */
    @Size(max = 32,message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
    * 分组
    */
    @Size(max = 32,message = "分组最大长度要小于 32")
    @NotBlank(message = "分组不能为空")
    private String groupKey;

    /**
    * 分组名称
    */
    @Size(max = 32,message = "分组名称最大长度要小于 32")
    @NotBlank(message = "分组名称不能为空")
    private String groupName;

    /**
    * 是否可用
    */
    @NotNull(message = "是否可用不能为null")
    private Integer judgeEnable;

    /**
    * 创建人员
    */
    @Size(max = 50,message = "创建人员最大长度要小于 50")
    private String createUser;

    /**
    * 创建日期
    */
    private Date createDate;

    /**
    * 修改人员
    */
    @Size(max = 50,message = "修改人员最大长度要小于 50")
    private String updateUser;

    /**
    * 修改日期
    */
    private Date updateDate;
}