package com.example.project.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.example.project.common.FileUploadSecurity;
import com.example.project.common.Result;
import com.example.project.common.annotation.AutoLog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Hardened file upload & download controller with extension allowlist, size limit,
 * and canonical root-containment path-traversal protection.
 */
@RestController
@RequestMapping("/file")
@Slf4j
public class FileController {

    private static final String FILES_DIR = "/files/";

    @Value("${server.port:9090}")
    private String port;
    @Value("${file.download.ip:localhost}")
    private String downloadIp;

    @PostMapping("/upload")
    @AutoLog("上传文件")
    public Result upload(MultipartFile file) throws IOException {
        if (file == null) {
            return Result.error("上传文件不能为空");
        }
        String extName;
        try {
            extName = FileUploadSecurity.validateUpload(file.getOriginalFilename(), file.getSize(), false);
        } catch (IllegalArgumentException e) {
            log.warn("Rejected file upload {}: {}", file.getOriginalFilename(), e.getMessage());
            return Result.error(e.getMessage());
        }
        String uniFileFlag = IdUtil.fastSimpleUUID();
        String fileFullName = uniFileFlag + StrUtil.DOT + extName;
        Path uploadPath = FileUploadSecurity.resolveSafeDownloadPath(resolveFilesBaseDir(), fileFullName);
        log.info("upload: orig={}, size={}, stored={}", file.getOriginalFilename(), file.getSize(), fileFullName);

        try {
            File uploadFile = uploadPath.toFile();
            File parentFile = uploadFile.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }
            file.transferTo(uploadFile);
        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.error("文件上传失败");
        }

        String url = "http://" + downloadIp + ":" + port + "/file/download/" + fileFullName;
        return Result.success(url);
    }

    @AutoLog("富文本-上传图片")
    @PostMapping("/uploadImg")
    public Dict uploadImg(MultipartFile file) throws IOException {
        if (file == null) {
            return Dict.create().set("errno", 1).set("message", "上传文件不能为空");
        }
        String extName;
        try {
            extName = FileUploadSecurity.validateUpload(file.getOriginalFilename(), file.getSize(), true);
        } catch (IllegalArgumentException e) {
            log.warn("Rejected image upload {}: {}", file.getOriginalFilename(), e.getMessage());
            return Dict.create().set("errno", 1).set("message", e.getMessage());
        }
        String uniFileFlag = IdUtil.fastSimpleUUID();
        String fileFullName = uniFileFlag + StrUtil.DOT + extName;
        Path uploadPath = FileUploadSecurity.resolveSafeDownloadPath(resolveFilesBaseDir(), fileFullName);
        log.info("uploadImg: orig={}, size={}, stored={}", file.getOriginalFilename(), file.getSize(), fileFullName);

        try {
            File uploadFile = uploadPath.toFile();
            File parentFile = uploadFile.getParentFile();
            if (!parentFile.exists()) {
                parentFile.mkdirs();
            }
            file.transferTo(uploadFile);
        } catch (Exception e) {
            log.error("图片上传失败", e);
            return Dict.create().set("errno", 1);
        }

        String url = "http://" + downloadIp + ":" + port + "/file/download/" + fileFullName;
        return Dict.create().set("errno", 0).set("data", Dict.create().set("url", url));
    }

    @GetMapping("/download/{fileFullName}")
    @AutoLog("下载文件")
    public void downloadFile(@PathVariable String fileFullName,
                             HttpServletResponse response) throws IOException {
        Path safePath;
        try {
            safePath = FileUploadSecurity.resolveSafeDownloadPath(resolveFilesBaseDir(), fileFullName);
        } catch (IllegalArgumentException | SecurityException e) {
            log.warn("Blocked suspicious download request: {}", fileFullName);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid filename");
            return;
        }
        if (!Files.isRegularFile(safePath)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "File not found");
            return;
        }
        byte[] bytes = FileUtil.readBytes(safePath.toFile());
        response.addHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileFullName, "UTF-8"));
        response.addHeader("X-Content-Type-Options", "nosniff");
        OutputStream os = response.getOutputStream();
        os.write(bytes);
        os.flush();
        os.close();
    }

    private Path resolveFilesBaseDir() {
        File workDir = new File(System.getProperty("user.dir"));
        File filesDir = new File(workDir, FILES_DIR);
        File parentFilesDir = new File(workDir.getParentFile() == null ? workDir : workDir.getParentFile(), FILES_DIR);
        if (!filesDir.exists() && parentFilesDir.exists()) {
            filesDir = parentFilesDir;
        }
        return filesDir.toPath().toAbsolutePath().normalize();
    }
}
