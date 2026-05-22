package com.xm.file.service;

import com.xm.file.domain.dto.TcFileWithByteArray;
import com.xm.file.domain.dto.TcFileWithInputStream;
import com.xm.file.domain.dto.UploadFileWithStream;
import com.xm.file.domain.entity.TcFile;
import com.xm.file.domain.params.*;

import com.xm.file.enums.FilePermissionEnum;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

public interface FileOption {

    TcFile uploadByUploadFileWithStream(UploadFileWithStream uploadFileWithStream);

    List<TcFileWithInputStream> readFileInputStreamByIdList(List<String> idList);

    List<TcFileWithInputStream> readPermissionFileInputStreamByIdList(List<String> idList,FilePermissionEnum permission);

    List<TcFileWithByteArray> readFileByteArrayByIdList(List<String> idList);

    List<TcFileWithByteArray> readPermissionFileByteArrayByIdList(List<String> idList,FilePermissionEnum permission);

    TcFileWithByteArray readFileByteArrayById(String id);

    TcFileWithByteArray readPermissionFileByteArrayById(String id,FilePermissionEnum permission);

    TcFileWithInputStream readFileInputStreamById(String id);

    TcFile deleteFile(String id);

    TcFile realDeleteFile(String id);

    void viewPermissionFile(String id,FilePermissionEnum permission, HttpServletResponse response);

    void downloadPermissionFile(String id, FilePermissionEnum permission, HttpServletResponse response);

    void viewFile(String id, HttpServletResponse response);

    void viewFileWithCacheControl(String id, HttpServletResponse response);

    void downloadFile(String id, HttpServletResponse response);

    Map<String, TcFile> getIdAndFileMapping(List<String> idList);

    List<TcFile> getFileInfoByIdList(List<String> idList);

    TcFile getFileInfoById(String id);

    CreateChunkUploadResult createChunkUpload(CreateChunkUploadParams params);

    UploadChunkResult uploadChunk(UploadChunkParams params,byte[] bytes);

    TcFile mergeChunk(MergeChunkParams params);
}
