package com.xm.file.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 文件
 */
@Data
@TableName(value = "tc_file")
public class TcFile implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(value = "id", type = IdType.INPUT)
    @Size(max = 32, message = "id最大长度要小于 32")
    @NotBlank(message = "id不能为空")
    private String id;

    /**
     * 0、不可用 1、可用
     */
    @TableField(value = "`status`")
    @Size(max = 10, message = "0、不可用 1、可用最大长度要小于 10")
    @NotBlank(message = "0、不可用 1、可用不能为空")
    private String status;

    /**
     * 文件名称（带后缀）
     */
    @TableField(value = "original_file_name")
    @Size(max = 50, message = "文件名称（带后缀）最大长度要小于 50")
    @NotBlank(message = "文件名称（带后缀）不能为空")
    private String originalFileName;

    /**
     * 文件名称(不带后缀)
     */
    @TableField(value = "file_name")
    @Size(max = 50, message = "文件名称(不带后缀)最大长度要小于 50")
    @NotBlank(message = "文件名称(不带后缀)不能为空")
    private String fileName;

    /**
     * 文件后缀
     */
    @TableField(value = "ext_name")
    @Size(max = 50, message = "文件后缀最大长度要小于 50")
    @NotBlank(message = "文件后缀不能为空")
    private String extName;

    /**
     * 文件大小(字节)
     */
    @TableField(value = "file_size")
    private Long fileSize;

    /**
     * 文件路径
     */
    @TableField(value = "`path`")
    @NotBlank(message = "文件路径不能为空")
    private String path;

    /**
     * 创建人员
     */
    @TableField(value = "create_user")
    @Size(max = 50, message = "创建人员最大长度要小于 50")
    private String createUser;

    /**
     * 创建日期
     */
    @TableField(value = "create_date")
    private Date createDate;

    /**
     * 修改人员
     */
    @TableField(value = "update_user")
    @Size(max = 50, message = "修改人员最大长度要小于 50")
    private String updateUser;

    /**
     * 修改日期
     */
    @TableField(value = "update_date")
    private Date updateDate;

    /**
     * md5码
     */
    @TableField(value = "md5")
    @Size(max = 255, message = "md5码最大长度要小于 255")
    private String md5;

    /**
     * private/public
     */
    @TableField(value = "permission")
    @Size(max = 50, message = "private/public最大长度要小于 50")
    private String permission;
}