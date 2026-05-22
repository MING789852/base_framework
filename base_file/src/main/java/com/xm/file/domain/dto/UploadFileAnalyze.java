package com.xm.file.domain.dto;

import com.xm.file.domain.entity.TcFile;
import lombok.Data;

@Data
public class UploadFileAnalyze {
    private TcFile uploadFile;
    private boolean exist;
    private byte[] readBytes;
}
