package com.example.resume.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.resume.dto.AiSettings;
import com.example.resume.entity.AiConfig;
import com.example.resume.mapper.AiConfigMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * AI 配置读写：
 * 1. 启动时把数据库里的配置应用到 AiService / ResumeImportService（覆盖 application.yml 默认值）；
 * 2. 后台保存配置后立即热生效，无需重启；
 * 3. 数据库没有记录时，沿用 application.yml 的值。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiConfigService {

    private final AiConfigMapper aiConfigMapper;
    private final AiService aiService;
    private final ResumeImportService resumeImportService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void loadOnStartup() {
        try {
            AiSettings settings = readFromDb();
            if (settings != null) {
                apply(settings);
                log.info("已加载数据库中的 AI 配置：model={}, timeout={}ms", settings.getModel(), settings.getTimeout());
            }
        } catch (Exception e) {
            log.warn("加载 AI 配置失败，沿用配置文件默认值: {}", e.getMessage());
        }
    }

    /** 当前生效的配置：优先数据库，其次 application.yml */
    public AiSettings getSettings() {
        AiSettings settings = null;
        try {
            settings = readFromDb();
        } catch (Exception e) {
            log.warn("读取 AI 配置失败: {}", e.getMessage());
        }
        return settings != null ? settings : currentFromServices();
    }

    /** 保存并立即生效 */
    public void update(AiSettings settings) {
        if (settings == null) {
            return;
        }
        apply(settings);
        try {
            String json = objectMapper.writeValueAsString(settings);
            AiConfig record = new AiConfig();
            record.setId(1L);
            record.setConfigJson(json);
            record.setUpdateTime(LocalDateTime.now());
            if (aiConfigMapper.selectById(1L) == null) {
                aiConfigMapper.insert(record);
            } else {
                aiConfigMapper.updateById(record);
            }
        } catch (Exception e) {
            log.warn("保存 AI 配置失败: {}", e.getMessage());
            throw new IllegalStateException("保存 AI 配置失败：" + e.getMessage(), e);
        }
    }

    private AiSettings readFromDb() throws Exception {
        AiConfig record = aiConfigMapper.selectOne(new LambdaQueryWrapper<AiConfig>()
                .eq(AiConfig::getId, 1L)
                .last("LIMIT 1"));
        if (record == null || record.getConfigJson() == null || record.getConfigJson().isBlank()) {
            return null;
        }
        return objectMapper.readValue(record.getConfigJson(), AiSettings.class);
    }

    private void apply(AiSettings settings) {
        aiService.applySettings(settings);
        resumeImportService.applySettings(settings);
    }

    private AiSettings currentFromServices() {
        AiSettings settings = aiService.currentSettings();
        settings.setImportModel(resumeImportService.currentImportModel());
        return settings;
    }
}
