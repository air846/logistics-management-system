package com.lms.controller;

import com.lms.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传下载控制器
 */
@Slf4j
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
@Tag(name = "文件管理", description = "文件上传下载接口")
public class FileController {
    
    @Value("${lms.file.upload-dir:./uploads}")
    private String uploadDir;
    
    @Value("${lms.file.max-size:10485760}") // 10MB
    private long maxFileSize;
    
    /**
     * 文件上传
     */
    @PostMapping("/upload")
    @Operation(summary = "文件上传", description = "上传单个文件")
    public ApiResponse<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            // 验证文件
            if (file.isEmpty()) {
                return ApiResponse.error("文件不能为空");
            }
            
            if (file.getSize() > maxFileSize) {
                return ApiResponse.error("文件大小不能超过10MB");
            }
            
            // 获取原始文件名
            String originalFilename = file.getOriginalFilename();
            if (!StringUtils.hasText(originalFilename)) {
                return ApiResponse.error("文件名不能为空");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (!isAllowedFileType(contentType)) {
                return ApiResponse.error("不支持的文件类型");
            }
            
            // 生成新文件名
            String fileExtension = getFileExtension(originalFilename);
            String newFileName = generateFileName() + fileExtension;
            
            // 创建上传目录
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // 保存文件
            Path filePath = uploadPath.resolve(newFileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // 构建响应
            Map<String, Object> result = new HashMap<>();
            result.put("originalName", originalFilename);
            result.put("fileName", newFileName);
            result.put("filePath", filePath.toString());
            result.put("fileSize", file.getSize());
            result.put("contentType", contentType);
            result.put("downloadUrl", "/files/download/" + newFileName);
            
            log.info("文件上传成功: {} -> {}", originalFilename, newFileName);
            return ApiResponse.success("上传成功", result);
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            return ApiResponse.error("文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量文件上传
     */
    @PostMapping("/upload/batch")
    @Operation(summary = "批量文件上传", description = "上传多个文件")
    public ApiResponse<Map<String, Object>> uploadFiles(@RequestParam("files") MultipartFile[] files) {
        try {
            if (files.length == 0) {
                return ApiResponse.error("请选择要上传的文件");
            }
            
            if (files.length > 10) {
                return ApiResponse.error("一次最多只能上传10个文件");
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("successCount", 0);
            result.put("failCount", 0);
            result.put("files", new HashMap<String, Object>());
            
            for (MultipartFile file : files) {
                try {
                    ApiResponse<Map<String, Object>> uploadResult = uploadFile(file);
                    if (uploadResult.getCode() == 0) {
                        ((Map<String, Object>) result.get("files")).put(file.getOriginalFilename(), uploadResult.getData());
                        result.put("successCount", (Integer) result.get("successCount") + 1);
                    } else {
                        result.put("failCount", (Integer) result.get("failCount") + 1);
                    }
                } catch (Exception e) {
                    result.put("failCount", (Integer) result.get("failCount") + 1);
                    log.error("文件上传失败: {}", file.getOriginalFilename(), e);
                }
            }
            
            return ApiResponse.success("批量上传完成", result);
            
        } catch (Exception e) {
            log.error("批量文件上传失败", e);
            return ApiResponse.error("批量上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 文件下载
     */
    @GetMapping("/download/{fileName}")
    @Operation(summary = "文件下载", description = "根据文件名下载文件")
    public ResponseEntity<Resource> downloadFile(@PathVariable("fileName") String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            
            // 获取文件的MIME类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                    .body(resource);
                    
        } catch (MalformedURLException e) {
            log.error("文件下载失败: {}", fileName, e);
            return ResponseEntity.badRequest().build();
        } catch (IOException e) {
            log.error("文件下载失败: {}", fileName, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 文件预览
     */
    @GetMapping("/preview/{fileName}")
    @Operation(summary = "文件预览", description = "在线预览文件")
    public ResponseEntity<Resource> previewFile(@PathVariable("fileName") String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            
            // 获取文件的MIME类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(resource);
                    
        } catch (Exception e) {
            log.error("文件预览失败: {}", fileName, e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 删除文件
     */
    @DeleteMapping("/{fileName}")
    @Operation(summary = "删除文件", description = "根据文件名删除文件")
    public ApiResponse<Void> deleteFile(@PathVariable("fileName") String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", fileName);
                return ApiResponse.success("删除成功");
            } else {
                return ApiResponse.error("文件不存在");
            }
            
        } catch (IOException e) {
            log.error("文件删除失败: {}", fileName, e);
            return ApiResponse.error("删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 生成文件名
     */
    private String generateFileName() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return timestamp + "_" + uuid;
    }
    
    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex > 0 ? fileName.substring(lastDotIndex) : "";
    }
    
    /**
     * 验证文件类型
     */
    private boolean isAllowedFileType(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return false;
        }
        
        // 允许的文件类型
        String[] allowedTypes = {
            "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp",
            "application/pdf",
            "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint", "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "text/plain", "text/csv",
            "application/zip", "application/x-rar-compressed"
        };
        
        for (String allowedType : allowedTypes) {
            if (contentType.startsWith(allowedType)) {
                return true;
            }
        }
        
        return false;
    }
}
