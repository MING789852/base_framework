package com.xm.form.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 表单详情模型
 */
@Data
@ToString
public class TcFormDetailModel implements Serializable {
    /**
     * 主键
     */
    @Size(max = 32, message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
     * 关联tc_form_main_model
     */
    @Size(max = 30, message = "关联tc_form_main_model最大长度要小于 30")
    @NotBlank(message = "关联tc_form_main_model不能为空")
    private String formMainModelId;

    /**
     * 字段编码
     */
    @Size(max = 100, message = "字段编码最大长度要小于 100")
    @NotBlank(message = "字段编码不能为空")
    private String fieldCode;

    /**
     * 字段名称
     */
    @Size(max = 100, message = "字段名称最大长度要小于 100")
    @NotBlank(message = "字段名称不能为空")
    private String fieldName;

    /**
     * 字段类型
     */
    @Size(max = 100, message = "字段类型最大长度要小于 100")
    @NotBlank(message = "字段类型不能为空")
    private String fieldType;

    /**
     * 备用字段1
     */
    @Size(max = 100, message = "备用字段1最大长度要小于 100")
    private String other1;

    /**
     * 备用字段2
     */
    @Size(max = 100, message = "备用字段2最大长度要小于 100")
    private String other2;

    /**
     * 备用字段3
     */
    @Size(max = 100, message = "备用字段3最大长度要小于 100")
    private String other3;

    /**
     * 序号
     */
    @NotNull(message = "序号不能为null")
    private Integer sequence;

    /**
     * 占位符
     */
    @Size(max = 100, message = "占位符最大长度要小于 100")
    private String placeholder;

    /**
     * 是否必填
     */
    @NotNull(message = "是否必填不能为null")
    private Boolean required;

    /**
     * 是否展示
     */
    @NotNull(message = "是否展示不能为null")
    private Boolean judgeShow;

    /**
     * 创建日期
     */
    private Date createDate;

    /**
     * 创建人员
     */
    @Size(max = 50, message = "创建人员最大长度要小于 50")
    private String createUser;

    /**
     * 更新日期
     */
    private Date updateDate;

    /**
     * 更新人员
     */
    @Size(max = 50, message = "更新人员最大长度要小于 50")
    private String updateUser;

    @Serial
    private static final long serialVersionUID = 1L;
}