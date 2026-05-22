package com.xm.module.sequence.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Date;

/**
 * 序号生成表
 */
@Data
public class TcSequence {
    /**
    * id
    */
    @NotNull(message = "id不能为null")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
    * 编码
    */
    @Size(max = 50,message = "编码最大长度要小于 50")
    @NotBlank(message = "编码不能为空")
    private String code;

    /**
    * 序号
    */
    private Long value;

    /**
    * 创建时间
    */
    private Date createDate;

    /**
    * 修改时间
    */
    private Date updateDate;
}