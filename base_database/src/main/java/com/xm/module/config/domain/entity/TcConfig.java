package com.xm.module.config.domain.entity;

import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TcConfig {
    /**
    * 主键
    */
    @Size(max = 32,message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
    * 组编码
    */
    @Size(max = 100,message = "组编码最大长度要小于 100")
    @NotBlank(message = "组编码不能为空")
    private String groupCode;

    /**
    * 编码
    */
    @Size(max = 100,message = "编码最大长度要小于 100")
    @NotBlank(message = "编码不能为空")
    private String configCode;

    /**
    * 配置值
    */
    private String configValue;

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