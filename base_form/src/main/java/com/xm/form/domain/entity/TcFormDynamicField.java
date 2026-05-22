package com.xm.form.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 表单实例动态字段
 */
@Data
@ToString
public class TcFormDynamicField implements Serializable {
    /**
     * 主键
     */
    @Size(max = 32, message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
     * 关联id
     */
    @Size(max = 32, message = "关联id最大长度要小于 32")
    @NotBlank(message = "关联id不能为空")
    private String refId;

    /**
     * 关联类型
     */
    @Size(max = 50, message = "关联类型最大长度要小于 50")
    @NotBlank(message = "关联类型不能为空")
    private String refType;

    /**
     * 表单id
     */
    @Size(max = 32, message = "表单id最大长度要小于 32")
    @NotBlank(message = "表单id不能为空")
    private String formInsId;

    /**
     * 表单id
     */
    @Size(max = 32, message = "表单id最大长度要小于 32")
    @NotBlank(message = "表单id不能为空")
    private String formDetailId;

    /**
     * 文本字段
     */
    @Size(max = 255, message = "文本字段最大长度要小于 255")
    private String fieldText;

    /**
     * 大文本字段
     */
    private String fieldBigText;

    /**
     * 日期字段
     */
    private Date fieldDate;

    @Serial
    private static final long serialVersionUID = 1L;
}