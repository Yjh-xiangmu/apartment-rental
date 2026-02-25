package com.rental.controller;

import com.rental.common.Result;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/file")
public class FileController {

    // 获取项目根目录
    private final String projectPath = System.getProperty("user.dir");
    private final String uploadDir = projectPath + "/files/";

    @PostMapping("/upload")
    public Result upload(@RequestParam MultipartFile file) throws IOException {
        if (file.isEmpty()) return Result.error("文件为空");

        // 1. 自动创建文件夹 (解决你点击没反应的问题之一)
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) return Result.error("创建上传目录失败，请检查权限");
        }

        // 2. 生成文件名
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + suffix;

        // 3. 保存
        File dest = new File(uploadDir + newFileName);
        file.transferTo(dest);

        // 4. 返回路径 (前端可以直接用 /images/xxx.jpg 访问)
        String url = "/images/" + newFileName;
        return Result.success(url);
    }
}