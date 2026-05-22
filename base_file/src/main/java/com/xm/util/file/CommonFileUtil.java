package com.xm.util.file;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xm.advice.exception.exception.CommonException;
import com.xm.auth.domain.entity.TcUser;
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
import com.xm.file.mapper.TcFileChunkMapper;
import com.xm.file.mapper.TcFileMapper;
import com.xm.interceptor.FileReadInterceptor;
import com.xm.util.auth.UserInfoUtil;
import com.xm.util.bean.SpringBeanUtil;
import com.xm.util.id.SnowIdUtil;
import com.xm.util.valid.ValidationUtils;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
public class CommonFileUtil {

    public static final FileProperty fileProperty;
    public static final TcFileMapper tcFileMapper;
    public static final TcFileChunkMapper fileChunkMapper;

    static {
        fileProperty = SpringBeanUtil.getBeanByClass(FileProperty.class);
        tcFileMapper = SpringBeanUtil.getBeanByClass(TcFileMapper.class);
        fileChunkMapper = SpringBeanUtil.getBeanByClass(TcFileChunkMapper.class);
    }

    public static String getUploadUserNickName(){
        TcUser currentLoginUserBySessionOrToken = UserInfoUtil.getCurrentLoginUserBySessionOrToken();
        if (currentLoginUserBySessionOrToken==null){
            return "system";
        }else {
            return currentLoginUserBySessionOrToken.getNickName();
        }
    }

    public static TcFile copyMD5FileRef(TcFile file) {
        if (file==null){
            return null;
        }
        String md5 = file.getMd5();
        if (StrUtil.isBlank(md5)){
            throw new CommonException("md5码为空，无法复制引用");
        }
        TcFile copy=new TcFile();
        BeanUtils.copyProperties(file,copy);
        copy.setStatus(FileStatusEnum.AVAILABLE.getValue());
        copy.setId(SnowIdUtil.getSnowId());
        copy.setCreateDate(new Date());
        copy.setUpdateUser(getUploadUserNickName());
        copy.setUpdateUser("MD5 COPY");
        return copy;
    }

    public static TcFile getFileByMd5WithPermission(String md5,TcFile temp, FilePermissionEnum permission) {
        if (StrUtil.isBlank(md5)){
            throw new CommonException("文件MD5码不能为空");
        }
        if (fileProperty.getAllowRepeatUpload()){
            return null;
        }else {
            LambdaQueryWrapper<TcFile> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper
                    .eq(TcFile::getMd5, md5);
            List<TcFile> fileList = tcFileMapper.selectList(lambdaQueryWrapper);
            if (CollectionUtil.isEmpty(fileList)){
                return null;
            }else {
                TcFile alreadyFile = fileList.getFirst();
                //处理md5码冲突
                //先判断文件大小是否相同
                if (!Objects.equals(temp.getFileSize(), alreadyFile.getFileSize())){
                    return null;
                }
                //判断文件后缀是否相同
                if (!Objects.equals(temp.getExtName(), alreadyFile.getExtName())){
                    return null;
                }
                TcFile copyMd5 = copyMD5FileRef(alreadyFile);
                //如果传入参数非空，修改文件名
                copyMd5.setFileName(temp.getFileName());
                copyMd5.setOriginalFileName(temp.getOriginalFileName());
                copyMd5.setExtName(temp.getExtName());
                copyMd5.setPermission(permission.getValue());
                tcFileMapper.insert(copyMd5);
                return copyMd5;
            }
        }
    }

    public static TcFile getSaveFileEntityWithPermission(String fileName, Long size, FilePermissionEnum permission){
        if (permission==null){
            permission=FilePermissionEnum.private_permission;
        }
        String prefix= FileUtil.getPrefix(fileName);
        String suffix=FileUtil.getSuffix(fileName);
        if (StrUtil.isBlank(suffix)){
            throw new CommonException(StrUtil.format("文件->【{}】后缀不能为空",fileName));
        }
        String id= SnowIdUtil.getSnowId();

        TcFile tcFile=new TcFile();
        tcFile.setId(id);
        tcFile.setOriginalFileName(fileName);
        tcFile.setFileName(prefix);
        tcFile.setExtName(suffix);

        Date now=new Date();
        int year= DateUtil.year(now);
        int month=DateUtil.month(now)+1;
        int date=DateUtil.dayOfMonth(now);

        StringBuilder reNameFile=new StringBuilder();
        //后缀不为空则拼接后缀
        if (StrUtil.isNotBlank(suffix)){
            reNameFile.append(id).append(".").append(suffix);
        }else {
            reNameFile.append(id);
        }
        //路径=年/月/日/后缀名/xxx.xxx
        tcFile.setPath(StrUtil.format("{}/{}/{}/{}/{}", Integer.toString(year), Integer.toString(month), Integer.toString(date),suffix,reNameFile.toString()));
//        tcFile.setPath(Paths.get(year.toString(),month.toString(),date.toString(),suffix,reNameFile.toString()).toString());
        if (size!=null){
            tcFile.setFileSize(size);
        }
        tcFile.setCreateDate(now);
        tcFile.setCreateUser(getUploadUserNickName());
        tcFile.setPermission(permission.getValue());
        return tcFile;
    }


    public static List<TcFileWithByteArray> convertStreamToByteArray(List<TcFileWithInputStream> tcFileWithInputStreams) {
        List<TcFileWithByteArray> list=new ArrayList<>();
        try{
            if (CollectionUtil.isEmpty(tcFileWithInputStreams)){
                return list;
            }
            for (TcFileWithInputStream fileWithInputStream:tcFileWithInputStreams){
                InputStream inputStream=fileWithInputStream.getInputStream();
                TcFileWithByteArray tcFileWithByteArray = new TcFileWithByteArray();
                BeanUtils.copyProperties(fileWithInputStream,tcFileWithByteArray);
                byte[] readBytes = IoUtil.readBytes(inputStream);
                tcFileWithByteArray.setReadBytes(readBytes);
                list.add(tcFileWithByteArray);
            }
            return list;
        }catch (Exception e){
            String msg=StrUtil.format("根据文件ID读取文件流失败", ExceptionUtil.stacktraceToString(e));
            log.error(msg);
            throw new CommonException(msg);
        }finally {
            if (CollectionUtil.isNotEmpty(tcFileWithInputStreams)){
                for (TcFileWithInputStream fileWithInputStream:tcFileWithInputStreams){
                    InputStream inputStream = fileWithInputStream.getInputStream();
                    try {
                        inputStream.close();
                    }catch (Exception e){
                        String msg=StrUtil.format("文件id->{},名称->{},流关闭失败",fileWithInputStream.getId(),fileWithInputStream.getFileName());
                        log.error(msg,e);
                    }
                }
            }
        }
    }

    public static void judgeAllowReadFile(List<String> idList){
        List<FileReadInterceptor> fileReadInterceptors = SpringBeanUtil.getBeanListOfType(FileReadInterceptor.class);
        if (CollectionUtil.isNotEmpty(fileReadInterceptors)){
            for (FileReadInterceptor interceptor:fileReadInterceptors){
                if (interceptor.allowRead(idList)){
                    log.info("文件授权->{}通过拦截器->{}",idList,interceptor.getClass().getName());
                }else {
                    throw new CommonException("无权限读取文件");
                }
            }
        }
    }

    public static void viewFileByByteArray(TcFileWithByteArray fileWithByteArray, HttpServletResponse response) {
        try {
            if (fileWithByteArray==null){
                throw new CommonException("文件不存在或无权限,无法查看");
            }
            byte[] readBytes = fileWithByteArray.getReadBytes();
            // 清空response
            response.reset();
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

    public static void downloadFileByteArray(TcFileWithByteArray fileWithByteArray, HttpServletResponse response){
        try {
            if (fileWithByteArray==null){
                throw new CommonException("文件不存在,无法查看");
            }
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

    public static UploadFileAnalyze uploadFileAnalyzeAction(UploadFileWithStream uploadFileWithStream){
        try (InputStream inputStream = uploadFileWithStream.getInputStream()) {
            UploadFileAnalyze uploadFileAnalyze = new UploadFileAnalyze();
            if (inputStream == null) {
                throw new CommonException("文件流为空");
            }
            if (StrUtil.isBlank(uploadFileWithStream.getFileName())) {
                throw new CommonException("文件名为空");
            }
            FilePermissionEnum permission = uploadFileWithStream.getPermission();
            if (permission == null) {
                permission = FilePermissionEnum.private_permission;
            }
            byte[] readBytes = IoUtil.readBytes(inputStream);
            String md5 = DigestUtil.md5Hex(readBytes);
            TcFile saveFileEntity = CommonFileUtil.getSaveFileEntityWithPermission(uploadFileWithStream.getFileName(), uploadFileWithStream.getFileSize(), permission);
            TcFile md5File=CommonFileUtil.getFileByMd5WithPermission(md5,saveFileEntity,permission);
            TcFile tcFile;
            boolean exist;
            if (md5File==null){
                tcFile = saveFileEntity;
                tcFile.setMd5(md5);
                tcFileMapper.insert(tcFile);
                exist=false;
            }else {
                tcFile=md5File;
                exist=true;
            }

            uploadFileAnalyze.setUploadFile(tcFile);
            uploadFileAnalyze.setExist(exist);
            uploadFileAnalyze.setReadBytes(readBytes);

            return uploadFileAnalyze;
        } catch (Exception e) {
            String msg = StrUtil.format("上传文件分析失败->{}", ExceptionUtil.stacktraceToString(e));
            log.error(msg);
            throw new CommonException(msg);
        }
    }


    public static CreateChunkUploadResult createChunkUpload(CreateChunkUploadParams params, Function<TcFile,String> getUploadId){
        String md5 = params.getMd5();
        if (md5 == null) {
            throw new CommonException("文件MD5不存在，无法判断是否继续分块上传");
        }
        FilePermissionEnum permission = FilePermissionEnum.mapping.get(params.getPermission());
        TcFile saveFileEntity = CommonFileUtil.getSaveFileEntityWithPermission(params.getFileName(), params.getFileSize(), permission);
        TcFile md5File= CommonFileUtil.getFileByMd5WithPermission(md5,saveFileEntity,permission);
        CreateChunkUploadResult result = new CreateChunkUploadResult();
        if (md5File==null) {
            LambdaQueryWrapper<TcFileChunk> chunkLambdaQueryWrapper = new LambdaQueryWrapper<>();
            chunkLambdaQueryWrapper.eq(TcFileChunk::getMd5, md5).orderByDesc(TcFileChunk::getChunkNumber);
            List<TcFileChunk> tcFileChunks = fileChunkMapper.selectList(chunkLambdaQueryWrapper);
            BeanUtils.copyProperties(params, result);
            result.setFileExists(false);
            if (CollectionUtil.isEmpty(tcFileChunks)) {
                String path = saveFileEntity.getPath();
                String uploadId = getUploadId.apply(saveFileEntity);
                result.setFilePath(path);
                result.setUploadId(uploadId);
                result.setAlreadyChunkNumberList(new ArrayList<>());
            } else {
                TcFileChunk tcFileChunk = tcFileChunks.getFirst();
                result.setFilePath(tcFileChunk.getFilePath());
                result.setUploadId(tcFileChunk.getUploadId());
                List<Integer> alreadyChunkNumberList = tcFileChunks.stream().map(TcFileChunk::getChunkNumber).collect(Collectors.toList());
                result.setAlreadyChunkNumberList(alreadyChunkNumberList);
            }
        } else {
            result.setFileExists(true);
            result.setFileId(md5File.getId());
        }
        return result;
    }

    public static UploadChunkResult uploadChunk(UploadChunkParams params, Function<TcFileChunk,TcFileChunk> handleChunk){
        ValidationUtils.validateEntity(params);
        Integer chunkNumber = params.getChunkNumber();
        Integer chunkSize = params.getChunkSize();
        String uploadId = params.getUploadId();
        String md5 = params.getMd5();
        String fileName = params.getFileName();
        String filePath = params.getFilePath();
        LambdaQueryWrapper<TcFileChunk> chunkLambdaQueryWrapper = new LambdaQueryWrapper<>();
        chunkLambdaQueryWrapper.eq(TcFileChunk::getMd5, md5).eq(TcFileChunk::getChunkNumber, chunkNumber);
        TcFileChunk tcFileChunk = fileChunkMapper.selectOne(chunkLambdaQueryWrapper);
        UploadChunkResult result = new UploadChunkResult();
        BeanUtils.copyProperties(params, result);
        try {
            if (tcFileChunk == null) {
                tcFileChunk = new TcFileChunk();
                tcFileChunk.setId(SnowIdUtil.getSnowId());
                tcFileChunk.setChunkSize(chunkSize);
                tcFileChunk.setChunkNumber(chunkNumber);
                tcFileChunk.setFilePath(filePath);
                tcFileChunk.setMd5(md5);
                tcFileChunk.setFileName(fileName);
                tcFileChunk.setUploadId(uploadId);
                tcFileChunk.setCreateDate(new Date());
                tcFileChunk = handleChunk.apply(tcFileChunk);
                fileChunkMapper.insert(tcFileChunk);
            }
            result.setChunkId(tcFileChunk.getId());
            result.setEtag(tcFileChunk.getOther1());
            return result;
        } catch (Exception e) {
            String msg = StrUtil.format("文件->{},第{}块上传失败", fileName, chunkNumber);
            log.error(msg, e);
            throw new CommonException(msg);
        }
    }

    public static TcFile mergeChunk(MergeChunkParams params, Consumer<List<TcFileChunk>> mergeChunk){
        String uploadId = params.getUploadId();
        String fileName = params.getFileName();
        String md5 = params.getMd5();
        String filePath = params.getFilePath();
        FilePermissionEnum permission = FilePermissionEnum.mapping.get(params.getPermission());
        if (permission==null){
            permission=FilePermissionEnum.private_permission;
        }
        LambdaQueryWrapper<TcFileChunk> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(TcFileChunk::getUploadId,uploadId);
        List<TcFileChunk> tcFileChunks = fileChunkMapper.selectList(lambdaQueryWrapper);
        if (CollectionUtil.isEmpty(tcFileChunks)){
            throw new CommonException("uploadId对应数据不存在，无法合并大文件");
        }
        long fileSize=0L;
        for (TcFileChunk chunk : tcFileChunks) {
            fileSize = fileSize + chunk.getChunkSize();
        }
        mergeChunk.accept(tcFileChunks);
        String prefix= FileUtil.getPrefix(fileName);
        String suffix=FileUtil.getSuffix(fileName);
        TcFile tcFile=new TcFile();
        tcFile.setId(SnowIdUtil.getSnowId());
        tcFile.setFileSize(fileSize);
        tcFile.setStatus(FileStatusEnum.AVAILABLE.getValue());
        tcFile.setOriginalFileName(fileName);
        tcFile.setFileName(prefix);
        tcFile.setExtName(suffix);
        tcFile.setMd5(md5);
        tcFile.setPath(filePath);
        tcFile.setPermission(permission.getValue());
        tcFile.setCreateDate(new Date());
        tcFile.setCreateUser("system");
        tcFileMapper.insert(tcFile);
        fileChunkMapper.delete(lambdaQueryWrapper);
        return tcFile;
    }
}
