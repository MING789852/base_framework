package com.xm.auth.domain.vo;

import com.xm.core.params.I18nLocale;
import lombok.Data;

import java.io.Serializable;

@Data
public class RouteMeta implements Serializable {
    private String title;

    private String icon;

    private boolean showLink;

    private boolean showParent;

    private boolean keepAlive;

    private boolean hiddenTag;

    private Integer rank;

    private I18nLocale i18nLocale;
}
