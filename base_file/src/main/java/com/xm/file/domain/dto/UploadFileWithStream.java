package com.xm.file.domain.dto;

import com.xm.file.enums.FilePermissionEnum;
import lombok.Data;

import java.io.InputStream;

@Data
public class UploadFileWithStream {
    private String fileName;
    private Long fileSize;
    private InputStream inputStream;
    private FilePermissionEnum permission=FilePermissionEnum.private_permission;

    public UploadFileWithStream() {
    }

    public UploadFileWithStream(String fileName, Long fileSize, InputStream inputStream, FilePermissionEnum permission) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.inputStream = inputStream;
        this.permission = permission;
    }
}
