package com.xm.flowable.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xm.advice.exception.exception.CommonException;
import com.xm.auth.domain.entity.TcUser;
import com.xm.flowable.domain.entity.TcBusinessApprovalInstance;
import com.xm.flowable.domain.entity.TcBusinessApproving;
import com.xm.flowable.enums.TaskStatusEnum;
import com.xm.flowable.mapper.TcBusinessApprovalInstanceMapper;
import com.xm.flowable.mapper.TcBusinessApprovingMapper;
import com.xm.flowable.service.FlowableBusinessService;
import com.xm.util.auth.UserInfoUtil;
import com.xm.util.id.SnowIdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowableBusinessServiceImpl implements FlowableBusinessService {

    private final TcBusinessApprovalInstanceMapper approvalInstanceMapper;
    private final TcBusinessApprovingMapper approvingMapper;

    @Override
    public List<TcBusinessApproving> getApprovingList(String businessType, String businessId) {
        LambdaQueryWrapper<TcBusinessApproving> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApproving::getBusinessType,businessType)
                .eq(TcBusinessApproving::getBusinessId,businessId);
        return approvingMapper.selectList(queryWrapper);
    }

    @Override
    public List<TcBusinessApproving> getApprovingList(String businessType, List<String> userIdList) {
        LambdaQueryWrapper<TcBusinessApproving> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApproving::getBusinessType,businessType)
                .in(TcBusinessApproving::getUserId,userIdList);
        return approvingMapper.selectList(queryWrapper);
    }

    @Override
    public List<TcBusinessApproving> getApprovingList(String businessType, String businessId, List<String> userIdList) {
        LambdaQueryWrapper<TcBusinessApproving> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApproving::getBusinessType,businessType)
                .eq(TcBusinessApproving::getBusinessId,businessId)
                .in(TcBusinessApproving::getUserId,userIdList);
        return approvingMapper.selectList(queryWrapper);
    }

    @Override
    public TcBusinessApprovalInstance getInstance(String businessType, String businessId) {
        LambdaQueryWrapper<TcBusinessApprovalInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApprovalInstance::getBusinessId,businessId)
                .eq(TcBusinessApprovalInstance::getBusinessType,businessType);
        return approvalInstanceMapper.selectOne(queryWrapper);
    }


    @Override
    public void saveOrUpdateInstance(TcBusinessApprovalInstance instance, TcUser creator) {
        String businessType = instance.getBusinessType();
        String businessId = instance.getBusinessId();
        if (StrUtil.isBlank(businessId)){
            throw new CommonException("业务ID不能为空");
        }
        if (StrUtil.isBlank(businessType)){
            throw new CommonException("业务类型不能为空");
        }
        LambdaQueryWrapper<TcBusinessApprovalInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApprovalInstance::getBusinessId,businessId)
                .eq(TcBusinessApprovalInstance::getBusinessType,businessType);
        TcBusinessApprovalInstance database = approvalInstanceMapper.selectOne(queryWrapper);
        if (creator==null){
            creator= UserInfoUtil.getCurrentLoginUserBySessionOrTokenNotNull();
        }
        if (database == null){
            instance.setId(SnowIdUtil.getSnowId());
            instance.setCreateUser(creator.getNickName());
            instance.setCreateUserId(creator.getId());
            instance.setCreateDate(new Date());
            approvalInstanceMapper.insert(instance);
        }else {
            instance.setId(database.getId());
            instance.setUpdateUser(creator.getNickName());
            instance.setUpdateUserId(creator.getId());
            instance.setUpdateDate(new Date());
            approvalInstanceMapper.updateById(instance);
        }
    }

    @Override
    public void updateInstanceStatus(String businessType, String businessId, TaskStatusEnum statusEnum, boolean finish) {
        if (StrUtil.isBlank(businessId)){
            throw new CommonException("业务ID不能为空");
        }
        if (StrUtil.isBlank(businessType)){
            throw new CommonException("业务类型不能为空");
        }
        LambdaQueryWrapper<TcBusinessApprovalInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApprovalInstance::getBusinessId,businessId)
                .eq(TcBusinessApprovalInstance::getBusinessType,businessType);
        TcBusinessApprovalInstance database = approvalInstanceMapper.selectOne(queryWrapper);
        if (database != null){
            TcBusinessApprovalInstance update=new TcBusinessApprovalInstance();
            update.setId(database.getId());
            update.setProcessStatus(statusEnum.name());
            update.setFinish(finish);
            approvalInstanceMapper.updateById(update);
        }
    }

    @Override
    public void deleteInstanceByProcessId(String processId) {
        LambdaQueryWrapper<TcBusinessApprovalInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApprovalInstance::getProcessId,processId);
        approvalInstanceMapper.delete(queryWrapper);
    }

    @Override
    public void deleteInstanceByProcessDefineKey(String processDefineKey) {
        LambdaQueryWrapper<TcBusinessApprovalInstance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApprovalInstance::getProcessDefineKey,processDefineKey);
        approvalInstanceMapper.delete(queryWrapper);
    }


    @Override
    public void deleteApprovingList(String businessType, String businessId) {
        LambdaQueryWrapper<TcBusinessApproving> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApproving::getBusinessType,businessType)
                .eq(TcBusinessApproving::getBusinessId,businessId);
        approvingMapper.delete(queryWrapper);
    }

    @Override
    public void deleteApprovingList(String businessType, String businessId, List<String> userIdList) {
        LambdaQueryWrapper<TcBusinessApproving> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TcBusinessApproving::getBusinessType,businessType)
                .eq(TcBusinessApproving::getBusinessId,businessId)
                .in(TcBusinessApproving::getUserId,userIdList);
        approvingMapper.delete(queryWrapper);
    }

    @Override
    public void saveOrUpdateApproving(TcBusinessApproving approving) {
        approvingMapper.insertOrUpdate(approving);
    }
}
