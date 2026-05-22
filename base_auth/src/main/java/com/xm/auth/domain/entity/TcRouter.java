package com.xm.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 路由
 */
@Data
@TableName(value = "tc_router")
public class TcRouter implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.INPUT)
    @Size(max = 32, message = "主键最大长度要小于 32")
    @NotBlank(message = "主键不能为空")
    private String id;

    /**
     * 路由地址
     */
    @TableField(value = "`path`")
    @Size(max = 100, message = "路由地址最大长度要小于 100")
    @NotBlank(message = "路由地址不能为空")
    private String path;

    /**
     * 路由名称
     */
    @TableField(value = "`name`")
    @Size(max = 100, message = "路由名称最大长度要小于 100")
    @NotBlank(message = "路由名称不能为空")
    private String name;

    /**
     * 标题
     */
    @TableField(value = "title")
    @Size(max = 100, message = "标题最大长度要小于 100")
    private String title;

    /**
     * 重定向
     */
    @TableField(value = "redirect")
    @Size(max = 100, message = "重定向最大长度要小于 100")
    private String redirect;

    /**
     * 菜单图标
     */
    @TableField(value = "icon")
    @Size(max = 100, message = "菜单图标最大长度要小于 100")
    private String icon;

    /**
     * 组件路径
     */
    @TableField(value = "component")
    @Size(max = 100, message = "组件路径最大长度要小于 100")
    private String component;

    /**
     * 是否在菜单中显示
     */
    @TableField(value = "show_link")
    private Boolean showLink;

    /**
     * 菜单升序排序,值越高越后（只对顶级路由有效）
     */
    @TableField(value = "rank_int")
    private Integer rankInt;

    /**
     * 路由组件缓存
     */
    @TableField(value = "keep_Alive")
    private Boolean keepAlive;

    /**
     * 0代表顶级菜单，1代表页面
     */
    @TableField(value = "`level`")
    private Integer level;

    /**
     * 是否存在按钮
     */
    @TableField(value = "has_button")
    private Boolean hasButton;

    /**
     * 父主键
     */
    @TableField(value = "parent_id")
    @Size(max = 32, message = "父主键最大长度要小于 32")
    private String parentId;

    /**
     * 是否可用
     */
    @TableField(value = "judge_enable")
    @NotNull(message = "是否可用不能为null")
    private Integer judgeEnable;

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
     * 不显示标签页
     */
    @TableField(value = "hidden_Tag")
    private Boolean hiddenTag;

    /**
     * 是否公开
     */
    @TableField(value = "judge_public")
    @NotNull(message = "是否公开不能为null")
    private Boolean judgePublic;

    /**
     * 是否全屏展示
     */
    @TableField(value = "fullscreen")
    private Boolean fullscreen;

    /**
     * 文本国际化JSON参数
     */
    @TableField(value = "i18n_locale")
    private String i18nLocale;
}