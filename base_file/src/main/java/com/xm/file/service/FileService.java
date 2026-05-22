package com.xm.file.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.file.domain.entity.TcFile;
import com.xm.file.domain.params.CreateChunkUploadParams;
import com.xm.file.domain.params.CreateChunkUploadResult;
import com.xm.file.domain.params.MergeChunkParams;
import com.xm.file.domain.params.UploadChunkResult;
import com.xm.module.core.params.QueryData;
import org.springframework.web.multipart.MultipartHttpServletRequest;

public interface FileService {
    Page<TcFile> selectByPage(QueryData<TcFile> queryData);

    TcFile uploadFile(MultipartHttpServletRequest request);

    CreateChunkUploadResult createChunkUpload(CreateChunkUploadParams params);

    UploadChunkResult uploadChunk(MultipartHttpServletRequest request);

    TcFile mergeChunk(MergeChunkParams params);
}
