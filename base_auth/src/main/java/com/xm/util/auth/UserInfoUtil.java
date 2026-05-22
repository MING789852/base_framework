package com.xm.util.auth;

import cn.hutool.core.collection.CollectionUtil;
import com.xm.advice.exception.exception.CommonException;
import com.xm.advice.exception.exception.UnAuthException;
import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.entity.TcRouter;
import com.xm.auth.domain.entity.TcUser;
import com.xm.auth.enums.LoginTypeEnum;
import com.xm.auth.enums.UserTypeEnum;
import com.xm.auth.service.TcUserRoleRelService;
import com.xm.auth.service.TcUserService;
import com.xm.consts.AuthCacheKey;
import com.xm.consts.SessionAttr;
import com.xm.util.auth.params.RequestAction;
import com.xm.util.bean.SpringBeanUtil;
import com.xm.util.cache.CacheUtil;
import com.xm.util.http.HttpRequestUtil;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.http.HttpSession;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
public class UserInfoUtil {

    private static final TcUserService userService;

    static {
        userService= SpringBeanUtil.getBeanByClass(TcUserService.class);
    }

    /**
     * 判断是否有指定路由操作权限
     */
    public static boolean haveRouterAction(String routerName,String actionName){
        if (isSuperPrivilege()){
            return true;
        }
        Map<String,String> currentRouterActionByRouterName = getCurrentRouterActionByRouterName(routerName);
        return currentRouterActionByRouterName.containsKey(actionName);
    }

    public static void  userAddRoleCode(List<String> userIdList,List<String> roleCodeList){
        TcUserRoleRelService beanByClass = SpringBeanUtil.getBeanByClass(TcUserRoleRelService.class);
        beanByClass.userAddRoleByRoleCode(userIdList,roleCodeList);
    }

    /**
     * 判断是否有指定角色权限
     */
    public static boolean haveRoleCode(List<String> roleCodeList){
        if (isSuperPrivilege()){
            return true;
        }
        List<TcRole> currentLoginRoleList = getCurrentLoginRoleBySessionOrToken();
        if (CollectionUtil.isEmpty(currentLoginRoleList)){
            return false;
        }
        if (CollectionUtil.isEmpty(roleCodeList)){
            return true;
        }
        return currentLoginRoleList.stream().anyMatch(role -> roleCodeList.contains(role.getRoleCode()));
    }

    /**
     * 获取特定路由操作的权限
     */
    public static Map<String,String> getCurrentRouterActionByRouterName(String routerName){
        Map<String, Map<String, String>> routerActionMapping = getCurrentRouterActionMapping();
        if (routerActionMapping.containsKey(routerName)){
            Map<String, String> map = routerActionMapping.get(routerName);
            if (CollectionUtil.isEmpty(map)){
                map=new HashMap<>();
            }
            return map;
        }
        return new HashMap<>();
    }

    /**
     * 获取路由操作映射
     * 外层key是路由编码(名称),内层key是路由操作编码，value是路由操作名称
     */
    public static Map<String, Map<String, String>> getCurrentRouterActionMapping(){
        HttpSession currentHttpSession = HttpRequestUtil.getCurrentHttpSession();
        if (currentHttpSession!=null){
            Object attribute = currentHttpSession.getAttribute(SessionAttr.attr_routerActionMapKey);
            if (attribute instanceof Map<?,?>){
                @SuppressWarnings("unchecked")
                Map<String, Map<String, String>> currentRouterActionMapping= (Map<String, Map<String, String>>) attribute;
                return currentRouterActionMapping;
            }
        }
        return new HashMap<>();
    }

    /**
     * 缓存路由操作映射
     * 外层key是路由编码(名称),内层key是路由操作编码，value是路由操作名称
     */
    public static void initCurrentRouterActionMapping(Map<String, Map<String, String>> currentRouterActionMapping){
        HttpSession currentHttpSession = HttpRequestUtil.getCurrentHttpSession();
        if (currentHttpSession!=null){
            currentHttpSession.setAttribute(SessionAttr.attr_routerActionMapKey,currentRouterActionMapping);
        }
    }


    public static void initCurrentRouter(List<TcRouter> routerList){
        HttpSession currentHttpSession = HttpRequestUtil.getCurrentHttpSession();
        if (currentHttpSession!=null){
            currentHttpSession.setAttribute(SessionAttr.attr_routerKey,routerList);
        }
    }

    public static void initCurrentRole(List<TcRole> roleList){
        HttpSession currentHttpSession = HttpRequestUtil.getCurrentHttpSession();
        if (currentHttpSession!=null){
            currentHttpSession.setAttribute(SessionAttr.attr_roleKey,roleList);
        }
    }

    public static void initCurrentUser(TcUser user){
        HttpSession currentHttpSession = HttpRequestUtil.getCurrentHttpSession();
        if (currentHttpSession!=null){
            currentHttpSession.setAttribute(SessionAttr.attr_userKey,user);
        }
    }

    /**
     * 判断是否超级管理员
     */
    public static boolean isSuperPrivilege(){
        TcUser currentLoginUserBySession = UserInfoUtil.getCurrentLoginUserBySessionOrToken();
        if (currentLoginUserBySession==null){
            throw new CommonException("未登录，无权限操作");
        }
        return "admin".equals(currentLoginUserBySession.getUsername());
    }

    /**
     * 根据sessionId获取访问记录
     */
    public static List<RequestAction> getRequestActionByUserName(String username){
        @SuppressWarnings("unchecked")
        List<RequestAction> requestActionList = (List<RequestAction>) CacheUtil.get(AuthCacheKey.getRequestAction(username));
        if (requestActionList==null){
            requestActionList=new ArrayList<>();
        }
        return requestActionList;
    }

    /**
     * 添加访问记录
     */
    public static void addRequestAction(RequestAction requestAction,TcUser user){
        String requestActionKey = AuthCacheKey.getRequestAction(user.getUsername());
        @SuppressWarnings("unchecked")
        List<RequestAction> requestActionList = (List<RequestAction>) CacheUtil.get(requestActionKey);
        if (requestActionList==null){
            requestActionList=new ArrayList<>();
        }
        requestActionList.add(requestAction);
        //时间最好与session保持一致
        CacheUtil.set(requestActionKey,requestActionList,2, TimeUnit.HOURS);
    }

    /**
     * 获取当前登录用户(非NULL)
     */
    public static TcUser getCurrentLoginUserBySessionOrTokenNotNull(){
        TcUser currentLoginUserBySession = getCurrentLoginUserBySessionOrToken();
        if (currentLoginUserBySession==null){
            log.error("【获取用户失败】accessToken或session都不存在登录用户");
            throw new UnAuthException("未登录");
        }
        return currentLoginUserBySession;
    }

    /**
     * (根据accessToken或session)获取当前登录用户
     */
    public static TcUser getCurrentLoginUserBySessionOrToken(){
        TcUser user = LoginSessionUtil.getCurrentLoginUserBySession();
        if (user==null){
            user = TokenSessionUtil.getCurrentLoginUserByAccessToken();
        }
        return user;
    }


    /**
     * 获取当前有效的登录凭证类型
     * 当AccessToken和Session同时存在时，默认认为它们是同一用户的合法凭证
     * @return 当前活跃的登录类型枚举，如果未登录返回 LoginType.NONE
     */
    public static LoginTypeEnum getCurrentLoginType() {
        try {
            TcUser sessionUser = LoginSessionUtil.getCurrentLoginUserBySession();
            TcUser tokenUser = TokenSessionUtil.getCurrentLoginUserByAccessToken();

             if (sessionUser != null && tokenUser != null && !sessionUser.getId().equals(tokenUser.getId())) {
                 log.warn("检测到Session和AccessToken指向不同用户，将优先使用AccessToken并清除旧Session");
                 LoginSessionUtil.removeSessionByUserName(sessionUser.getUsername());
                 return LoginTypeEnum.ACCESS_TOKEN;
             }

            if (sessionUser != null && tokenUser != null) {
                return LoginTypeEnum.ACCESS_TOKEN_AND_SESSION;
            }
            if (tokenUser != null) {
                return LoginTypeEnum.ACCESS_TOKEN;
            }
            if (sessionUser != null) {
                return LoginTypeEnum.SESSION;
            }
            return LoginTypeEnum.NONE;
        } catch (Exception e) {
            // 根据你的日志框架记录日志，例如 log.error("获取登录类型失败", e);
            // 此处选择静默处理，返回未登录。也可以选择抛出业务异常。
            return LoginTypeEnum.NONE;
        }
    }

    /**
     * (根据accessToken或session)获取当前登录用户的角色列表
     */
    public static List<TcRole> getCurrentLoginRoleBySessionOrToken(){
        List<TcRole> currentLoginRoleBySession = LoginSessionUtil.getCurrentLoginRoleBySession();
        if (CollectionUtil.isNotEmpty(currentLoginRoleBySession)){
            return currentLoginRoleBySession;
        }
        return TokenSessionUtil.getCurrentLoginRoleByAccessToken();
    }


    /**
     * 更新最后一次登录时间
     */
    public static void updateLastLoginTime(String id, Date date){
        userService.updateLastLoginTime(id,date);
    }

    /**
     * 根据用户ID获取用户
     */
    public static List<TcUser> getUserListByIdList(List<String> idList){
        return userService.getUserListByIdList(idList);
    }

    /**
     * 根据用户ID获取用户
     */
    public static TcUser getUserById(String id){
        return userService.getUserById(id);
    }

    /**
     * 根据用户名获取用户
     */
    public static List<TcUser> getUserListByUserNameList(List<String> userNameList){
        return userService.getUserListByUserNameList(userNameList);
    }

    /**
     * 根据用户名获取用户
     */
    public static TcUser getUserByUserName(String userName){
        return userService.getUserByUserName(userName);
    }

    /**
     * 根据工号获取用户
     */
    public static List<TcUser> getUserListByNickNameList(List<String> nickNameList){
        return userService.getUserListByNickNameList(nickNameList);
    }

    /**
     * 根据工号获取用户
     */
    public static TcUser getUserByWorkNum(String workNum){
        return userService.getUserByWorkNum(workNum);
    }

    /**
    * 获取所有默认类型用户
     */
    public static List<TcUser> getUserList(){
        List<Integer> userTypeList = Arrays.stream(UserTypeEnum.values()).map(UserTypeEnum::getValue).toList();
        return userService.getUserListByUserType(userTypeList);
    }

    /**
     * 判断是否登录
     */
    public static boolean isLogin(){
        return UserInfoUtil.getCurrentLoginUserBySessionOrToken() != null;
    }
}
