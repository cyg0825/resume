package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.service.AssetVersionService;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import lombok.Generated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin/cache"})
public class CacheController {
   private final AssetVersionService assetVersionService;

   @PostMapping({"/refresh"})
   public Result<Map<String, Object>> refresh() {
      long ts = this.assetVersionService.refresh();
      String time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(ts));
      return Result.success(Map.of("refreshedAt", time, "message", "缓存已刷新，全站图片将按最新文件重新加载"));
   }

   @Generated
   public CacheController(final AssetVersionService assetVersionService) {
      this.assetVersionService = assetVersionService;
   }
}
