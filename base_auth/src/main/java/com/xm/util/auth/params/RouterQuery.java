package com.xm.util.auth.params;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.xm.auth.domain.vo.RouterVo;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class RouterQuery {
    //路由操作映射
    private Map<String, Map<String, String>> routerActionMapping;
    //路由列表
    private List<RouterVo> router;
    //角色编码
    private List<String> roles;
    //部门ID
    private List<String> departments;
}
