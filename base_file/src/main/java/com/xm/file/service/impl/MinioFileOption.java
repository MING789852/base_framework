package com.xm.file.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xm.advice.exception.exception.CommonException;
import com.xm.configuration.file.FileProperty;
import com.xm.configuration.minio.MinioTemplate;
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
import io.minio.ObjectWriteResponse;
import io.minio.UploadPartResponse;
import io.minio.messages.Part;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service("minio-file-option")
@RequiredArgsConstructor
@Slf4j
public class MinioFileOption implements FileOption {

    private final TcFileMapper tcFileMapper;
    //path为桶名
    private final FileProperty fileProperty;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TcFile uploadByUploadFileWithStream(UploadFileWithStream uploadFileWithStream) {
        try {
            UploadFileAnalyze uploadFileAnalyze = CommonFileUtil.uploadFileAnalyzeAction(uploadFileWithStream);
            TcFile uploadFile = uploadFileAnalyze.getUploadFile();
            byte[] readBytes = uploadFileAnalyze.getReadBytes();
            boolean exist = uploadFileAnalyze.isExist();
            if (!exist) {
                String path = uploadFile.getPath();
                MinioTemplate.putObject(fileProperty.getPath(), path, readBytes);
            }
            return uploadFile;
        } catch (Exception e) {
            String msg = StrUtil.format("上传minio失败->{}", ExceptionUtil.stacktraceToString(e));
            log.error(msg);
            throw new CommonException(msg);
        }
    }

    private List<TcFileWithInputStream> readFileInputStreamByFileList(List<TcFile> fileList) {
        if (CollectionUtil.isEmpty(fileList)){
            return null;
        }
        List<TcFileWithInputStream> list=new ArrayList<>();
        for (TcFile tcFile:fileList){
            if (tcFile != null) {
                if (FileStatusEnum.NOT_AVAILABLE.getValue().equals(tcFile.getStatus())) {
                    continue;
                }
                String fileName = tcFile.getPath();
                InputStream objectInfo = MinioTemplate.getObjectInputStream(fileProperty.getPath(), fileName);
                TcFileWithInputStream fileWithInputStream=new TcFileWithInputStream();
                BeanUtils.copyProperties(tcFile, fileWithInputStream);
                fileWithInputStream.setInputStream(objectInfo);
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
        if (permission==null){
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
    public TcFileWithByteArray readFileByteArrayById(String id){
        if (StrUtil.isBlank(id)){
            return null;
        }
        List<TcFileWithByteArray> list = readFileByteArrayByIdList(Collections.singletonList(id));
        if (CollectionUtil.isEmpty(list)){
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<TcFileWithByteArray> readPermissionFileByteArrayByIdList(List<String> idList, FilePermissionEnum permission) {
        List<TcFileWithInputStream> tcFileWithInputStreams = readPermissionFileInputStreamByIdList(idList,permission);
        return CommonFileUtil.convertStreamToByteArray(tcFileWithInputStreams);
    }

    @Override
    public TcFileWithByteArray readPermissionFileByteArrayById(String id, FilePermissionEnum permission) {
        if (StrUtil.isBlank(id)){
            return null;
        }
        List<TcFileWithByteArray> list = readPermissionFileByteArrayByIdList(Collections.singletonList(id), permission);
        if (CollectionUtil.isEmpty(list)){
            return null;
        }
        return list.getFirst();
    }

    @Override
    public TcFileWithInputStream readFileInputStreamById(String id) {
        if (StrUtil.isBlank(id)){
            return null;
        }
        List<TcFileWithInputStream> list = readFileInputStreamByIdList(Collections.singletonList(id));
        if (CollectionUtil.isEmpty(list)){
            return null;
        }
        return list.getFirst();
    }

    @Override
    public List<TcFileWithByteArray> readFileByteArrayByIdList(List<String> idList) {
        List<TcFileWithInputStream> tcFileWithInputStreams = readFileInputStreamByIdList(idList);
        return CommonFileUtil.convertStreamToByteArray(tcFileWithInputStreams);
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
                String path = tcFile.getPath();
                MinioTemplate.removeObject(fileProperty.getPath(),path);
                tcFileMapper.deleteById(id);
            }
            return tcFile;
        } catch (Exception e){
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
        if (fileWithByteArray == null) {
            throw new CommonException("文件ID不存在");
        }
        try {
            byte[] readBytes = fileWithByteArray.getReadBytes();
            // 设置response的Header
            response.setCharacterEncoding("UTF-8");
            String extName = fileWithByteArray.getExtName();
            if (StrUtil.isBlank(extName)) {
                extName = "";
            }
            extName = extName.toLowerCase();
            if ("pdf".equalsIgnoreCase(extName)) {
                response.setContentType("application/pdf");
            } else if (Arrays.asList("jpeg", "png", "gif", "bmp").contains(extName)) {
                response.setContentType(StrUtil.format("image/{}", extName));
            } else if (Arrays.asList("txt", "json", "css", "js", "ts").contains(extName)) {
                response.setContentType("text/plain");
            } else {
                response.setContentType("application/octet-stream");
            }
            // 设置文件长度
            response.setContentLengthLong(fileWithByteArray.getFileSize());

            // 在线打开方式 文件名应该编码成UTF-8
            response.setHeader("Content-Disposition", "inline; filename=" + URLEncoder.encode(fileWithByteArray.getOriginalFileName(), StandardCharsets.UTF_8));

            OutputStream outputStream = response.getOutputStream();
            outputStream.write(readBytes);
            outputStream.flush();
            outputStream.close();

        } catch (Exception e) {
            log.error("文件查看失败", e);
            throw new CommonException("文件查看失败");
        }
    }

    @Override
    public void viewFileWithCacheControl(String id, HttpServletResponse response) {
        // 设置缓存控制头
        response.setHeader("Cache-Control", "max-age=2592000");
        response.setHeader("Pragma", "cache"); // 兼容HTTP/1.0
        response.setHeader("ETag",id);
        viewFile(id, response);
    }

    @Override
    public void downloadFile(String id, HttpServletResponse response) {
        TcFileWithByteArray fileWithByteArray = readFileByteArrayById(id);
        if (fileWithByteArray == null) {
            throw new CommonException("文件ID不存在");
        }
        try {
            byte[] readBytes = fileWithByteArray.getReadBytes();
            // 清空response
            response.reset();
            // 设置response的Header
            response.setCharacterEncoding("UTF-8");
            // 设置文件长度
            response.setContentLengthLong(fileWithByteArray.getFileSize());
            // 字节流
            response.setContentType("application/octet-stream");
            // 在线下载方式 文件名应该编码成UTF-8
            response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(fileWithByteArray.getOriginalFileName(), StandardCharsets.UTF_8));

            OutputStream outputStream = response.getOutputStream();
            outputStream.write(readBytes);
            outputStream.flush();
            outputStream.close();

        } catch (Exception e) {
            log.error("文件下载失败", e);
            throw new CommonException("文件下载失败");
        }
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
        return CommonFileUtil.createChunkUpload(params,tcFile -> {
            String path = tcFile.getPath();
            return MinioTemplate.createMultipartUpload(fileProperty.getPath(), path);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadChunkResult uploadChunk(UploadChunkParams params,byte[] bytes) {
        return CommonFileUtil.uploadChunk(params,tcFileChunk -> {
            Integer chunkNumber = params.getChunkNumber();
            Integer chunkSize = params.getChunkSize();
            String uploadId = params.getUploadId();
            String filePath = params.getFilePath();
            UploadPartResponse uploadPartResponse = MinioTemplate.uploadPart(uploadId, fileProperty.getPath(), filePath, bytes, chunkNumber, chunkSize);
            String etag = uploadPartResponse.etag();
            tcFileChunk.setOther1(etag);
            return tcFileChunk;
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TcFile mergeChunk(MergeChunkParams params) {
        return CommonFileUtil.mergeChunk(params, tcFileChunks -> {
            String uploadId = params.getUploadId();
            String filePath = params.getFilePath();
            Part[] parts=new Part[tcFileChunks.size()];
            for (int i=0;i<tcFileChunks.size();i++){
                TcFileChunk chunk = tcFileChunks.get(i);
                parts[i]=new Part(chunk.getChunkNumber(),chunk.getOther1());
            }
            ObjectWriteResponse objectWriteResponse = MinioTemplate.completeMultipartUpload(uploadId, fileProperty.getPath(), filePath, parts);
            log.info("合并成功，minio文件etag->{}",objectWriteResponse.etag());
        });
    }
}
