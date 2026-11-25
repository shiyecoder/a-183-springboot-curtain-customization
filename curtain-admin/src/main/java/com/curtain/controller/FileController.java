package com.curtain.controller;

import com.curtain.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 * 处理图片和文件上传，保存到D盘指定目录
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /**
     * 文件上传
     * @param file 上传的文件
     * @return 文件访问URL
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }
        try {
            // 获取原始文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            String ext = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                ext = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            // 生成新的文件名（UUID防止重名）
            String newFilename = UUID.randomUUID().toString().replace("-", "") + ext;
            // 确保上传目录存在
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            // 保存文件
            File destFile = new File(uploadPath + newFilename);
            file.transferTo(destFile);
            // 返回文件名（前端显示时拼接 /uploads/ 前缀）
            return Result.success("上传成功", newFilename);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
}
