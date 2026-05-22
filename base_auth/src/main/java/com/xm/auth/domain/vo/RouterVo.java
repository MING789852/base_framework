package com.xm.auth.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.xm.core.params.I18nLocale;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class RouterVo implements Serializable {
    private String path;

    private String name;

    private String component;

    private String redirect;

    private Boolean fullscreen;

    private RouteMeta meta;

    //如果无子路由则忽略，防止前端误判报错
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<RouterVo> children;
}
