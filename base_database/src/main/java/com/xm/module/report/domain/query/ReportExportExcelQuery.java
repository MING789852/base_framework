package com.xm.module.report.domain.query;

import com.xm.core.params.ColumnProps;
import com.xm.module.report.domain.dto.ReportQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ReportExportExcelQuery extends ReportQuery {
    private List<ColumnProps> columnPropsList;
}
