package com.xm.auth.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.xm.auth.domain.dto.UpdatePasswordDto;
import com.xm.auth.domain.dto.UpdateUserInfoDto;
import com.xm.auth.domain.entity.TcUser;
import com.xm.auth.domain.vo.LoginUserVo;
import com.xm.auth.domain.vo.UserEnableVo;
import com.xm.auth.enums.UserTypeEnum;
import com.xm.auth.mapper.TcUserMapper;
import com.xm.module.core.params.QueryData;
import com.xm.module.core.service.BaseService;
import com.xm.util.auth.params.RequestAction;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface TcUserService extends BaseService<TcUserMapper,TcUser> {
    Page<TcUser> selectByPage(QueryData<TcUser> queryData);

    void updateLastLoginTime(String id, Date date);

    String changeEnable(UserEnableVo userEnableVo);

    String addSystemUser(List<TcUser> list);

    String saveOrUpdateData(List<TcUser> tcUserList, Boolean allowUpdateUser);

    Map<Integer,String> getUserTypeMapping();

    Map<String,String> getUserIdAndNickNameMapping();

    String viewPassword(TcUser user);

    String updatePassword(UpdatePasswordDto updatePasswordDto);

    String updateUserInfo(UpdateUserInfoDto updateUserInfoDto);

    String removeLoginUser(List<LoginUserVo> loginUserVoList);

    List<RequestAction> getRequestAction(LoginUserVo loginUserVo);

    List<LoginUserVo> getAllLoginUser(String searchText);

    List<TcUser> getUserListByUserType(List<Integer> userTypeList);

    List<TcUser> getUserListByIdList(List<String> idList);

    TcUser getUserById(String id);

    List<TcUser> getUserListByUserNameList(List<String> userNameList);

    TcUser getUserByUserName(String userName);

    List<TcUser> getUserListByNickNameList(List<String> nickNameList);

    TcUser getUserByWorkNum(String workNum);

    String resetLoginTry(List<TcUser> list);
}
