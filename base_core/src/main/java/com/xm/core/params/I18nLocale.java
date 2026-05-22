package com.xm.core.params;

import lombok.Data;

@Data
public class I18nLocale {
    private String zh;
    private String en;

    public I18nLocale(String en) {
        this.en = en;
    }

    public I18nLocale() {
    }
}
