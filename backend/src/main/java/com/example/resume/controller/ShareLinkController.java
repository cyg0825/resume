package com.example.resume.controller;

import com.example.resume.common.BusinessException;
import com.example.resume.common.Result;
import com.example.resume.common.SimpleRateLimiter;
import com.example.resume.dto.ShareLinkCreateRequest;
import com.example.resume.dto.ShareTokenUpdateRequest;
import com.example.resume.entity.ResumeVersion;
import com.example.resume.entity.ShareLink;
import com.example.resume.mapper.ResumeVersionMapper;
import com.example.resume.service.ShareLinkService;
import com.example.resume.util.IpUtils;
import com.example.resume.vo.ShareAccessVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Generated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api"})
public class ShareLinkController {
   private final ShareLinkService shareLinkService;
   private final SimpleRateLimiter rateLimiter;
   private final ResumeVersionMapper resumeVersionMapper;

   @GetMapping({"/share/access"})
   public Result<ShareAccessVO> access(@RequestParam String token, HttpServletRequest request) {
      String ip = IpUtils.getClientIp(request);
      if (!this.rateLimiter.allow("share-access:" + ip)) {
         throw new BusinessException(429, "访问过于频繁，请稍后再试");
      } else {
         return Result.success(this.shareLinkService.accessByToken(token, ip));
      }
   }

   /** 本机打开首页时自动换取访问令牌；只允许回环地址调用，避免公网暴露 */
   @GetMapping({"/share/latest"})
   public Result<Map<String, String>> latest(HttpServletRequest request) {
      String ip = IpUtils.getClientIp(request);
      boolean local = "127.0.0.1".equals(ip) || "::1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip);
      if (!local) {
         throw new BusinessException(403, "仅本机可获取默认访问链接");
      }
      LocalDateTime now = LocalDateTime.now();
      // 只挑版本仍然存在的链接，避免指向已删除版本导致打开是空白页
      List<ShareLink> usable = new ArrayList<>();
      for (ShareLink link : this.shareLinkService.list()) {
         boolean valid = Integer.valueOf(1).equals(link.getEnabled())
               && (link.getExpireTime() == null || link.getExpireTime().isAfter(now))
               && (link.getMaxViews() == null || link.getViewCount() == null
                     || link.getViewCount() < link.getMaxViews());
         if (!valid) {
            continue;
         }
         if (link.getVersionId() != null
               && this.resumeVersionMapper.selectById(link.getVersionId()) == null) {
            continue;
         }
         usable.add(link);
      }
      if (usable.isEmpty()) {
         throw new BusinessException(404, "还没有可用的专属链接，请先在后台生成");
      }
      ShareLink chosen = usable.get(0);
      for (ShareLink link : usable) {
         ResumeVersion version = link.getVersionId() == null ? null
               : this.resumeVersionMapper.selectById(link.getVersionId());
         if (version != null && Integer.valueOf(1).equals(version.getIsDefault())) {
            chosen = link;
            break;
         }
      }
      Map<String, String> data = new HashMap<>();
      data.put("token", chosen.getToken());
      return Result.success(data);
   }

   @GetMapping({"/admin/share-links"})
   public Result<List<ShareLink>> list() {
      return Result.success(this.shareLinkService.list());
   }

   @PostMapping({"/admin/share-links"})
   public Result<ShareLink> create(@Valid @RequestBody ShareLinkCreateRequest request) {
      return Result.success(this.shareLinkService.create(request));
   }

   @PutMapping({"/admin/share-links/{id}/disable"})
   public Result<Void> disable(@PathVariable Long id) {
      this.shareLinkService.disable(id);
      return Result.success();
   }

   @PutMapping({"/admin/share-links/{id}/token"})
   public Result<ShareLink> updateToken(@PathVariable Long id, @Valid @RequestBody ShareTokenUpdateRequest request) {
      return Result.success(this.shareLinkService.updateToken(id, request.getToken()));
   }

   @Generated
   public ShareLinkController(final ShareLinkService shareLinkService, final SimpleRateLimiter rateLimiter,
         final ResumeVersionMapper resumeVersionMapper) {
      this.shareLinkService = shareLinkService;
      this.rateLimiter = rateLimiter;
      this.resumeVersionMapper = resumeVersionMapper;
   }
}
