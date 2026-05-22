package com.xm.form.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 标签关联
 */
@Data
@ToString
public class TcFormLabelRef implements Serializable {
    /**
    * 关联业务id
    */
    @Size(max = 32,message = "关联业务id最大长度要小于 32")
    @NotBlank(message = "关联业务id不能为空")
    private String refBusinessId;

    /**
    * 关联类型
    */
    @Size(max = 50,message = "关联类型最大长度要小于 50")
    @NotBlank(message = "关联类型不能为空")
    private String refType;

    /**
    * 关联标签id
    */
    @Size(max = 32,message = "关联标签id最大长度要小于 32")
    @NotBlank(message = "关联标签id不能为空")
    private String refLabelId;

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