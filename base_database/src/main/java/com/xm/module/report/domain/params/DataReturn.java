package com.xm.module.report.domain.params;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class DataReturn {
    private List<Map<String,Object>> dataList;
    private Page<Map<String,Object>> dataPage;
}
