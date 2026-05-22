package com.xm.auth.domain.params;

import com.xm.auth.domain.vo.RoleRelUserVo;
import com.xm.core.params.ColumnProps;
import com.xm.module.core.params.QueryData;
import lombok.Data;

import java.util.List;

@Data
public class RoleUserExportExcel {
    private String roleId;
    private QueryData<RoleRelUserVo> queryData;
    private List<ColumnProps> columnPropsList;
}
