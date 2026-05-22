package com.xm.flowable.domain.params;

import com.xm.auth.domain.entity.TcUser;
import lombok.Data;

@Data
public class CallBackOtherParams {
    private String processDefinitionKey;
    private TcUser creator;
}
