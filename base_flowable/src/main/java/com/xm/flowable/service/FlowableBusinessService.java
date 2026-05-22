package com.xm.flowable.service;

import com.xm.auth.domain.entity.TcUser;
import com.xm.flowable.domain.entity.TcBusinessApprovalInstance;
import com.xm.flowable.domain.entity.TcBusinessApproving;
import com.xm.flowable.enums.TaskStatusEnum;

import java.util.List;

public interface FlowableBusinessService {
    List<TcBusinessApproving> getApprovingList(String businessType,String businessId);
    List<TcBusinessApproving> getApprovingList(String businessType,List<String> userIdList);
    List<TcBusinessApproving> getApprovingList(String businessType,String businessId,List<String> userIdList);

    TcBusinessApprovalInstance getInstance(String businessType,String businessId);

    void saveOrUpdateInstance(TcBusinessApprovalInstance instance, TcUser creator);
    void updateInstanceStatus(String businessType, String businessId, TaskStatusEnum statusEnum, boolean finish);
    void deleteInstanceByProcessId(String processId);
    void deleteInstanceByProcessDefineKey(String processDefineKey);

    void deleteApprovingList(String businessType,String businessId);
    void deleteApprovingList(String businessType, String businessId,List<String> userIdList);
    void saveOrUpdateApproving(TcBusinessApproving approving);
}
