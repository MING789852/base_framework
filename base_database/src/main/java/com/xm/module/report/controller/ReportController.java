package com.xm.module.report.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.core.params.ColumnProps;
import com.xm.module.report.domain.dto.GenerateColumns;
import com.xm.module.report.domain.dto.ReportQuery;
import com.xm.module.report.domain.query.ReportExportExcelQuery;
import com.xm.module.report.domain.vo.ReportColumnConfig;
import com.xm.module.report.service.ReportService;
import com.xm.core.params.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("report")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @PostMapping("generateColumnsBySql")
    public Result<List<ColumnProps>> generateColumnsBySql(@RequestBody GenerateColumns generateColumns){
        return Result.successForData(reportService.generateColumnsBySql(generateColumns));
    }


    @PostMapping("generateQueryColumnsByShowColumns")
    public Result<List<ColumnProps>> generateQueryColumnsByShowColumns(@RequestBody List<ColumnProps> showColumns){
        return Result.successForData(reportService.generateQueryColumnsByShowColumns(showColumns));
    }

    @GetMapping("getConfig")
    public Result<ReportColumnConfig> getConfig(String reportType){
        return Result.successForData(reportService.getAllConfig(reportType));
    }

    @GetMapping("clearDataCache")
    public Result<String> clearDataCache(){
        return Result.successForData(reportService.clearDataCache());
    }

    @PostMapping("saveConfig")
    public Result<String> saveConfig(@RequestBody ReportColumnConfig reportColumnConfig){
        return Result.successForData(reportService.saveConfig(reportColumnConfig));
    }

    @PostMapping("selectByPage")
    public Result<Page<Map<String,Object>>> selectByPage(@RequestBody ReportQuery reportQuery){
        return Result.successForData(reportService.selectByPage(reportQuery));
    }

    @PostMapping("exportExcel")
    public void exportExcel(@RequestBody ReportExportExcelQuery exportExcel, HttpServletResponse response){
        reportService.exportExcel(exportExcel,response);
    }
}
