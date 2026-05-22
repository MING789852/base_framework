package com.xm.util.env;

import com.xm.util.bean.SpringBeanUtil;
import org.springframework.core.env.Environment;


public class EnvironmentUtil {
    private final static Environment environment;

    static {
        environment = SpringBeanUtil.getBeanByClass(Environment.class);
    }

    public static String getProperty(String key) {
        return environment.getProperty(key, "");
    }
}
