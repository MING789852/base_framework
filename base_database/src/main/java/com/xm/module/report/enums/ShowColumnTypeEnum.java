package com.xm.module.report.enums;

import com.xm.core.consts.ColumnPropsType;
import lombok.Getter;

@Getter
public enum ShowColumnTypeEnum {
    EDIT_INPUT("可编辑文本",ColumnPropsType.EDIT_INPUT),
    EDIT_MONTH("可编辑月份",ColumnPropsType.EDIT_MONTH),
    EDIT_DATE("可编辑日期",ColumnPropsType.EDIT_DATE),
    EDIT_OPTION ("可编辑选择框",ColumnPropsType.EDIT_OPTION),
    INPUT("文本框",ColumnPropsType.INPUT),
    DATE_COMMON("日期格式化",ColumnPropsType.DATE_COMMON),
    DATE_TIME_COMMON("日期时间格式化",ColumnPropsType.DATE_TIME_COMMON),
    COMMON("文本展示",ColumnPropsType.COMMON),
    DICT_COMMON("字典展示文本转换",ColumnPropsType.DICT_COMMON),
    LEVEL("层级", ColumnPropsType.LEVEL);
    private final String label;
    private final String value;

    ShowColumnTypeEnum(String label, String value) {
        this.label = label;
        this.value = value;
    }
}
