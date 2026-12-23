package com.dms.device.controller;

import com.dms.device.common.Result;
import com.dms.device.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /** 上传图片/头像/设备图 */
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(defaultValue = "device") String module) {
        return Result.ok("上传成功", fileService.upload(file, module));
    }

    @DeleteMapping
    public Result<Void> delete(@RequestParam String objectName) {
        fileService.delete(objectName);
        return Result.ok();
    }

    @GetMapping("/presigned")
    public Result<String> presigned(@RequestParam String objectName) {
        return Result.ok(fileService.presignedUrl(objectName));
    }
}
