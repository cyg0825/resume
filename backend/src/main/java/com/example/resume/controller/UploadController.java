package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.service.FileStorageService;
import java.util.Map;
import lombok.Generated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/api/admin"})
public class UploadController {
   private final FileStorageService fileStorageService;

   @PostMapping({"/upload"})
   public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
      String url = this.fileStorageService.storeImage(file);
      return Result.success(Map.of("url", url));
   }

   @Generated
   public UploadController(final FileStorageService fileStorageService) {
      this.fileStorageService = fileStorageService;
   }
}
