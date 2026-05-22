package com.xm.file.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xm.advice.exception.exception.CommonException;
import com.xm.configuration.file.FileProperty;
import com.xm.file.domain.dto.TcFileWithByteArray;
import com.xm.file.domain.dto.TcFileWithInputStream;
import com.xm.file.domain.dto.UploadFileAnalyze;
import com.xm.file.domain.dto.UploadFileWithStream;
import com.xm.file.domain.entity.TcFile;
import com.xm.file.domain.entity.TcFileChunk;
import com.xm.file.domain.params.*;
import com.xm.file.enums.FilePermissionEnum;
import com.xm.file.enums.FileStatusEnum;
import com.xm.file.mapper.TcFileMapper;
import com.xm.file.service.FileOption;
import com.xm.util.file.CommonFileUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedInputStream;
import java.io.File;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

@Service("local-file-option")
@RequiredArgsConstructor
@Slf4j
public class LocalFileOption implements FileOption {

    private final TcFileMapper tcFileMapper;

    private final FileProperty fileProperty;

    private String getFullFilePath(String path) {
        if (StrUtil.isBlank(path)) {
            return null;
        } else {
            return Paths.get(fileProperty.getPath(), path).toString();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TcFile uploadByUploadFileWithStream(UploadFileWithStream uploadFileWithStream) {
        try {
            UploadFileAnalyze uploadFileAnalyze = CommonFileUtil.uploadFileAnalyzeAction(uploadFileWithStream);
            TcFile uploadFile = uploadFileAnalyze.getUploadFile();
            byte[] readBytes = uploadFileAnalyze.getReadBytes();
            boolean exist = uploadFileAnalyze.isExist();
            if (!exist) {
                String fullFilePath = getFullFilePath(uploadFile.getPath());
                FileUtil.writeBytes(readBytes, fullFilePath);
            }
            return uploadFile;
        } catch (Exception e) {
            String msg = StrUtil.format("上传文件失败->{}", ExceptionUtil.stacktraceToString(e));
            log.error(msg);
            throw new CommonException(msg);
        }
    }

    private List<TcFileWithInputStream> readFileInputStreamByFileList(List<TcFile> fileList) {
        if (CollectionUtil.isEmpty(fileList)) {
            return null;
        }
        List<TcFileWithInputStream> list = new ArrayList<>();
        for (TcFile tcFile : fileList) {
            if (tcFile != null) {
                if (FileStatusEnum.NOT_AVAILABLE.getValue().equals(tcFile.getStatus())) {
                    continue;
                }
                String fullFilePath = getFullFilePath(tcFile.getPath());
                BufferedInputStream inputStream = FileUtil.getInputStream(fullFilePath);
                TcFileWithInputStream fileWithInputStream = new TcFileWithInputStream();
                BeanUtils.copyProperties(tcFile, fileWithInputStream);
                fileWithInputStream.setInputStream(inputStream);
                list.add(fileWithInputStream);
            }
        }
        return list;
    }


    @Override
    public List<TcFileWithInputStream> readFileInputStreamByIdList(List<String> idList) {
        if (CollectionUtil.isEmpty(idList)) {
            return null;
        }
        CommonFileUtil.judgeAllowReadFile(idList);
        List<TcFile> fileList = tcFileMapper.selectByIds(idList);
        return readFileInputStreamByFileList(fileList);
    }

    @Override
    public List<TcFileWithInputStream> readPermissionFileInputStreamByIdList(List<String> idList, FilePermissionEnum permission) {
        if (permission == null) {
            throw new CommonException("权限选项为空，无法读取");
        }
        LambdaQueryWrapper<TcFile> queryWrapper = new LambdaQueryWrapper<>();
        CommonFileUtil.judgeAllowReadFile(idList);
        queryWrapper.in(TcFile::getId, idList);
        queryWrapper.eq(TcFile::getPermission, permission.getValue());
        List<TcFile> fileList = tcFileMapper.selectList(queryWrapper);
        return readFileInputStreamByFileList(fileList);
    }


    @Override
    public List<TcFileWithByteArray> readFileByteArrayByIdList(List<String> idList) {
        List<TcFileWithInputStream> tcFileWithInputStreams = readFileInputStreamByIdList(idList);
        return CommonFileUtil.convertStreamToByteArray(tcFileWithInputStreams);
    }

    @Override
    public List<TcFileWithByteArray> readPermissionFileByteArrayByIdList(List<String> idList, FilePermissionEnum permission) {
        List<TcFileWithInputStream> tcFileWithInputStreams = readPermissionFileInputStreamByIdList(idList, permission);
        return CommonFileUtil.convertStreamToByteArray(tcFileWithInputStreams);
    }


    @Override
    public TcFileWithByteArray readFileByteArrayById(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        List<TcFileWithByteArray> list = readFileByteArrayByIdList(Collections.singletonList(id));
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public TcFileWithByteArray readPermissionFileByteArrayById(String id, FilePermissionEnum permission) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        List<TcFileWithByteArray> list = readPermissionFileByteArrayByIdList(Collections.singletonList(id), permission);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return list.getFirst();
    }

    @Override
    public TcFileWithInputStream readFileInputStreamById(String id) {
        if (StrUtil.isBlank(id)) {
            return null;
        }
        List<TcFileWithInputStream> list = readFileInputStreamByIdList(Collections.singletonList(id));
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        return list.getFirst();
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public TcFile deleteFile(String id) {
        try {
            TcFile tcFile = tcFileMapper.selectById(id);
            //假删
            if (tcFile != null) {
                TcFile newTcFile = new TcFile();
                newTcFile.setId(tcFile.getId());
                newTcFile.setStatus(FileStatusEnum.NOT_AVAILABLE.getValue());
                tcFileMapper.updateById(newTcFile);
            }

            return tcFile;
        } catch (Exception e) {
            String msg = StrUtil.format("文件删除失败,ID->{}", id);
            log.error(msg, e);
            throw new CommonException(msg);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TcFile realDeleteFile(String id) {
        try {
            TcFile tcFile = tcFileMapper.selectById(id);
            //真删
            if (tcFile != null) {
                tcFileMapper.deleteById(id);
                FileUtil.del(getFullFilePath(tcFile.getPath()));
            }
            return tcFile;
        } catch (Exception e) {
            String msg = StrUtil.format("文件实际删除失败,ID->{}", id);
            log.error(msg, e);
            throw new CommonException(msg);
        }
    }


    @Override
    public void viewPermissionFile(String id, FilePermissionEnum permission, HttpServletResponse response) {
        TcFileWithByteArray fileWithByteArray = readPermissionFileByteArrayById(id, permission);
        CommonFileUtil.viewFileByByteArray(fileWithByteArray, response);
    }

    @Override
    public void downloadPermissionFile(String id, FilePermissionEnum permission, HttpServletResponse response) {
        TcFileWithByteArray fileWithByteArray = readPermissionFileByteArrayById(id, permission);
        CommonFileUtil.downloadFileByteArray(fileWithByteArray, response);
    }

    @Override
    public void viewFile(String id, HttpServletResponse response) {
        TcFileWithByteArray fileWithByteArray = readFileByteArrayById(id);
        CommonFileUtil.viewFileByByteArray(fileWithByteArray, response);
    }

    @Override
    public void viewFileWithCacheControl(String id, HttpServletResponse response) {
        // 设置缓存控制头
        response.setHeader("Cache-Control", "max-age=2592000");
        response.setHeader("Pragma", "cache"); // 兼容HTTP/1.0
        response.setHeader("ETag", id);
        viewFile(id, response);
    }

    @Override
    public void downloadFile(String id, HttpServletResponse response) {
        TcFileWithByteArray fileWithByteArray = readFileByteArrayById(id);
        CommonFileUtil.downloadFileByteArray(fileWithByteArray, response);
    }

    @Override
    public Map<String, TcFile> getIdAndFileMapping(List<String> idList) {
        Map<String, TcFile> mapping = new HashMap<>();
        if (CollectionUtil.isEmpty(idList)) {
            return mapping;
        }
        QueryWrapper<TcFile> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", idList);
        List<TcFile> tcFileList = tcFileMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(tcFileList)) {
            return mapping;
        } else {
            for (TcFile tcFile : tcFileList) {
                if (FileStatusEnum.NOT_AVAILABLE.getValue().equals(tcFile.getStatus())) {
                    continue;
                }
                mapping.put(tcFile.getId(), tcFile);
            }
            return mapping;
        }
    }

    @Override
    public List<TcFile> getFileInfoByIdList(List<String> idList) {
        List<TcFile> emptyFileList = new ArrayList<>();
        if (CollectionUtil.isEmpty(idList)) {
            return emptyFileList;
        }
        QueryWrapper<TcFile> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", idList);
        List<TcFile> tcFileList = tcFileMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(tcFileList)) {
            return emptyFileList;
        } else {
            return tcFileList.stream().filter(item -> FileStatusEnum.AVAILABLE.getValue().equals(item.getStatus())).collect(Collectors.toList());
        }
    }

    @Override
    public TcFile getFileInfoById(String id) {
        return tcFileMapper.selectById(id);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public CreateChunkUploadResult createChunkUpload(CreateChunkUploadParams params) {
        return CommonFileUtil.createChunkUpload(params, tcFile -> IdUtil.fastUUID());
    }

    private String getChunkUploadPath(TcFileChunk tcFileChunk) {
        return getFullFilePath(StrUtil.format("chunkUpload/{}_{}", tcFileChunk.getUploadId(), tcFileChunk.getChunkNumber()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadChunkResult uploadChunk(UploadChunkParams params, byte[] bytes) {
        return CommonFileUtil.uploadChunk(params, tcFileChunk -> {
            tcFileChunk.setOther1("上传服务器本地");
            FileUtil.writeBytes(bytes, getChunkUploadPath(tcFileChunk));
            return tcFileChunk;
        });
    }

    @Override
    public TcFile mergeChunk(MergeChunkParams params) {
        return CommonFileUtil.mergeChunk(params, tcFileChunks -> {
            //删除旧文件再上传新文件
            String finalFilePath = getFullFilePath(tcFileChunks.getFirst().getFilePath());
            FileUtil.del(finalFilePath);
            File mergeFile = FileUtil.touch(finalFilePath);
            for (TcFileChunk chunk : tcFileChunks) {
                byte[] chunkBytes = FileUtil.readBytes(getChunkUploadPath(chunk));
                FileUtil.writeBytes(chunkBytes, mergeFile, 0, chunk.getChunkSize(), true);
            }
            //删除所有临时文件
            for (TcFileChunk tcFileChunk : tcFileChunks) {
                FileUtil.del(getChunkUploadPath(tcFileChunk));
            }
        });
    }
}
