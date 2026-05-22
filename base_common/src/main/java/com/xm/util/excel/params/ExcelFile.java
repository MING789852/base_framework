package com.xm.util.excel.params;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class ExcelFile {
    private final String name;
    private final byte[] readBytes;
}
