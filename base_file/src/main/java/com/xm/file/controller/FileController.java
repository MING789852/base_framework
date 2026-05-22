package com.xm.file.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xm.annotation.IgnoreAuth;
import com.xm.core.params.Result;
import com.xm.file.domain.entity.TcFile;
import com.xm.file.domain.params.*;
import com.xm.file.service.FileService;
import com.xm.module.core.params.QueryData;
import com.xm.util.file.FileOptionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;


    @GetMapping({"view"})
    public void view(@RequestParam("id")String id, HttpServletResponse response){
        FileOptionUtil.viewFile(id, response);
    }

    @GetMapping("viewPublic")
    @IgnoreAuth
    public void viewPublic(@RequestParam("id")String id, HttpServletResponse response){
        FileOptionUtil.viewPublicFile(id, response);
    }

    @GetMapping({"viewWithCacheControl"})
    public void viewWithCacheControl(@RequestParam("id")String id, HttpServletResponse response){
        FileOptionUtil.viewFileWithCacheControl(id, response);
    }

    @GetMapping("download")
    public void download(@RequestParam("id")String id, HttpServletResponse response){
        FileOptionUtil.downloadFile(id, response);
    }

    @GetMapping("downloadPublic")
    @IgnoreAuth
    public void downloadPublic(@RequestParam("id")String id, HttpServletResponse response){
        FileOptionUtil.downloadPublicFile(id, response);
    }

    @PostMapping("getIdAndFileMapping")
    public Map<String, TcFile> getIdAndFileMapping(@RequestBody List<String> idList){
        return FileOptionUtil.getIdAndFileMapping(idList);
    }

    @PostMapping("getFileInfoByIdList")
    public Result<List<TcFile>> getFileInfoByIdList(@RequestBody List<String> idList){
        return Result.successForData(FileOptionUtil.getFileInfoByIdList(idList));
    }

    @PostMapping("selectByPage")
    public Result<Page<TcFile>> selectByPage(@RequestBody QueryData<TcFile> queryData) {
        return Result.successForData(fileService.selectByPage(queryData));
    }


    @PostMapping("uploadFile")
    public Result<TcFile> uploadFile(MultipartHttpServletRequest request){
        return Result.successForData(fileService.uploadFile(request));
    }


    @PostMapping("createChunkUpload")
    public Result<CreateChunkUploadResult> createChunkUpload(@RequestBody CreateChunkUploadParams params){
        return Result.successForData(fileService.createChunkUpload(params));
    }

    @PostMapping("uploadChunk")
    public Result<UploadChunkResult> uploadChunk(MultipartHttpServletRequest request){
        return Result.successForData(fileService.uploadChunk(request));
    }

    @PostMapping("mergeChunk")
    public Result<TcFile> mergeChunk(@RequestBody MergeChunkParams params){
        return Result.successForData(fileService.mergeChunk(params));
    }
}
