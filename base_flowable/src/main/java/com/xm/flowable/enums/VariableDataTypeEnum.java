package com.xm.flowable.enums;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.xm.advice.exception.exception.CommonException;
import com.xm.flowable.domain.dto.VariableData;

import java.math.BigDecimal;

public class VariableDataTypeEnum {
    //BigDecimal类型
    public final static String BigDecimal_type="BigDecimal";
    //String类型
    public final static String String_type="String";
    //Integer类型
    public final static String Integer_type= "Integer";
    //Boolean类型
    public final static String Boolean_type="Boolean";
    //Double类型
    public final static String Double_type="Double";
    //Float类型
    public final static String Float_type="Float";
    //Long类型
    public final static String Long_type="Long";
    //ListJson类型
    public final static String ListJson="ListJson";

    public static Object convertStrValueToObjValue(VariableData variableData){
        if (variableData!=null){
            String type = variableData.getType();
            if (type==null){
                throw new CommonException(StrUtil.format("请指定变量->{}类型", variableData.getKey()));
            }
            return switch (type) {
                case VariableDataTypeEnum.BigDecimal_type -> new BigDecimal(variableData.getValue().toString());
                case VariableDataTypeEnum.String_type -> variableData.getValue().toString();
                case VariableDataTypeEnum.Integer_type -> Integer.parseInt(variableData.getValue().toString());
                case VariableDataTypeEnum.Boolean_type -> Boolean.parseBoolean(variableData.getValue().toString());
                case VariableDataTypeEnum.Double_type -> Double.parseDouble(variableData.getValue().toString());
                case VariableDataTypeEnum.Float_type -> Float.parseFloat(variableData.getValue().toString());
                case VariableDataTypeEnum.Long_type -> Long.parseLong(variableData.getValue().toString());
                case VariableDataTypeEnum.ListJson -> JSONUtil.toList(variableData.getValue().toString(), Object.class);
                default -> variableData.getValue();
            };
        }else {
            return null;
        }
    }
}
