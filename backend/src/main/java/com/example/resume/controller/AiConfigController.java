package com.example.resume.controller;

import com.example.resume.common.Result;
import com.example.resume.dto.AiSettings;
import com.example.resume.service.AiConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 配置：后台「主题与站点 → AI 设置」读写。
 * 保存后立即生效（覆盖 application.yml 中的默认值并写入 ai_config 表）。
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AiConfigController {

    private final AiConfigService aiConfigService;

    @GetMapping("/ai-config")
    public Result<AiSettings> get() {
        return Result.success(aiConfigService.getSettings());
    }

    @PutMapping("/ai-config")
    public Result<Void> update(@RequestBody AiSettings settings) {
        aiConfigService.update(settings);
        return Result.success();
    }
}
