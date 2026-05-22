package com.xm.module.report.domain.vo;

import com.xm.core.params.ColumnProps;
import com.xm.module.report.domain.params.DataDictMapping;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Map;

@Data
public class ReportColumnConfig {
    //表配置的数据字典
    private Map<String, Object> dictList;
    @NotBlank(message = "SQL语句不能为空")
    private String sql;
    @NotBlank(message = "数据库类型不能为空")
    private String dbTypeName;
    private List<ColumnProps> queryColumnList;
    @NotEmpty(message = "展示列不能为空")
    private List<ColumnProps> showColumnList;
    @NotBlank(message = "报表类型不能为空")
    private String reportType;
    @NotBlank(message = "数据源不能为空")
    private String dataSource;
    //数据字典映射列表
    private List<DataDictMapping>  dataDictMappingList;
    //数据字典映射
    private Map<String,Object> dataDictMapping;

    //查询是否显示在表头
    private Boolean queryInHeader=true;
    //查询在表头是否带条件 true 就是row[prop] false就是row[prop+'_$_'+queryCondition]
    private Boolean queryInHeaderWithCondition=false;
    //查询条件在弹窗是否带条件 true 就是row[prop] false就是row[prop+'_$_'+queryCondition]
    private Boolean queryWithCondition=false;

    //是否使用缓存
    private Boolean useCache=true;
}
