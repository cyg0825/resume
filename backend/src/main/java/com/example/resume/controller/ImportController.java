package com.example.resume.controller;

import com.example.resume.common.BusinessException;
import com.example.resume.common.Result;
import com.example.resume.service.ResumeImportService;
import java.io.IOException;
import lombok.Generated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/api/admin/import"})
public class ImportController {
   private final ResumeImportService resumeImportService;

   @PostMapping({"/pdf"})
   public Result<ResumeImportService.ImportResult> importPdf(@RequestParam("file") MultipartFile file) {
      if (file != null && !file.isEmpty()) {
         String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "简历.pdf";
         if (!filename.toLowerCase().endsWith(".pdf")) {
            throw new BusinessException(400, "仅支持 PDF 格式文件");
         } else {
            try {
               return Result.success(this.resumeImportService.importPdf(file.getBytes(), filename));
            } catch (IOException var4) {
               throw new BusinessException(500, "文件读取失败：" + var4.getMessage());
            }
         }
      } else {
         throw new BusinessException(400, "请选择要导入的 PDF 文件");
      }
   }

   @Generated
   public ImportController(final ResumeImportService resumeImportService) {
      this.resumeImportService = resumeImportService;
   }
}
