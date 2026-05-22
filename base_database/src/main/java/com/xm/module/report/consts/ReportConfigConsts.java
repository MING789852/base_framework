package com.xm.module.report.consts;

public class ReportConfigConsts {
    public static String getSqlConfigKey(String reportType){
        String suffixSql = "_sql";
        return reportType+ suffixSql;
    }

    public static String getDbTypeConfigKey(String reportType){
        String suffixDbType = "_db_type";
        return reportType+ suffixDbType;
    }

    public static String getDbSourceConfigKey(String reportType){
        String suffixDbSource = "_db_source";
        return reportType+ suffixDbSource;
    }

    public static String getDataDictMappingListKey(String reportType){
        String suffixDataMappingList = "_data_dict_mapping_list";
        return reportType+ suffixDataMappingList;
    }

    public static String getQueryInHeaderKey(String reportType){
        String suffixQueryInHeader = "_query_in_header";
        return reportType+ suffixQueryInHeader;
    }

    public static String getQueryWithConditionKey(String reportType){
        String suffixQueryWithCondition = "_query_with_condition";
        return reportType+ suffixQueryWithCondition;
    }

    public static String getQueryInHeaderWithConditionKey(String reportType){
        String suffixQueryInHeaderWithCondition = "_query_in_header_with_condition";
        return reportType+ suffixQueryInHeaderWithCondition;
    }

    public static String getUseCacheKey(String reportType){
        String suffixUseCache = "_use_cache";
        return reportType+ suffixUseCache;
    }

    public static String getQueryColumnListKey(String reportType){
        String suffixQueryColumnList = "_query_column_list";
        return reportType+ suffixQueryColumnList;
    }

    public static String getShowColumnListKey(String reportType){
        String suffixShowColumnList = "_show_column_list";
        return reportType+ suffixShowColumnList;
    }
}
