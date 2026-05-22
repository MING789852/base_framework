package com.xm.file.domain.params;

import com.xm.file.enums.FilePermissionEnum;
import lombok.Data;

@Data
public class MergeChunkParams {
    private String uploadId;
    private String fileName;
    private String filePath;
    private String md5;
    private String permission = FilePermissionEnum.private_permission.getValue();;
}
