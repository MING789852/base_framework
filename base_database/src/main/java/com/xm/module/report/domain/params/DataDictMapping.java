package com.xm.module.report.domain.params;

import lombok.Data;

import java.util.List;

@Data
public class DataDictMapping {
    private String prop;
    private List<DataDict> dictList;
}
