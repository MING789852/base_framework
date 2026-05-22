package com.xm.status.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 状态明细实例
 */
@Data
@ToString
public class TcStatusDetailInstance implements Serializable {
    /**
    * 主键
    */
    @Size(max = 32,message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
    * 关联id
    */
    @Size(max = 32,message = "关联id最大长度要小于 32")
    @NotBlank(message = "关联id不能为空")
    private String refId;

    /**
    * 关联类型
    */
    @Size(max = 50,message = "关联类型最大长度要小于 50")
    @NotBlank(message = "关联类型不能为空")
    private String refType;

    /**
    * 关联备用字段
    */
    @Size(max = 50,message = "关联备用字段最大长度要小于 50")
    private String refFiled1;

    /**
    * 关联备用字段
    */
    @Size(max = 50,message = "关联备用字段最大长度要小于 50")
    private String refFiled2;

    /**
    * 序号
    */
    private Integer sequence;

    /**
    * 关联tc_status_main_model
    */
    @Size(max = 32,message = "关联tc_status_main_model最大长度要小于 32")
    @NotBlank(message = "关联tc_status_main_model不能为空")
    private String statusMainModelId;

    /**
    * 关联tc_status_main_instance
    */
    @Size(max = 32,message = "关联tc_status_main_instance最大长度要小于 32")
    @NotBlank(message = "关联tc_status_main_instance不能为空")
    private String statusMainInstanceId;

    /**
    * 关联tc_status_detail_model
    */
    @Size(max = 32,message = "关联tc_status_detail_model最大长度要小于 32")
    @NotBlank(message = "关联tc_status_detail_model不能为空")
    private String statusDetailModelId;

    /**
    * 关联tc_form_main_model
    */
    @Size(max = 30,message = "关联tc_form_main_model最大长度要小于 30")
    private String formMainModelId;

    /**
    * 关联tc_form_main_instance
    */
    @Size(max = 32,message = "关联tc_form_main_instance最大长度要小于 32")
    private String formMainInstanceId;

    /**
    * 是否激活中
    */
    @NotNull(message = "是否激活中不能为null")
    private Boolean active;

    /**
    * 创建日期
    */
    private Date createDate;

    /**
    * 创建人员
    */
    @Size(max = 50,message = "创建人员最大长度要小于 50")
    private String createUser;

    /**
    * 更新日期
    */
    private Date updateDate;

    /**
    * 更新人员
    */
    @Size(max = 50,message = "更新人员最大长度要小于 50")
    private String updateUser;

    @Serial
    private static final long serialVersionUID = 1L;
}