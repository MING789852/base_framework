package com.xm.auth.service;

import cn.hutool.json.JSONObject;
import com.xm.auth.domain.entity.TcRole;
import com.xm.auth.domain.entity.TcRouter;
import com.xm.auth.domain.vo.AddRouterVo;
import com.xm.auth.domain.vo.RouterWithActionTreeNodeVo;
import com.xm.auth.domain.vo.TcRouterVo;
import com.xm.util.auth.params.RouterQuery;

import java.util.List;

public interface TcRouterService {

    //获取当前用户角色、路由、路由操作数据
    RouterQuery getCurrentRouter();
    //获取所有路由，携带子路由(从level0开始)
    //用于展示
    List<TcRouterVo> getRouterList();
    //获取所有私有路由，携带子路由(从level0开始)
    //用于展示
    List<TcRouterVo> getPrivateRouterList();
    //添加路由
    String addRouter(AddRouterVo addRouterVo);
    //更新路由
    String updateRouter(TcRouter router);
    //删除路由
    String deleteRouter(List<TcRouter> tcRouterList);
    //根据角色获取私有路由(从level1开始)
    List<TcRouter> getPrivateRouter(List<TcRole> roleList);
    //获取所有公开路由
    List<TcRouter> getPublicRouter();
    //获取所有路由
    List<TcRouter> getAllRouter();

    //获取所有路由并且携带对应路由操作
    List<RouterWithActionTreeNodeVo> getRouterWithAction(TcRole role);
}
