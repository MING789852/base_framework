package com.xm.util.auth;

import com.xm.auth.domain.entity.*;
import com.xm.auth.service.*;
import com.xm.util.bean.SpringBeanUtil;

import java.util.*;

public class LoginQueryUtil {
    private static final TcRoleService roleService;
    private static final TcRouterActionService routerActionService;

    static {
        roleService= SpringBeanUtil.getBeanByClass(TcRoleService.class);
        routerActionService= SpringBeanUtil.getBeanByClass(TcRouterActionService.class);
    }

    public static List<TcRole> getUserRoleListByUser(String userId){
        return roleService.getRoleListByUser(Collections.singletonList(userId));
    }

    public static List<TcRole> getDeptRoleListByUser(String userId){
        return roleService.getDeptRoleListByUser(Collections.singletonList(userId));
    }

    public static List<TcRole> getAllRoleListByUser(String userId){
        List<TcRole> roleList=new ArrayList<>();
        List<TcRole> roleListByDept = getDeptRoleListByUser(userId);
        List<TcRole> roleListByUser = getUserRoleListByUser(userId);

        roleList.addAll(roleListByDept);
        roleList.addAll(roleListByUser);
        return roleList;
    }

    public static List<TcRouterAction> getRouterActionByRoleAndRouter(List<String> roleIdList, List<String> routerIdList){
        return routerActionService.getRouterActionByRoleAndRouter(roleIdList, routerIdList);
    }
}
