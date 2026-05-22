package com.xm.file.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.advice.exception.exception.CommonException;
import com.xm.file.domain.dto.UploadFileWithStream;
import com.xm.file.domain.entity.TcFile;
import com.xm.file.domain.params.*;
import com.xm.file.enums.FilePermissionEnum;
import com.xm.file.mapper.TcFileMapper;
import com.xm.file.service.FileService;
import com.xm.module.core.params.QueryData;
import com.xm.util.file.FileOptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {
    private final TcFileMapper tcFileMapper;

    @Override
    public Page<TcFile> selectByPage(QueryData<TcFile> queryData) {
        Page<TcFile> page = Page.of(queryData.getCurrent(), queryData.getSize());
        QueryWrapper<TcFile> queryWrapper = queryData.generateQueryWrapper();
        return tcFileMapper.selectPage(page, queryWrapper);
    }

    @Override
    public TcFile uploadFile(MultipartHttpServletRequest request) {
        try {
            String data = request.getParameter("data");
            UploadFileParams params= JSONUtil.toBean(data,UploadFileParams.class);
            MultipartFile multipartFile=request.getFile("file");
            if (multipartFile==null){
                throw new CommonException("上传文件为空");
            }
            UploadFileWithStream uploadFileWithStream=new UploadFileWithStream();
            uploadFileWithStream.setFileName(params.getFileName());
            uploadFileWithStream.setFileSize(params.getFileSize());
            FilePermissionEnum filePermissionEnum = FilePermissionEnum.mapping.get(params.getPermission());
            if (filePermissionEnum==null){
                filePermissionEnum=FilePermissionEnum.private_permission;
            }
            uploadFileWithStream.setPermission(filePermissionEnum);
            uploadFileWithStream.setInputStream(multipartFile.getInputStream());
            return FileOptionUtil.uploadByUploadFileWithStream(uploadFileWithStream);
        }catch (Exception e){
            throw new CommonException(e.getMessage());
        }
    }

    @Override
    public CreateChunkUploadResult createChunkUpload(CreateChunkUploadParams params) {
        return FileOptionUtil.createChunkUpload(params);
    }

    @Override
    public UploadChunkResult uploadChunk(MultipartHttpServletRequest request) {
        String data = request.getParameter("data");
        UploadChunkParams params= JSONUtil.toBean(data,UploadChunkParams.class);
        MultipartFile multipartFile=request.getFile("file");
        if (multipartFile==null){
            throw new CommonException("上传文件为空");
        }
        try {
            return FileOptionUtil.uploadChunk(params,multipartFile.getBytes());
        }catch (Exception e){
            throw new CommonException(e.getMessage());
        }
    }

    @Override
    public TcFile mergeChunk(MergeChunkParams params) {
        return FileOptionUtil.mergeChunk(params);
    }
}
