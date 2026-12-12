package com.example.resume.service;

import com.example.resume.common.BusinessException;
import com.example.resume.util.ImageCompressUtil;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(FileStorageService.class);
   private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp", ".svg", ".bmp");
   @Value("${app.upload.dir}")
   private String uploadDir;
   @Value("${app.upload.url-prefix}")
   private String urlPrefix;

   @PostConstruct
   public void init() {
      String absolute = Paths.get(this.uploadDir).toAbsolutePath().normalize().toString();

      boolean writable;
      try {
         Files.createDirectories(Paths.get(absolute));
         writable = Files.isWritable(Paths.get(absolute));
      } catch (Exception var4) {
         writable = false;
      }

      log.info("========== 文件上传目录配置生效: uploadDir={} | 绝对路径={} | 可写={} ==========", new Object[]{this.uploadDir, absolute, writable});
   }

   public String storeImage(MultipartFile file) {
      if (file != null && !file.isEmpty()) {
         String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
         String extension = "";
         int dot = original.lastIndexOf(46);
         if (dot >= 0) {
            extension = original.substring(dot).toLowerCase();
         }

         if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(400, "仅支持图片格式：jpg/jpeg/png/gif/webp/svg/bmp");
         } else {
            String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
            String baseName = UUID.randomUUID().toString().replace("-", "");
            byte[] compressed = null;

            try {
               compressed = ImageCompressUtil.compressIfNeeded(file.getBytes(), extension);
            } catch (IOException var15) {
               log.warn("读取上传文件失败，改用原样保存: {}", var15.getMessage());
            }

            String savedExt = compressed != null ? ".jpg" : extension;
            String fileName = baseName + savedExt;
            Path targetDir = Paths.get(this.uploadDir, datePart);
            Path targetFile = targetDir.resolve(fileName);

            try {
               Files.createDirectories(targetDir);
               if (!Files.isWritable(targetDir)) {
                  log.error("上传目录不可写: {}（运行用户={}）", targetDir.toAbsolutePath(), System.getProperty("user.name"));
                  throw new BusinessException(
                     500,
                     "上传目录不可写: "
                        + targetDir.toAbsolutePath()
                        + "（当前运行用户: "
                        + System.getProperty("user.name")
                        + "）。请在服务器执行: chown -R "
                        + System.getProperty("user.name")
                        + ":"
                        + System.getProperty("user.name")
                        + " "
                        + Paths.get(this.uploadDir).toAbsolutePath()
                        + " && chmod -R 755 "
                        + Paths.get(this.uploadDir).toAbsolutePath()
                  );
               }

               if (compressed != null) {
                  Files.write(targetFile, compressed);
                  log.info("图片已压缩保存: {} (原始 {}KB → {}KB)", new Object[]{fileName, file.getSize() / 1024L, compressed.length / 1024});
               } else {
                  file.transferTo(targetFile.toAbsolutePath().toFile());
               }
            } catch (BusinessException var16) {
               throw var16;
            } catch (IOException var17) {
               log.error("图片保存失败，目标路径: {}", targetFile.toAbsolutePath(), var17);
               boolean permissionDenied = var17 instanceof AccessDeniedException
                  || var17.getMessage() != null && var17.getMessage().contains("Permission denied");
               String hint = permissionDenied
                  ? "（权限不足，请在服务器执行: chown -R "
                     + System.getProperty("user.name")
                     + ":"
                     + System.getProperty("user.name")
                     + " "
                     + Paths.get(this.uploadDir).toAbsolutePath()
                     + " && chmod -R 755 "
                     + Paths.get(this.uploadDir).toAbsolutePath()
                     + "）"
                  : "";
               throw new BusinessException(
                  500, "文件保存失败: 目标目录=" + targetDir.toAbsolutePath() + " | 原因(" + var17.getClass().getSimpleName() + "): " + var17.getMessage() + hint
               );
            }

            return this.urlPrefix + "/" + datePart + "/" + fileName;
         }
      } else {
         throw new BusinessException(400, "上传文件不能为空");
      }
   }
}
