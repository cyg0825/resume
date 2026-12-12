package com.example.resume.service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ConcurrentHashMap;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AssetVersionService {
   @Generated
   private static final Logger log = LoggerFactory.getLogger(AssetVersionService.class);
   @Value("${app.upload.dir:./uploads}")
   private String uploadDir;
   @Value("${app.upload.url-prefix:/uploads}")
   private String urlPrefix;
   private Path uploadRoot;
   private final ConcurrentHashMap<String, long[]> cache = new ConcurrentHashMap<>();
   private static final long TTL_MS = 3000L;

   @PostConstruct
   void init() {
      this.uploadRoot = Paths.get(this.uploadDir).toAbsolutePath().normalize();
      log.info("资源指纹服务就绪: root={}, prefix={}", this.uploadRoot, this.urlPrefix);
   }

   public String decorate(String url) {
      String clean = stripVersion(url);
      if (clean == null || clean.isBlank()) {
         return clean;
      } else if (!clean.startsWith(this.urlPrefix + "/")) {
         return clean;
      } else {
         String rel = clean.substring(this.urlPrefix.length() + 1);
         Long version = this.versionOf(rel);
         return version == null ? clean : clean + "?v=" + version;
      }
   }

   private Long versionOf(String relativePath) {
      long now = System.currentTimeMillis();
      long[] hit = this.cache.get(relativePath);
      if (hit != null && now - hit[1] < 3000L) {
         return hit[0] == 0L ? null : hit[0];
      } else {
         File file = this.uploadRoot.resolve(relativePath).toFile();
         long mtime = file.isFile() ? file.lastModified() : 0L;
         this.cache.put(relativePath, new long[]{mtime, now});
         return mtime == 0L ? null : mtime;
      }
   }

   public long refresh() {
      int size = this.cache.size();
      this.cache.clear();
      long ts = System.currentTimeMillis();
      log.info("资源指纹缓存已清空（{} 项），全站图片版本已刷新", size);
      return ts;
   }

   public static String stripVersion(String url) {
      if (url == null) {
         return null;
      } else {
         int q = url.indexOf(63);
         if (q < 0) {
            return url;
         } else {
            String base = url.substring(0, q);
            String query = url.substring(q + 1);
            StringBuilder kept = new StringBuilder();

            String[] var8;
            for (String pair : var8 = query.split("&")) {
               if (!pair.isEmpty() && !pair.startsWith("v=")) {
                  if (kept.length() > 0) {
                     kept.append('&');
                  }

                  kept.append(pair);
               }
            }

            return kept.length() == 0 ? base : base + "?" + kept;
         }
      }
   }
}
