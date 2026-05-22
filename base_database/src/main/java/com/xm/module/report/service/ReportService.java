package com.xm.module.report.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.core.params.ColumnProps;
import com.xm.module.report.domain.dto.GenerateColumns;
import com.xm.module.report.domain.dto.ReportQuery;
import com.xm.module.report.domain.query.ReportExportExcelQuery;
import com.xm.module.report.domain.vo.ReportColumnConfig;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface ReportService{
    Page<Map<String,Object>> selectByPage(ReportQuery reportQuery);

    List<Map<String,Object>> selectByList(ReportQuery reportQuery);

    void exportExcel(ReportExportExcelQuery exportExcel, HttpServletResponse response);

    List<ColumnProps> generateColumnsBySql(GenerateColumns generateColumns);

    List<ColumnProps> generateQueryColumnsByShowColumns(List<ColumnProps> showColumns);

    ReportColumnConfig getAllConfig(String reportType);

    String saveConfig(ReportColumnConfig reportColumnConfig);

    String clearDataCache();
}
