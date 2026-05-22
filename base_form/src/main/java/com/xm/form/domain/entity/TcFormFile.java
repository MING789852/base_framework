package com.xm.form.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 单据附件
 */
@Data
@ToString
public class TcFormFile implements Serializable {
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
     * 关联字段
     */
    @Size(max = 50, message = "关联字段最大长度要小于 50")
    @NotBlank(message = "关联字段不能为空")
    private String refField;

    /**
     * 序号
     */
    private Integer sequence;

    /**
     * 文件id
     */
    @Size(max = 50, message = "文件id最大长度要小于 50")
    @NotBlank(message = "文件id不能为空")
    private String fileId;

    /**
     * 文件名称
     */
    @Size(max = 100, message = "文件名称最大长度要小于 100")
    @NotBlank(message = "文件名称不能为空")
    private String fileName;

    /**
     * 文件类型
     */
    @Size(max = 50, message = "文件类型最大长度要小于 50")
    @NotBlank(message = "文件类型不能为空")
    private String fileType;

    /**
     * 文件大小
     */
    private Long fileSize;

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
     * 创建人员id
     */
    @Size(max = 50, message = "创建人员id最大长度要小于 50")
    private String createUserId;

    @Serial
    private static final long serialVersionUID = 1L;
}