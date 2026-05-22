package com.xm.flowable.domain.entity;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

/**
 * 流程模型
 */
@Data
@ToString
public class TcFlowableModel implements Serializable {
    /**
    * 流程定义key
    */
    @Size(max = 100,message = "流程定义key最大长度要小于 100")
    @NotBlank(message = "流程定义key不能为空")
    private String processDefinitionKey;

    /**
    * 流程定义名称
    */
    @Size(max = 100,message = "流程定义名称最大长度要小于 100")
    @NotBlank(message = "流程定义名称不能为空")
    private String processDefinitionName;

    /**
    * 创建人员
    */
    @Size(max = 100,message = "创建人员最大长度要小于 100")
    private String createUser;

    /**
    * 创建日期
    */
    private Date createDate;

    @Serial
    private static final long serialVersionUID = 1L;
}