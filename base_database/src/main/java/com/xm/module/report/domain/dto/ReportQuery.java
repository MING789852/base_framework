package com.xm.module.report.domain.dto;

import com.xm.module.core.params.QueryData;
import lombok.Data;

import java.util.Map;


@Data
public class ReportQuery {
    private String reportType;
    private QueryData<Map<String,Object>> queryData;
}
