package com.xm.util.dict;

import com.xm.module.dict.service.TcDictService;
import com.xm.util.bean.SpringBeanUtil;

import java.util.Map;

public class DictUtil {
    private static final TcDictService dictService;

    static {
        dictService = SpringBeanUtil.getBeanByClass(TcDictService.class);
    }

    public static Map<String, String> getDictByGroupKey(String groupKey){
        return dictService.getDictByGroupKey(groupKey);
    }
}
