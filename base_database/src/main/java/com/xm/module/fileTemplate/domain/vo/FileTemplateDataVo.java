package com.xm.module.fileTemplate.domain.vo;

import com.xm.file.domain.entity.TcFile;
import lombok.Data;

import java.util.List;

@Data
public class FileTemplateDataVo {
    private String id;
    private String templateType;
    //json串
    private String templateFile;
    private List<TcFile> fileList;
}
