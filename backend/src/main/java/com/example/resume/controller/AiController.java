package com.example.resume.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.resume.common.Result;
import com.example.resume.dto.AiChatRequest;
import com.example.resume.entity.AiChatHistory;
import com.example.resume.service.AiService;
import com.example.resume.service.SiteConfigService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.Generated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api"})
public class AiController {
   private final AiService aiService;
   private final SiteConfigService siteConfigService;

   @PostMapping({"/ai/chat"})
   public Result<Map<String, Object>> chat(@Valid @RequestBody AiChatRequest request) {
      return !Integer.valueOf(1).equals(this.siteConfigService.getConfig().getAiEnabled())
         ? Result.error(403, "AI 问答功能已关闭")
         : Result.success(this.aiService.chat(request));
   }

   @GetMapping({"/admin/ai/history"})
   public Result<Page<AiChatHistory>> history(
      @RequestParam(defaultValue = "1") long current, @RequestParam(defaultValue = "10") long size, @RequestParam(required = false) String sessionId
   ) {
      return Result.success(this.aiService.adminPage(current, size, sessionId));
   }

   @DeleteMapping({"/admin/ai/history/{id}"})
   public Result<Void> delete(@PathVariable Long id) {
      this.aiService.delete(id);
      return Result.success();
   }

   @DeleteMapping({"/admin/ai/history"})
   public Result<Void> clear() {
      this.aiService.clear();
      return Result.success();
   }

   @Generated
   public AiController(final AiService aiService, final SiteConfigService siteConfigService) {
      this.aiService = aiService;
      this.siteConfigService = siteConfigService;
   }
}
