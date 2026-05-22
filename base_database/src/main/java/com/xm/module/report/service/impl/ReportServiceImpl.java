package com.xm.module.report.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.ast.statement.SQLSelectItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.advice.exception.exception.CommonException;
import com.xm.module.config.domain.entity.TcConfig;
import com.xm.core.cache.config.CustomCacheConfig;
import com.xm.module.core.mapper.CoreBaseMapper;
import com.xm.core.params.ColumnProps;
import com.xm.module.core.params.QueryData;
import com.xm.emuns.DbTypeEnum;
import com.xm.module.report.consts.ReportConfigConsts;
import com.xm.module.report.domain.dto.GenerateColumns;
import com.xm.module.report.domain.dto.ReportQuery;
import com.xm.module.report.domain.params.DataDict;
import com.xm.module.report.domain.params.DataDictMapping;
import com.xm.module.report.domain.params.DataReturn;
import com.xm.module.report.domain.query.ReportExportExcelQuery;
import com.xm.module.report.domain.vo.ReportColumnConfig;
import com.xm.core.enums.QueryColumnTypeEnum;
import com.xm.core.enums.QueryConditionEnum;
import com.xm.module.report.enums.ShowColumnTypeEnum;
import com.xm.module.report.service.ReportService;
import com.xm.util.config.ConfigUtil;
import com.xm.util.bean.SpringBeanUtil;
import com.xm.util.excel.params.DynamicExcelWithMerge;
import com.xm.util.excel.ExcelUtils;
import com.xm.util.sql.PageSqlResult;
import com.xm.util.sql.SqlGenerateUtil;
import com.xm.util.valid.ValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletResponse;
import javax.sql.DataSource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final CoreBaseMapper baseMapper;

    private final String configGroup = "report";

    @Qualifier(CustomCacheConfig.cacheManager)
    private final CacheManager cacheManager;


    private DataReturn selectData(ReportQuery reportQuery,ReportColumnConfig dataBaseConfig,int type){
        try {
            DataReturn dataReturn=new DataReturn();

            //解析SQL
            String sql = dataBaseConfig.getSql();
            String dbTypeName = dataBaseConfig.getDbTypeName();
            DbType dbType = null;
            DbTypeEnum dbTypeEnum = null;
            if (DbTypeEnum.mysql.name().equals(dbTypeName)){
                dbType=DbType.mysql;
                dbTypeEnum = DbTypeEnum.mysql;
            }
            if (DbTypeEnum.sqlserver.name().equals(dbTypeName)){
                dbType=DbType.sqlserver;
                dbTypeEnum = DbTypeEnum.sqlserver;
            }
            if (StrUtil.isBlank(sql)){
                throw new CommonException("未配置SQL");
            }else {
                SQLStatement sqlStatement = SQLUtils.parseSingleStatement(sql, dbType, false);
                if (!(sqlStatement instanceof SQLSelectStatement)){
                    throw new CommonException("非查询语句");
                }
            }

            //切换数据源
            String dataSource = dataBaseConfig.getDataSource();
            if (dataSource==null){
                dataSource="tckj";
            }
            DynamicDataSourceContextHolder.push(dataSource);

            QueryData<Map<String,Object>> queryData = reportQuery.getQueryData();
            Page<Map<String,Object>> page=new Page<>(queryData.getCurrent(), queryData.getSize());
            QueryWrapper<Map<String,Object>> queryWrapper = queryData.generateQueryWrapperDisUnderlineCase();
            if (type==0){
                if (DbTypeEnum.sqlserver.equals(dbTypeEnum)){
                    PageSqlResult pageSqlResult = SqlGenerateUtil.getPageSql(sql, queryData.getCurrent(), queryData.getSize(), queryWrapper, dbTypeEnum);
                    String countSql = pageSqlResult.getCountSql();
                    String pageSql = pageSqlResult.getPageSql();
                    Long count = baseMapper.selectCountByOnlySql(countSql,queryWrapper);
                    List<Map<String, Object>> mapList = baseMapper.selectMapListByOnlySql(pageSql,queryWrapper);
                    page.setRecords(mapList);
                    page.setTotal(count);

                    dataReturn.setDataPage(page);
                    return dataReturn;
                }else {
                    dataReturn.setDataPage(baseMapper.selectPageBySql(page, sql, queryWrapper));
                    return dataReturn;
                }
            }else {
                if (DbTypeEnum.sqlserver.equals(dbTypeEnum)){
                    sql = SqlGenerateUtil.getSql(sql, queryWrapper, dbTypeEnum);
                    List<Map<String, Object>> mapList = baseMapper.selectMapListByOnlySql(sql, queryWrapper);
                    dataReturn.setDataList(mapList);
                }else {
                    List<Map<String, Object>> mapList = baseMapper.selectListBySql(sql, queryWrapper);
                    dataReturn.setDataList(mapList);
                }
                return dataReturn;
            }
        }finally {
            DynamicDataSourceContextHolder.clear();
        }
    }

    @Override
//    @Cacheable(value = "report_selectByPage#1h",keyGenerator = CustomCacheConfig.keyGeneratorName)
    @SuppressWarnings("unchecked")
    public Page<Map<String, Object>> selectByPage(ReportQuery reportQuery) {

        //获取数据库配置
        String reportType = reportQuery.getReportType();
        ReportService reportService = SpringBeanUtil.getBeanByClass(ReportService.class);
        ReportColumnConfig dataBaseConfig = reportService.getAllConfig(reportType);

        Boolean useCache = dataBaseConfig.getUseCache();
        if (useCache){
            Cache cache = cacheManager.getCache("report_selectByPage#1h");
            //KeyGenerator决定，但由于是手动操作，所以可以直接使用参数决定
            String jsonStr=JSONUtil.toJsonStr(reportQuery);
            String key = DigestUtil.md5Hex(jsonStr);
            Page<Map<String, Object>> page=null;
            if (cache!=null){
                page = (Page<Map<String, Object>>) cache.get(key,Page.class);
            }
            if (page!=null){
                return page;
            }else {
                DataReturn dataReturn=selectData(reportQuery,dataBaseConfig,0);
                page = dataReturn.getDataPage();
                if (cache != null) {
                    cache.put(key,page);
                }
                return page;
            }
        }else {
            DataReturn dataReturn=selectData(reportQuery,dataBaseConfig,0);
            return dataReturn.getDataPage();
        }
    }

    @Override
//    @Cacheable(value = "report_selectByList#1h",keyGenerator = CustomCacheConfig.keyGeneratorName)
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> selectByList(ReportQuery reportQuery) {
        //获取数据库配置
        String reportType = reportQuery.getReportType();
        ReportService reportService = SpringBeanUtil.getBeanByClass(ReportService.class);
        ReportColumnConfig dataBaseConfig = reportService.getAllConfig(reportType);

        Boolean useCache = dataBaseConfig.getUseCache();

        if (useCache){
            Cache cache = cacheManager.getCache("report_selectByList#1h");
            //KeyGenerator决定，但由于是手动操作，所以可以直接使用参数决定
            String jsonStr=JSONUtil.toJsonStr(reportQuery);
            String key = DigestUtil.md5Hex(jsonStr);
            List<Map<String, Object>> list=null;
            if (cache!=null){
                list = (List<Map<String, Object>>) cache.get(key,List.class);
            }
            if (list!=null){
                return list;
            }else {
                DataReturn dataReturn=selectData(reportQuery,dataBaseConfig,1);
                list = dataReturn.getDataList();
                if (cache != null) {
                    cache.put(key,list);
                }
                return list;
            }
        }else {
            DataReturn dataReturn=selectData(reportQuery,dataBaseConfig,1);
            return dataReturn.getDataList();
        }
    }

    @Override
    public void exportExcel(ReportExportExcelQuery exportExcel, HttpServletResponse response) {
        QueryData<Map<String, Object>> queryData = exportExcel.getQueryData();
        if (queryData ==null){
            throw new CommonException("queryParams为空，无法导出excel");
        }
//        Map<String, Object> queryMap = queryData.getQueryParams();
//        if (CollectionUtil.isEmpty(queryMap)){
//            throw new CommonException("查询条件为空，无法导出");
//        }
        List<ColumnProps> columnPropsList = exportExcel.getColumnPropsList();
        if (CollectionUtil.isEmpty(columnPropsList)){
            throw new CommonException("列配置为空，无法导出excel");
        }
        ReportService beanByClass = SpringBeanUtil.getBeanByClass(ReportService.class);
        List<Map<String, Object>> mapList = beanByClass.selectByList(exportExcel);
        if (CollectionUtil.isEmpty(mapList)){
            throw new CommonException("数据为空，无需导出excel");
        }
        try {
            DynamicExcelWithMerge<Object> dynamicExcelWithMerge = new DynamicExcelWithMerge<>();
            dynamicExcelWithMerge.setMainColumns(columnPropsList);
            dynamicExcelWithMerge.setMainTableData(mapList);
            Workbook workbook = ExcelUtils.exportDynamicDataWithMergeToExcel(dynamicExcelWithMerge);
            ExcelUtils.exportExcel(workbook,response);
        } catch (Exception e) {
            String msg= StrUtil.format("导出excel失败->{}", ExceptionUtil.stacktraceToString(e));
            log.error(msg);
            throw new CommonException(msg);
        }

    }


    @Override
    public List<ColumnProps> generateColumnsBySql(GenerateColumns generateColumns) {
        String sql = generateColumns.getSql();
        String dbTypeName = generateColumns.getDbTypeName();
        if (StrUtil.isBlank(sql)){
            throw new CommonException("解析SQL为空");
        }
        if (StrUtil.isBlank(dbTypeName)){
            throw new CommonException("数据库类型为空");
        }
        DbType dbType = null;
        if (DbTypeEnum.mysql.name().equals(dbTypeName)){
            dbType=DbType.mysql;
        }
        if (DbTypeEnum.sqlserver.name().equals(dbTypeName)){
            dbType=DbType.sqlserver;
        }

        List<ColumnProps> reportColumnsList=new ArrayList<>();
        SQLStatement sqlStatement = SQLUtils.parseSingleStatement(sql, dbType, false);

        if (sqlStatement instanceof SQLSelectStatement sqlSelectStatement){
            // 获取SELECT项
            SQLSelect select = sqlSelectStatement.getSelect();
            SQLSelectQueryBlock query = (SQLSelectQueryBlock) select.getQuery();

            // 打印每个SELECT项的别名
            for (SQLSelectItem selectItem : query.getSelectList()) {
                ColumnProps reportColumns=new ColumnProps();

                String alias = selectItem.getAlias();
                if (alias != null) {
                    reportColumns.setProp(alias);
                    reportColumns.setLabel(alias);
                }else {
                    SQLExpr sqlExpr= selectItem.getExpr();
                    reportColumns.setProp(sqlExpr.toString());
                    reportColumns.setLabel(sqlExpr.toString());
                }
                reportColumns.setFixed(false);
                reportColumns.setAlign("center");
                reportColumns.setHeaderAlign("center");
                reportColumns.setType(ShowColumnTypeEnum.COMMON.getValue());
                reportColumns.setWidth("150");
//                reportColumns.setMinWidth("150");
                reportColumns.setQuery(true);
                reportColumns.setQueryType(QueryColumnTypeEnum.INPUT.getValue());
                reportColumns.setQueryCondition(QueryConditionEnum.EQ.getValue());

                reportColumnsList.add(reportColumns);
            }
        }
        return reportColumnsList;
    }

    @Override
    public List<ColumnProps> generateQueryColumnsByShowColumns(List<ColumnProps> showColumns) {
        List<ColumnProps> reportColumnsList=new ArrayList<>();
        if (CollectionUtil.isEmpty(showColumns)){
            return reportColumnsList;
        }
        for (ColumnProps showColumn:showColumns){
            ColumnProps reportColumns=new ColumnProps();

            reportColumns.setProp(showColumn.getProp());
            reportColumns.setLabel(showColumn.getLabel());

            reportColumns.setFixed(false);
            reportColumns.setAlign("center");
            reportColumns.setHeaderAlign("center");
            reportColumns.setType(ShowColumnTypeEnum.COMMON.getValue());

            reportColumns.setQuery(true);
            reportColumns.setQueryType(QueryColumnTypeEnum.INPUT.getValue());
            reportColumns.setQueryCondition(QueryConditionEnum.LIKE.getValue());
            reportColumnsList.add(reportColumns);
        }

        return reportColumnsList;
    }


    @Override
    @Cacheable(value = "report_getAllConfig#u",keyGenerator = CustomCacheConfig.keyGeneratorName)
    public ReportColumnConfig getAllConfig(String reportType) {
        ReportColumnConfig reportColumnConfig=new ReportColumnConfig();
        Map<String, Object> dictList=new HashMap<>();
        reportColumnConfig.setDictList(dictList);
        TcConfig reportSql = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getSqlConfigKey(reportType));
        if (reportSql!=null){
            reportColumnConfig.setSql(reportSql.getConfigValue());
        }
        TcConfig reportDbType = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getDbTypeConfigKey(reportType));
        if (reportDbType!=null){
            reportColumnConfig.setDbTypeName(reportDbType.getConfigValue());
        }
        TcConfig dataSource = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getDbSourceConfigKey(reportType));
        if (dataSource!=null){
            reportColumnConfig.setDataSource(dataSource.getConfigValue());
        }
        TcConfig dataDictMappingListConfig = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getDataDictMappingListKey(reportType));
        if (dataDictMappingListConfig!=null){
            String configValue = dataDictMappingListConfig.getConfigValue();
            if (StrUtil.isNotBlank(configValue)){
                reportColumnConfig.setDataDictMappingList(JSONUtil.toList(JSONUtil.parseArray(configValue), DataDictMapping.class));
            }
        }
        TcConfig queryInHeader = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getQueryInHeaderKey(reportType));
        if (queryInHeader!=null){
            reportColumnConfig.setQueryInHeader(Boolean.parseBoolean(queryInHeader.getConfigValue()));
        }
        TcConfig queryWithCondition = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getQueryWithConditionKey(reportType));
        if (queryWithCondition!=null){
            reportColumnConfig.setQueryWithCondition(Boolean.parseBoolean(queryWithCondition.getConfigValue()));
        }
        TcConfig queryInHeaderWithCondition = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getQueryInHeaderWithConditionKey(reportType));
        if (queryInHeaderWithCondition!=null){
            reportColumnConfig.setQueryInHeaderWithCondition(Boolean.parseBoolean(queryInHeaderWithCondition.getConfigValue()));
        }
        TcConfig useCache = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getUseCacheKey(reportType));
        if (useCache!=null){
            reportColumnConfig.setUseCache(Boolean.parseBoolean(useCache.getConfigValue()));
        }
        TcConfig showColumnListConfig = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getShowColumnListKey(reportType));
        if (showColumnListConfig!=null){
            String configValue = showColumnListConfig.getConfigValue();
            if (StrUtil.isBlank(configValue)){
                configValue="[]";
            }
            reportColumnConfig.setShowColumnList(JSONUtil.toList(configValue, ColumnProps.class));
        }else {
            reportColumnConfig.setShowColumnList(new ArrayList<>());
        }
        TcConfig queryColumnListConfig = ConfigUtil.getConfig(configGroup, ReportConfigConsts.getQueryColumnListKey(reportType));
        if (queryColumnListConfig!=null){
            String configValue = queryColumnListConfig.getConfigValue();
            if (StrUtil.isBlank(configValue)){
                configValue="[]";
            }
            reportColumnConfig.setQueryColumnList(JSONUtil.toList(configValue, ColumnProps.class));
        }else {
            reportColumnConfig.setQueryColumnList(new ArrayList<>());
        }


        if (CollectionUtil.isNotEmpty(reportColumnConfig.getDataDictMappingList())){
            List<DataDictMapping> dataDictMappingList = reportColumnConfig.getDataDictMappingList();
            reportColumnConfig.setDataDictMappingList(dataDictMappingList);
            Map<String,Object> dataDictMapping =  dataDictMappingList
                    .stream()
                    .collect(Collectors.groupingBy(DataDictMapping::getProp,
                            Collectors.collectingAndThen(Collectors.toList(),
                                    item->item.stream().map(DataDictMapping::getDictList).flatMap(Collection::stream)
                                            .collect(Collectors.toMap(DataDict::getValue,  DataDict::getLabel)))));
            reportColumnConfig.setDataDictMapping(dataDictMapping);
            reportColumnConfig.setDataDictMapping(dataDictMapping);
        }else {
            reportColumnConfig.setDataDictMappingList(new ArrayList<>());
            reportColumnConfig.setDataDictMapping(new HashMap<>());
        }

        Map<String,String> align=new HashMap<>();
        align.put("center","居中");
        align.put("right","右对齐");
        align.put("left","左对齐");

        dictList.put("headerAlign",align);
        dictList.put("align",align);

        Map<String,String> showColumnTypeMap=new HashMap<>();
        for (ShowColumnTypeEnum showColumnTypeEnum: ShowColumnTypeEnum.values()){
            showColumnTypeMap.put(showColumnTypeEnum.getValue(),showColumnTypeEnum.getLabel());
        }
        dictList.put("type",showColumnTypeMap);
        Map<String,String> queryConditionMap=new HashMap<>();
        for (QueryConditionEnum queryConditionEnum:QueryConditionEnum.values()){
            queryConditionMap.put(queryConditionEnum.getValue(),queryConditionEnum.getLabel());
        }
        dictList.put("queryCondition",queryConditionMap);
        Map<String,String> queryTypeMap=new HashMap<>();
        for (QueryColumnTypeEnum queryColumnTypeEnum: QueryColumnTypeEnum.values()){
            queryTypeMap.put(queryColumnTypeEnum.getValue(),queryColumnTypeEnum.getLabel());
        }
        dictList.put("queryType",queryTypeMap);

        Map<String,String> dbTypeNameMap=new HashMap<>();
        for (DbTypeEnum dbTypeEnum:DbTypeEnum.values()){
            dbTypeNameMap.put(dbTypeEnum.name(),dbTypeEnum.name());
        }
        dictList.put("dbTypeName",dbTypeNameMap);


        Map<String, DataSource> dataSourceMap = SpringBeanUtil.getGenericMapBean("dataSourceMap");
        Set<String> dataSourceKeys = dataSourceMap.keySet();
        Map<String,String> dataSourceNameMap=new HashMap<>();
        for (String dataSourceKey:dataSourceKeys){
            dataSourceNameMap.put(dataSourceKey,dataSourceKey);
        }
        dictList.put("dataSource",dataSourceNameMap);

        return reportColumnConfig;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheEvict(value = {"report_getDataBaseConfig#u","report_getAllConfig#u",
            "report_selectByPage#1h","report_selectByList#1h"},allEntries = true)
    public String saveConfig(ReportColumnConfig reportColumnConfig) {
        ValidationUtils.validateEntity(reportColumnConfig);
        String sql = reportColumnConfig.getSql();
        String dbTypeName = reportColumnConfig.getDbTypeName();
        String reportType = reportColumnConfig.getReportType();
        List<ColumnProps> showColumnList = reportColumnConfig.getShowColumnList();
        List<ColumnProps> queryColumnList = reportColumnConfig.getQueryColumnList();
        String dataSource = reportColumnConfig.getDataSource();
        List<DataDictMapping> dataDictMappingList = reportColumnConfig.getDataDictMappingList();
        Boolean queryInHeader = reportColumnConfig.getQueryInHeader();
        Boolean queryInHeaderWithCondition = reportColumnConfig.getQueryInHeaderWithCondition();
        Boolean queryWithCondition = reportColumnConfig.getQueryWithCondition();
        Boolean useCache = reportColumnConfig.getUseCache();

        //解析SQL
        DbType dbType = null;
        if (DbTypeEnum.mysql.name().equals(dbTypeName)){
            dbType=DbType.mysql;
        }
        if (DbTypeEnum.sqlserver.name().equals(dbTypeName)){
            dbType=DbType.sqlserver;
        }
        if (StrUtil.isBlank(sql)){
            throw new CommonException("未配置SQL");
        }else {
            SQLStatement sqlStatement;
            try {
                //注意sqlserver只支持with (NOLOCK)不支持(NOLOCK)
                sqlStatement = SQLUtils.parseSingleStatement(sql, dbType, false);
            }catch (Exception e){
                throw new CommonException(StrUtil.format("校验SQL错误->{}",e.getMessage()));
            }
            if (!(sqlStatement instanceof SQLSelectStatement)){
                throw new CommonException("非查询语句");
            }
        }

        ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getSqlConfigKey(reportType),sql);
        ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getDbTypeConfigKey(reportType),dbTypeName);
        ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getDbSourceConfigKey(reportType),dataSource);
        if (queryInHeader!=null){
            ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getQueryInHeaderKey(reportType),queryInHeader.toString());
        }
        if (queryInHeaderWithCondition!=null){
            ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getQueryInHeaderWithConditionKey(reportType),queryInHeaderWithCondition.toString());
        }
        if (queryWithCondition!=null){
            ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getQueryWithConditionKey(reportType),queryWithCondition.toString());
        }
        if (useCache!=null){
            ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getUseCacheKey(reportType),useCache.toString());
        }
        if (CollectionUtil.isNotEmpty(dataDictMappingList)){
            // 找出所有重复的prop元素
            Set<String> duplicates = dataDictMappingList.stream().map(DataDictMapping::getProp)
                    .collect(Collectors.groupingBy(s -> s, Collectors.counting()))
                    .entrySet()
                    .stream()
                    .filter(entry -> entry.getValue() > 1)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());
            if (CollectionUtil.isNotEmpty(duplicates)){
                throw new CommonException(StrUtil.format("数据字典prop重复->{}",duplicates));
            }
            // 找出所有重复的Dict key 元素
            for (DataDictMapping dataDictMapping:dataDictMappingList){
                Set<String> duplicatesDictKey = dataDictMapping.getDictList().stream().map(DataDict::getValue)
                        .collect(Collectors.groupingBy(s -> s, Collectors.counting()))
                        .entrySet()
                        .stream()
                        .filter(entry -> entry.getValue() > 1)
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toSet());
                if (CollectionUtil.isNotEmpty(duplicatesDictKey)){
                    throw new CommonException(StrUtil.format("数据字典key重复->{}",duplicatesDictKey));
                }
            }
            ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getDataDictMappingListKey(reportType), JSONUtil.toJsonStr(dataDictMappingList));
        }


        if (CollectionUtil.isNotEmpty(showColumnList)){
            ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getShowColumnListKey(reportType), JSONUtil.toJsonStr(showColumnList));
        }
        if (CollectionUtil.isNotEmpty(queryColumnList)){
            ConfigUtil.saveConfig(configGroup,ReportConfigConsts.getQueryColumnListKey(reportType), JSONUtil.toJsonStr(queryColumnList));
        }
        return "操作成功";
    }

    @Override
    @CacheEvict(value = {"report_selectByPage#1h","report_selectByList#1h"},allEntries = true)
    public String clearDataCache() {
        return "操作成功,请重新查询数据";
    }
}
